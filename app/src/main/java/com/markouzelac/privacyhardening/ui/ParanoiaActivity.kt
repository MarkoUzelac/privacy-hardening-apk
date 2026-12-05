package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.DnsVpnService
import com.markouzelac.privacyhardening.pro.Pro

/**
 * Paranoia mode (Pro): per-app DNS firewall + guided background restrictions.
 *
 * Honest limits (also in README): without root, no app can switch off JavaScript inside other
 * apps' WebViews or force-stop their background work. We cut name resolution per app (Android 10+,
 * best effort) and open the system screens where the user restricts background activity.
 */
class ParanoiaActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var appList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        val col = Ui.screen(this, tr("Paranoja način", "Paranoia mode"),
            tr("Za visokorizične korisnike (novinari, aktivisti, odvjetnici). Strože, ali neke aplikacije mogu prestati raditi.",
                "For high-risk users (journalists, activists, lawyers). Stricter, but some apps may stop working."))

        if (!Pro.isPro(this)) {
            col.addView(Ui.card(this, Ui.GOLD).apply {
                addView(Ui.text(this@ParanoiaActivity, tr(
                    "Ovo je Pro značajka. U ovoj open-source verziji Pro se otključava besplatno u Postavkama (\"Otključaj Pro\"). Verzija u Trgovini Play koristila bi jednokratnu kupnju – vidi MONETIZATION.md.",
                    "This is a Pro feature. In this open-source build Pro is unlocked for free in Settings (\"Unlock Pro\"). A Play Store build would use a one-time purchase – see MONETIZATION.md."), 14f))
                addView(Ui.button(this@ParanoiaActivity, tr("Otvori postavke", "Open settings")) { startActivity(Intent(this@ParanoiaActivity, SettingsActivity::class.java)) })
            })
        }

        col.addView(Ui.switch(this, tr("Paranoja način uključen", "Paranoia mode on"), prefs.paranoiaEnabled) {
            if (it && !Pro.isPro(this)) { recreate(); return@switch }
            prefs.paranoiaEnabled = it
            EventLog.add(if (it) tr("Paranoja način UKLJUČEN", "Paranoia mode ON") else tr("Paranoja način ISKLJUČEN", "Paranoia mode OFF"))
            DnsVpnService.reload(this)
        }.apply { isEnabled = Pro.isPro(this@ParanoiaActivity) })

        col.addView(Ui.section(this, tr("1. DNS vatrozid po aplikaciji", "1. Per-app DNS firewall")))
        col.addView(Ui.text(this, tr(
            "Odabranim aplikacijama DNS upiti dobivaju odgovor \"ne postoji\", pa se ne mogu spojiti na poslužitelje po imenu. Radi na Androidu 10+ (prepoznavanje aplikacije po vezi), \"najbolji pokušaj\": aplikacije s ugrađenim IP adresama ili vlastitim DNS-over-HTTPS to zaobilaze.",
            "Selected apps get \"does not exist\" answers to DNS lookups, so they cannot reach servers by name. Works on Android 10+ (connection-owner lookup), best effort: apps with hard-coded IPs or their own DNS-over-HTTPS bypass it."), 13f, Ui.MUTED))
        if (Build.VERSION.SDK_INT < 29) col.addView(Ui.text(this, tr("Vaš Android je stariji od 10 – vatrozid po aplikaciji nije dostupan.", "Your Android is older than 10 – the per-app firewall is not available."), 13f, Ui.WARN))
        col.addView(Ui.switch(this, tr("Način \"dopusti samo odabrane\" (strogo)", "\"Allow only selected\" mode (strict)"), prefs.firewallMode == "allow") {
            prefs.firewallMode = if (it) "allow" else "block"
            DnsVpnService.reload(this)
            renderApps()
        }.apply { isEnabled = Pro.isPro(this@ParanoiaActivity) })
        appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(appList)

        col.addView(Ui.section(this, tr("2. Ograniči rad u pozadini", "2. Restrict background activity")))
        col.addView(Ui.text(this, tr(
            "Za svaku aplikaciju: Info → Baterija → \"Ograničeno\" i Mobilni podaci → isključite \"Pozadinski podaci\". Aplikacija ovo ne može učiniti umjesto vas.",
            "For each app: Info → Battery → \"Restricted\" and Mobile data → turn off \"Background data\". The app cannot do this for you."), 13f, Ui.MUTED))

        col.addView(Ui.section(this, tr("3. JavaScript u WebView-u drugih aplikacija", "3. JavaScript in other apps' WebViews")))
        col.addView(Ui.card(this, Ui.WARN).apply {
            addView(Ui.text(this@ParanoiaActivity, tr(
                "Bez roota nijedna aplikacija ne može isključiti JavaScript u WebView-u drugih aplikacija. Što možete: (a) ažurirati Android System WebView i Chrome, (b) u Chromeu: Postavke → Privatnost i sigurnost → \"JavaScript optimizacija i sigurnost\" – isključite optimizator (Chrome 133+), (c) uključiti Naprednu zaštitu na Androidu 16+, koja to radi automatski, (d) u \"Provjeri aplikacije\" pregledati WebView-teške aplikacije i ukloniti nepotrebne.",
                "Without root no app can disable JavaScript inside other apps' WebViews. What you can do: (a) update Android System WebView and Chrome, (b) in Chrome: Settings → Privacy and security → \"JavaScript optimization & security\" – turn off the optimizer (Chrome 133+), (c) enable Advanced Protection on Android 16+, which does this automatically, (d) review WebView-heavy apps in \"Scan apps\" and remove unneeded ones."), 13f, Ui.WARN))
            addView(Ui.button(this@ParanoiaActivity, tr("Ažuriraj Android System WebView", "Update Android System WebView")) {
                SystemScreens.openUrl(this@ParanoiaActivity, "https://play.google.com/store/apps/details?id=com.google.android.webview")
            })
        })
        renderApps()
    }

    private fun renderApps() {
        appList.removeAllViews()
        val pm = packageManager
        val launchable = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName }.distinct().filter { it != packageName }
        val apps = launchable.mapNotNull { p -> runCatching { pm.getApplicationInfo(p, 0) }.getOrNull() }
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || (it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
        val selected = prefs.firewallPackages.toMutableSet()
        val pro = Pro.isPro(this)
        appList.addView(Ui.text(this, if (prefs.firewallMode == "allow") tr("Označene aplikacije SMIJU koristiti internet:", "Ticked apps MAY use the internet:")
            else tr("Označenim aplikacijama BLOKIRAJ internet (DNS):", "BLOCK internet (DNS) for ticked apps:"), 14f, Ui.TEXT, bold = true))
        for (ai in apps) {
            val label = pm.getApplicationLabel(ai).toString()
            val card = Ui.card(this)
            card.addView(Ui.check(this, label, ai.packageName in selected) { on ->
                if (on) selected.add(ai.packageName) else selected.remove(ai.packageName)
                prefs.firewallPackages = selected.toSet()
                DnsVpnService.reload(this)
            }.apply { isEnabled = pro })
            card.addView(Ui.row(this,
                Ui.smallButton(this, tr("Baterija / info", "Battery / info")) { SystemScreens.appDetails(this, ai.packageName) },
                Ui.smallButton(this, tr("Pozadinski podaci", "Background data")) { SystemScreens.backgroundData(this, ai.packageName) }))
            appList.addView(card)
        }
    }
}
