package com.markouzelac.privacyhardening.links

import com.markouzelac.privacyhardening.dns.DomainMatcher
import com.markouzelac.privacyhardening.feeds.FeedParsers

/**
 * Offline heuristics for links found in SMS or text shared to the app. Smishing (SMS phishing)
 * with links is one of the most common Android infection and account-takeover vectors
 * (see docs/android-remote-infection-vectors.md). Pure Kotlin, unit tested.
 *
 * Verdicts are *hints*, not proof: a clean result does not mean a link is safe.
 */
object LinkChecker {

    enum class Flag {
        BLOCKLISTED_SPYWARE, BLOCKLISTED_MALWARE, BLOCKLISTED_TRACKER, BLOCKLISTED_CUSTOM,
        IP_LITERAL, PUNYCODE, SHORTENER, ABUSED_TLD, USERINFO_TRICK, BRAND_LOOKALIKE, NOT_HTTPS, APK_DOWNLOAD,
    }

    data class LinkVerdict(val url: String, val host: String, val flags: Set<Flag>) {
        val severity: Int get() = flags.maxOfOrNull { SEVERITY.getValue(it) } ?: 0
    }

    private val SEVERITY = mapOf(
        Flag.BLOCKLISTED_SPYWARE to 3, Flag.BLOCKLISTED_MALWARE to 3, Flag.APK_DOWNLOAD to 3,
        Flag.BRAND_LOOKALIKE to 2, Flag.USERINFO_TRICK to 2, Flag.IP_LITERAL to 2, Flag.PUNYCODE to 2,
        Flag.BLOCKLISTED_CUSTOM to 2, Flag.SHORTENER to 1, Flag.ABUSED_TLD to 1, Flag.NOT_HTTPS to 1,
        Flag.BLOCKLISTED_TRACKER to 1,
    )

    private val URL_RE = Regex("(?i)\\b((?:https?://|www\\.)[^\\s<>\"']+|[a-z0-9][a-z0-9-]{0,62}(?:\\.[a-z0-9-]{1,63})*\\.[a-z]{2,24}/[^\\s<>\"']*)")

    val SHORTENERS = setOf(
        "bit.ly", "tinyurl.com", "t.ly", "is.gd", "cutt.ly", "rb.gy", "ow.ly", "goo.su", "shorturl.at",
        "s.id", "t.co", "tiny.cc", "rebrand.ly", "bl.ink", "short.io", "v.gd", "qrco.de", "u.to", "clck.ru",
        "linktr.ee", "lnkd.in", "buff.ly", "surl.li", "tny.im", "shorturl.asia",
    )

    /** TLDs repeatedly reported as disproportionately abused in phishing (e.g. Spamhaus / Interisle reports). */
    val ABUSED_TLDS = setOf(
        "zip", "mov", "top", "xyz", "click", "link", "cfd", "sbs", "rest", "icu", "cyou", "buzz",
        "monster", "quest", "lol", "bond", "gq", "tk", "ml", "cf", "ga", "work", "support", "live", "shop",
    )

    /**
     * Brands frequently impersonated in Croatian smishing (parcel, bank, tax and toll scams) mapped
     * to their legitimate registrable domains. A host mentioning the brand but not on these domains
     * is flagged as a possible look-alike.
     */
    val BRANDS: Map<String, Set<String>> = mapOf(
        "posta" to setOf("posta.hr"),
        "hrvatskaposta" to setOf("posta.hr"),
        "fina" to setOf("fina.hr"),
        "porezna" to setOf("porezna-uprava.gov.hr", "gov.hr"),
        "gov-hr" to setOf("gov.hr"),
        "hzzo" to setOf("hzzo.hr"),
        "zaba" to setOf("zaba.hr"),
        "pbz" to setOf("pbz.hr"),
        "erste" to setOf("erstebank.hr", "erste.hr", "erstegroup.com"),
        "addiko" to setOf("addiko.hr", "addiko.com"),
        "otpbanka" to setOf("otpbanka.hr"),
        "hpb" to setOf("hpb.hr"),
        "rba" to setOf("rba.hr"),
        "hac" to setOf("hac.hr"),
        "enc" to setOf("hac.hr", "enc.hr"),
        "dhl" to setOf("dhl.com", "dhl.hr", "dhl.de"),
        "gls" to setOf("gls-croatia.com", "gls-group.eu", "gls-group.com"),
        "overseas" to setOf("overseas.hr"),
        "dpd" to setOf("dpd.hr", "dpd.com"),
        "revolut" to setOf("revolut.com"),
        "paypal" to setOf("paypal.com"),
        "netflix" to setOf("netflix.com"),
        "whatsapp" to setOf("whatsapp.com", "wa.me"),
        "a1" to setOf("a1.hr", "a1.net"),
        "telemach" to setOf("telemach.hr"),
        "hrvatskitelekom" to setOf("hrvatskitelekom.hr", "t.ht.hr"),
    )

    fun extractUrls(text: String): List<String> =
        URL_RE.findAll(text).map { it.value.trimEnd('.', ',', ')', ']', '!', '?', ';', ':') }.distinct().toList()

    fun check(url: String, matcher: DomainMatcher?): LinkVerdict {
        val withScheme = if (url.contains("://")) url else "http://$url"
        val host = FeedParsers.hostOf(withScheme) ?: ""
        val flags = HashSet<Flag>()
        val authority = withScheme.substringAfter("://").substringBefore('/')
        if (authority.contains('@')) flags.add(Flag.USERINFO_TRICK)
        if (Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host) || host.contains(':')) flags.add(Flag.IP_LITERAL)
        if (host.split('.').any { it.startsWith("xn--") }) flags.add(Flag.PUNYCODE)
        if (host in SHORTENERS || SHORTENERS.any { host.endsWith(".$it") }) flags.add(Flag.SHORTENER)
        if (host.substringAfterLast('.') in ABUSED_TLDS) flags.add(Flag.ABUSED_TLD)
        if (url.startsWith("http://", ignoreCase = true)) flags.add(Flag.NOT_HTTPS)
        val path = withScheme.substringAfter("://").substringAfter('/', "").substringBefore('?').lowercase()
        if (path.endsWith(".apk") || path.endsWith(".xapk") || path.endsWith(".apks")) flags.add(Flag.APK_DOWNLOAD)
        if (looksLikeBrand(host)) flags.add(Flag.BRAND_LOOKALIKE)
        when (matcher?.match(host)) {
            DomainMatcher.Category.SPYWARE_IOC -> flags.add(Flag.BLOCKLISTED_SPYWARE)
            DomainMatcher.Category.MALWARE -> flags.add(Flag.BLOCKLISTED_MALWARE)
            DomainMatcher.Category.TRACKER -> flags.add(Flag.BLOCKLISTED_TRACKER)
            DomainMatcher.Category.CUSTOM -> flags.add(Flag.BLOCKLISTED_CUSTOM)
            null -> {}
        }
        return LinkVerdict(url, host, flags)
    }

    fun looksLikeBrand(host: String): Boolean {
        val h = host.lowercase()
        val labels = h.split('.', '-', '_')
        for ((brand, official) in BRANDS) {
            if (official.any { h == it || h.endsWith(".$it") }) continue
            val mentioned = if (brand.length <= 4) labels.contains(brand)
            else labels.any { it.startsWith(brand) || it.endsWith(brand) }
            if (mentioned) return true
        }
        return false
    }

    fun checkText(text: String, matcher: DomainMatcher?): List<LinkVerdict> = extractUrls(text).map { check(it, matcher) }
}
