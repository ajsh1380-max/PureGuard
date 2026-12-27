package com.pureguard.blocker.service.vpn

object DnsPacketHandler {
    data class DnsQueryInfo(val queriedHost: String, val ipHeaderLen: Int, val dnsPayloadOffset: Int, val dnsPayloadLength: Int)

    fun parseIpv4UdpDns(packet: ByteArray, length: Int): DnsQueryInfo? {
        if (length < 40 || ((packet[0].toInt() shr 4) and 0x0F) != 4) return null
        val ipLen = (packet[0].toInt() and 0x0F) * 4
        if ((packet[9].toInt() and 0xFF) != 17 || readU16(packet, ipLen + 2) != 53) return null
        val dnsOff = ipLen + 8
        val host = readDomain(packet, dnsOff + 12, length) ?: return null
        return DnsQueryInfo(host, ipLen, dnsOff, length - dnsOff)
    }

    fun buildNxDomainResponse(queryPacket: ByteArray, info: DnsQueryInfo): ByteArray {
        val dns = queryPacket.copyOfRange(info.dnsPayloadOffset, info.dnsPayloadOffset + info.dnsPayloadLength)
        if (dns.size >= 4) {
            dns[2] = ((dns[2].toInt() and 0x7F) or 0x80).toByte()
            dns[3] = ((dns[3].toInt() and 0xF0) or 0x03).toByte()
        }
        return wrapIpv4UdpReply(queryPacket, info.ipHeaderLen, dns)
    }

    fun wrapIpv4UdpReply(queryPacket: ByteArray, ipLen: Int, dnsResp: ByteArray): ByteArray {
        val total = ipLen + 8 + dnsResp.size
        val out = ByteArray(total)
        System.arraycopy(queryPacket, 0, out, 0, ipLen)
        System.arraycopy(queryPacket, 16, out, 12, 4)
        System.arraycopy(queryPacket, 12, out, 16, 4)
        writeU16(out, 2, total); writeU16(out, 10, 0); writeU16(out, 10, checksum(out, ipLen))
        writeU16(out, ipLen, readU16(queryPacket, ipLen + 2))
        writeU16(out, ipLen + 2, readU16(queryPacket, ipLen))
        writeU16(out, ipLen + 4, 8 + dnsResp.size); writeU16(out, ipLen + 6, 0)
        System.arraycopy(dnsResp, 0, out, ipLen + 8, dnsResp.size)
        return out
    }

    private fun readDomain(buf: ByteArray, start: Int, end: Int): String? {
        var idx = start; val parts = mutableListOf<String>()
        while (idx < end) {
            val len = buf[idx].toInt() and 0xFF
            if (len == 0) break
            if ((len and 0xC0) != 0 || idx + 1 + len > end) return null
            parts.add(String(buf, idx + 1, len, Charsets.US_ASCII)); idx += 1 + len
        }
        return if (parts.isEmpty()) null else parts.joinToString(".").lowercase()
    }

    private fun readU16(b: ByteArray, o: Int) = ((b[o].toInt() and 0xFF) shl 8) or (b[o + 1].toInt() and 0xFF)
    private fun writeU16(b: ByteArray, o: Int, v: Int) { b[o] = ((v shr 8) and 0xFF).toByte(); b[o + 1] = (v and 0xFF).toByte() }
    private fun checksum(h: ByteArray, len: Int): Int {
        var s = 0; var i = 0; while (i < len) { s += readU16(h, i); i += 2 }
        while ((s shr 16) != 0) s = (s and 0xFFFF) + (s shr 16)
        return s.inv() and 0xFFFF
    }
}
