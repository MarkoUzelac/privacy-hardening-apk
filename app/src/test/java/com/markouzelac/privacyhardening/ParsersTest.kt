package com.markouzelac.privacyhardening

import com.markouzelac.privacyhardening.feeds.FeedParsers
import com.markouzelac.privacyhardening.links.LinkChecker
import com.markouzelac.privacyhardening.dns.DomainMatcher
import com.markouzelac.privacyhardening.scan.TrackerSignatures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsersTest {
    @Test fun hosts() {
        val r = FeedParsers.parseHostsOrDomains("""
            # comment
            127.0.0.1 localhost
            0.0.0.0 ads.example.com tracker.example.org # inline
            plain-domain.net
            195.178.51.251
            ::1 ip6-localhost
        """.trimIndent())
        assertEquals(setOf("ads.example.com", "tracker.example.org", "plain-domain.net"), r.domains)
        assertEquals(1, r.skippedIps)
    }

    @Test fun adblockOnlyPureDomainRules() {
        val r = FeedParsers.parseAdblock("""
            ! Title: EasyPrivacy
            ||tracker.example^
            ||ads.example^${'$'}third-party
            ||example.com/path/pixel.gif
            @@||good.example^
            ##.banner
            ||site.example^${'$'}script,domain=foo.com
        """.trimIndent())
        assertEquals(setOf("tracker.example", "ads.example"), r.domains)
    }

    @Test fun stix2() {
        val txt = """{"type":"bundle","objects":[
          {"type":"indicator","pattern":"[domain-name:value='fearevolve.com']"},
          {"type":"indicator","pattern":"[domain-name:value='1.2.3.4']"},
          {"type":"indicator","pattern":"[url:value='https://jobmarcher.com/x']"},
          {"type":"indicator","pattern":"[app:id='com.serv.services']"}]}"""
        val r = FeedParsers.parseStix2(txt)
        assertEquals(setOf("fearevolve.com", "jobmarcher.com"), r.domains)
        assertEquals(setOf("com.serv.services"), r.packages)
        assertEquals(1, r.skippedIps)
    }

    @Test fun mvtIndex() {
        val yaml = """
indicators:
  -
    type: github
    name: Candiru
    github:
      owner: mvt-project
      repo: mvt-indicators
      branch: main
      path: candiru/candiru.stix2
  -
    type: github
    github:
      owner: AmnestyTech
      repo: investigations
      branch: master
      path: 2021-07-18_nso/pegasus.stix2
"""
        assertEquals(listOf(
            "https://raw.githubusercontent.com/mvt-project/mvt-indicators/main/candiru/candiru.stix2",
            "https://raw.githubusercontent.com/AmnestyTech/investigations/master/2021-07-18_nso/pegasus.stix2",
        ), FeedParsers.parseMvtIndex(yaml))
    }

    @Test fun urlhausAndThreatfox() {
        val csv = "# comment\n\"1\",\"2026-12-01 10:00:00\",\"http://bad.example.com/a.apk\",\"online\",\"\",\"malware_download\",\"apk\",\"x\",\"y\"\n" +
            "\"2\",\"2026-12-01\",\"http://1.2.3.4/x\",\"online\",\"\",\"m\",\"\",\"\",\"\"\n"
        val r = FeedParsers.parseUrlhausCsv(csv)
        assertEquals(setOf("bad.example.com"), r.domains)
        assertEquals(1, r.skippedIps)
        val tf = """{"query_status":"ok","data":[{"id":"1","ioc":"c2.example.net","threat_type":"botnet_cc","ioc_type":"domain"},
            {"id":"2","ioc_type":"url","ioc":"https://drop.example.org/p"},{"id":"3","ioc":"5.6.7.8:443","ioc_type":"ip:port"}]}"""
        val t = FeedParsers.parseThreatfoxJson(tf)
        assertEquals(setOf("c2.example.net", "drop.example.org"), t.domains)
    }

    @Test fun trackerSignatures() {
        val sigs = TrackerSignatures.parseCondensed("""{"trackers": [{"id": 1, "n": "Teemo", "c": "com.databerries.|com.geolocstation.", "cat": ["Analytics"]}, {"id": 2, "n": "Empty", "c": "", "cat": []}, {"id": 3, "n": "Firebase Analytics", "c": "com.google.firebase.analytics.", "cat": ["Analytics"]}]}""")
        assertEquals(3, sigs.size)
        val ts = TrackerSignatures(sigs)
        assertEquals(2, ts.size) // empty signature ignored
        val hits = ts.detect(listOf("com.example.Main", "com.google.firebase.analytics.FirebaseAnalytics", "androidx.core.Foo"))
        assertEquals(listOf("Firebase Analytics"), hits.map { it.name })
    }

    @Test fun linkChecker() {
        val m = DomainMatcher().apply { add(DomainMatcher.Category.SPYWARE_IOC, listOf("mtrtb.com")) }
        val v = LinkChecker.checkText("Vaš paket čeka: https://posta-hr.delivery-track.top/p?id=1 i http://noas.mtrtb.com/getAd ili bit.ly/abc", m)
        assertEquals(3, v.size)
        assertTrue(LinkChecker.Flag.BRAND_LOOKALIKE in v[0].flags)
        assertTrue(LinkChecker.Flag.ABUSED_TLD in v[0].flags)
        assertTrue(LinkChecker.Flag.BLOCKLISTED_SPYWARE in v[1].flags)
        assertTrue(LinkChecker.Flag.SHORTENER in v[2].flags)
        val ok = LinkChecker.check("https://www.posta.hr/pracenje", m)
        assertFalse(LinkChecker.Flag.BRAND_LOOKALIKE in ok.flags)
        assertTrue(LinkChecker.Flag.APK_DOWNLOAD in LinkChecker.check("https://x.example/update.apk", null).flags)
    }
}
