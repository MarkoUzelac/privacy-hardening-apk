package com.markouzelac.privacyhardening.scan

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Notifier
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.dns.Blocklists
import com.markouzelac.privacyhardening.ui.ScanActivity
import java.io.File

/**
 * On-device app audit. Defensive heuristics derived from public reporting on Android spyware and
 * stalkerware (see README "Research basis"): sideloading, abuse of accessibility / notification
 * access / device admin, SMS access, tracker SDKs (Exodus signatures), WebView-heavy hybrid apps,
 * and package names published as spyware IOCs (MVT / Amnesty).
 *
 * Results are hints for the user to review — a flag is not proof an app is malicious.
 */
object AppScanner {

    enum class Level { INFO, LOW, MEDIUM, HIGH, CRITICAL }

    data class Finding(val level: Level, val hr: String, val en: String) {
        fun text() = tr(hr, en)
    }

    data class AppReport(
        val pkg: String,
        val label: String,
        val system: Boolean,
        val installer: String?,
        val sideloaded: Boolean,
        val firstInstall: Long,
        val lastUpdate: Long,
        val versionName: String?,
        val versionCode: Long,
        val uid: Int,
        val enabled: Boolean,
        val requested: List<String>,
        val granted: Set<String>,
        val trackers: List<String>,
        val webViewScore: Int,
        val dexPartial: Boolean,
        val dexScanned: Boolean,
        val findings: List<Finding>,
        val apkPath: String?,
    ) {
        val level: Level get() = findings.maxOfOrNull { it.level } ?: Level.INFO
    }

    val KNOWN_STORES = setOf(
        "com.android.vending", "com.google.android.feedback", "com.amazon.venezia", "org.fdroid.fdroid",
        "org.fdroid.basic", "com.aurora.store", "com.sec.android.app.samsungapps", "com.huawei.appmarket",
        "com.xiaomi.market", "com.xiaomi.mipicks", "com.heytap.market", "com.oppo.market", "com.bbk.appstore",
        "com.vivo.appstore", "dev.imranr.obtainium", "com.machiav3lli.fdroid", "com.looker.droidify",
        "app.accrescent.client", "com.android.shell",
    )
    private val PACKAGE_INSTALLERS = setOf(
        "com.google.android.packageinstaller", "com.android.packageinstaller", "com.samsung.android.packageinstaller",
        "com.miui.packageinstaller",
    )

    /** Dangerous / sensitive permissions that commodity spyware and stalkerware rely on. */
    val SENSITIVE = linkedMapOf(
        Manifest.permission.READ_SMS to ("čitanje SMS-ova" to "read SMS"),
        Manifest.permission.RECEIVE_SMS to ("primanje SMS-ova" to "receive SMS"),
        Manifest.permission.SEND_SMS to ("slanje SMS-ova" to "send SMS"),
        Manifest.permission.READ_CALL_LOG to ("popis poziva" to "call log"),
        Manifest.permission.RECORD_AUDIO to ("mikrofon" to "microphone"),
        Manifest.permission.CAMERA to ("kamera" to "camera"),
        Manifest.permission.ACCESS_FINE_LOCATION to ("precizna lokacija" to "precise location"),
        "android.permission.ACCESS_BACKGROUND_LOCATION" to ("lokacija u pozadini" to "background location"),
        Manifest.permission.READ_CONTACTS to ("kontakti" to "contacts"),
        Manifest.permission.READ_PHONE_STATE to ("stanje telefona" to "phone state"),
        Manifest.permission.SYSTEM_ALERT_WINDOW to ("prikaz preko drugih aplikacija" to "draw over other apps"),
        Manifest.permission.REQUEST_INSTALL_PACKAGES to ("instaliranje aplikacija" to "install apps"),
        "android.permission.QUERY_ALL_PACKAGES" to ("popis svih aplikacija" to "list all apps"),
        "android.permission.MANAGE_EXTERNAL_STORAGE" to ("pristup svim datotekama" to "all files access"),
        Manifest.permission.PACKAGE_USAGE_STATS to ("statistika korištenja" to "usage stats"),
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to ("usluga pristupačnosti" to "accessibility service"),
        "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE" to ("čitanje obavijesti" to "notification access"),
        "android.permission.BIND_DEVICE_ADMIN" to ("administrator uređaja" to "device admin"),
    )

    private val HYBRID_FRAMEWORKS = listOf(
        "org.apache.cordova", "com.getcapacitor", "io.ionic", "io.flutter.plugins.webviewflutter",
        "com.pichillilorenzo.flutter_inappwebview", "com.reactnativecommunity.webview", "com.tencent.smtt",
        "org.xwalk.core", "com.uc.webview",
    )
    /** Bundled browser engines that ship their own (often outdated) Chromium instead of system WebView. */
    private val EMBEDDED_ENGINES = listOf("org.xwalk.core", "com.tencent.smtt", "com.uc.webview", "org.chromium.content.browser")

    data class ScanOptions(val includeSystem: Boolean = false, val deep: Boolean = true)

    fun installedPackages(ctx: Context): List<PackageInfo> {
        val pm = ctx.packageManager
        @Suppress("DEPRECATION")
        val flags = PackageManager.GET_PERMISSIONS
        return if (Build.VERSION.SDK_INT >= 33) pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
        else @Suppress("DEPRECATION") pm.getInstalledPackages(flags)
    }

    fun scanAll(ctx: Context, opts: ScanOptions, progress: (Int, Int, String) -> Unit): List<AppReport> {
        Blocklists.ensureLoaded(ctx)
        val ctxInfo = SystemContext.load(ctx)
        val pkgs = installedPackages(ctx).filter { opts.includeSystem || !isSystem(it.applicationInfo) }
            .filter { it.packageName != ctx.packageName }
        val out = ArrayList<AppReport>()
        pkgs.forEachIndexed { i, p ->
            val label = runCatching { p.applicationInfo?.loadLabel(ctx.packageManager)?.toString() }.getOrNull() ?: p.packageName
            progress(i + 1, pkgs.size, label)
            out.add(analyze(ctx, p, opts.deep, ctxInfo))
        }
        return out.sortedWith(compareByDescending<AppReport> { it.level }.thenBy { it.label.lowercase() })
    }

    fun isSystem(ai: ApplicationInfo?): Boolean = ai != null &&
        (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

    /** Accessibility / notification-listener / device-admin state of the device (what is *enabled*). */
    class SystemContext(val a11yDeclared: Set<String>, val a11yEnabled: Set<String>, val nlEnabled: Set<String>, val admins: Set<String>) {
        companion object {
            fun load(ctx: Context): SystemContext {
                val pm = ctx.packageManager
                val declared = runCatching {
                    @Suppress("DEPRECATION")
                    pm.queryIntentServices(Intent(AccessibilityService.SERVICE_INTERFACE), PackageManager.GET_META_DATA).map { it.serviceInfo.packageName }.toSet()
                }.getOrDefault(emptySet())
                val a11y = runCatching {
                    Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
                        ?.split(':')?.map { it.substringBefore('/') }?.filter { it.isNotBlank() }?.toSet()
                }.getOrNull() ?: emptySet()
                val nl = runCatching {
                    Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners")
                        ?.split(':')?.map { it.substringBefore('/') }?.filter { it.isNotBlank() }?.toSet()
                }.getOrNull() ?: emptySet()
                val admins = runCatching {
                    (ctx.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager).activeAdmins?.map { it.packageName }?.toSet()
                }.getOrNull() ?: emptySet()
                return SystemContext(declared, a11y, nl, admins)
            }
        }
    }

    fun installerOf(ctx: Context, pkg: String): String? = runCatching {
        if (Build.VERSION.SDK_INT >= 30) {
            val s = ctx.packageManager.getInstallSourceInfo(pkg)
            s.installingPackageName ?: s.initiatingPackageName
        } else @Suppress("DEPRECATION") ctx.packageManager.getInstallerPackageName(pkg)
    }.getOrNull()

    fun analyze(ctx: Context, p: PackageInfo, deep: Boolean, sys: SystemContext = SystemContext.load(ctx)): AppReport {
        val ai = p.applicationInfo
        val pm = ctx.packageManager
        val label = runCatching { ai?.loadLabel(pm)?.toString() }.getOrNull() ?: p.packageName
        val system = isSystem(ai)
        val installer = installerOf(ctx, p.packageName)
        val sideloaded = !system && (installer == null || installer in PACKAGE_INSTALLERS || installer !in KNOWN_STORES)
        val requested = p.requestedPermissions?.toList() ?: emptyList()
        val granted = HashSet<String>()
        p.requestedPermissions?.forEachIndexed { i, perm ->
            val f = p.requestedPermissionsFlags?.getOrNull(i) ?: 0
            if ((f and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0) granted.add(perm)
        }
        val findings = ArrayList<Finding>()

        if (p.packageName in Blocklists.spywarePackages) {
            findings.add(Finding(Level.CRITICAL,
                "Naziv paketa je na javnom popisu spyware/stalkerware IOC-ova (MVT/Amnesty/Echap). Odmah potražite stručnu pomoć (Access Now Helpline) prije brisanja.",
                "Package name is on a public spyware/stalkerware IOC list (MVT/Amnesty/Echap). Seek expert help (Access Now Helpline) before removing it."))
        }

        val sensitive = requested.filter { it in SENSITIVE.keys }
        val a11yOn = p.packageName in sys.a11yEnabled
        val nlOn = p.packageName in sys.nlEnabled
        val adminOn = p.packageName in sys.admins
        val smsGranted = granted.any { it == Manifest.permission.READ_SMS || it == Manifest.permission.RECEIVE_SMS }

        if (sideloaded) {
            findings.add(Finding(Level.LOW,
                "Instalirano izvan poznate trgovine (izvor: ${installer ?: "nepoznat"}).",
                "Installed outside a known store (source: ${installer ?: "unknown"})."))
            val powerful = listOf(a11yOn, nlOn, adminOn, smsGranted).count { it }
            if (powerful > 0) findings.add(Finding(Level.HIGH,
                "Sideloadana aplikacija ima uključen moćan pristup (pristupačnost/obavijesti/administrator/SMS) – tipičan obrazac Android spywarea i bankovnih trojanaca.",
                "Sideloaded app has powerful access enabled (accessibility/notifications/device admin/SMS) – a typical pattern of Android spyware and banking trojans."))
            else if (sensitive.size >= 4) findings.add(Finding(Level.MEDIUM,
                "Sideloadana aplikacija traži ${sensitive.size} osjetljivih dozvola.",
                "Sideloaded app requests ${sensitive.size} sensitive permissions."))
        }
        if (!system) {
            if (a11yOn) findings.add(Finding(Level.MEDIUM, "Usluga pristupačnosti je UKLJUČENA – može čitati zaslon i upravljati telefonom.", "Accessibility service is ENABLED – it can read the screen and control the phone."))
            else if (p.packageName in sys.a11yDeclared) findings.add(Finding(Level.LOW, "Aplikacija nudi uslugu pristupačnosti (nije uključena).", "App offers an accessibility service (not enabled)."))
            if (nlOn) findings.add(Finding(Level.MEDIUM, "Pristup obavijestima je UKLJUČEN – može čitati poruke i kodove iz obavijesti.", "Notification access is ENABLED – it can read messages and codes in notifications."))
            if (adminOn) findings.add(Finding(Level.MEDIUM, "Aplikacija je administrator uređaja.", "App is a device administrator."))
        }

        var trackers = emptyList<String>()
        var webScore = 0
        var partial = false
        var dexScanned = false
        val apk = ai?.sourceDir
        if (deep && apk != null && !system) {
            try {
                val r = DexClassReader.readApk(File(apk))
                partial = r.partial
                dexScanned = true
                trackers = Blocklists.trackerSignatures.detect(r.classNames).map { it.name }.distinct().sorted()
                webScore = webViewScore(r.classNames, requested)
            } catch (_: Exception) {
                partial = true
            }
        }
        if (trackers.isNotEmpty()) findings.add(Finding(if (trackers.size >= 5) Level.LOW else Level.INFO,
            "Tracker SDK-ovi (${trackers.size}): ${trackers.take(8).joinToString(", ")}${if (trackers.size > 8) "…" else ""}",
            "Tracker SDKs (${trackers.size}): ${trackers.take(8).joinToString(", ")}${if (trackers.size > 8) "…" else ""}"))
        if (webScore >= 3) findings.add(Finding(Level.MEDIUM,
            "WebView-teška aplikacija (izlaže JavaScript sučelja ili koristi hibridni/ugrađeni preglednički engine). Ažurirajte Android System WebView i aplikaciju.",
            "WebView-heavy app (exposes JavaScript interfaces or uses a hybrid/embedded browser engine). Keep Android System WebView and the app updated."))

        return AppReport(
            pkg = p.packageName, label = label, system = system, installer = installer, sideloaded = sideloaded,
            firstInstall = p.firstInstallTime, lastUpdate = p.lastUpdateTime, versionName = p.versionName,
            versionCode = if (Build.VERSION.SDK_INT >= 28) p.longVersionCode else @Suppress("DEPRECATION") p.versionCode.toLong(),
            uid = ai?.uid ?: -1, enabled = ai?.enabled ?: true, requested = requested, granted = granted,
            trackers = trackers, webViewScore = webScore, dexPartial = partial, dexScanned = dexScanned,
            findings = findings, apkPath = apk,
        )
    }

    /**
     * Heuristic, documented in README: +2 if the app references @JavascriptInterface (exposes
     * native code to web content), +2 for a hybrid framework, +2 for an embedded engine,
     * +1 if it references WebView at all and has INTERNET.
     */
    fun webViewScore(classNames: Collection<String>, requested: List<String>): Int {
        val set = classNames.toHashSet()
        var s = 0
        if ("android.webkit.JavascriptInterface" in set) s += 2
        val sorted = classNames.sorted()
        if (HYBRID_FRAMEWORKS.any { TrackerSignatures.prefixHit(sorted, "$it.") }) s += 2
        if (EMBEDDED_ENGINES.any { TrackerSignatures.prefixHit(sorted, "$it.") }) s += 2
        if ("android.webkit.WebView" in set && Manifest.permission.INTERNET in requested) s += 1
        return s
    }

    // ---- install-time checks -------------------------------------------------------------------

    /**
     * Uses PackageManager.getChangedPackages(). Sequence numbers restart at every boot, so the boot
     * count is stored too. The very first run only records the current position (no alert flood).
     */
    fun changedPackagesSince(ctx: Context, p: Prefs): List<String> {
        val boot = runCatching { Settings.Global.getInt(ctx.contentResolver, Settings.Global.BOOT_COUNT) }.getOrDefault(-1)
        val firstRun = !p.sp.contains("pkg_boot")
        if (p.sp.getInt("pkg_boot", -2) != boot) {
            p.sp.edit().putInt("pkg_boot", boot).apply()
            p.lastPackageSequence = 0
        }
        val cp = ctx.packageManager.getChangedPackages(p.lastPackageSequence) ?: return emptyList()
        p.lastPackageSequence = cp.sequenceNumber
        return if (firstRun) emptyList() else cp.packageNames
    }

    fun checkNewPackage(ctx: Context, pkg: String) {
        if (pkg == ctx.packageName) return
        val info = runCatching {
            if (Build.VERSION.SDK_INT >= 33) ctx.packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            else @Suppress("DEPRECATION") ctx.packageManager.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
        }.getOrNull() ?: return
        Blocklists.ensureLoaded(ctx)
        val r = analyze(ctx, info, deep = true)
        EventLog.add(tr("Nova/ažurirana aplikacija provjerena: ${r.label} → ${r.level}", "New/updated app checked: ${r.label} → ${r.level}"))
        if (r.level >= Level.MEDIUM) {
            Notifier.post(ctx, 4000 + (pkg.hashCode() and 0xFFF), Notifier.CH_ALERTS,
                tr("Provjerite novu aplikaciju: ${r.label}", "Review new app: ${r.label}"),
                r.findings.filter { it.level >= Level.MEDIUM }.joinToString("\n") { it.text() },
                Intent(ctx, ScanActivity::class.java))
        }
    }
}
