package com.markouzelac.privacyhardening.dns

import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.OsConstants
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.markouzelac.privacyhardening.R
import com.markouzelac.privacyhardening.core.EventLog
import com.markouzelac.privacyhardening.core.Notifier
import com.markouzelac.privacyhardening.core.Prefs
import com.markouzelac.privacyhardening.core.tr
import com.markouzelac.privacyhardening.pro.Pro
import com.markouzelac.privacyhardening.scan.AppScanner
import com.markouzelac.privacyhardening.ui.MainActivity
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/**
 * Local DNS-filtering "VPN". Only DNS traffic is routed into the tunnel: the VPN advertises a
 * virtual DNS server (10.111.222.2) and routes just that /32, so all other traffic keeps using the
 * normal network and never touches this app. Each DNS query is checked against the blocklists:
 *  - blocked  → answered locally with NXDOMAIN;
 *  - allowed  → forwarded over a protected UDP socket to the user's chosen resolver.
 *
 * Paranoia mode (Pro) adds a per-app DNS firewall on Android 10+ using
 * ConnectivityManager.getConnectionOwnerUid(). Apps that hard-code IP addresses or use their own
 * DNS-over-HTTPS bypass DNS filtering; this is documented in the README.
 */
class DnsVpnService : VpnService() {

    companion object {
        const val ACTION_START = "start"
        const val ACTION_STOP = "stop"
        const val ACTION_RELOAD = "reload"
        private const val VPN_ADDR = "10.111.222.1"
        private const val DNS_ADDR = "10.111.222.2"
        private const val NOTIF_ID = 1001

        @Volatile var running = false
            private set
        val blockedSession = AtomicLong(0)
        val allowedSession = AtomicLong(0)
        /** Last blocked names (newest first) for the UI; kept in memory only. */
        val recentBlocked = java.util.concurrent.ConcurrentLinkedDeque<String>()
        /** Spyware IOC hits seen while running, persisted only as a counter + local log line. */
        val iocHits = ConcurrentHashMap<String, Long>()

        fun start(ctx: Context) {
            Prefs(ctx).vpnWanted = true
            ContextCompat.startForegroundService(ctx, Intent(ctx, DnsVpnService::class.java).setAction(ACTION_START))
        }

        fun stop(ctx: Context) {
            Prefs(ctx).vpnWanted = false
            ctx.startService(Intent(ctx, DnsVpnService::class.java).setAction(ACTION_STOP))
        }

        fun reload(ctx: Context) {
            if (running) ctx.startService(Intent(ctx, DnsVpnService::class.java).setAction(ACTION_RELOAD))
        }
    }

    private var tun: ParcelFileDescriptor? = null
    private var reader: Thread? = null
    private val pool = Executors.newFixedThreadPool(6)
    private lateinit var prefs: Prefs
    private var pkgReceiver: BroadcastReceiver? = null
    @Volatile private var uidPolicy: UidPolicy = UidPolicy.NONE

    private class UidPolicy(val mode: String, val uids: Set<Int>) {
        companion object { val NONE = UidPolicy("off", emptySet()) }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { shutdown(); stopSelf(); return START_NOT_STICKY }
            ACTION_RELOAD -> { Blocklists.reloadAsync(this) { refreshUidPolicy() }; return START_STICKY }
        }
        startForegroundCompat()
        if (tun == null) establish()
        return START_STICKY
    }

    private fun startForegroundCompat() {
        val n = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(NOTIF_ID, n)
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, Notifier.CH_VPN)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(tr("Zaštita aktivna", "Protection active"))
            .setContentText(tr("Lokalno DNS blokiranje: blokirano ${blockedSession.get()}", "Local DNS blocking: ${blockedSession.get()} blocked"))
            .setContentIntent(pi)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun establish() {
        Blocklists.ensureLoaded(this)
        refreshUidPolicy()
        val b = Builder()
            .setSession(tr("Zaštita privatnosti (lokalni DNS)", "Privacy hardening (local DNS)"))
            .addAddress(VPN_ADDR, 32)
            .addDnsServer(DNS_ADDR)
            .addRoute(DNS_ADDR, 32)
            .setBlocking(true)
            .setMtu(1500)
        if (Build.VERSION.SDK_INT >= 29) b.setMetered(false)
        runCatching { b.addDisallowedApplication(packageName) }
        val pfd = try { b.establish() } catch (e: Exception) { null }
        if (pfd == null) {
            EventLog.add(tr("VPN nije pokrenut (nema dozvole ili ga je zamijenio drugi VPN)", "VPN not started (no consent or replaced by another VPN)"))
            stopSelf(); return
        }
        tun = pfd
        running = true
        EventLog.add(tr("DNS zaštita uključena (resolver ${prefs.upstreamDns})", "DNS protection on (resolver ${prefs.upstreamDns})"))
        registerPackageWatcher()
        reader = Thread({ loop(pfd) }, "dns-tun").apply { start() }
    }

    private fun loop(pfd: ParcelFileDescriptor) {
        val input = FileInputStream(pfd.fileDescriptor)
        val output = FileOutputStream(pfd.fileDescriptor)
        val buf = ByteArray(32767)
        try {
            while (!Thread.currentThread().isInterrupted) {
                val n = input.read(buf)
                if (n <= 0) { Thread.sleep(5); continue }
                val q = DnsPacket.parseQuery(buf, n) ?: continue
                handle(q, output)
            }
        } catch (_: InterruptedException) {
        } catch (e: Exception) {
            if (running) EventLog.add(tr("DNS petlja zaustavljena: ${e.message}", "DNS loop stopped: ${e.message}"))
        }
    }

    private fun handle(q: DnsPacket.Query, out: FileOutputStream) {
        val category = Blocklists.matcher.match(q.name)
        val firewalled = category == null && isFirewalled(q)
        if (category != null || firewalled) {
            write(out, DnsPacket.buildReply(q, DnsPacket.blockedResponse(q.dns)))
            onBlocked(q.name, category)
            return
        }
        pool.execute { forward(q, out) }
    }

    private fun onBlocked(name: String, category: DomainMatcher.Category?) {
        val total = blockedSession.incrementAndGet()
        recentBlocked.addFirst("${categoryTag(category)} $name")
        while (recentBlocked.size > 200) recentBlocked.pollLast()
        if (total % 25 == 0L) prefs.blockedTotal = prefs.blockedTotal + 25
        if (category == DomainMatcher.Category.SPYWARE_IOC) {
            val prev = iocHits.put(name, System.currentTimeMillis())
            prefs.iocHitsTotal = prefs.iocHitsTotal + 1
            if (prev == null) {
                EventLog.add(tr("⚠ Blokiran upit prema spyware IOC domeni: $name", "⚠ Blocked a lookup of a spyware IOC domain: $name"))
                Notifier.post(this, 3000 + (name.hashCode() and 0xFFF), Notifier.CH_ALERTS,
                    tr("Upozorenje: spyware IOC domena", "Warning: spyware IOC domain"),
                    tr("Uređaj je pokušao kontaktirati $name, domenu povezanu s komercijalnim spywareom. Upit je blokiran. To NIJE dokaz zaraze (moguć je i oglas ili poveznica). Pogledajte \"Što ako sumnjam na spyware\" u aplikaciji.",
                        "The device tried to reach $name, a domain linked to commercial spyware. The lookup was blocked. This is NOT proof of infection (an ad or link can cause it). See \"If you suspect spyware\" in the app."),
                    Intent(this, MainActivity::class.java).putExtra("show_ioc_help", true))
            }
        }
    }

    private fun categoryTag(c: DomainMatcher.Category?) = when (c) {
        DomainMatcher.Category.SPYWARE_IOC -> "[SPY]"
        DomainMatcher.Category.MALWARE -> "[MAL]"
        DomainMatcher.Category.TRACKER -> "[TRK]"
        DomainMatcher.Category.CUSTOM -> "[USR]"
        null -> "[FW]"
    }

    private fun isFirewalled(q: DnsPacket.Query): Boolean {
        val pol = uidPolicy
        if (pol.mode == "off" || Build.VERSION.SDK_INT < 29) return false
        val uid = try {
            val cm = getSystemService(ConnectivityManager::class.java)
            cm.getConnectionOwnerUid(OsConstants.IPPROTO_UDP,
                InetSocketAddress(InetAddress.getByAddress(q.srcIp), q.srcPort),
                InetSocketAddress(InetAddress.getByAddress(q.dstIp), q.dstPort))
        } catch (_: Exception) { -1 }
        if (uid < 10000) return false // unknown, root or system: never cut
        return when (pol.mode) {
            "block" -> uid in pol.uids
            "allow" -> uid !in pol.uids
            else -> false
        }
    }

    private fun refreshUidPolicy() {
        if (!Pro.isPro(this) || !prefs.paranoiaEnabled) { uidPolicy = UidPolicy.NONE; return }
        val uids = prefs.firewallPackages.mapNotNull { p -> runCatching { packageManager.getApplicationInfo(p, 0).uid }.getOrNull() }.toSet()
        uidPolicy = UidPolicy(prefs.firewallMode, uids)
    }

    private fun forward(q: DnsPacket.Query, out: FileOutputStream) {
        val response = try {
            DatagramSocket().use { s ->
                protect(s)
                s.soTimeout = 5000
                val upstream = InetAddress.getByName(prefs.upstreamDns)
                s.send(DatagramPacket(q.dns, q.dns.size, upstream, 53))
                val rb = ByteArray(4096)
                val p = DatagramPacket(rb, rb.size)
                s.receive(p)
                rb.copyOf(p.length)
            }
        } catch (_: Exception) {
            DnsPacket.servfailResponse(q.dns)
        }
        allowedSession.incrementAndGet()
        write(out, DnsPacket.buildReply(q, response))
    }

    private fun write(out: FileOutputStream, pkt: ByteArray) {
        synchronized(out) { runCatching { out.write(pkt) } }
    }

    /** While protection runs, new installs are scanned immediately (true install-time check). */
    private fun registerPackageWatcher() {
        if (pkgReceiver != null) return
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                val pkg = i.data?.schemeSpecificPart ?: return
                if (i.getBooleanExtra(Intent.EXTRA_REPLACING, false) && i.action == Intent.ACTION_PACKAGE_ADDED) return
                pool.execute { AppScanner.checkNewPackage(applicationContext, pkg) }
            }
        }
        val f = IntentFilter().apply { addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REPLACED); addDataScheme("package") }
        ContextCompat.registerReceiver(this, r, f, ContextCompat.RECEIVER_NOT_EXPORTED)
        pkgReceiver = r
    }

    private fun shutdown() {
        running = false
        reader?.interrupt(); reader = null
        runCatching { tun?.close() }; tun = null
        pkgReceiver?.let { runCatching { unregisterReceiver(it) } }; pkgReceiver = null
        prefs.blockedTotal = prefs.blockedTotal + (blockedSession.get() % 25)
        EventLog.add(tr("DNS zaštita isključena", "DNS protection off"))
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onRevoke() {
        EventLog.add(tr("Sustav je opozvao VPN (drugi VPN ili korisnik)", "System revoked the VPN (another VPN or the user)"))
        shutdown()
        stopSelf()
    }

    override fun onDestroy() {
        if (running) shutdown()
        pool.shutdownNow()
        super.onDestroy()
    }
}
