package com.markouzelac.privacyhardening.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.SystemScreens

/**
 * Guided settings checklist. Android lets an app *open* these screens but not change them, so
 * each item explains why it matters and opens the closest system screen (with fallbacks).
 */
object Checklist {

    class Item(
        val id: String,
        val titleHr: String, val titleEn: String,
        val whyHr: String, val whyEn: String,
        val open: (Context) -> Unit,
    )

    private fun s(ctx: Context, vararg i: Intent) { SystemScreens.open(ctx, *i) }

    val items: List<Item> = listOf(
        Item("adid", "Izbriši ili resetiraj oglasni ID", "Delete or reset the advertising ID",
            "Google → Oglasi → \"Izbriši oglasni ID\" (Android 12+) ili \"Resetiraj\". Bez ID-a aplikacije teže povezuju vaše ponašanje. Aplikacija vas na to podsjeća prema rasporedu.",
            "Google → Ads → \"Delete advertising ID\" (Android 12+) or \"Reset\". Without it apps can link your behaviour less easily. The app reminds you on a schedule.",
            { c -> SystemScreens.adsPrivacy(c); Prefs(c).lastAdIdReset = System.currentTimeMillis() }),
        Item("adpers", "Isključi personalizirane oglase (Google račun)", "Turn off personalized ads (Google account)",
            "Moj centar za oglase → Personalizirani oglasi: isključeno. Smanjuje profiliranje za ciljane oglase (koje je zloupotrijebio AdFection).",
            "My Ad Center → Personalized ads: off. Reduces profiling for targeted ads (abused by AdFection).",
            { c -> SystemScreens.openUrl(c, "https://myadcenter.google.com/") }),
        Item("activity", "Ograniči Google aktivnost na webu i u aplikacijama", "Limit Google Web & App Activity",
            "myactivity.google.com → Kontrole aktivnosti: isključite ili postavite automatsko brisanje (3 mj.).",
            "myactivity.google.com → Activity controls: turn off or set auto-delete (3 months).",
            { c -> SystemScreens.openUrl(c, "https://myactivity.google.com/activitycontrols") }),
        Item("update", "Instaliraj sva ažuriranja sustava", "Install all system updates",
            "Zakrpe sustava i Google Play sistemska ažuriranja zatvaraju ranjivosti koje koriste exploit lanci. Ovo je najvažniji korak.",
            "OS patches and Google Play system updates close the vulnerabilities exploit chains use. This is the most important step.",
            { c -> s(c, Intent("android.settings.SYSTEM_UPDATE_SETTINGS"), Intent(Settings.ACTION_DEVICE_INFO_SETTINGS), Intent(Settings.ACTION_SETTINGS)) }),
        Item("webview", "Ažuriraj Chrome i Android System WebView", "Update Chrome and Android System WebView",
            "Exploit lanci preko web stranica i oglasa ciljaju preglednički engine. Ažurirajte oba u Trgovini Play.",
            "Exploit chains via web pages and ads target the browser engine. Update both in the Play Store.",
            { c -> SystemScreens.open(c, Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.webview")),
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.webview"))) }),
        Item("advprot", "Uključi Naprednu zaštitu (Android 16+)", "Enable Advanced Protection (Android 16+)",
            "Postavke → Sigurnost i privatnost → Napredna zaštita. Blokira sideloading, 2G, ograničava JavaScript optimizator u Chromeu i dr. Na starijim verzijama: Google Program napredne zaštite za račun.",
            "Settings → Security & privacy → Advanced Protection. Blocks sideloading and 2G, limits Chrome's JavaScript optimizer and more. On older versions: Google's Advanced Protection Program for the account.",
            { c -> s(c, Intent(Settings.ACTION_SECURITY_SETTINGS), Intent(Settings.ACTION_SETTINGS)) }),
        Item("privdns", "Provjeri Privatni DNS", "Check Private DNS",
            "Ako je Privatni DNS postavljen na vlastitog poslužitelja, on zaobilazi DNS blokiranje ove aplikacije. Postavite \"Automatski\" ili \"Isključeno\", ili koristite filtrirajući DNS (npr. dns.quad9.net).",
            "If Private DNS uses a custom provider it bypasses this app's DNS blocking. Set \"Automatic\" or \"Off\", or use a filtering DNS (e.g. dns.quad9.net).",
            { c -> SystemScreens.privateDns(c) }),
        Item("alwaysvpn", "Uvijek uključen VPN (opcija)", "Always-on VPN (optional)",
            "Postavke → VPN → zupčanik pored ove aplikacije → \"Uvijek uključen VPN\". Zaštita se tada pokreće sama nakon restarta.",
            "Settings → VPN → gear next to this app → \"Always-on VPN\". Protection then starts by itself after a reboot.",
            { c -> SystemScreens.vpnSettings(c) }),
        Item("unknown", "Zabrani instalaciju iz nepoznatih izvora", "Block installs from unknown sources",
            "Provjerite koje aplikacije smiju instalirati druge aplikacije i isključite sve nepotrebne (preglednici, chat aplikacije). Sideloading je glavni put za Android spyware.",
            "Review which apps may install other apps and turn off all unnecessary ones (browsers, chat apps). Sideloading is the main route for Android spyware.",
            { c -> s(c, Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES), Intent(Settings.ACTION_SECURITY_SETTINGS)) }),
        Item("playprotect", "Uključi Google Play zaštitu", "Turn on Google Play Protect",
            "Trgovina Play → profil → Play zaštita → uključeno skeniranje aplikacija.",
            "Play Store → profile → Play Protect → app scanning on.",
            { c -> s(c, Intent("com.google.android.gms.security.settings.VerifyAppsSettingsActivity").setPackage("com.google.android.gms"),
                Intent(Settings.ACTION_SECURITY_SETTINGS)) }),
        Item("a11y", "Pregledaj usluge pristupačnosti", "Review accessibility services",
            "Uključene usluge pristupačnosti mogu čitati zaslon i klikati umjesto vas. Isključite sve koje ne prepoznajete.",
            "Enabled accessibility services can read the screen and tap for you. Turn off anything you don't recognise.",
            { c -> s(c, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }),
        Item("notif", "Pregledaj pristup obavijestima", "Review notification access",
            "Aplikacije s pristupom obavijestima vide poruke i jednokratne kodove.",
            "Apps with notification access can see messages and one-time codes.",
            { c -> s(c, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS), Intent(Settings.ACTION_SETTINGS)) }),
        Item("admin", "Pregledaj administratore uređaja", "Review device admin apps",
            "Spyware se često registrira kao administrator da ga je teže ukloniti.",
            "Spyware often registers as device admin to make removal harder.",
            { c -> s(c, Intent().setClassName("com.android.settings", "com.android.settings.DeviceAdminSettings"), Intent(Settings.ACTION_SECURITY_SETTINGS)) }),
        Item("perms", "Upravitelj dozvola: lokacija, mikrofon, kamera", "Permission manager: location, mic, camera",
            "Ostavite \"Samo dok se aplikacija koristi\" i isključite preciznu lokaciju gdje nije potrebna.",
            "Use \"Only while using the app\" and turn off precise location where not needed.",
            { c -> s(c, Intent("android.intent.action.MANAGE_PERMISSIONS"), Intent(Settings.ACTION_PRIVACY_SETTINGS), Intent(Settings.ACTION_SETTINGS)) }),
        Item("scan", "Isključi Wi-Fi i Bluetooth skeniranje", "Turn off Wi-Fi and Bluetooth scanning",
            "Lokacija → Usluge lokacije: isključite skeniranje. Inače telefon traži mreže i uređaje i kad je Wi-Fi/Bluetooth isključen.",
            "Location → Location services: turn off scanning. Otherwise the phone looks for networks and devices even with Wi-Fi/Bluetooth off.",
            { c -> s(c, Intent("android.settings.LOCATION_SCANNING_SETTINGS"), Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }),
        Item("2g", "Isključi 2G (ako telefon nudi)", "Turn off 2G (if offered)",
            "Mreža → SIM → \"Dopusti 2G\": isključeno. Štiti od lažnih baznih stanica (IMSI catcher) koje spuštaju vezu na 2G.",
            "Network → SIM → \"Allow 2G\": off. Protects against fake base stations (IMSI catchers) that downgrade to 2G.",
            { c -> s(c, Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS), Intent(Settings.ACTION_WIRELESS_SETTINGS)) }),
        Item("bt", "Bluetooth isključen kad se ne koristi", "Bluetooth off when not in use",
            "Smanjuje površinu za napade na blizinu (npr. ranjivosti Bluetooth stoga).",
            "Reduces proximity attack surface (e.g. Bluetooth stack vulnerabilities).",
            { c -> s(c, Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }),
        Item("lock", "Jaka zaključavanje zaslona + automatski restart", "Strong screen lock + regular restart",
            "Koristite PIN od 6+ znamenki ili lozinku. Redovito ponovno pokrenite telefon: neki spyware ne preživljava restart. Neki telefoni imaju \"automatski restart\".",
            "Use a 6+ digit PIN or password. Restart the phone regularly: some spyware does not survive a reboot. Some phones offer \"auto restart\".",
            { c -> s(c, Intent(Settings.ACTION_SECURITY_SETTINGS)) }),
        Item("chrome", "Chrome: obriši kolačiće, uključi Pojačanu zaštitu", "Chrome: clear cookies, enable Enhanced protection",
            "Chrome → Postavke → Privatnost i sigurnost: Sigurno pregledavanje → Pojačana zaštita; Oglašavanje → isključite teme oglasa; Izbriši podatke pregledavanja.",
            "Chrome → Settings → Privacy and security: Safe Browsing → Enhanced; Ad privacy → turn off ad topics; Delete browsing data.",
            { c -> c.startActivity(Intent(c, CookiesActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }),
    )
}
