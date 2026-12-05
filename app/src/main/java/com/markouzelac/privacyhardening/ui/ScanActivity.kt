package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.scan.AppScanner
import com.markouzelac.privacyhardening.scan.MvtExport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class ScanActivity : Activity() {

    companion object {
        @Volatile var lastReports: List<AppScanner.AppReport> = emptyList()
        private const val REQ_EXPORT = 21
    }

    private lateinit var progress: TextView
    private lateinit var results: LinearLayout
    private val main = Handler(Looper.getMainLooper())
    private val bg = Executors.newSingleThreadExecutor()
    private var includeSystem = false
    private var withHashes = false
    @Volatile private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = Ui.screen(this, tr("Provjera aplikacija", "App scan"),
            tr("Traži: aplikacije izvan trgovine s opasnim dozvolama, uključen pristup pristupačnosti/obavijestima/administratoru, tracker SDK-ove (Exodus potpisi), WebView-teške aplikacije i nazive paketa s javnih spyware IOC popisa. Oznaka nije dokaz zlonamjernosti.",
                "Looks for: apps from outside a store with dangerous permissions, enabled accessibility/notification/device-admin access, tracker SDKs (Exodus signatures), WebView-heavy apps and package names from public spyware IOC lists. A flag is not proof of malice."))
        col.addView(Ui.button(this, tr("Detaljna provjera (s tracker SDK-ovima)", "Deep scan (with tracker SDKs)"), primary = true) { scan(deep = true) })
        col.addView(Ui.button(this, tr("Brza provjera (samo dozvole i izvor)", "Quick scan (permissions and source only)")) { scan(deep = false) })
        col.addView(Ui.check(this, tr("Uključi sistemske aplikacije", "Include system apps"), false) { includeSystem = it })
        col.addView(Ui.check(this, tr("Izvoz: uključi SHA-256 APK-ova (sporije)", "Export: include APK SHA-256 (slower)"), false) { withHashes = it })
        col.addView(Ui.button(this, tr("Izvoz JSON (MVT-kompatibilna polja)", "Export JSON (MVT-compatible fields)")) { export() })
        progress = Ui.text(this, "", 13f, Ui.MUTED)
        col.addView(progress)
        results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(results)
        col.addView(Ui.text(this, tr(
            "Vidljivost: aplikacija ne traži dozvolu QUERY_ALL_PACKAGES. Vidi aplikacije s ikonom u pokretaču i one koje nude osjetljive usluge (pristupačnost, obavijesti, SMS, VPN, tipkovnica, administrator). Skrivene aplikacije bez ikone i bez takvih usluga mogu ostati nevidljive.",
            "Visibility: the app does not request QUERY_ALL_PACKAGES. It sees apps with a launcher icon and apps offering sensitive services (accessibility, notifications, SMS, VPN, keyboard, device admin). Hidden apps with no icon and no such services may stay invisible."),
            12f, Ui.MUTED).apply { setPadding(0, 24, 0, 0) })
        if (lastReports.isNotEmpty()) render(lastReports)
    }

    private fun scan(deep: Boolean) {
        if (busy) return
        busy = true
        results.removeAllViews()
        bg.execute {
            val t0 = System.currentTimeMillis()
            val reports = try {
                AppScanner.scanAll(this, AppScanner.ScanOptions(includeSystem, deep)) { i, n, label ->
                    main.post { progress.text = tr("Provjeravam $i/$n: $label", "Checking $i/$n: $label") }
                }
            } catch (e: Exception) {
                main.post { progress.text = "⚠ ${e.message}" }; busy = false; return@execute
            }
            lastReports = reports
            val secs = (System.currentTimeMillis() - t0) / 1000
            EventLog.add(tr("Provjera aplikacija: ${reports.size} aplikacija, ${reports.count { it.level >= AppScanner.Level.MEDIUM }} za pregled (${secs}s)",
                "App scan: ${reports.size} apps, ${reports.count { it.level >= AppScanner.Level.MEDIUM }} to review (${secs}s)"))
            main.post {
                progress.text = tr("Gotovo: ${reports.size} aplikacija za ${secs}s", "Done: ${reports.size} apps in ${secs}s")
                render(reports); busy = false
            }
        }
    }

    private fun color(l: AppScanner.Level) = when (l) {
        AppScanner.Level.CRITICAL, AppScanner.Level.HIGH -> Ui.BAD
        AppScanner.Level.MEDIUM -> Ui.WARN
        AppScanner.Level.LOW -> Ui.GOLD
        AppScanner.Level.INFO -> Ui.MUTED
    }

    private fun levelName(l: AppScanner.Level) = when (l) {
        AppScanner.Level.CRITICAL -> tr("KRITIČNO", "CRITICAL")
        AppScanner.Level.HIGH -> tr("VISOK RIZIK", "HIGH RISK")
        AppScanner.Level.MEDIUM -> tr("PREGLEDAJ", "REVIEW")
        AppScanner.Level.LOW -> tr("NIZAK", "LOW")
        AppScanner.Level.INFO -> tr("OK", "OK")
    }

    private fun render(reports: List<AppScanner.AppReport>) {
        results.removeAllViews()
        for (r in reports.take(400)) {
            val card = Ui.card(this, if (r.level >= AppScanner.Level.MEDIUM) color(r.level) else null)
            card.addView(Ui.text(this, "${levelName(r.level)} · ${r.label}", 16f, color(r.level), bold = true))
            card.addView(Ui.text(this, r.pkg + (if (r.sideloaded) tr("  · izvan trgovine", "  · outside store") else ""), 12f, Ui.MUTED, mono = true))
            for (f in r.findings) card.addView(Ui.text(this, "• " + f.text(), 13f))
            if (r.dexPartial) card.addView(Ui.text(this, tr("(SDK provjera djelomična – prevelika aplikacija)", "(SDK check partial – app too large)"), 11f, Ui.MUTED))
            card.addView(Ui.row(this,
                Ui.smallButton(this, tr("Info / dozvole", "Info / permissions")) { SystemScreens.appDetails(this, r.pkg) },
                Ui.smallButton(this, tr("Deinstaliraj", "Uninstall")) { SystemScreens.uninstall(this, r.pkg) }))
            results.addView(card)
        }
    }

    private fun export() {
        if (lastReports.isEmpty()) {
            Toast.makeText(this, tr("Prvo pokrenite provjeru.", "Run a scan first."), Toast.LENGTH_LONG).show(); return
        }
        val name = "privacy-hardening-export-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT).format(Date()) + ".json"
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/json").putExtra(Intent.EXTRA_TITLE, name), REQ_EXPORT)
    }

    @Deprecated("simple result handling")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (requestCode != REQ_EXPORT || resultCode != RESULT_OK || uri == null) return
        progress.text = tr("Izvozim…", "Exporting…")
        bg.execute {
            val ok = runCatching {
                val json = MvtExport.build(this, lastReports, withHashes).toString(2)
                contentResolver.openOutputStream(uri)!!.use { it.write(json.toByteArray()) }
            }.isSuccess
            EventLog.add(if (ok) tr("Izvještaj izvezen (JSON)", "Report exported (JSON)") else tr("Izvoz nije uspio", "Export failed"))
            main.post { progress.text = if (ok) tr("Izvezeno ✓", "Exported ✓") else tr("Izvoz nije uspio", "Export failed") }
        }
    }
}
