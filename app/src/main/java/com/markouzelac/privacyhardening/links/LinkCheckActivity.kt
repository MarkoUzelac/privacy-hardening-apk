package com.markouzelac.privacyhardening.links

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import com.markouzelac.privacyhardening.ui.Ui
import java.util.concurrent.Executors

/**
 * Check links from an SMS/chat. Works with Android "Share" (select the message → Share → this app)
 * or by pasting text. This is the Play-policy-friendly alternative to reading SMS automatically.
 */
class LinkCheckActivity : Activity() {
    private val main = Handler(Looper.getMainLooper())
    private val bg = Executors.newSingleThreadExecutor()
    private lateinit var out: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val shared = if (intent?.action == Intent.ACTION_SEND) intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty() else ""
        val col = Ui.screen(this, tr("Provjera poveznice / SMS-a", "Check a link / SMS"),
            tr("Zalijepite poruku ili je podijelite u ovu aplikaciju (Dijeli → Zaštita privatnosti). Provjera je lokalna; Google Safe Browsing samo ako ste unijeli vlastiti ključ.",
                "Paste a message or share it to this app (Share → Privacy Hardening). The check is local; Google Safe Browsing only if you entered your own key."))
        val input = Ui.input(this, shared, tr("Tekst poruke ili poveznica", "Message text or link"), multiline = true)
        col.addView(input)
        col.addView(Ui.button(this, tr("Provjeri", "Check"), primary = true) { check(input.text.toString()) })
        out = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(out)
        if (shared.isNotBlank()) check(shared)
    }

    private fun check(text: String) {
        out.removeAllViews()
        bg.execute {
            Blocklists.ensureLoaded(this)
            val verdicts = LinkChecker.checkText(text, Blocklists.matcher)
            val key = Prefs(this).safeBrowsingKey
            val gsb = runCatching { SafeBrowsing.lookup(key, verdicts.map { if (it.url.contains("://")) it.url else "http://${it.url}" }) }
            main.post { render(verdicts, gsb.getOrNull(), gsb.exceptionOrNull()?.message, key.isNotBlank()) }
        }
    }

    private fun render(v: List<LinkChecker.LinkVerdict>, gsb: Map<String, String>?, gsbErr: String?, gsbOn: Boolean) {
        if (v.isEmpty()) { out.addView(Ui.text(this, tr("Nije pronađena nijedna poveznica.", "No link found."), 14f, Ui.MUTED)); return }
        for (x in v) {
            val hit = gsb?.entries?.firstOrNull { it.key.contains(x.host) }?.value
            val sev = if (hit != null) 3 else x.severity
            val color = when (sev) { 3 -> Ui.BAD; 2 -> Ui.WARN; 1 -> Ui.GOLD; else -> Ui.OK }
            val card = Ui.card(this, color)
            card.addView(Ui.text(this, when (sev) {
                3 -> tr("OPASNO – ne otvarajte", "DANGEROUS – do not open")
                2 -> tr("SUMNJIVO", "SUSPICIOUS")
                1 -> tr("OPREZ", "CAUTION")
                else -> tr("Nema poznatih znakova opasnosti (to ne znači da je sigurno)", "No known warning signs (that does not mean it is safe)")
            }, 15f, color, bold = true))
            card.addView(Ui.text(this, x.url, 12f, Ui.TEXT, mono = true))
            for (f in x.flags) card.addView(Ui.text(this, "• " + describe(f), 13f))
            if (hit != null) card.addView(Ui.text(this, "• Google Safe Browsing: $hit", 13f))
            out.addView(card)
        }
        if (gsbOn && gsbErr != null) out.addView(Ui.text(this, "Safe Browsing: $gsbErr", 12f, Ui.MUTED))
    }

    private fun describe(f: LinkChecker.Flag): String = when (f) {
        LinkChecker.Flag.BLOCKLISTED_SPYWARE -> tr("Domena je na popisu spyware IOC-ova", "Domain is on a spyware IOC list")
        LinkChecker.Flag.BLOCKLISTED_MALWARE -> tr("Domena je na popisu malwarea/phishinga", "Domain is on a malware/phishing list")
        LinkChecker.Flag.BLOCKLISTED_TRACKER -> tr("Domena za praćenje/oglase", "Tracking/ad domain")
        LinkChecker.Flag.BLOCKLISTED_CUSTOM -> tr("Na vašem vlastitom popisu blokiranja", "On your own blocklist")
        LinkChecker.Flag.IP_LITERAL -> tr("Poveznica vodi na golu IP adresu", "Link points to a bare IP address")
        LinkChecker.Flag.PUNYCODE -> tr("Punycode (xn--) – moguća lažna slova", "Punycode (xn--) – possible look-alike letters")
        LinkChecker.Flag.SHORTENER -> tr("Skraćivač poveznica skriva pravo odredište", "Link shortener hides the real destination")
        LinkChecker.Flag.ABUSED_TLD -> tr("Domena na često zlorabljenoj vršnoj domeni", "Domain on a frequently abused TLD")
        LinkChecker.Flag.USERINFO_TRICK -> tr("Trik s \"@\" u adresi (pravo odredište je iza @)", "\"@\" trick in the address (real destination is after @)")
        LinkChecker.Flag.BRAND_LOOKALIKE -> tr("Spominje poznatu tvrtku/instituciju, ali nije njezina službena domena", "Mentions a known brand/institution but is not its official domain")
        LinkChecker.Flag.NOT_HTTPS -> tr("Nije HTTPS", "Not HTTPS")
        LinkChecker.Flag.APK_DOWNLOAD -> tr("Preuzimanje APK-a – nikad ne instalirajte aplikacije iz poruka", "APK download – never install apps from messages")
    }
}
