package com.markouzelac.privacyhardening.feeds

import com.markouzelac.privacyhardening.dns.DomainMatcher

/**
 * Parsers that turn public threat-intelligence / blocklist formats into plain domain lists.
 * Pure Kotlin (no Android, no JSON library) so every parser is unit tested on the JVM.
 *
 * Everything here is *defensive*: we only extract hostnames to refuse DNS lookups for, and
 * Android package names to flag during the on-device app scan.
 */
object FeedParsers {

    data class Result(val domains: Set<String>, val packages: Set<String> = emptySet(), val skippedIps: Int = 0)

    private val HOST_SKIP = setOf(
        "localhost", "localhost.localdomain", "local", "broadcasthost", "ip6-localhost",
        "ip6-loopback", "ip6-localnet", "ip6-mcastprefix", "ip6-allnodes", "ip6-allrouters",
        "ip6-allhosts", "0.0.0.0",
    )
    private val IPISH = Regex("^(\\d{1,3}(\\.\\d{1,3}){3}|[0-9a-fA-F:]+:[0-9a-fA-F:]*)$")

    /** hosts-file format ("0.0.0.0 example.com") or one domain per line. "#" and "!" start comments. */
    fun parseHostsOrDomains(text: String): Result {
        val out = HashSet<String>()
        var ips = 0
        text.lineSequence().forEach { raw ->
            val line = raw.substringBefore('#').trim()
            if (line.isEmpty() || line.startsWith("!") || line.startsWith("[")) return@forEach
            val tokens = line.split(Regex("\\s+"))
            val candidates = if (tokens.size > 1 && IPISH.matches(tokens[0])) tokens.drop(1) else tokens.take(1)
            for (t in candidates) {
                if (t in HOST_SKIP) continue
                if (IPISH.matches(t)) { ips++; continue }
                DomainMatcher.normalize(t)?.let { out.add(it) }
            }
        }
        return Result(out, skippedIps = ips)
    }

    private val ADBLOCK_DOMAIN = Regex("^\\|\\|([a-z0-9._-]+)\\^(\\$(third-party|3p|all|document|important)(,(third-party|3p|all|document|important))*)?$")

    /**
     * EasyList / EasyPrivacy syntax. Only *pure domain* rules ("||tracker.example^", optionally
     * "$third-party") can be enforced at DNS level; path rules, cosmetic rules, exceptions ("@@")
     * and rules restricted to specific sites are ignored on purpose (documented in README).
     */
    fun parseAdblock(text: String): Result {
        val out = HashSet<String>()
        text.lineSequence().forEach { raw ->
            val line = raw.trim().lowercase()
            if (line.isEmpty() || line.startsWith("!") || line.startsWith("@@") || line.startsWith("[")) return@forEach
            val m = ADBLOCK_DOMAIN.matchEntire(line) ?: return@forEach
            DomainMatcher.normalize(m.groupValues[1])?.let { out.add(it) }
        }
        return Result(out)
    }

    private val STIX_DOMAIN = Regex("domain-name:value\\s*=\\s*\\\\?'([^'\\\\]+)\\\\?'")
    private val STIX_URL = Regex("url:value\\s*=\\s*\\\\?'([^'\\\\]+)\\\\?'")
    private val STIX_APP = Regex("app:id\\s*=\\s*\\\\?'([^'\\\\]+)\\\\?'")

    /** STIX 2 bundles as published by Amnesty Tech / mvt-project (patterns like [domain-name:value='x']). */
    fun parseStix2(text: String): Result {
        val domains = HashSet<String>()
        val pkgs = HashSet<String>()
        var ips = 0
        STIX_DOMAIN.findAll(text).forEach { m ->
            val v = m.groupValues[1]
            if (IPISH.matches(v)) ips++ else DomainMatcher.normalize(v)?.let { domains.add(it) }
        }
        STIX_URL.findAll(text).forEach { m ->
            val h = hostOf(m.groupValues[1])
            if (h != null) { if (IPISH.matches(h)) ips++ else DomainMatcher.normalize(h)?.let { domains.add(it) } }
        }
        STIX_APP.findAll(text).forEach { m ->
            val p = m.groupValues[1].trim()
            if (PACKAGE.matches(p)) pkgs.add(p)
        }
        return Result(domains, pkgs, ips)
    }

    private val PACKAGE = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

    /**
     * mvt-project/mvt-indicators "indicators.yaml": returns raw.githubusercontent.com URLs of all
     * STIX2 files it references. Minimal line-based reader for the fixed structure of that file.
     */
    fun parseMvtIndex(yaml: String): List<String> {
        val urls = ArrayList<String>()
        var owner: String? = null; var repo: String? = null; var branch: String? = null
        for (raw in yaml.lineSequence()) {
            val line = raw.trim()
            when {
                line.startsWith("owner:") -> owner = line.substringAfter(':').trim()
                line.startsWith("repo:") -> repo = line.substringAfter(':').trim()
                line.startsWith("branch:") -> branch = line.substringAfter(':').trim()
                line.startsWith("path:") -> {
                    val path = line.substringAfter(':').trim()
                    if (owner != null && repo != null && branch != null && path.endsWith(".stix2")) {
                        urls.add("https://raw.githubusercontent.com/$owner/$repo/$branch/$path")
                    }
                    owner = null; repo = null; branch = null
                }
                line == "-" -> { owner = null; repo = null; branch = null }
            }
        }
        return urls.distinct()
    }

    /** URLhaus CSV export (id,dateadded,url,url_status,...). Extracts hostnames; IP hosts are counted and skipped. */
    fun parseUrlhausCsv(text: String): Result = parseCsvUrlColumn(text, 2)

    /** PhishTank "online-valid.csv" (phish_id,url,phish_detail_url,...). */
    fun parsePhishtankCsv(text: String): Result = parseCsvUrlColumn(text, 1)

    private fun parseCsvUrlColumn(text: String, column: Int): Result {
        val out = HashSet<String>()
        var ips = 0
        text.lineSequence().forEach { raw ->
            if (raw.isBlank() || raw.startsWith("#")) return@forEach
            val cols = splitCsv(raw)
            if (cols.size <= column) return@forEach
            val url = cols[column]
            if (!url.startsWith("http")) return@forEach
            val host = hostOf(url) ?: return@forEach
            if (IPISH.matches(host)) { ips++; return@forEach }
            DomainMatcher.normalize(host)?.let { out.add(it) }
        }
        return Result(out, skippedIps = ips)
    }

    private val TF_OBJ = Regex("\\{[^{}]*\\}")
    private val TF_IOC = Regex("\"ioc\"\\s*:\\s*\"([^\"]+)\"")
    private val TF_TYPE = Regex("\"ioc_type\"\\s*:\\s*\"([^\"]+)\"")

    /** ThreatFox API v1 "get_iocs" JSON response. Takes ioc_type "domain" and the host of "url" IOCs. */
    fun parseThreatfoxJson(text: String): Result {
        val out = HashSet<String>()
        var ips = 0
        TF_OBJ.findAll(text).forEach { m ->
            val obj = m.value
            val ioc = TF_IOC.find(obj)?.groupValues?.get(1) ?: return@forEach
            when (TF_TYPE.find(obj)?.groupValues?.get(1)) {
                "domain" -> DomainMatcher.normalize(ioc)?.let { out.add(it) }
                "url" -> hostOf(ioc)?.let { h -> if (IPISH.matches(h)) ips++ else DomainMatcher.normalize(h)?.let { out.add(it) } }
                "ip:port" -> ips++
            }
        }
        return Result(out, skippedIps = ips)
    }

    fun hostOf(url: String): String? {
        var s = url.trim()
        val scheme = s.indexOf("://")
        if (scheme >= 0) s = s.substring(scheme + 3)
        s = s.substringBefore('/').substringBefore('?').substringBefore('#')
        s = s.substringAfterLast('@')
        if (s.startsWith("[")) return s.substringAfter('[').substringBefore(']')
        s = s.substringBefore(':')
        return s.lowercase().trimEnd('.').ifEmpty { null }
    }

    fun splitCsv(line: String): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var q = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && q && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> q = !q
                c == ',' && !q -> { out.add(sb.toString()); sb.setLength(0) }
                else -> sb.append(c)
            }
            i++
        }
        out.add(sb.toString())
        return out
    }
}
