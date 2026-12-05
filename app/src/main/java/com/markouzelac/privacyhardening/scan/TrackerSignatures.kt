package com.markouzelac.privacyhardening.scan

/**
 * Tracker SDK detection using Exodus Privacy code signatures
 * (https://reports.exodus-privacy.eu.org/api/trackers, ODbL 1.0 / DbCL 1.0).
 *
 * Signatures are regular expressions over Java class names, but almost all of them are plain
 * package prefixes ("com.databerries.|com.geolocstation."). Prefixes are matched with a binary
 * search over the sorted class list (fast even for apps with 100k classes); the few non-trivial
 * patterns fall back to a regex search over distinct package names.
 */
class TrackerSignatures(trackers: List<Tracker>) {

    data class Tracker(val id: Int, val name: String, val codeSignature: String, val categories: List<String>)

    private class Compiled(val tracker: Tracker, val prefixes: List<String>, val regexes: List<Regex>)

    private val compiled: List<Compiled> = trackers.mapNotNull { t ->
        val prefixes = ArrayList<String>()
        val regexes = ArrayList<Regex>()
        for (alt in t.codeSignature.split('|')) {
            val a = alt.trim()
            if (a.length < 4) continue // empty or too generic: would match everything
            if (SIMPLE.matches(a)) prefixes.add(a.replace("\\.", ".").replace("\\$", "$"))
            else runCatching { Regex(a) }.getOrNull()?.let { regexes.add(it) }
        }
        if (prefixes.isEmpty() && regexes.isEmpty()) null else Compiled(t, prefixes, regexes)
    }

    val size get() = compiled.size

    fun detect(classNames: Collection<String>): List<Tracker> {
        if (classNames.isEmpty()) return emptyList()
        val sorted = classNames.toMutableList().apply { sort() }
        val packages by lazy { classNames.map { it.substringBeforeLast('.', "") }.toSet() }
        val hits = ArrayList<Tracker>()
        for (c in compiled) {
            val hit = c.prefixes.any { prefixHit(sorted, it) } ||
                (c.regexes.isNotEmpty() && packages.any { p -> c.regexes.any { r -> r.containsMatchIn(p) } })
            if (hit) hits.add(c.tracker)
        }
        return hits
    }

    companion object {
        private val SIMPLE = Regex("^[A-Za-z0-9_.$\\\\]+$")

        /** True if some element of [sorted] starts with [prefix] (exodus regex '.' treated literally). */
        fun prefixHit(sorted: List<String>, prefix: String): Boolean {
            var lo = 0
            var hi = sorted.size
            while (lo < hi) {
                val mid = (lo + hi) ushr 1
                if (sorted[mid] < prefix) lo = mid + 1 else hi = mid
            }
            return lo < sorted.size && sorted[lo].startsWith(prefix)
        }

        private val ENTRY = Regex("\\{\"id\":\\s*(\\d+),\\s*\"n\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"c\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"cat\":\\s*\\[([^\\]]*)\\]\\}")

        /** Parses the condensed bundled format: {"trackers":[{"id":1,"n":"Teemo","c":"com.x.|com.y.","cat":["Analytics"]}]}. */
        fun parseCondensed(json: String): List<Tracker> = ENTRY.findAll(json).map { m ->
            Tracker(
                id = m.groupValues[1].toInt(),
                name = unescape(m.groupValues[2]),
                codeSignature = unescape(m.groupValues[3]),
                categories = m.groupValues[4].split(',').map { it.trim().trim('"') }.filter { it.isNotEmpty() },
            )
        }.toList()

        private fun unescape(s: String): String {
            val sb = StringBuilder()
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '\\' && i + 1 < s.length) {
                    when (val n = s[i + 1]) {
                        'u' -> if (i + 5 < s.length) { sb.append(s.substring(i + 2, i + 6).toInt(16).toChar()); i += 6; continue }
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        else -> sb.append(n)
                    }
                    i += 2
                    continue
                }
                sb.append(c); i++
            }
            return sb.toString()
        }
    }
}
