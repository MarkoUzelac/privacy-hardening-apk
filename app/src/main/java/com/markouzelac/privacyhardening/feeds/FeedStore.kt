package com.markouzelac.privacyhardening.feeds

import android.content.Context
import android.content.SharedPreferences
import java.io.File

/** Per-feed files (last good copy) and metadata. Writes are atomic: temp file + rename. */
class FeedStore(ctx: Context) {
    private val dir = File(ctx.filesDir, "feeds").apply { mkdirs() }
    private val sp: SharedPreferences = ctx.getSharedPreferences("feeds", Context.MODE_PRIVATE)

    data class Meta(
        val enabled: Boolean,
        val lastSuccess: Long,
        val lastAttempt: Long,
        val count: Int,
        val packages: Int,
        val error: String?,
    )

    fun meta(f: Feed) = Meta(
        enabled = sp.getBoolean("en_${f.id}", f.defaultOn),
        lastSuccess = sp.getLong("ok_${f.id}", 0),
        lastAttempt = sp.getLong("try_${f.id}", 0),
        count = sp.getInt("n_${f.id}", 0),
        packages = sp.getInt("p_${f.id}", 0),
        error = sp.getString("err_${f.id}", null),
    )

    fun setEnabled(f: Feed, on: Boolean) = sp.edit().putBoolean("en_${f.id}", on).apply()

    fun etag(f: Feed): String? = sp.getString("etag_${f.id}", null)
    fun lastModified(f: Feed): String? = sp.getString("lm_${f.id}", null)

    fun markAttempt(f: Feed) = sp.edit().putLong("try_${f.id}", System.currentTimeMillis()).apply()

    fun markError(f: Feed, err: String) = sp.edit().putString("err_${f.id}", err.take(300)).apply()

    fun markNotModified(f: Feed) = sp.edit().putLong("ok_${f.id}", System.currentTimeMillis()).remove("err_${f.id}").apply()

    fun saveSuccess(f: Feed, domains: Collection<String>, packages: Collection<String>, etag: String?, lastModified: String?) {
        writeAtomic(domainsFile(f), domains.sorted().joinToString("\n"))
        writeAtomic(packagesFile(f), packages.sorted().joinToString("\n"))
        sp.edit()
            .putLong("ok_${f.id}", System.currentTimeMillis())
            .putInt("n_${f.id}", domains.size)
            .putInt("p_${f.id}", packages.size)
            .remove("err_${f.id}")
            .putString("etag_${f.id}", etag)
            .putString("lm_${f.id}", lastModified)
            .apply()
    }

    fun saveRaw(f: Feed, text: String, count: Int, etag: String?, lastModified: String?) {
        writeAtomic(rawFile(f), text)
        sp.edit()
            .putLong("ok_${f.id}", System.currentTimeMillis())
            .putInt("n_${f.id}", count)
            .remove("err_${f.id}")
            .putString("etag_${f.id}", etag)
            .putString("lm_${f.id}", lastModified)
            .apply()
    }

    fun hasData(f: Feed) = domainsFile(f).exists() || rawFile(f).exists()

    fun domainsFile(f: Feed) = File(dir, "${f.id}.domains")
    fun packagesFile(f: Feed) = File(dir, "${f.id}.packages")
    fun rawFile(f: Feed) = File(dir, "${f.id}.raw")

    fun readDomains(f: Feed): List<String> = readLines(domainsFile(f))
    fun readPackages(f: Feed): List<String> = readLines(packagesFile(f))

    private fun readLines(file: File): List<String> =
        if (file.exists()) runCatching { file.readLines().filter { it.isNotBlank() } }.getOrDefault(emptyList()) else emptyList()

    private fun writeAtomic(target: File, text: String) {
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    fun newestSuccess(): Long = Feeds.ALL.filter { meta(it).enabled }.maxOfOrNull { meta(it).lastSuccess } ?: 0L
    fun oldestEnabledSuccess(): Long = Feeds.ALL.filter { meta(it).enabled }.minOfOrNull { meta(it).lastSuccess } ?: 0L
}
