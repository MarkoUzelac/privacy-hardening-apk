package com.markouzelac.privacyhardening.dns

/**
 * Minimal IPv4/UDP/DNS packet helpers for the local DNS-filtering VPN.
 *
 * Only what is needed to (a) read the question name of a DNS query that arrived on the tun
 * interface and (b) write a reply packet back. Pure Kotlin, no Android dependencies, unit tested.
 * This code never crafts traffic towards other hosts; it only answers the device's own DNS queries.
 */
object DnsPacket {

    const val PROTO_UDP = 17
    const val DNS_PORT = 53

    data class Query(
        val srcIp: ByteArray,
        val dstIp: ByteArray,
        val srcPort: Int,
        val dstPort: Int,
        /** Raw DNS payload (header + question + any additional records). */
        val dns: ByteArray,
        /** Lower-case query name without trailing dot, e.g. "example.com". */
        val name: String,
        val qtype: Int,
    )

    private fun u8(b: ByteArray, i: Int) = b[i].toInt() and 0xFF
    private fun u16(b: ByteArray, i: Int) = (u8(b, i) shl 8) or u8(b, i + 1)

    /** Parses an IPv4 UDP datagram to port 53 carrying a DNS query. Returns null for anything else. */
    fun parseQuery(packet: ByteArray, length: Int = packet.size): Query? {
        if (length < 28) return null
        val version = u8(packet, 0) shr 4
        if (version != 4) return null
        val ihl = (u8(packet, 0) and 0x0F) * 4
        if (ihl < 20 || length < ihl + 8) return null
        val totalLen = u16(packet, 2)
        if (totalLen > length || totalLen < ihl + 8) return null
        if (u8(packet, 9) != PROTO_UDP) return null
        // Ignore fragments.
        val fragField = u16(packet, 6)
        if ((fragField and 0x1FFF) != 0 || (fragField and 0x2000) != 0) return null
        val srcIp = packet.copyOfRange(12, 16)
        val dstIp = packet.copyOfRange(16, 20)
        val srcPort = u16(packet, ihl)
        val dstPort = u16(packet, ihl + 2)
        if (dstPort != DNS_PORT) return null
        val udpLen = u16(packet, ihl + 4)
        if (udpLen < 8 || ihl + udpLen > totalLen) return null
        val dns = packet.copyOfRange(ihl + 8, ihl + udpLen)
        val (name, qtype) = parseQuestion(dns) ?: return null
        return Query(srcIp, dstIp, srcPort, dstPort, dns, name, qtype)
    }

    /** Returns (name, qtype) of the first question, or null if the payload is not a standard query. */
    fun parseQuestion(dns: ByteArray): Pair<String, Int>? {
        if (dns.size < 12) return null
        val flags = u16(dns, 2)
        val isResponse = (flags and 0x8000) != 0
        val opcode = (flags shr 11) and 0x0F
        if (isResponse || opcode != 0) return null
        val qdcount = u16(dns, 4)
        if (qdcount < 1) return null
        var i = 12
        val sb = StringBuilder()
        var guard = 0
        while (true) {
            if (i >= dns.size || guard++ > 128) return null
            val len = u8(dns, i)
            if (len == 0) { i++; break }
            if ((len and 0xC0) != 0) return null // compression is not valid in a question we generate
            if (len > 63 || i + 1 + len > dns.size) return null
            if (sb.isNotEmpty()) sb.append('.')
            for (k in 0 until len) {
                val c = u8(dns, i + 1 + k).toChar()
                sb.append(c.lowercaseChar())
            }
            i += 1 + len
            if (sb.length > 253) return null
        }
        if (i + 4 > dns.size) return null
        val qtype = u16(dns, i)
        return sb.toString() to qtype
    }

    /** Index just after the first question (header + QNAME + QTYPE + QCLASS). */
    private fun questionEnd(dns: ByteArray): Int {
        var i = 12
        while (i < dns.size) {
            val len = u8(dns, i)
            if (len == 0) return i + 1 + 4
            i += 1 + len
        }
        return dns.size
    }

    /**
     * Builds a DNS response for a blocked name: same ID and question, QR=1, RA=1, RCODE=NXDOMAIN,
     * no answers. Additional records (e.g. EDNS OPT) from the query are dropped.
     */
    fun blockedResponse(queryDns: ByteArray): ByteArray {
        val end = questionEnd(queryDns).coerceAtMost(queryDns.size)
        val out = queryDns.copyOfRange(0, end)
        val rd = u8(queryDns, 2) and 0x01
        out[2] = (0x80 or rd).toByte()          // QR=1, opcode 0, AA=0, TC=0, RD copied
        out[3] = (0x80 or 0x03).toByte()        // RA=1, RCODE=3 (NXDOMAIN)
        out[4] = 0; out[5] = 1                  // QDCOUNT=1
        out[6] = 0; out[7] = 0                  // ANCOUNT
        out[8] = 0; out[9] = 0                  // NSCOUNT
        out[10] = 0; out[11] = 0                // ARCOUNT
        return out
    }

    /** SERVFAIL response used when the upstream resolver cannot be reached. */
    fun servfailResponse(queryDns: ByteArray): ByteArray {
        val out = blockedResponse(queryDns)
        out[3] = (0x80 or 0x02).toByte()
        return out
    }

    /** Wraps a DNS payload into an IPv4/UDP packet travelling back from the DNS server to the client. */
    fun buildReply(q: Query, dnsPayload: ByteArray): ByteArray {
        val udpLen = 8 + dnsPayload.size
        val total = 20 + udpLen
        val p = ByteArray(total)
        p[0] = 0x45
        p[1] = 0
        p[2] = (total shr 8).toByte(); p[3] = total.toByte()
        p[4] = 0; p[5] = 0
        p[6] = 0x40; p[7] = 0                   // Don't fragment
        p[8] = 64                               // TTL
        p[9] = PROTO_UDP.toByte()
        System.arraycopy(q.dstIp, 0, p, 12, 4)  // source = the DNS server address we answered for
        System.arraycopy(q.srcIp, 0, p, 16, 4)  // destination = the querying client
        val hc = checksum(p, 0, 20)
        p[10] = (hc shr 8).toByte(); p[11] = hc.toByte()
        val u = 20
        p[u] = (q.dstPort shr 8).toByte(); p[u + 1] = q.dstPort.toByte()
        p[u + 2] = (q.srcPort shr 8).toByte(); p[u + 3] = q.srcPort.toByte()
        p[u + 4] = (udpLen shr 8).toByte(); p[u + 5] = udpLen.toByte()
        System.arraycopy(dnsPayload, 0, p, u + 8, dnsPayload.size)
        val uc = udpChecksum(p, q.dstIp, q.srcIp, u, udpLen)
        p[u + 6] = (uc shr 8).toByte(); p[u + 7] = uc.toByte()
        return p
    }

    fun checksum(b: ByteArray, off: Int, len: Int, initial: Long = 0): Int {
        var sum = initial
        var i = off
        while (i + 1 < off + len) { sum += ((u8(b, i) shl 8) or u8(b, i + 1)).toLong(); i += 2 }
        if (i < off + len) sum += (u8(b, i) shl 8).toLong()
        while (sum shr 16 != 0L) sum = (sum and 0xFFFF) + (sum shr 16)
        return (sum.inv() and 0xFFFF).toInt()
    }

    private fun udpChecksum(p: ByteArray, src: ByteArray, dst: ByteArray, off: Int, udpLen: Int): Int {
        var pseudo = 0L
        pseudo += ((u8(src, 0) shl 8) or u8(src, 1)).toLong()
        pseudo += ((u8(src, 2) shl 8) or u8(src, 3)).toLong()
        pseudo += ((u8(dst, 0) shl 8) or u8(dst, 1)).toLong()
        pseudo += ((u8(dst, 2) shl 8) or u8(dst, 3)).toLong()
        pseudo += PROTO_UDP.toLong()
        pseudo += udpLen.toLong()
        val c = checksum(p, off, udpLen, pseudo)
        return if (c == 0) 0xFFFF else c
    }

    /** Builds a DNS query payload (used by tests and by the self-test in the UI). */
    fun buildQuery(id: Int, name: String, qtype: Int = 1): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        out.write(id shr 8); out.write(id)
        out.write(0x01); out.write(0x00)        // RD
        out.write(0); out.write(1)              // QDCOUNT
        repeat(6) { out.write(0) }
        for (label in name.trimEnd('.').split('.')) {
            val bytes = label.toByteArray(Charsets.US_ASCII)
            out.write(bytes.size); out.write(bytes)
        }
        out.write(0)
        out.write(qtype shr 8); out.write(qtype)
        out.write(0); out.write(1)              // IN
        return out.toByteArray()
    }

    /** Wraps a DNS payload into an IPv4/UDP packet from client to server (tests only). */
    fun buildRequestPacket(src: ByteArray, dst: ByteArray, srcPort: Int, dns: ByteArray): ByteArray {
        val fake = Query(dst, src, DNS_PORT, srcPort, dns, "", 1)
        return buildReply(fake, dns)
    }
}
