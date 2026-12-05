package com.markouzelac.privacyhardening.ui

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.markouzelac.privacyhardening.BuildConfig
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.DnsVpnService
import com.markouzelac.privacyhardening.work.Schedules

class SettingsActivity : Activity() {
    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        val col = Ui.screen(this, tr("Postavke", "Settings"), "v${BuildConfig.VERSION_NAME}")

        col.addView(Ui.section(this, tr("DNS", "DNS")))
        val resolvers = listOf(
            "9.9.9.9" to "Quad9 (9.9.9.9) – " + tr("blokira malware, bez zapisivanja IP-a", "blocks malware, no IP logging"),
            "1.1.1.2" to "Cloudflare for Families (1.1.1.2) – " + tr("blokira malware", "blocks malware"),
            "1.1.1.1" to "Cloudflare (1.1.1.1)",
            "8.8.8.8" to "Google (8.8.8.8)",
        )
        val curIdx = resolvers.indexOfFirst { it.first == prefs.upstreamDns }.coerceAtLeast(0)
        col.addView(Ui.button(this, tr("Resolver: ", "Resolver: ") + resolvers[curIdx].second) {
            AlertDialog.Builder(this).setTitle(tr("Odaberite DNS resolver", "Choose DNS resolver"))
                .setSingleChoiceItems(resolvers.map { it.second }.toTypedArray(), curIdx) { d, which ->
                    prefs.upstreamDns = resolvers[which].first
                    EventLog.add(tr("DNS resolver: ", "DNS resolver: ") + prefs.upstreamDns)
                    if (DnsVpnService.running) { DnsVpnService.stop(this); DnsVpnService.start(this) }
                    d.dismiss(); recreate()
                }.show()
        })
        col.addView(Ui.switch(this, tr("Pokreni zaštitu nakon ponovnog pokretanja", "Start protection after reboot"), prefs.autoStartOnBoot) { prefs.autoStartOnBoot = it })

        col.addView(Ui.section(this, tr("Vlastiti popisi", "Own lists")))
        col.addView(Ui.text(this, tr("Dopuštene domene (jedna po retku; uključuje poddomene):", "Allowed domains (one per line; includes subdomains):"), 13f, Ui.MUTED))
        val allow = Ui.input(this, prefs.allowlist, "example.com", multiline = true)
        col.addView(allow)
        col.addView(Ui.text(this, tr("Dodatno blokirane domene:", "Extra blocked domains:"), 13f, Ui.MUTED))
        val block = Ui.input(this, prefs.customBlocklist, "tracker.example", multiline = true)
        col.addView(block)

        col.addView(Ui.section(this, tr("API ključevi (opcionalno)", "API keys (optional)")))
        col.addView(Ui.text(this, tr("abuse.ch Auth-Key (besplatno na auth.abuse.ch) – za izravne URLhaus i ThreatFox feedove:",
            "abuse.ch Auth-Key (free at auth.abuse.ch) – for direct URLhaus and ThreatFox feeds:"), 13f, Ui.MUTED))
        val abuse = Ui.input(this, prefs.abuseChKey, "Auth-Key", secret = true)
        col.addView(abuse)
        col.addView(Ui.text(this, tr("Google Safe Browsing API ključ – samo za \"Provjeri poveznicu\". Pazite: provjerene poveznice šalju se Googleu.",
            "Google Safe Browsing API key – only for \"Check a link\". Note: checked links are sent to Google."), 13f, Ui.MUTED))
        val gsb = Ui.input(this, prefs.safeBrowsingKey, "API key", secret = true)
        col.addView(gsb)

        col.addView(Ui.button(this, tr("Spremi", "Save"), primary = true) {
            prefs.allowlist = allow.text.toString()
            prefs.customBlocklist = block.text.toString()
            prefs.abuseChKey = abuse.text.toString()
            prefs.safeBrowsingKey = gsb.text.toString()
            DnsVpnService.reload(this)
            com.markouzelac.privacyhardening.dns.Blocklists.reloadAsync(this)
            Toast.makeText(this, tr("Spremljeno", "Saved"), Toast.LENGTH_SHORT).show()
        })

        col.addView(Ui.section(this, tr("Raspored", "Schedule")))
        val feedOpts = listOf(12, 24, 72)
        col.addView(Ui.button(this, tr("Osvježavanje feedova: svakih ${prefs.feedIntervalHours} h", "Feed refresh: every ${prefs.feedIntervalHours} h")) {
            AlertDialog.Builder(this).setItems(feedOpts.map { "$it h" }.toTypedArray()) { _, w ->
                prefs.feedIntervalHours = feedOpts[w]; Schedules.ensure(this); recreate()
            }.show()
        })
        val adOpts = listOf(0, 7, 14, 30)
        col.addView(Ui.button(this, tr("Podsjetnik za oglasni ID: ", "Ad-ID reminder: ") +
            if (prefs.adIdReminderDays == 0) tr("isključen", "off") else tr("svakih ${prefs.adIdReminderDays} dana", "every ${prefs.adIdReminderDays} days")) {
            AlertDialog.Builder(this).setItems(adOpts.map { if (it == 0) tr("Isključeno", "Off") else tr("$it dana", "$it days") }.toTypedArray()) { _, w ->
                prefs.adIdReminderDays = adOpts[w]; Schedules.ensure(this); recreate()
            }.show()
        })
        col.addView(Ui.switch(this, tr("Provjeri nove i ažurirane aplikacije", "Check new and updated apps"), prefs.installWatchEnabled) { prefs.installWatchEnabled = it })

        col.addView(Ui.section(this, tr("SMS upozorenja", "SMS alerts")))
        if (BuildConfig.SMS_GUARD) {
            col.addView(Ui.text(this, tr(
                "Kad stigne SMS s poveznicom, aplikacija je lokalno provjeri i upozori vas. Sadržaj SMS-a se ne sprema i ne šalje nikamo. Dozvola za kontakte je opcionalna (za prepoznavanje nepoznatih brojeva).",
                "When an SMS with a link arrives, the app checks it locally and warns you. SMS content is not stored or sent anywhere. Contacts permission is optional (to recognise unknown numbers)."), 13f, Ui.MUTED))
            col.addView(Ui.switch(this, tr("Upozori na poveznice u SMS-ovima", "Warn about links in SMS"), prefs.smsAlertsEnabled) { on ->
                prefs.smsAlertsEnabled = on
                if (on) {
                    val need = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_CONTACTS)
                        .filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
                    if (need.isNotEmpty()) requestPermissions(need.toTypedArray(), 31)
                }
            })
        } else {
            col.addView(Ui.text(this, tr(
                "Ova (standardna) verzija ne čita SMS-ove – Google Play dopušta SMS dozvole samo zadanim SMS aplikacijama. Koristite \"Provjeri poveznicu / SMS\" ili Dijeli → ova aplikacija. Automatska upozorenja postoje u zasebnoj \"smsguard\" verziji za ručnu instalaciju (vidi README).",
                "This (standard) build does not read SMS – Google Play allows SMS permissions only for default SMS apps. Use \"Check a link / SMS\" or Share → this app. Automatic alerts exist in the separate sideload-only \"smsguard\" build (see README)."), 13f, Ui.MUTED))
        }

        col.addView(Ui.section(this, "Pro"))
        col.addView(Ui.switch(this, tr("Otključaj Pro (open-source verzija: besplatno)", "Unlock Pro (open-source build: free)"), prefs.proUnlocked) {
            prefs.proUnlocked = it
            if (!it) prefs.paranoiaEnabled = false
            DnsVpnService.reload(this)
        })

        col.addView(Ui.section(this, tr("Ostalo", "Other")))
        col.addView(Ui.button(this, tr("Jezik aplikacije (HR / EN)", "App language (HR / EN)")) { SystemScreens.appLanguage(this) })
        col.addView(Ui.button(this, tr("Obriši zapisnik", "Clear log")) { EventLog.clear(); Toast.makeText(this, "OK", Toast.LENGTH_SHORT).show() })
        col.addView(Ui.button(this, tr("Izvorni kod i dokumentacija (GitHub)", "Source code and docs (GitHub)")) {
            SystemScreens.openUrl(this, "https://github.com/MarkoUzelac/privacy-hardening-apk")
        })
        col.addView(Ui.text(this, tr(
            "Privatnost: bez telemetrije, analitike, oglasa i računa. Mrežni promet aplikacije: DNS upiti prema odabranom resolveru, preuzimanje javnih feedova (HTTPS) i, samo ako ste unijeli ključ, Safe Browsing provjere.",
            "Privacy: no telemetry, analytics, ads or accounts. App network traffic: DNS queries to the chosen resolver, downloads of public feeds (HTTPS) and, only if you entered a key, Safe Browsing checks."), 12f, Ui.MUTED).apply { setPadding(0, 24, 0, 0) })
        if (Build.VERSION.SDK_INT < 29) col.addView(Ui.text(this, tr("Android < 10: vatrozid po aplikaciji nije dostupan.", "Android < 10: per-app firewall unavailable."), 12f, Ui.WARN))
    }
}
