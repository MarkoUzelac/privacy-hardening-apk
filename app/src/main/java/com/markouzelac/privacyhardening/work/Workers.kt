package com.markouzelac.privacyhardening.work

import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Notifier
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.feeds.FeedUpdater
import com.markouzelac.privacyhardening.scan.AppScanner
import com.markouzelac.privacyhardening.ui.ScanActivity
import com.markouzelac.privacyhardening.ui.SettingsLauncherActivity
import java.util.concurrent.TimeUnit

/** Refreshes threat feeds and blocklists in the background. */
class FeedWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val force = inputData.getBoolean("force", false)
        val out = FeedUpdater.updateAll(applicationContext, force)
        return if (out.failed > 0 && out.ok == 0 && out.unchanged == 0 && runAttemptCount < 3) Result.retry() else Result.success()
    }
}

/**
 * Reminds the user to delete/reset the Google advertising ID. Android does not allow third-party
 * apps to reset it silently, so the notification opens the system "Ads" screen.
 */
class AdIdReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val p = Prefs(applicationContext)
        if (p.adIdReminderDays <= 0) return Result.success()
        Notifier.post(applicationContext, 2001, Notifier.CH_REMINDERS,
            tr("Vrijeme je za reset oglasnog ID-a", "Time to reset your advertising ID"),
            tr("Dodirnite za otvaranje Google postavki oglasa → \"Izbriši/Resetiraj oglasni ID\".",
                "Tap to open Google ad settings → \"Delete/Reset advertising ID\"."),
            SettingsLauncherActivity.intent(applicationContext, SettingsLauncherActivity.TARGET_ADS))
        EventLog.add(tr("Podsjetnik: reset oglasnog ID-a", "Reminder: reset advertising ID"))
        return Result.success()
    }
}

/**
 * "Install-time" check: Android no longer delivers PACKAGE_ADDED to manifest receivers, so new and
 * updated apps are found with PackageManager.getChangedPackages() every few hours (and instantly
 * while the protection service is running, see DnsVpnService).
 */
class InstallWatchWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val p = Prefs(applicationContext)
        if (!p.installWatchEnabled) return Result.success()
        val changed = AppScanner.changedPackagesSince(applicationContext, p)
        for (pkg in changed) AppScanner.checkNewPackage(applicationContext, pkg)
        return Result.success()
    }
}

object Schedules {
    fun ensure(ctx: Context) {
        val wm = WorkManager.getInstance(ctx)
        val p = Prefs(ctx)
        val net = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        wm.enqueueUniquePeriodicWork("feeds", ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<FeedWorker>(p.feedIntervalHours.toLong().coerceAtLeast(6), TimeUnit.HOURS)
                .setConstraints(net).setInitialDelay(15, TimeUnit.MINUTES).build())
        if (p.adIdReminderDays > 0) {
            wm.enqueueUniquePeriodicWork("adid", ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<AdIdReminderWorker>(p.adIdReminderDays.toLong(), TimeUnit.DAYS)
                    .setInitialDelay(p.adIdReminderDays.toLong(), TimeUnit.DAYS).build())
        } else wm.cancelUniqueWork("adid")
        wm.enqueueUniquePeriodicWork("installwatch", ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<InstallWatchWorker>(6, TimeUnit.HOURS).build())
    }

    fun refreshFeedsNow(ctx: Context, force: Boolean = true) {
        val net = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        WorkManager.getInstance(ctx).enqueueUniqueWork("feeds_now", ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<FeedWorker>().setConstraints(net)
                .setInputData(androidx.work.workDataOf("force" to force)).build())
    }
}
