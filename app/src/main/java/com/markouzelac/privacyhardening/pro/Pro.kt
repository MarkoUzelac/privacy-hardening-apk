package com.markouzelac.privacyhardening.pro

import android.content.Context
import com.markouzelac.privacyhardening.core.Prefs

/**
 * Pro entitlement. This open-source build has no payment code: Pro features (paranoia mode,
 * per-app DNS firewall) are unlocked with a switch in Settings. A Google Play build would replace
 * [isPro] with a Play Billing check (one-time "Pro" in-app product); see MONETIZATION.md.
 */
object Pro {
    fun isPro(ctx: Context): Boolean = Prefs(ctx).proUnlocked
}
