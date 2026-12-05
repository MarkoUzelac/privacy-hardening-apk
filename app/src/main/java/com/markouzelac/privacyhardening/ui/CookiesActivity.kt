package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebViewDatabase
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr

/**
 * Browser cookie shortcuts. Android sandboxes every app, so no normal app can delete another
 * app's cookies. We (1) clear this app's own WebView cookies/storage, and (2) list installed
 * browsers with the exact in-browser path plus a shortcut to the browser's App info → Storage.
 */
class CookiesActivity : Activity() {

    private data class Browser(val pkg: String, val name: String, val pathHr: String, val pathEn: String)

    private val known = listOf(
        Browser("com.android.chrome", "Chrome", "⋮ → Povijest → Izbriši podatke pregledavanja → Kolačići i podaci web-lokacija. Postavke → Privatnost i sigurnost → Kolačići trećih strana: Blokiraj.",
            "⋮ → History → Delete browsing data → Cookies and site data. Settings → Privacy and security → Third-party cookies: Block."),
        Browser("org.mozilla.firefox", "Firefox", "⋮ → Postavke → Izbriši podatke pregledavanja. Pojačana zaštita od praćenja: Stroga.",
            "⋮ → Settings → Delete browsing data. Enhanced Tracking Protection: Strict."),
        Browser("org.mozilla.focus", "Firefox Focus", "Koš za smeće u alatnoj traci briše sve.", "The trash icon in the toolbar erases everything."),
        Browser("com.sec.android.app.sbrowser", "Samsung Internet", "☰ → Postavke → Osobni podaci pregledavanja → Izbriši podatke pregledavanja. Uključite Pametnu zaštitu od praćenja.",
            "☰ → Settings → Personal browsing data → Delete browsing data. Turn on Smart anti-tracking."),
        Browser("com.brave.browser", "Brave", "⋮ → Postavke → Izbriši podatke pregledavanja. Shields: Agresivno blokiranje trackera.",
            "⋮ → Settings → Clear browsing data. Shields: Aggressive tracker blocking."),
        Browser("com.microsoft.emmx", "Edge", "⋯ → Postavke → Privatnost i sigurnost → Izbriši podatke pregledavanja. Sprječavanje praćenja: Strogo.",
            "⋯ → Settings → Privacy and security → Clear browsing data. Tracking prevention: Strict."),
        Browser("com.opera.browser", "Opera", "Profil → Povijest → Izbriši podatke.", "Profile → History → Clear data."),
        Browser("com.duckduckgo.mobile.android", "DuckDuckGo", "Gumb s plamenom (Fire) briše kartice i podatke.", "The Fire button clears tabs and data."),
        Browser("com.vivaldi.browser", "Vivaldi", "Postavke → Privatnost → Izbriši podatke pregledavanja.", "Settings → Privacy → Clear browsing data."),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = Ui.screen(this, tr("Kolačići preglednika", "Browser cookies"),
            tr("Android ne dopušta jednoj aplikaciji brisanje kolačića druge aplikacije. Ovdje dobivate prečace i točne korake za svaki preglednik.",
                "Android does not let one app delete another app's cookies. Here you get shortcuts and exact steps for each browser."))

        col.addView(Ui.button(this, tr("Obriši kolačiće ove aplikacije (WebView)", "Clear this app's cookies (WebView)"), primary = true) {
            CookieManager.getInstance().removeAllCookies { EventLog.add(tr("Obrisani WebView kolačići ove aplikacije", "Cleared this app's WebView cookies")) }
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
            runCatching { WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword() }
        })

        col.addView(Ui.section(this, tr("Instalirani preglednici", "Installed browsers")))
        val installed = installedBrowsers()
        if (installed.isEmpty()) col.addView(Ui.text(this, tr("Nije pronađen nijedan preglednik.", "No browser found."), 14f, Ui.MUTED))
        for ((pkg, label) in installed) {
            val b = known.firstOrNull { it.pkg == pkg }
            val card = Ui.card(this)
            card.addView(Ui.text(this, label, 17f, bold = true))
            card.addView(Ui.text(this, b?.let { tr(it.pathHr, it.pathEn) }
                ?: tr("Postavke preglednika → Privatnost → Izbriši podatke pregledavanja.", "Browser settings → Privacy → Clear browsing data."), 13f, Ui.MUTED))
            card.addView(Ui.row(this,
                Ui.smallButton(this, tr("Otvori preglednik", "Open browser")) {
                    packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
                },
                Ui.smallButton(this, tr("Info → Pohrana", "Info → Storage")) { SystemScreens.appDetails(this, pkg) }))
            col.addView(card)
        }
        col.addView(Ui.text(this, tr("Savjet: \"Info → Pohrana → Izbriši podatke\" briše SVE podatke preglednika (i prijave). \"Izbriši predmemoriju\" ne briše kolačiće.",
            "Tip: \"Info → Storage → Clear data\" erases ALL browser data (including logins). \"Clear cache\" does not remove cookies."), 13f, Ui.WARN).apply { setPadding(0, 24, 0, 0) })
    }

    private fun installedBrowsers(): List<Pair<String, String>> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE)
        @Suppress("DEPRECATION")
        val handlers = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL).map { it.activityInfo.packageName }
        val all = (handlers + known.map { it.pkg }).distinct().filter { p ->
            runCatching { pm.getApplicationInfo(p, 0); true }.getOrDefault(false)
        }
        return all.filter { it != packageName }.map { p -> p to (runCatching { pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString() }.getOrDefault(p)) }
    }
}
