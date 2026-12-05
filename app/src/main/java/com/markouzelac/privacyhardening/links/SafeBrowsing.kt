package com.markouzelac.privacyhardening.links

import com.markouzelac.privacyhardening.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional Google Safe Browsing Lookup API v4 check, only when the user entered their own API key.
 * Privacy trade-off (documented in README): the full URLs being checked are sent to Google.
 */
object SafeBrowsing {
    fun lookup(apiKey: String, urls: List<String>): Map<String, String> {
        if (apiKey.isBlank() || urls.isEmpty()) return emptyMap()
        val body = JSONObject()
            .put("client", JSONObject().put("clientId", "privacy-hardening-apk").put("clientVersion", BuildConfig.VERSION_NAME))
            .put("threatInfo", JSONObject()
                .put("threatTypes", JSONArray(listOf("MALWARE", "SOCIAL_ENGINEERING", "UNWANTED_SOFTWARE", "POTENTIALLY_HARMFUL_APPLICATION")))
                .put("platformTypes", JSONArray(listOf("ANY_PLATFORM")))
                .put("threatEntryTypes", JSONArray(listOf("URL")))
                .put("threatEntries", JSONArray(urls.take(50).map { JSONObject().put("url", it) })))
        val c = URL("https://safebrowsing.googleapis.com/v4/threatMatches:find?key=" + java.net.URLEncoder.encode(apiKey, "UTF-8")).openConnection() as HttpURLConnection
        try {
            c.requestMethod = "POST"
            c.doOutput = true
            c.connectTimeout = 10_000
            c.readTimeout = 15_000
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toString().toByteArray()) }
            if (c.responseCode != 200) error("Safe Browsing HTTP ${c.responseCode}")
            val resp = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            val out = HashMap<String, String>()
            val matches = resp.optJSONArray("matches") ?: return out
            for (i in 0 until matches.length()) {
                val m = matches.getJSONObject(i)
                out[m.getJSONObject("threat").getString("url")] = m.getString("threatType")
            }
            return out
        } finally {
            c.disconnect()
        }
    }
}
