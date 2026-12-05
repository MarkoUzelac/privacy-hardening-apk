package com.markouzelac.privacyhardening.feeds

import android.content.Context
import com.markouzelac.privacyhardening.BuildConfig
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads enabled feeds, validates them and keeps the last good copy when a download fails or
 * looks broken (too few entries). Only HTTPS GET/POST to the public sources listed in [Feeds];
 * the only data sent is the optional abuse.ch Auth-Key the user entered. No telemetry.
 */
object FeedUpdater {

    private const val MAX_BYTES = 16L * 1024 * 1024
    private val UA = "privacy-hardening-apk/${BuildConfig.VERSION_NAME} (+https://github.com/MarkoUzelac/privacy-hardening-apk)"

    data class Outcome(val ok: Int, val unchanged: Int, val failed: Int, val skipped: Int)

    @Synchronized
    fun updateAll(ctx: Context, force: Boolean = false, onlyId: String? = null): Outcome {
        val store = FeedStore(ctx)
        val prefs = Prefs(ctx)
        var ok = 0; var unchanged = 0; var failed = 0; var skipped = 0
        for (f in Feeds.ALL) {
            if (onlyId != null && f.id != onlyId) continue
            val meta = store.meta(f)
            if (!meta.enabled) { skipped++; continue }
            if (f.key == FeedKey.ABUSE_CH && prefs.abuseChKey.isBlank()) {
                store.markError(f, tr("Potreban je besplatni abuse.ch Auth-Key (Postavke).", "A free abuse.ch Auth-Key is required (Settings)."))
                skipped++; continue
            }
            store.markAttempt(f)
            try {
                when (updateOne(ctx, store, prefs, f, force || !store.hasData(f))) {
                    Status.UPDATED -> ok++
                    Status.NOT_MODIFIED -> unchanged++
                }
            } catch (e: Exception) {
                failed++
                val msg = (e.message ?: e.javaClass.simpleName).take(200)
                store.markError(f, msg)
                EventLog.add(tr("Feed ${f.nameHr}: greška ($msg), zadržana zadnja dobra verzija", "Feed ${f.nameEn}: error ($msg), kept last good copy"))
            }
        }
        Blocklists.reloadAsync(ctx)
        EventLog.add(tr("Feedovi osvježeni: $ok novo, $unchanged bez promjene, $failed greška",
            "Feeds refreshed: $ok updated, $unchanged unchanged, $failed failed"))
        return Outcome(ok, unchanged, failed, skipped)
    }

    private enum class Status { UPDATED, NOT_MODIFIED }

    private class Response(val code: Int, val body: String, val etag: String?, val lastModified: String?)

    private fun updateOne(ctx: Context, store: FeedStore, prefs: Prefs, f: Feed, force: Boolean): Status {
        when (f.format) {
            FeedFormat.MVT_INDEX -> return updateMvtIndex(store, f)
            FeedFormat.THREATFOX_API -> {
                val body = JSONObject().put("query", "get_iocs").put("days", 7).toString()
                val r = http(f.url, null, null, post = body, headers = mapOf("Auth-Key" to prefs.abuseChKey, "Content-Type" to "application/json"))
                val res = FeedParsers.parseThreatfoxJson(r.body)
                return save(store, f, res, r)
            }
            else -> {}
        }
        val url = f.url.replace("{KEY}", prefs.abuseChKey)
        val r = http(url, if (force) null else store.etag(f), if (force) null else store.lastModified(f))
        if (r.code == 304) { store.markNotModified(f); return Status.NOT_MODIFIED }
        if (f.format == FeedFormat.EXODUS_TRACKERS) {
            val (condensed, n) = condenseExodus(r.body)
            if (n < f.minEntries) error("only $n trackers parsed")
            store.saveRaw(f, condensed, n, r.etag, r.lastModified)
            return Status.UPDATED
        }
        val res = when (f.format) {
            FeedFormat.HOSTS -> FeedParsers.parseHostsOrDomains(r.body)
            FeedFormat.ADBLOCK -> FeedParsers.parseAdblock(r.body)
            FeedFormat.STIX2 -> FeedParsers.parseStix2(r.body)
            FeedFormat.URLHAUS_CSV -> FeedParsers.parseUrlhausCsv(r.body)
            FeedFormat.PHISHTANK_CSV -> FeedParsers.parsePhishtankCsv(r.body)
            else -> error("unsupported")
        }
        return save(store, f, res, r)
    }

    private fun save(store: FeedStore, f: Feed, res: FeedParsers.Result, r: Response): Status {
        val n = res.domains.size + res.packages.size
        if (n < f.minEntries) error("only $n entries parsed (minimum ${f.minEntries})")
        store.saveSuccess(f, res.domains, res.packages, r.etag, r.lastModified)
        return Status.UPDATED
    }

    /** Follows the mvt-indicators index and merges every referenced STIX2 bundle. */
    private fun updateMvtIndex(store: FeedStore, f: Feed): Status {
        val index = http(f.url, null, null)
        val urls = FeedParsers.parseMvtIndex(index.body).take(60)
        if (urls.isEmpty()) error("index contained no STIX2 files")
        val domains = HashSet<String>()
        val pkgs = HashSet<String>()
        var okFiles = 0
        val failures = ArrayList<String>()
        for (u in urls) {
            try {
                val r = http(u, null, null)
                val res = FeedParsers.parseStix2(r.body)
                domains.addAll(res.domains); pkgs.addAll(res.packages)
                okFiles++
            } catch (e: Exception) {
                failures.add(u.substringAfterLast('/'))
            }
        }
        if (okFiles == 0 || okFiles * 2 < urls.size) error("only $okFiles/${urls.size} STIX2 files downloaded")
        val n = domains.size + pkgs.size
        if (n < f.minEntries) error("only $n entries parsed")
        store.saveSuccess(f, domains, pkgs, null, null)
        if (failures.isNotEmpty()) store.markError(f, "OK $okFiles/${urls.size}; failed: ${failures.joinToString(", ").take(200)}")
        return Status.UPDATED
    }

    /** Converts the Exodus API JSON into the compact format read by TrackerSignatures. */
    private fun condenseExodus(body: String): Pair<String, Int> {
        val trackers = JSONObject(body).getJSONObject("trackers")
        val out = JSONArray()
        val keys = trackers.keys()
        while (keys.hasNext()) {
            val t = trackers.getJSONObject(keys.next())
            val cats = t.optJSONArray("categories") ?: JSONArray()
            out.put(JSONObject().put("id", t.getInt("id")).put("n", t.optString("name")).put("c", t.optString("code_signature")).put("cat", cats))
        }
        // Serialise in the fixed key order expected by TrackerSignatures.parseCondensed.
        val sb = StringBuilder("{\"trackers\": [")
        for (i in 0 until out.length()) {
            val o = out.getJSONObject(i)
            if (i > 0) sb.append(", ")
            sb.append("{\"id\": ").append(o.getInt("id"))
                .append(", \"n\": ").append(JSONObject.quote(o.getString("n")))
                .append(", \"c\": ").append(JSONObject.quote(o.getString("c")))
                .append(", \"cat\": ").append(o.getJSONArray("cat").toString())
                .append("}")
        }
        sb.append("]}")
        return sb.toString() to out.length()
    }

    private fun http(url: String, etag: String?, lastModified: String?, post: String? = null, headers: Map<String, String> = emptyMap()): Response {
        require(url.startsWith("https://")) { "HTTPS only" }
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 20_000
            c.readTimeout = 45_000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", UA)
            c.setRequestProperty("Accept-Encoding", "gzip")
            etag?.let { c.setRequestProperty("If-None-Match", it) }
            lastModified?.let { c.setRequestProperty("If-Modified-Since", it) }
            headers.forEach { (k, v) -> c.setRequestProperty(k, v) }
            if (post != null) {
                c.requestMethod = "POST"
                c.doOutput = true
                c.outputStream.use { it.write(post.toByteArray()) }
            }
            val code = c.responseCode
            if (code == 304) return Response(304, "", etag, lastModified)
            if (code !in 200..299) error("HTTP $code")
            var input = c.inputStream
            if ("gzip".equals(c.contentEncoding, ignoreCase = true)) input = java.util.zip.GZIPInputStream(input)
            val out = ByteArrayOutputStream()
            input.use { s ->
                val buf = ByteArray(32 * 1024)
                var total = 0L
                while (true) {
                    val n = s.read(buf)
                    if (n < 0) break
                    total += n
                    if (total > MAX_BYTES) error("response larger than ${MAX_BYTES / 1024 / 1024} MB")
                    out.write(buf, 0, n)
                }
            }
            return Response(code, out.toString("UTF-8"), c.getHeaderField("ETag"), c.getHeaderField("Last-Modified"))
        } finally {
            c.disconnect()
        }
    }
}
