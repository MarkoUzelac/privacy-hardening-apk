package com.markouzelac.privacyhardening.core

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast

/**
 * Opens system settings screens. Android does not let a normal app change privacy settings of the
 * system or of other apps, so the app *guides* the user to the right screen. Every entry has a
 * fallback chain because OEMs (Samsung, Xiaomi, ...) move screens around.
 */
object SystemScreens {

    /** Google Play services "Ads" screen: delete/reset advertising ID, opt out of personalization. */
    const val ACTION_ADS_PRIVACY = "com.google.android.gms.settings.ADS_PRIVACY"

    fun adsPrivacy(ctx: Context) = open(ctx,
        Intent(ACTION_ADS_PRIVACY),
        Intent(Settings.ACTION_PRIVACY_SETTINGS),
        Intent(Settings.ACTION_SETTINGS))

    fun privateDns(ctx: Context) = open(ctx,
        Intent("android.settings.PRIVATE_DNS_SETTINGS"),
        Intent(Settings.ACTION_WIRELESS_SETTINGS),
        Intent(Settings.ACTION_SETTINGS))

    fun vpnSettings(ctx: Context) = open(ctx, Intent(Settings.ACTION_VPN_SETTINGS), Intent(Settings.ACTION_WIRELESS_SETTINGS))

    fun appDetails(ctx: Context, pkg: String) = open(ctx,
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")),
        Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))

    fun backgroundData(ctx: Context, pkg: String) = open(ctx,
        Intent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS, Uri.parse("package:$pkg")),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))

    fun uninstall(ctx: Context, pkg: String) = open(ctx,
        Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))

    fun appLanguage(ctx: Context): Boolean = if (Build.VERSION.SDK_INT >= 33) open(ctx,
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.parse("package:${ctx.packageName}")),
        Intent(Settings.ACTION_LOCALE_SETTINGS)) else open(ctx, Intent(Settings.ACTION_LOCALE_SETTINGS))

    fun open(ctx: Context, vararg intents: Intent): Boolean {
        for (i in intents) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                ctx.startActivity(i)
                return true
            } catch (_: ActivityNotFoundException) {
            } catch (_: SecurityException) {
            }
        }
        Toast.makeText(ctx, tr("Ovaj ekran nije dostupan na vašem uređaju.", "This screen is not available on your device."), Toast.LENGTH_LONG).show()
        return false
    }

    fun openUrl(ctx: Context, url: String): Boolean = open(ctx, Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    fun copy(ctx: Context, label: String, text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(ctx, tr("Kopirano", "Copied"), Toast.LENGTH_SHORT).show()
    }
}
