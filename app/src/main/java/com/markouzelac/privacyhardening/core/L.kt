package com.markouzelac.privacyhardening.core

import android.content.Context
import com.markouzelac.privacyhardening.R

/**
 * Tiny bilingual helper. Croatian is the default language of the app (res/values), English is
 * used when the phone/app language is English (res/values-en). `tr("hr", "en")` picks the
 * variant matching the resource configuration Android selected.
 */
object L {
    @Volatile var hr: Boolean = true
        private set

    fun init(ctx: Context) {
        hr = ctx.getString(R.string.lang_code) == "hr"
    }

    fun tr(hrText: String, enText: String): String = if (hr) hrText else enText
}

fun tr(hrText: String, enText: String): String = L.tr(hrText, enText)
