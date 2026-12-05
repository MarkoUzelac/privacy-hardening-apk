package com.markouzelac.privacyhardening

import com.markouzelac.privacyhardening.dns.DnsPacket
import com.markouzelac.privacyhardening.dns.DomainMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DnsPacketTest {
    private val client = byteArrayOf(10, 111, 222.toByte(), 1)
    private val server = byteArrayOf(10, 111, 222.toByte(), 2)

    @Test fun parsesQueryAndBuildsNxdomain() {
        val dns = DnsPacket.buildQuery(0x1234, "Tracker.MTRTB.com", 1)
        val pkt = DnsPacket.buildRequestPacket(client, server, 40000, dns)
        val q = DnsPacket.parseQuery(pkt)
        assertNotNull(q)
        assertEquals("tracker.mtrtb.com", q!!.name)
        assertEquals(1, q.qtype)
        assertEquals(40000, q.srcPort)

        val resp = DnsPacket.blockedResponse(q.dns)
        assertEquals(0x12, resp[0].toInt() and 0xFF)
        assertEquals(0x34, resp[1].toInt() and 0xFF)
        assertEquals(0x81, resp[2].toInt() and 0xFF)
        assertEquals(0x83, resp[3].toInt() and 0xFF) // RA + NXDOMAIN
        val reply = DnsPacket.buildReply(q, resp)
        // IPv4 header checksum must verify to 0.
        assertEquals(0, DnsPacket.checksum(reply, 0, 20))
        // Reply goes from server back to client port.
        assertEquals(40000, ((reply[22].toInt() and 0xFF) shl 8) or (reply[23].toInt() and 0xFF))
        assertEquals(server.toList(), reply.copyOfRange(12, 16).toList())
        assertEquals(client.toList(), reply.copyOfRange(16, 20).toList())
    }

    @Test fun rejectsNonDns() {
        val dns = DnsPacket.buildQuery(1, "example.com")
        val pkt = DnsPacket.buildRequestPacket(client, server, 40000, dns)
        pkt[22] = 0; pkt[23] = 80 // destination port 80
        assertNull(DnsPacket.parseQuery(pkt))
        assertNull(DnsPacket.parseQuery(ByteArray(10)))
    }

    @Test fun matcherSuffixesAndAllowlist() {
        val m = DomainMatcher()
        m.add(DomainMatcher.Category.SPYWARE_IOC, listOf("mtrtb.com", "fearevolve[.]com"))
        m.add(DomainMatcher.Category.TRACKER, listOf("doubleclick.net", "com"))
        m.allow(listOf("ok.doubleclick.net"))
        assertEquals(DomainMatcher.Category.SPYWARE_IOC, m.match("noas.mtrtb.com"))
        assertEquals(DomainMatcher.Category.SPYWARE_IOC, m.match("fearevolve.com."))
        assertEquals(DomainMatcher.Category.TRACKER, m.match("ad.doubleclick.net"))
        assertNull(m.match("ok.doubleclick.net"))
        assertNull(m.match("example.com")) // bare TLD "com" is never a valid rule
        assertNull(m.match("mtrtb.com.evil-not-listed.org"))
    }

    @Test fun protectedDomainsNeverBlockedWhole() {
        val m = DomainMatcher()
        m.protected = setOf("google.com")
        m.add(DomainMatcher.Category.TRACKER, listOf("google.com", "ads.google.com"))
        assertNull(m.match("www.google.com"))
        assertEquals(DomainMatcher.Category.TRACKER, m.match("ads.google.com"))
        m.add(DomainMatcher.Category.CUSTOM, listOf("google.com"))
        assertEquals(DomainMatcher.Category.CUSTOM, m.match("mail.google.com"))
    }
}
