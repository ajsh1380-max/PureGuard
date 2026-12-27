package com.pureguard.blocker.service.vpn

import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.ServiceCompat
import com.pureguard.blocker.core.text.DomainMatcher
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.service.watchdog.RecoveryNotificationManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import javax.inject.Inject

@AndroidEntryPoint
class LocalDnsVpnService : VpnService() {
    @Inject lateinit var domainMatcher: DomainMatcher
    @Inject lateinit var directBootStore: DirectBootStore
    @Inject lateinit var externalVpnMonitor: ExternalVpnMonitor

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tun: ParcelFileDescriptor? = null
    private var job: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { shutdown(); stopSelf(); return START_NOT_STICKY }
        externalVpnMonitor.refresh()
        if (externalVpnMonitor.externalVpnActive.value) { stopSelf(); return START_NOT_STICKY }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, 1003, RecoveryNotificationManager.buildWatchdogNotification(this, "Local DNS family filter active"), type)
        startTun()
        return START_STICKY
    }

    private fun startTun() {
        if (tun != null) return
        val b = Builder().setSession("PureGuard DNS").addAddress("10.88.0.2", 32).addDnsServer("1.1.1.3").addRoute("1.1.1.3", 32).setBlocking(true)
        runCatching { b.addDisallowedApplication(packageName) }
        val pfd = b.establish() ?: run { stopSelf(); return }
        tun = pfd; externalVpnMonitor.localVpnIsRunning = true; directBootStore.localVpnFilterEnabled = true
        job = scope.launch {
            val inp = FileInputStream(pfd.fileDescriptor); val out = FileOutputStream(pfd.fileDescriptor)
            val pkt = ByteArray(32767); val up = InetAddress.getByName("1.1.1.3")
            while (isActive) {
                val len = try { inp.read(pkt) } catch (e: Exception) { break }
                if (len <= 0) continue
                val q = DnsPacketHandler.parseIpv4UdpDns(pkt, len) ?: continue
                if (domainMatcher.isHostBlocked(q.queriedHost)) {
                    runCatching { out.write(DnsPacketHandler.buildNxDomainResponse(pkt, q)) }; continue
                }
                DatagramSocket().use { s ->
                    protect(s); s.soTimeout = 2500
                    val dnsBytes = pkt.copyOfRange(q.dnsPayloadOffset, q.dnsPayloadOffset + q.dnsPayloadLength)
                    runCatching {
                        s.send(DatagramPacket(dnsBytes, dnsBytes.size, up, 53))
                        val rb = ByteArray(4096); val rp = DatagramPacket(rb, rb.size); s.receive(rp)
                        out.write(DnsPacketHandler.wrapIpv4UdpReply(pkt, q.ipHeaderLen, rb.copyOf(rp.length)))
                    }
                }
            }
        }
    }

    override fun onRevoke() { shutdown(); stopSelf(); super.onRevoke() }
    private fun shutdown() {
        job?.cancel(); job = null; runCatching { tun?.close() }; tun = null
        externalVpnMonitor.localVpnIsRunning = false; directBootStore.localVpnFilterEnabled = false; externalVpnMonitor.refresh()
    }
    override fun onDestroy() { shutdown(); scope.cancel(); super.onDestroy() }
    companion object { const val ACTION_STOP = "com.pureguard.blocker.STOP_VPN" }
}
