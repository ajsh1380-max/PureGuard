package com.pureguard.blocker.core.clock

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NtpSyncClient @Inject constructor() {
    private val ntpHosts = listOf("time.google.com", "time.cloudflare.com", "pool.ntp.org")

    suspend fun fetchVerifiedUtcMs(timeoutMs: Int = 2500): Long? = withContext(Dispatchers.IO) {
        for (host in ntpHosts) {
            val result = queryHost(host, timeoutMs)
            if (result != null && result > MIN_PLAUSIBLE_UTC_MS) return@withContext result
        }
        null
    }

    private fun queryHost(host: String, timeoutMs: Int): Long? = try {
        DatagramSocket().use { socket ->
            socket.soTimeout = timeoutMs
            val address = InetAddress.getByName(host)
            val buffer = ByteArray(48)
            buffer[0] = 0b00_011_011
            val t0Nano = System.nanoTime()
            socket.send(DatagramPacket(buffer, buffer.size, address, 123))
            socket.receive(DatagramPacket(buffer, buffer.size))
            val rttMs = ((System.nanoTime() - t0Nano) / 1_000_000L).coerceAtLeast(0L)
            val sec = readU32(buffer, 40) - 2_208_988_800L
            val frac = (readU32(buffer, 44) * 1000L) / 0x1_0000_0000L
            val serverUtc = sec * 1000L + frac
            if (serverUtc <= MIN_PLAUSIBLE_UTC_MS) null else serverUtc + (rttMs / 2L)
        }
    } catch (_: Exception) { null }

    private fun readU32(d: ByteArray, o: Int): Long =
        ((d[o].toLong() and 0xFFL) shl 24) or
            ((d[o + 1].toLong() and 0xFFL) shl 16) or
            ((d[o + 2].toLong() and 0xFFL) shl 8) or
            (d[o + 3].toLong() and 0xFFL)

    companion object { private const val MIN_PLAUSIBLE_UTC_MS = 1_704_067_200_000L }
}
