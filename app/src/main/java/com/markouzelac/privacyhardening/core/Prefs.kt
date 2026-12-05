package com.markouzelac.privacyhardening.core

import android.content.Context
import android.content.SharedPreferences

/** All settings live in one private SharedPreferences file. Nothing is synced or uploaded. */
class Prefs(ctx: Context) {
    val sp: SharedPreferences = ctx.applicationContext.getSharedPreferences("pha", Context.MODE_PRIVATE)

    var vpnWanted: Boolean
        get() = sp.getBoolean("vpn_wanted", false)
        set(v) = sp.edit().putBoolean("vpn_wanted", v).apply()

    var autoStartOnBoot: Boolean
        get() = sp.getBoolean("autostart_boot", true)
        set(v) = sp.edit().putBoolean("autostart_boot", v).apply()

    /** Upstream resolver for allowed queries (plain DNS over UDP/53, IPv4). */
    var upstreamDns: String
        get() = sp.getString("upstream_dns", "9.9.9.9") ?: "9.9.9.9"
        set(v) = sp.edit().putString("upstream_dns", v).apply()

    var allowlist: String
        get() = sp.getString("allowlist", "") ?: ""
        set(v) = sp.edit().putString("allowlist", v).apply()

    var customBlocklist: String
        get() = sp.getString("custom_block", "") ?: ""
        set(v) = sp.edit().putString("custom_block", v).apply()

    var safeBrowsingKey: String
        get() = sp.getString("gsb_key", "") ?: ""
        set(v) = sp.edit().putString("gsb_key", v.trim()).apply()

    var abuseChKey: String
        get() = sp.getString("abusech_key", "") ?: ""
        set(v) = sp.edit().putString("abusech_key", v.trim()).apply()

    var feedIntervalHours: Int
        get() = sp.getInt("feed_interval_h", 24)
        set(v) = sp.edit().putInt("feed_interval_h", v).apply()

    /** 0 = reminder off. */
    var adIdReminderDays: Int
        get() = sp.getInt("adid_days", 30)
        set(v) = sp.edit().putInt("adid_days", v).apply()

    var lastAdIdReset: Long
        get() = sp.getLong("adid_last", 0L)
        set(v) = sp.edit().putLong("adid_last", v).apply()

    var smsAlertsEnabled: Boolean
        get() = sp.getBoolean("sms_alerts", false)
        set(v) = sp.edit().putBoolean("sms_alerts", v).apply()

    var proUnlocked: Boolean
        get() = sp.getBoolean("pro_unlocked", false)
        set(v) = sp.edit().putBoolean("pro_unlocked", v).apply()

    var paranoiaEnabled: Boolean
        get() = sp.getBoolean("paranoia", false)
        set(v) = sp.edit().putBoolean("paranoia", v).apply()

    /** "block" = cut DNS for selected apps; "allow" = only selected apps may resolve names. */
    var firewallMode: String
        get() = sp.getString("fw_mode", "block") ?: "block"
        set(v) = sp.edit().putString("fw_mode", v).apply()

    var firewallPackages: Set<String>
        get() = sp.getStringSet("fw_pkgs", emptySet())?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("fw_pkgs", v).apply()

    var blockedTotal: Long
        get() = sp.getLong("blocked_total", 0L)
        set(v) = sp.edit().putLong("blocked_total", v).apply()

    var iocHitsTotal: Long
        get() = sp.getLong("ioc_hits_total", 0L)
        set(v) = sp.edit().putLong("ioc_hits_total", v).apply()

    var lastPackageSequence: Int
        get() = sp.getInt("pkg_seq", 0)
        set(v) = sp.edit().putInt("pkg_seq", v).apply()

    var installWatchEnabled: Boolean
        get() = sp.getBoolean("install_watch", true)
        set(v) = sp.edit().putBoolean("install_watch", v).apply()

    fun checklistDone(id: String) = sp.getBoolean("chk_$id", false)
    fun setChecklistDone(id: String, done: Boolean) = sp.edit().putBoolean("chk_$id", done).apply()

    fun lines(s: String): List<String> = s.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
}
