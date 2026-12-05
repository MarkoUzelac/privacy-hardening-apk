package com.markouzelac.privacyhardening.ui

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.LinearLayout
import android.widget.TextView
import com.markouzelac.privacyhardening.R
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import com.markouzelac.privacyhardening.dns.DnsVpnService
import com.markouzelac.privacyhardening.dns.DomainMatcher
import com.markouzelac.privacyhardening.feeds.FeedStore
import com.markouzelac.privacyhardening.pro.Pro
import com.markouzelac.privacyhardening.scan.AppScanner
import com.markouzelac.privacyhardening.work.Schedules
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView
    private lateinit var logView: TextView
    private val main = Handler(Looper.getMainLooper())
    private val bg = Executors.newSingleThreadExecutor()
    private val logListener: () -> Unit = { main.post { renderLog() } }
    private val ticker = object : Runnable {
        override fun run() { renderStatus(); main.postDelayed(this, 2000) }
    }

    companion object { private const val REQ_VPN = 10 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        val col = Ui.screen(this, getString(R.string.app_name), tr("Obrambeni alat za privatnost. Bez praćenja, bez oglasa, sve ostaje na uređaju.",
            "Defensive privacy tool. No tracking, no ads, everything stays on the device."))

        col.addView(Ui.button(this, tr("🛡  ZAŠTITI", "🛡  HARDEN"), primary = true, big = true) { harden() })

        status = Ui.text(this, "", 15f)
        col.addView(Ui.card(this).apply { addView(status) })

        col.addView(Ui.button(this, tr("Uključi / isključi DNS blokiranje", "Turn DNS blocking on / off")) { toggleVpn() })
        col.addView(Ui.button(this, tr("Popis koraka privatnosti", "Privacy checklist")) { open(ChecklistActivity::class.java) })
        col.addView(Ui.button(this, tr("Provjeri aplikacije", "Scan apps")) { open(ScanActivity::class.java) })
        col.addView(Ui.button(this, tr("Kolačići preglednika", "Browser cookies")) { open(CookiesActivity::class.java) })
        col.addView(Ui.button(this, tr("Feedovi prijetnji", "Threat feeds")) { open(FeedsActivity::class.java) })
        col.addView(Ui.button(this, tr("Provjeri poveznicu / SMS", "Check a link / SMS")) { open(com.markouzelac.privacyhardening.links.LinkCheckActivity::class.java) })
        col.addView(Ui.button(this, tr("Paranoja način (Pro)", "Paranoia mode (Pro)")) { open(ParanoiaActivity::class.java) })
        col.addView(Ui.button(this, tr("OSINT istraživanje", "OSINT research")) { open(OsintActivity::class.java) })
        col.addView(Ui.button(this, tr("Što ako sumnjam na spyware?", "What if I suspect spyware?")) { showIocHelp() })
        col.addView(Ui.button(this, tr("Postavke", "Settings")) { open(SettingsActivity::class.java) })

        col.addView(Ui.disclaimer(this))

        col.addView(Ui.section(this, tr("Zapisnik", "Status log")))
        logView = Ui.text(this, "", 12f, Ui.MUTED, mono = true)
        col.addView(Ui.card(this).apply { addView(logView) })

        Blocklists.reloadAsync(this)
        if (intent?.getBooleanExtra("show_ioc_help", false) == true) showIocHelp()
    }

    override fun onResume() {
        super.onResume()
        EventLog.addListener(logListener)
        renderLog()
        main.post(ticker)
    }

    override fun onPause() {
        EventLog.removeListener(logListener)
        main.removeCallbacks(ticker)
        super.onPause()
    }

    private fun open(c: Class<*>) = startActivity(Intent(this, c))

    private fun renderLog() {
        logView.text = EventLog.snapshot().takeLast(80).reversed().joinToString("\n").ifEmpty {
            tr("Još nema događaja. Pritisnite ZAŠTITI.", "No events yet. Press HARDEN.")
        }
    }

    private fun renderStatus() {
        val m = Blocklists.matcher
        val store = FeedStore(this)
        val newest = store.newestSuccess()
        val df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        val on = DnsVpnService.running
        val done = Checklist.items.count { prefs.checklistDone(it.id) }
        status.text = buildString {
            append(if (on) tr("● DNS blokiranje: UKLJUČENO", "● DNS blocking: ON") else tr("○ DNS blokiranje: ISKLJUČENO", "○ DNS blocking: OFF"))
            append('\n')
            append(tr("Blokirano (ova sesija): ", "Blocked (this session): ")).append(DnsVpnService.blockedSession.get())
            append(tr("   ukupno: ", "   total: ")).append(prefs.blockedTotal + DnsVpnService.blockedSession.get() % 25)
            append('\n')
            append(tr("Spyware IOC pogoci: ", "Spyware IOC hits: ")).append(prefs.iocHitsTotal)
            append('\n')
            append(tr("Popisi: ", "Lists: ")).append(m.size(DomainMatcher.Category.SPYWARE_IOC)).append(" IOC · ")
                .append(m.size(DomainMatcher.Category.MALWARE)).append(" malware · ")
                .append(m.size(DomainMatcher.Category.TRACKER)).append(" tracker")
            append('\n')
            append(tr("Feedovi osvježeni: ", "Feeds refreshed: ")).append(if (newest > 0) df.format(Date(newest)) else tr("još nikad (koriste se ugrađeni popisi)", "never yet (bundled lists in use)"))
            append('\n')
            append(tr("Koraci privatnosti: ", "Privacy steps: ")).append("$done/${Checklist.items.size}")
            append("   Pro: ").append(if (Pro.isPro(this@MainActivity)) "✓" else "–")
        }
        status.setTextColor(if (on) Ui.OK else Ui.TEXT)
    }

    private fun toggleVpn() {
        if (DnsVpnService.running) DnsVpnService.stop(this) else requestVpn()
    }

    private fun requestVpn() {
        val i = VpnService.prepare(this)
        if (i != null) startActivityForResult(i, REQ_VPN) else DnsVpnService.start(this)
    }

    @Deprecated("Activity result API kept simple on purpose")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_VPN) {
            if (resultCode == RESULT_OK) DnsVpnService.start(this)
            else EventLog.add(tr("VPN dozvola odbijena – DNS blokiranje nije uključeno", "VPN consent denied – DNS blocking not enabled"))
        }
    }

    /**
     * One tap: start DNS blocking, refresh threat feeds if stale, clear this app's own WebView data,
     * (re)schedule reminders and install checks, run a quick app audit, then point to the next
     * manual step. Everything is logged.
     */
    private fun harden() {
        EventLog.add(tr("— Pokrećem ZAŠTITU —", "— Starting HARDEN —"))
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 11)
        }
        // 1. DNS blocking
        if (!DnsVpnService.running) { EventLog.add(tr("1/6 Uključujem lokalno DNS blokiranje", "1/6 Enabling local DNS blocking")); requestVpn() }
        else EventLog.add(tr("1/6 DNS blokiranje već radi", "1/6 DNS blocking already running"))
        // 2. Feeds
        val store = FeedStore(this)
        val stale = System.currentTimeMillis() - store.oldestEnabledSuccess() > prefs.feedIntervalHours * 3_600_000L
        if (stale) { Schedules.refreshFeedsNow(this); EventLog.add(tr("2/6 Osvježavam feedove prijetnji u pozadini", "2/6 Refreshing threat feeds in the background")) }
        else EventLog.add(tr("2/6 Feedovi su svježi", "2/6 Feeds are fresh"))
        // 3. Own WebView storage
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        EventLog.add(tr("3/6 Obrisani kolačići i web-pohrana ove aplikacije", "3/6 Cleared this app's cookies and web storage"))
        // 4. Schedules
        Schedules.ensure(this)
        EventLog.add(tr("4/6 Zakazani: osvježavanje feedova, podsjetnik za oglasni ID (${prefs.adIdReminderDays} d), provjera novih aplikacija",
            "4/6 Scheduled: feed refresh, ad-ID reminder (${prefs.adIdReminderDays} d), new-app checks"))
        // 5. Quick audit (no DEX parsing, fast)
        bg.execute {
            val reports = runCatching { AppScanner.scanAll(this, AppScanner.ScanOptions(includeSystem = false, deep = false)) { _, _, _ -> } }.getOrDefault(emptyList())
            val high = reports.count { it.level >= AppScanner.Level.HIGH }
            val med = reports.count { it.level == AppScanner.Level.MEDIUM }
            val side = reports.count { it.sideloaded }
            EventLog.add(tr("5/6 Brza provjera ${reports.size} aplikacija: $high visok rizik, $med srednji, $side izvan trgovine",
                "5/6 Quick check of ${reports.size} apps: $high high risk, $med medium, $side outside a store"))
            main.post { nextStep() }
        }
    }

    private fun nextStep() {
        val next = Checklist.items.firstOrNull { !prefs.checklistDone(it.id) }
        EventLog.add(tr("6/6 Gotovo. Sljedeći ručni korak: ${next?.titleHr ?: "svi koraci odrađeni ✓"}",
            "6/6 Done. Next manual step: ${next?.titleEn ?: "all steps done ✓"}"))
        if (next == null) return
        AlertDialog.Builder(this)
            .setTitle(tr("Sljedeći korak", "Next step"))
            .setMessage(tr("${next.titleHr}\n\n${next.whyHr}", "${next.titleEn}\n\n${next.whyEn}"))
            .setPositiveButton(tr("Otvori", "Open")) { _, _ -> next.open(this); prefs.setChecklistDone(next.id, true) }
            .setNeutralButton(tr("Svi koraci", "All steps")) { _, _ -> open(ChecklistActivity::class.java) }
            .setNegativeButton(tr("Kasnije", "Later"), null)
            .show()
    }

    private fun showIocHelp() {
        AlertDialog.Builder(this)
            .setTitle(tr("Sumnjam na spyware – što sada?", "I suspect spyware – what now?"))
            .setMessage(tr(
                "1. Ne brišite ništa i ne resetirajte telefon prije savjeta – brisanje uništava dokaze.\n" +
                    "2. Kontaktirajte Access Now Digital Security Helpline (besplatno, 24/7): accessnow.org/help\n" +
                    "3. Za forenziku: Amnesty Security Lab ili Citizen Lab; alat MVT (Mobile Verification Toolkit) pokreće se s računala.\n" +
                    "4. Izvezite izvještaj (Provjeri aplikacije → Izvoz JSON) i sačuvajte ga.\n" +
                    "5. Ažurirajte sustav, uključite Naprednu zaštitu (Android 16+), redovito ponovno pokrećite telefon.\n" +
                    "6. Pogledajte docs/legal u repozitoriju za prijavu AZOP-u / DORH-u.\n\n" +
                    "Pogodak IOC domene NIJE dokaz zaraze.",
                "1. Do not delete anything or factory-reset before getting advice – it destroys evidence.\n" +
                    "2. Contact the Access Now Digital Security Helpline (free, 24/7): accessnow.org/help\n" +
                    "3. For forensics: Amnesty Security Lab or Citizen Lab; MVT (Mobile Verification Toolkit) runs from a computer.\n" +
                    "4. Export the report (Scan apps → Export JSON) and keep it.\n" +
                    "5. Update the OS, enable Advanced Protection (Android 16+), reboot regularly.\n" +
                    "6. See docs/legal in the repository for complaints to data-protection authorities / prosecutors.\n\n" +
                    "An IOC domain hit is NOT proof of infection."))
            .setPositiveButton("accessnow.org/help") { _, _ -> SystemScreens.openUrl(this, "https://www.accessnow.org/help/") }
            .setNegativeButton(tr("Zatvori", "Close"), null)
            .show()
    }
}
