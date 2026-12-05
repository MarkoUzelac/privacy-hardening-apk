package com.markouzelac.privacyhardening.feeds

/**
 * Public threat-intelligence and blocklist sources the app can refresh on its own
 * (WorkManager, default every 24 h, only on an unmetered-or-any network the user chose).
 *
 * Every URL below was checked on 5 Dec 2026. abuse.ch (URLhaus / ThreatFox) has required a free
 * Auth-Key for exports since 21 Oct 2026, so the direct abuse.ch feeds are disabled until the user
 * enters a key; a keyless community mirror of URLhaus is used by default instead.
 */
enum class FeedFormat { HOSTS, ADBLOCK, STIX2, MVT_INDEX, URLHAUS_CSV, PHISHTANK_CSV, THREATFOX_API, EXODUS_TRACKERS }

enum class FeedKind { SPYWARE, MALWARE, TRACKERS, SCANNER }

enum class FeedKey { NONE, ABUSE_CH }

data class Feed(
    val id: String,
    val nameHr: String,
    val nameEn: String,
    val url: String,
    val format: FeedFormat,
    val kind: FeedKind,
    val defaultOn: Boolean,
    /** Fewer parsed entries than this = treat the download as broken and keep the last good copy. */
    val minEntries: Int,
    val key: FeedKey = FeedKey.NONE,
    val source: String,
    val license: String,
)

object Feeds {
    val ALL: List<Feed> = listOf(
        // --- Mercenary spyware IOCs -------------------------------------------------------------
        Feed("mvt_indicators", "MVT/Amnesty spyware IOC-ovi (svi STIX2)", "MVT/Amnesty spyware IOCs (all STIX2)",
            "https://raw.githubusercontent.com/mvt-project/mvt-indicators/main/indicators.yaml",
            FeedFormat.MVT_INDEX, FeedKind.SPYWARE, true, 50,
            source = "mvt-project/mvt-indicators index: Amnesty Tech, Citizen Lab, Google TAG, Lookout et al. (Pegasus, Predator, Candiru, NoviSpy, RCS Lab, Quadream, Spyrtacus, ...)",
            license = "Per-file; see each STIX2 bundle's source"),
        Feed("amnesty_nso", "Amnesty: NSO Pegasus domene (2021)", "Amnesty: NSO Pegasus domains (2021)",
            "https://raw.githubusercontent.com/AmnestyTech/investigations/master/2021-07-18_nso/domains.txt",
            FeedFormat.HOSTS, FeedKind.SPYWARE, true, 100,
            source = "Amnesty Tech, Forensic Methodology Report: How to catch NSO Group's Pegasus, 18 Jul 2021",
            license = "See AmnestyTech/investigations"),
        Feed("amnesty_cytrox", "Amnesty: Cytrox/Predator domene (2021)", "Amnesty: Cytrox/Predator domains (2021)",
            "https://raw.githubusercontent.com/AmnestyTech/investigations/master/2021-12-16_cytrox/domains.txt",
            FeedFormat.HOSTS, FeedKind.SPYWARE, true, 50,
            source = "Amnesty Tech / Citizen Lab, Cytrox Predator, 16 Dec 2021",
            license = "See AmnestyTech/investigations"),

        // --- Malware & phishing -----------------------------------------------------------------
        Feed("urlhaus_mirror", "URLhaus zlonamjerne domene (zrcalo, bez ključa)", "URLhaus malicious hosts (mirror, no key)",
            "https://malware-filter.gitlab.io/malware-filter/urlhaus-filter-hosts-online.txt",
            FeedFormat.HOSTS, FeedKind.MALWARE, true, 50,
            source = "malware-filter/urlhaus-filter (derived from abuse.ch URLhaus)",
            license = "CC0 (URLhaus data) / MIT (urlhaus-filter)"),
        Feed("phishing_filter", "Phishing domene (PhishTank, OpenPhish)", "Phishing hosts (PhishTank, OpenPhish)",
            "https://malware-filter.gitlab.io/malware-filter/phishing-filter-hosts.txt",
            FeedFormat.HOSTS, FeedKind.MALWARE, true, 500,
            source = "malware-filter/phishing-filter (OpenPhish, IPThreat, PhishTank)",
            license = "See gitlab.com/malware-filter/phishing-filter"),
        Feed("urlhaus_direct", "URLhaus izravno (abuse.ch ključ)", "URLhaus direct (abuse.ch key)",
            "https://urlhaus-api.abuse.ch/v2/files/exports/{KEY}/recent.csv",
            FeedFormat.URLHAUS_CSV, FeedKind.MALWARE, false, 50, FeedKey.ABUSE_CH,
            source = "abuse.ch URLhaus recent export", license = "CC0"),
        Feed("threatfox_direct", "ThreatFox C2/payload domene (abuse.ch ključ)", "ThreatFox C2/payload domains (abuse.ch key)",
            "https://threatfox-api.abuse.ch/api/v1/",
            FeedFormat.THREATFOX_API, FeedKind.MALWARE, false, 10, FeedKey.ABUSE_CH,
            source = "abuse.ch ThreatFox API v1 get_iocs (7 days)", license = "CC0"),
        Feed("phishtank_direct", "PhishTank izravno (velika datoteka ~8 MB)", "PhishTank direct (large file ~8 MB)",
            "https://data.phishtank.com/data/online-valid.csv",
            FeedFormat.PHISHTANK_CSV, FeedKind.MALWARE, false, 500,
            source = "PhishTank (Cisco Talos) online-valid", license = "PhishTank terms of use"),

        // --- Ads & trackers ---------------------------------------------------------------------
        Feed("easyprivacy", "EasyPrivacy (praćenje)", "EasyPrivacy (tracking)",
            "https://easylist.to/easylist/easyprivacy.txt",
            FeedFormat.ADBLOCK, FeedKind.TRACKERS, true, 1000,
            source = "EasyList authors", license = "GPLv3 / CC BY-SA 3.0"),
        Feed("easylist", "EasyList (oglasi)", "EasyList (ads)",
            "https://easylist.to/easylist/easylist.txt",
            FeedFormat.ADBLOCK, FeedKind.TRACKERS, true, 1000,
            source = "EasyList authors", license = "GPLv3 / CC BY-SA 3.0"),
        Feed("peterlowe", "Peter Lowe ad/tracking popis", "Peter Lowe ad/tracking list",
            "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext",
            FeedFormat.HOSTS, FeedKind.TRACKERS, true, 1000,
            source = "pgl.yoyo.org", license = "See pgl.yoyo.org/adservers (free for personal use)"),
        Feed("stevenblack", "StevenBlack unified hosts (veliko)", "StevenBlack unified hosts (large)",
            "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
            FeedFormat.HOSTS, FeedKind.TRACKERS, false, 10000,
            source = "StevenBlack/hosts", license = "MIT"),

        // --- Scanner signatures -----------------------------------------------------------------
        Feed("exodus_trackers", "Exodus potpisi tracker SDK-ova", "Exodus tracker SDK signatures",
            "https://reports.exodus-privacy.eu.org/api/trackers",
            FeedFormat.EXODUS_TRACKERS, FeedKind.SCANNER, true, 100,
            source = "Exodus Privacy", license = "ODbL 1.0 / DbCL 1.0"),
    )

    fun byId(id: String) = ALL.firstOrNull { it.id == id }
}
