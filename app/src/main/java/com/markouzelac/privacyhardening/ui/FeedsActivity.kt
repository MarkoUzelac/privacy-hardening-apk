package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.DnsVpnService
import com.markouzelac.privacyhardening.feeds.FeedKey
import com.markouzelac.privacyhardening.feeds.FeedKind
import com.markouzelac.privacyhardening.feeds.FeedStore
import com.markouzelac.privacyhardening.feeds.FeedUpdater
import com.markouzelac.privacyhardening.feeds.Feeds
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.Executors

/** "Feedovi prijetnji": which public lists are active, when each was last refreshed, and errors. */
class FeedsActivity : Activity() {
    private lateinit var list: LinearLayout
    private val main = Handler(Looper.getMainLooper())
    private val bg = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = Ui.screen(this, tr("Feedovi prijetnji", "Threat feeds"),
            tr("Popisi se osvježavaju sami (zadano svaka 24 h). Ako preuzimanje ne uspije ili izgleda neispravno, zadržava se zadnja dobra verzija. Ugrađeni popisi rade i bez interneta.",
                "Lists refresh automatically (default every 24 h). If a download fails or looks broken, the last good copy is kept. Bundled lists work offline."))
        col.addView(Ui.button(this, tr("Osvježi sve sada", "Refresh all now"), primary = true) { refresh(null) })
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(list)
        col.addView(Ui.text(this, tr(
            "Napomena: abuse.ch (URLhaus, ThreatFox) od 21.10.2026. traži besplatni Auth-Key za izravna preuzimanja – unesite ga u Postavkama. Bez ključa koristi se zrcalo URLhausa (malware-filter). Google Safe Browsing koristi se samo za provjeru poveznica, uz vaš vlastiti API ključ.",
            "Note: since 21 Oct 2026 abuse.ch (URLhaus, ThreatFox) requires a free Auth-Key for direct downloads – enter it in Settings. Without a key the URLhaus mirror (malware-filter) is used. Google Safe Browsing is only used for link checks, with your own API key."),
            12f, Ui.MUTED).apply { setPadding(0, 24, 0, 0) })
        render()
    }

    private fun refresh(id: String?) {
        EventLog.add(tr("Ručno osvježavanje feedova…", "Manual feed refresh…"))
        bg.execute {
            FeedUpdater.updateAll(this, force = true, onlyId = id)
            DnsVpnService.reload(this)
            main.post { render() }
        }
    }

    private fun render() {
        list.removeAllViews()
        val store = FeedStore(this)
        val prefs = Prefs(this)
        val df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        for (kind in FeedKind.values()) {
            list.addView(Ui.section(this, when (kind) {
                FeedKind.SPYWARE -> tr("Komercijalni spyware (IOC)", "Mercenary spyware (IOC)")
                FeedKind.MALWARE -> tr("Malware i phishing", "Malware & phishing")
                FeedKind.TRACKERS -> tr("Oglasi i praćenje", "Ads & tracking")
                FeedKind.SCANNER -> tr("Potpisi za skener aplikacija", "App scanner signatures")
            }))
            for (f in Feeds.ALL.filter { it.kind == kind }) {
                val m = store.meta(f)
                val card = Ui.card(this, if (m.error != null && m.enabled) Ui.WARN else null)
                card.addView(Ui.switch(this, tr(f.nameHr, f.nameEn), m.enabled) { on ->
                    store.setEnabled(f, on)
                    if (on) refresh(f.id) else DnsVpnService.reload(this)
                })
                val last = if (m.lastSuccess > 0) df.format(Date(m.lastSuccess)) else tr("nikad", "never")
                val needsKey = f.key == FeedKey.ABUSE_CH && prefs.abuseChKey.isBlank()
                card.addView(Ui.text(this, buildString {
                    append(tr("Zadnje osvježeno: ", "Last refreshed: ")).append(last)
                    if (m.count > 0) append(" · ").append(m.count).append(tr(" unosa", " entries"))
                    if (m.packages > 0) append(" · ").append(m.packages).append(tr(" paketa", " packages"))
                    if (needsKey) append('\n').append(tr("Potreban abuse.ch ključ (Postavke)", "Needs abuse.ch key (Settings)"))
                    if (m.error != null && m.enabled) append('\n').append("⚠ ").append(m.error)
                    append('\n').append(tr("Izvor: ", "Source: ")).append(f.source)
                    append('\n').append(tr("Licenca: ", "License: ")).append(f.license)
                }, 12f, Ui.MUTED))
                list.addView(card)
            }
        }
    }
}
