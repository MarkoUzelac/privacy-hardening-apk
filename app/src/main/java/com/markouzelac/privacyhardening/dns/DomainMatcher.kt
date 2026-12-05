package com.markouzelac.privacyhardening.dns

/**
 * Suffix-based domain matcher: a rule "example.com" blocks "example.com" and every subdomain.
 * Separate sets per category so the UI can say *why* something was blocked.
 */
class DomainMatcher {

    enum class Category { SPYWARE_IOC, MALWARE, TRACKER, CUSTOM }

    private val sets = Category.values().associateWith { HashSet<String>() }
    private val allow = HashSet<String>()

    /** Exact domains never blocked as a whole by list categories (see assets/protected_domains.txt). */
    var protected: Set<String> = emptySet()

    fun add(category: Category, domains: Iterable<String>) {
        val s = sets.getValue(category)
        val guard = category != Category.CUSTOM
        for (d in domains) normalize(d)?.let { if (!guard || it !in protected) s.add(it) }
    }

    fun allow(domains: Iterable<String>) {
        for (d in domains) normalize(d)?.let { allow.add(it) }
    }

    fun size(category: Category) = sets.getValue(category).size
    fun totalSize() = sets.values.sumOf { it.size }

    /** Returns the category that blocks [name], or null if allowed. Spyware IOCs win over others. */
    fun match(name: String): Category? {
        val n = normalize(name) ?: return null
        if (suffixHit(allow, n)) return null
        for (c in ORDER) if (suffixHit(sets.getValue(c), n)) return c
        return null
    }

    private fun suffixHit(set: Set<String>, name: String): Boolean {
        if (set.isEmpty()) return false
        var d = name
        while (true) {
            if (set.contains(d)) return true
            val dot = d.indexOf('.')
            if (dot < 0) return false
            d = d.substring(dot + 1)
            if (d.indexOf('.') < 0) return false // never match a bare TLD
        }
    }

    companion object {
        private val ORDER = listOf(Category.SPYWARE_IOC, Category.MALWARE, Category.CUSTOM, Category.TRACKER)
        private val LABEL = Regex("^[a-z0-9_]([a-z0-9_-]{0,61}[a-z0-9_])?$")
        private val IPV4 = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")

        /** Lower-cases, strips defanging "[.]", wildcards and trailing dots; returns null if not a hostname. */
        fun normalize(raw: String): String? {
            var d = raw.trim().lowercase().replace("[.]", ".").removePrefix("*.").removePrefix(".").trimEnd('.')
            if (d.length < 3 || d.length > 253) return null
            if (!d.contains('.')) return null
            if (IPV4.matches(d)) return null
            if (d.contains(':')) return null
            for (label in d.split('.')) if (!LABEL.matches(label)) return null
            return d
        }
    }
}
