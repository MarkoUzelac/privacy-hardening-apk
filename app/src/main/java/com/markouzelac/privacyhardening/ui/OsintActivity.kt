package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import com.markouzelac.privacyhardening.core.SystemScreens
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import org.json.JSONObject

/**
 * OSINT research helper: curated search queries and public-registry links about mercenary spyware
 * vendors, their published IOC domains, leaked/public documents and ownership records.
 *
 * Deliberately excluded: generic "index of", admin-panel, login-panel or misconfigured-server dorks.
 * Those find vulnerable systems of unrelated third parties and are not needed for defensive research.
 * Queries open in the user's own browser (nothing is fetched by this app).
 * Source of truth: assets/osint_queries.json (also rendered to OSINT_CHEATSHEET.md / .pdf).
 */
class OsintActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = JSONObject(Blocklists.assetText(this, "osint_queries.json"))
        val hr = tr("hr", "en") == "hr"
        val col = Ui.screen(this, tr("OSINT istraživanje", "OSINT research"),
            root.getJSONObject("intro").getString(if (hr) "hr" else "en"))
        col.addView(Ui.card(this, Ui.WARN).apply {
            addView(Ui.text(this@OsintActivity, root.getJSONObject("exclusion").getString(if (hr) "hr" else "en"), 13f, Ui.WARN))
        })
        val cats = root.getJSONArray("categories")
        for (i in 0 until cats.length()) {
            val c = cats.getJSONObject(i)
            col.addView(Ui.section(this, c.getString(if (hr) "title_hr" else "title_en")))
            col.addView(Ui.text(this, c.getString(if (hr) "desc_hr" else "desc_en"), 13f, Ui.MUTED))
            val items = c.getJSONArray("items")
            for (j in 0 until items.length()) {
                val it = items.getJSONObject(j)
                val q = it.getString("q")
                val type = it.optString("type", "google")
                val url = if (type == "url") q else "https://www.google.com/search?q=" + Uri.encode(q)
                val card = Ui.card(this)
                card.addView(Ui.text(this, it.getString(if (hr) "purpose_hr" else "purpose_en"), 14f))
                card.addView(Ui.text(this, q, 12f, Ui.GOLD, mono = true))
                card.addView(Ui.row(this,
                    Ui.smallButton(this, tr("Kopiraj", "Copy")) { SystemScreens.copy(this, "query", q) },
                    Ui.smallButton(this, tr("Otvori u pregledniku", "Open in browser")) { SystemScreens.openUrl(this, url) }))
                col.addView(card)
            }
        }
        col.addView(Ui.text(this, root.getJSONObject("ethics").getString(if (hr) "hr" else "en"), 12f, Ui.MUTED).apply { setPadding(0, 24, 0, 0) })
    }
}
