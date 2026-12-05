package com.markouzelac.privacyhardening.scan

import android.content.Context
import android.os.Build
import com.markouzelac.privacyhardening.BuildConfig
import com.markouzelac.privacyhardening.dns.DnsVpnService
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Exports an on-device triage report as JSON. The "packages" entries use the same field names as
 * the Packages module of Amnesty's Mobile Verification Toolkit (mvt-android: package_name,
 * installer, system, third_party, disabled, uid, first_install_time, last_update_time, files[].sha256,
 * permissions[]), so the file can be compared with MVT/STIX2 indicators by scripts such as
 * tools/check_export.py. It is NOT a replacement for a full MVT/AndroidQF acquisition made from a
 * computer, which also covers logs, processes and system settings this app cannot read.
 */
object MvtExport {

    private fun iso(ms: Long): String {
        val f = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSSSS", Locale.ROOT)
        f.timeZone = TimeZone.getTimeZone("UTC")
        return f.format(Date(ms))
    }

    fun sha256(file: File): String? = runCatching {
        val md = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { s ->
            val buf = ByteArray(256 * 1024)
            while (true) { val n = s.read(buf); if (n < 0) break; md.update(buf, 0, n) }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()

    fun build(ctx: Context, reports: List<AppScanner.AppReport>, withHashes: Boolean): JSONObject {
        val root = JSONObject()
        root.put("generator", "privacy-hardening-apk ${BuildConfig.VERSION_NAME}")
        root.put("format", "mvt-packages-compatible/1")
        root.put("created_at_utc", iso(System.currentTimeMillis()))
        root.put("note", "On-device triage export. Field names follow mvt-android's Packages module. Not a full MVT/AndroidQF acquisition.")
        root.put("device", JSONObject()
            .put("manufacturer", Build.MANUFACTURER).put("model", Build.MODEL)
            .put("android_version", Build.VERSION.RELEASE).put("sdk_int", Build.VERSION.SDK_INT)
            .put("security_patch", Build.VERSION.SECURITY_PATCH).put("build_fingerprint", Build.FINGERPRINT))
        val arr = JSONArray()
        for (r in reports) {
            val o = JSONObject()
                .put("package_name", r.pkg)
                .put("label", r.label)
                .put("installer", r.installer ?: JSONObject.NULL)
                .put("system", r.system)
                .put("third_party", !r.system)
                .put("disabled", !r.enabled)
                .put("uid", r.uid)
                .put("version_name", r.versionName ?: JSONObject.NULL)
                .put("version_code", r.versionCode)
                .put("first_install_time", iso(r.firstInstall))
                .put("last_update_time", iso(r.lastUpdate))
                .put("sideloaded", r.sideloaded)
            val perms = JSONArray()
            r.requested.forEach { perms.put(JSONObject().put("name", it).put("granted", it in r.granted)) }
            o.put("permissions", perms)
            val files = JSONArray()
            r.apkPath?.let { path ->
                val f = JSONObject().put("path", path)
                if (withHashes) sha256(File(path))?.let { f.put("sha256", it) }
                files.put(f)
            }
            o.put("files", files)
            o.put("trackers", JSONArray(r.trackers))
            o.put("webview_score", r.webViewScore)
            o.put("risk_level", r.level.name)
            o.put("findings", JSONArray(r.findings.map { "${it.level}: ${it.en}" }))
            arr.put(o)
        }
        root.put("packages", arr)
        val hits = JSONArray()
        DnsVpnService.iocHits.forEach { (d, t) -> hits.put(JSONObject().put("domain", d).put("first_seen_utc", iso(t))) }
        root.put("dns_spyware_ioc_hits", hits)
        root.put("dns_recent_blocked", JSONArray(DnsVpnService.recentBlocked.toList().take(200)))
        return root
    }
}
