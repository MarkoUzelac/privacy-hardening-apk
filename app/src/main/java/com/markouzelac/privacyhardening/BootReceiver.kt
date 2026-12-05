package com.markouzelac.privacyhardening

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.DnsVpnService
import com.markouzelac.privacyhardening.work.Schedules

/** Restarts the DNS blocker after reboot/app update if the user had it on and allowed auto-start. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        Schedules.ensure(context)
        val p = Prefs(context)
        if (p.vpnWanted && p.autoStartOnBoot && VpnService.prepare(context) == null) {
            EventLog.add(tr("Automatsko pokretanje zaštite nakon ponovnog pokretanja", "Auto-starting protection after boot/update"))
            DnsVpnService.start(context)
        }
    }
}
