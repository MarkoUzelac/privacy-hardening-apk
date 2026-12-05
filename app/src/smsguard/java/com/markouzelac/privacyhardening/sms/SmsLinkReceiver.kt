package com.markouzelac.privacyhardening.sms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Telephony
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Notifier
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import com.markouzelac.privacyhardening.links.LinkCheckActivity
import com.markouzelac.privacyhardening.links.LinkChecker

/**
 * smsguard flavor only (sideload build). Checks links in incoming SMS locally and warns when the
 * sender is unknown or a link looks dangerous. The message text is never stored or transmitted;
 * only the first link is put into the notification so the user can re-check it.
 */
class SmsLinkReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        if (!Prefs(context).smsAlertsEnabled) return
        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (msgs.isEmpty()) return
        val sender = msgs[0].displayOriginatingAddress ?: ""
        val body = msgs.joinToString("") { it.displayMessageBody ?: "" }
        val pending = goAsync()
        Thread {
            try {
                Blocklists.ensureLoaded(context)
                val verdicts = LinkChecker.checkText(body, Blocklists.matcher)
                if (verdicts.isEmpty()) return@Thread
                val unknown = !isContact(context, sender)
                val worst = verdicts.maxByOrNull { it.severity }!!
                if (worst.severity == 0 && !unknown) return@Thread
                val level = when (worst.severity) {
                    3 -> tr("OPASNA poveznica", "DANGEROUS link")
                    2 -> tr("Sumnjiva poveznica", "Suspicious link")
                    else -> tr("Poveznica od nepoznatog broja", "Link from an unknown number")
                }
                EventLog.add(tr("SMS poveznica provjerena: ${worst.host} ($level)", "SMS link checked: ${worst.host} ($level)"))
                Notifier.post(context, 5000 + (sender.hashCode() and 0xFFF), Notifier.CH_ALERTS,
                    "$level: ${worst.host}",
                    tr("Pošiljatelj: ${if (unknown) "nepoznat" else "u kontaktima"} ($sender). Ne otvarajte poveznicu ako ne očekujete poruku. Dodirnite za detalje.",
                        "Sender: ${if (unknown) "unknown" else "in contacts"} ($sender). Don't open the link unless you expected the message. Tap for details."),
                    Intent(context, LinkCheckActivity::class.java).setAction(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, worst.url))
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun isContact(ctx: Context, number: String): Boolean {
        if (number.isBlank() || number.any { it.isLetter() }) return false // alphanumeric sender IDs are never contacts
        if (ctx.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return false
        return runCatching {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            ctx.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)?.use { it.count > 0 } ?: false
        }.getOrDefault(false)
    }
}
