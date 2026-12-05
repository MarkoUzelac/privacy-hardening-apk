package com.markouzelac.privacyhardening.dns

import android.content.Context
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.feeds.FeedKind
import com.markouzelac.privacyhardening.feeds.FeedStore
import com.markouzelac.privacyhardening.feeds.Feeds
import com.markouzelac.privacyhardening.scan.TrackerSignatures
import java.util.concurrent.Executors

/**
 * Holds the active blocklists. Bundled lists (assets/blocklists) always load, so the app works
 * offline from the first start; downloaded feeds are merged on top. The active matcher is swapped
 * atomically after a reload, so DNS filtering never sees a half-built list.
 */
object Blocklists {

    @Volatile var matcher: DomainMatcher = DomainMatcher()
        private set
    @Volatile var spywarePackages: Set<String> = emptySet()
        private set
    @Volatile var trackerSignatures: TrackerSignatures = TrackerSignatures(emptyList())
        private set
    @Volatile var loaded = false
        private set

    private val exec = Executors.newSingleThreadExecutor()

    fun reloadAsync(ctx: Context, then: (() -> Unit)? = null) {
        val app = ctx.applicationContext
        exec.execute { reload(app); then?.invoke() }
    }

    fun ensureLoaded(ctx: Context) { if (!loaded) reload(ctx.applicationContext) }

    @Synchronized
    fun reload(ctx: Context) {
        val m = DomainMatcher()
        m.protected = asset(ctx, "protected_domains.txt").toSet()
        val pkgs = HashSet<String>()
        val store = FeedStore(ctx)
        val prefs = Prefs(ctx)

        m.add(DomainMatcher.Category.SPYWARE_IOC, asset(ctx, "blocklists/spyware_ioc_bundled.txt"))
        m.add(DomainMatcher.Category.TRACKER, asset(ctx, "blocklists/trackers_bundled.txt"))
        pkgs.addAll(asset(ctx, "blocklists/spyware_packages.txt"))

        for (f in Feeds.ALL) {
            if (!store.meta(f).enabled) continue
            val cat = when (f.kind) {
                FeedKind.SPYWARE -> DomainMatcher.Category.SPYWARE_IOC
                FeedKind.MALWARE -> DomainMatcher.Category.MALWARE
                FeedKind.TRACKERS -> DomainMatcher.Category.TRACKER
                FeedKind.SCANNER -> null
            } ?: continue
            m.add(cat, store.readDomains(f))
            if (f.kind == FeedKind.SPYWARE) pkgs.addAll(store.readPackages(f))
        }
        m.add(DomainMatcher.Category.CUSTOM, prefs.lines(prefs.customBlocklist))
        m.allow(prefs.lines(prefs.allowlist))

        val exodus = Feeds.byId("exodus_trackers")!!
        val raw = store.rawFile(exodus).takeIf { it.exists() && store.meta(exodus).enabled }?.readText()
        var sigs = raw?.let { TrackerSignatures.parseCondensed(it) }.orEmpty()
        if (sigs.size < 100) sigs = TrackerSignatures.parseCondensed(assetText(ctx, "exodus_trackers.json"))

        matcher = m
        spywarePackages = pkgs
        trackerSignatures = TrackerSignatures(sigs)
        loaded = true
        EventLog.add(tr(
            "Popisi učitani: ${m.size(DomainMatcher.Category.SPYWARE_IOC)} spyware IOC, ${m.size(DomainMatcher.Category.MALWARE)} malware, ${m.size(DomainMatcher.Category.TRACKER)} tracker domena, ${sigs.size} SDK potpisa",
            "Lists loaded: ${m.size(DomainMatcher.Category.SPYWARE_IOC)} spyware IOC, ${m.size(DomainMatcher.Category.MALWARE)} malware, ${m.size(DomainMatcher.Category.TRACKER)} tracker domains, ${sigs.size} SDK signatures"))
    }

    private fun asset(ctx: Context, name: String): List<String> =
        assetText(ctx, name).lineSequence().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }.toList()

    fun assetText(ctx: Context, name: String): String =
        runCatching { ctx.assets.open(name).bufferedReader().use { it.readText() } }.getOrDefault("")
}
