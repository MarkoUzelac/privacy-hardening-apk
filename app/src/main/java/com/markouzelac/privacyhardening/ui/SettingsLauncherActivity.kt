package com.markouzelac.privacyhardening.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.SystemScreens

/** Invisible trampoline used by notifications to open a system screen with fallbacks. */
class SettingsLauncherActivity : Activity() {
    companion object {
        const val TARGET_ADS = "ads"
        fun intent(ctx: Context, target: String) = Intent(ctx, SettingsLauncherActivity::class.java).putExtra("target", target)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (intent.getStringExtra("target")) {
            TARGET_ADS -> { SystemScreens.adsPrivacy(this); Prefs(this).lastAdIdReset = System.currentTimeMillis() }
        }
        finish()
    }
}
