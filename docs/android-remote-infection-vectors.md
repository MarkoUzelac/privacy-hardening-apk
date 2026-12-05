# Android remote infection vectors (defensive threat model)

*Version 1.0 · 5 December 2026 · part of [privacy-hardening-apk](../README.md)*

This document lists **publicly documented** ways Android phones have been compromised or tracked
**without the user installing anything or (in most cases) interacting**, and maps each one to a
defence. It exists to justify the app's features and its threat-feed sources.

**Framing:** detection and defence only. It summarises what researchers have *published*; it
contains no exploit details, no payloads and no instructions to attack anyone. Where a vector needs
one click or one tap, that is stated.

**Confidence labels:** **Confirmed** = forensic or vendor-confirmed in-the-wild use;
**Reported** = credible reporting/leaked documents without public forensic proof;
**Research** = demonstrated by researchers, in-the-wild use not public.

---

## Sažetak na hrvatskom

Plaćenički spyware (Pegasus, Predator, Candiru, Graphite) i Android malware danas najčešće ulaze
na pet načina: (1) **ciljanim oglasima** koji bez klika učitavaju exploit u preglednik (AdFection,
Citizen Lab, listopad 2026.; Intellexa „Aladdin”, prosinac 2025.); (2) **exploit lancima u
pregledniku/WebView-u** preko zlonamjernih ili kompromitiranih stranica; (3) **mrežnim
napadima**: ubacivanjem preusmjeravanja u nekriptirani promet kod operatera, lažnim baznim
stanicama i zloupotrebom SS7 za praćenje lokacije; (4) **porukama** (SMS/MMS, WhatsApp) s
datotekama koje sustav sam obrađuje (Stagefright 2015., Samsung Qmage 2020., LANDFALL 2024./25.),
te SMS-ovima s poveznicama; (5) **lažnim aplikacijama i sideloadingom** uz društveni inženjering.
Rjeđe su napadi na **Bluetooth/Wi-Fi čipove** u blizini i **preuzimanje Google računa**.
Praćenje je moguće i **bez ikakve zaraze**: oglasni ID, real-time bidding, SDK-ovi za lokaciju i
fingerprinting.

**Što stvarno štiti:** redovita ažuriranja sustava i Chromea/WebViewa (najvažnije), Napredna
zaštita na Androidu 16+, isključen 2G, isključeno instaliranje iz nepoznatih izvora, brisanje
oglasnog ID-a i ograničavanje personaliziranih oglasa, DNS blokiranje poznate infrastrukture,
oprez s poveznicama i redovito ponovno pokretanje telefona. Ova aplikacija pokriva dio toga
(DNS blokiranje, IOC feedovi, provjera aplikacija i poveznica, vođene postavke), ali **ne može
zaustaviti zero-click exploit u sustavu** – to mogu samo zakrpe proizvođača.

---

## Summary table

| # | Vector | User action | Best public example (year) | Main defence | What this app does |
|---|---|---|---|---|---|
| 1 | Malicious targeted ads | none | Citizen Lab AdFection (2026); Intellexa "Aladdin" (2025) | OS/Chrome updates, delete ad ID, ad personalization off, DNS blocking of ad-tech infra | Blocks Discover-Tech/Controlium & tracker domains; ad-ID reminder; checklist |
| 2 | Browser / WebView exploit chains | 0–1 click | Google TAG (2022, 2023), GTIG Intellexa (2025) | Update Chrome + WebView; Chrome JS-optimizer off / Advanced Protection | IOC/malware DNS blocking; WebView-heavy app flag; update shortcuts |
| 3 | Network injection, rogue base stations, SS7 | none | Citizen Lab "Predator in the Wires" (2023); Citizen Lab "Circles" (2020) | HTTPS-only, disable 2G, Advanced Protection | 2G checklist item; HTTPS-only app traffic |
| 4 | Fake apps & sideloading | install tap | Google TAG/Lookout RCS Lab "Hermit" (2022); Amnesty NoviSpy (2024) | Block unknown sources, Play Protect | Sideload + permission scanner; install-time checks; IOC package names |
| 5 | SMS/MMS & messenger media parsing; smishing | none / 1 click | Stagefright (2015); Project Zero Qmage (2020); Unit 42 LANDFALL (2025) | Patches; disable MMS auto-download; Advanced Protection | Link checker (share/SMS); smsguard alerts |
| 6 | Bluetooth / Wi-Fi proximity | none (nearby) | BlueBorne (2017); Project Zero Broadcom Wi-Fi (2017); BlueFrag (2020) | Patches; radios off when unused | Checklist (Bluetooth, scanning) |
| 7 | Cloud account compromise | none on phone | Google TAG phishing reports; FT on NSO cloud claims (2019) | Passkeys/security keys, Advanced Protection Program | Checklist links; phishing feeds |
| 8 | Tracking without infection | none | Vines et al. ADINT (2017); Reardon et al. (2019); FTC v. Kochava (2022) | Delete ad ID, permission hygiene, tracker blocking | Tracker DNS blocking; Exodus SDK scan; ad-ID reminder |

---

## 1. Ad-based zero-click delivery

**What is documented.**
- **AdFection / Discover-Tech (Confirmed).** Citizen Lab Report 195 (Marczak, Christl,
  Scott-Railton, Perry, Anstis, Deibert, *Exposing AdFection*, 15 Oct 2026) provides the first
  public technical confirmation of zero-click mercenary spyware delivered via targeted ads: devices
  at Al Jazeera were infected with Candiru (rebranded "Integrity Labs") spyware. Discover-Tech's
  "Controlium" platform used normal ad-buying (real-time bidding) to target specific devices; the
  served ad tag loaded a remote "getAd" loader that only delivered malicious code to the intended
  target, which is why ad-verification vendors did not see it. Domains named in the report include
  `mtrtb.com`, `mydsp.io`, `controlium.net`, `powerium.net`, `discover-tech.io`,
  `dtech.adtimizer.co`, `events.myweb3id.io`, and Candiru C&C servers `fearevolve.com`,
  `jobmarcher.com`, `insightenterprisells.com`, `plasticbells.com`.
  Source: https://citizenlab.ca/research/how-discover-tech-turned-targeted-ads-into-a-pipeline-for-spyware/
- **Intellexa "Aladdin" (Reported).** Amnesty Security Lab's technical briefing on the
  "Intellexa Leaks" (4 Dec 2025) describes leaked material on Aladdin, a delivery vector that uses
  the mobile advertising ecosystem to force a target's browser to open a Predator infection link
  without a click. Google Threat Intelligence Group (3 Dec 2025) reported identifying and shutting
  down ad accounts created for this purpose.
  Sources: https://securitylab.amnesty.org/latest/2025/12/intellexa-leaks-predator-spyware-operations-exposed/ ·
  https://cloud.google.com/blog/topics/threat-intelligence/intellexa-zero-day-exploits-continue
- **Insanet "Sherlock" (Reported).** Haaretz (14 Sep 2023) reported an Israeli system marketed to
  infect devices via ads.

**How to detect/defend.** The ad only delivers a *browser exploit*; patched Chrome/WebView defeats
known exploits. Deleting the advertising ID and turning off ad personalization reduce how precisely
a device can be targeted. DNS-blocking the ad-tech infrastructure named in reports prevents the
loader from being fetched. Android 16 Advanced Protection disables Chrome's JavaScript optimizers,
which Google says would have mitigated about half of exploited V8 bugs (Google, 8 Jul 2025:
https://blog.google/security/advancing-protection-in-chrome-on/).

**In this app:** spyware IOC list (bundled + MVT feed) incl. all Report 195 domains; EasyList/
EasyPrivacy/Exodus tracker blocking; scheduled ad-ID reset reminder; checklist items "Delete
advertising ID", "Personalized ads off", "Advanced Protection".

## 2. Browser and WebView exploit chains (watering holes, one-click links)

**What is documented.**
- **Predator on Android via Chrome (Confirmed).** Google TAG (*Protecting Android users from 0-Day
  attacks*, 19 May 2022) documented five zero-days (four in Chrome, one in Android) packaged by
  Cytrox and sold to government-backed actors, delivered via one-time links.
- **Commercial spyware chains against Samsung/Chrome (Confirmed).** Google TAG (*Spyware vendors
  use 0-days and n-days against popular platforms*, 29 Mar 2023) described Android exploit chains
  delivered via SMS links, and a full chain against the Samsung Internet browser.
- **Intellexa (Confirmed).** GTIG (3 Dec 2025) attributes a long series of Chrome and Android
  zero-days to Intellexa.
- Predator relies "almost exclusively" on 1-click browser exploits (Amnesty, Dec 2025).

**WebView angle.** Apps that embed web content in a WebView inherit the system WebView's
vulnerabilities; apps that expose native functions to page JavaScript (`@JavascriptInterface`)
or ship their own outdated browser engine (e.g. Crosswalk, Tencent X5) widen the attack surface.
This is an engineering inference from Android's WebView security guidance
(https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges), not a
claim that such apps are malicious.

**How to detect/defend.** Update Chrome and Android System WebView; turn off Chrome's JavaScript
optimizer ("JavaScript optimization & security", Chrome 133+) or use Advanced Protection; avoid
opening unexpected links; block known exploit-delivery and malware domains.

**In this app:** URLhaus/ThreatFox/phishing feeds + spyware IOCs via DNS; "WebView-heavy" flag in
the app scanner (heuristic documented in README); update shortcuts in the checklist.

## 3. Network-level attacks

**What is documented.**
- **Network injection (Confirmed).** Citizen Lab (*Predator in the Wires*, 22 Sep 2023): while
  Ahmed Eltantawy visited plain-HTTP sites over Vodafone Egypt, a middlebox redirected him to a
  Predator exploit site — zero-click from the user's perspective. Amnesty's *Predator Files*
  (Oct 2023) describes Intellexa "tactical" and "strategic" network-injection products.
- **ISP-assisted delivery (Confirmed).** Google TAG (*Spyware vendors target users in Italy and
  Kazakhstan*, 23 Jun 2022) reported RCS Lab "Hermit" cases where the ISP disabled the target's
  mobile data and an SMS posing as the carrier lured them to an app "to restore connectivity".
- **SS7 location tracking (Confirmed).** Citizen Lab (*Running in Circles*, 1 Dec 2020) mapped
  likely customers of Circles, which exploits SS7 signalling to locate phones — no infection needed.
- **Fake base stations / 2G downgrade (Confirmed use, contested scope).** EFF released the
  open-source *Rayhunter* detector (Mar 2025) because IMSI catchers commonly force 2G.

**How to detect/defend.** HTTPS everywhere (Chrome "Always use secure connections"), disable 2G
("Allow 2G" off, Android 12+ on supported devices), Advanced Protection (blocks 2G and WEP), use
a trusted VPN on hostile networks. SS7 tracking cannot be fixed on the handset.

**In this app:** checklist item "Turn off 2G"; the app's own traffic is HTTPS-only
(`network_security_config.xml`). DNS filtering does not stop on-path injection.

## 4. Malicious app listings and sideloading social engineering

**What is documented.**
- **Hermit (Confirmed)** — Google TAG and Lookout (Jun 2022): apps impersonating carriers and
  messaging apps, distributed outside Play.
- **NoviSpy (Confirmed)** — Amnesty (*A Digital Prison*, 16 Dec 2024): Serbian authorities
  installed Android spyware on activists' phones, partly while the phones were held (physical
  access) — package names published as IOCs.
- **Banking trojans** such as GodFather (Group-IB, Dec 2022; Zimperium, Jun 2025) and the
  "Godfather Tech" toolkit (CloudSEK, 26 Nov 2026) spread via sideloaded APKs and abuse
  Accessibility to take over the device.
- Android 16 Advanced Protection blocks installs and updates from unknown sources (Google Android
  Help, "Improve device security with Advanced Protection", accessed 5 Dec 2026).

**How to detect/defend.** Never install APKs from messages; turn off "Install unknown apps" for
browsers and messengers; keep Play Protect on; review Accessibility, notification access and
device-admin apps.

**In this app:** scanner flags sideloaded apps with powerful access, IOC package names (Amnesty,
MVT, Echap stalkerware list), new/updated apps checked at install time; checklist items.

## 5. SMS, MMS and messenger media

**What is documented.**
- **Stagefright (Research → patched)** — Zimperium (Joshua Drake), Jul 2015: media-parsing bugs
  reachable by MMS auto-retrieval; led to Android's monthly security bulletins.
- **Samsung Qmage (Research)** — Google Project Zero (Mateusz Jurczyk), May 2020: zero-click MMS
  bugs in Samsung's image codec (CVE-2020-8899), patched May 2020.
- **LANDFALL (Confirmed)** — Palo Alto Networks Unit 42 (Nov 2025): commercial-grade Android
  spyware delivered in malicious DNG images, likely via WhatsApp, exploiting Samsung's image
  library (CVE-2025-21042, patched April 2025) — in use since mid-2024.
  https://unit42.paloaltonetworks.com/landfall-is-new-commercial-grade-android-spyware/
- **WhatsApp VoIP zero-click (Confirmed)** — CVE-2019-3568 (May 2019), exploited by NSO on
  Android and iOS; basis of *WhatsApp v. NSO* (N.D. Cal., verdict May 2025).
- **Smishing** — links in SMS remain the most common 1-click vector (Google TAG 2023; RCS Lab 2022).

**How to detect/defend.** Install every security patch; turn off MMS auto-download in the SMS
app; in messengers, limit auto-download of media from unknown contacts; never open links from
unexpected SMS; Advanced Protection enables link-spam protection in Google Messages.

**In this app:** "Check a link / SMS" (share-to-app, offline heuristics + blocklists + optional
Safe Browsing); smsguard build alerts on incoming SMS links. Parsing exploits themselves cannot be
blocked by an app.

## 6. Bluetooth and Wi-Fi proximity attacks

**What is documented (Research; patched).** *BlueBorne* (Armis, Sep 2017); Broadcom Wi-Fi SoC
remote code execution (Google Project Zero, Gal Beniamini, Apr 2017) and *Broadpwn*
(Exodus Intelligence, 2017, CVE-2017-9417); *BlueFrag* CVE-2020-0022 (ERNW, Feb 2020) — zero-click
over Bluetooth on Android 8/9; *QualPwn* (Tencent Blade, Aug 2019). Leaked Intellexa material
also references proximity/tactical delivery (Amnesty, Dec 2025, Reported).

**How to detect/defend.** Patches; turn Bluetooth off when unused; disable Wi-Fi/Bluetooth
scanning; don't auto-join open Wi-Fi.

**In this app:** checklist items "Bluetooth off", "Wi-Fi/Bluetooth scanning off".

## 7. Cloud account compromise

**What is documented.** Account takeover gives access to backups, photos, location history and
messages without touching the phone. Google TAG regularly documents credential-phishing campaigns
against at-risk users. The *Financial Times* (Jul 2019) reported NSO marketing the ability to
pull data from victims' cloud accounts using tokens taken from an infected phone (Reported).

**How to detect/defend.** Passkeys or hardware security keys; Google Advanced Protection Program
for the account; review "Your devices" and third-party app access; turn on 2-step verification.

**In this app:** checklist links to Google account controls; phishing feeds block known phishing
domains at DNS level.

## 8. Tracking without infection

**What is documented.**
- **ADINT** — Vines, Roesner, Kohno, *Exploring ADINT: Using Ad Targeting for Surveillance on a
  Budget* (ACM WPES 2017): buying ads to locate and track individuals.
- **RTB data exposure** — Irish Council for Civil Liberties, *The Biggest Data Breach* (May 2022).
- **Location data from SDKs** — U.S. FTC v. Kochava (filed Aug 2022); Citizen Lab Report 195
  (2026) documents Discover-Tech's ADINT-style targeting at "billion-bid" scale.
- **Permission side channels** — Reardon et al., *50 Ways to Leak Your Data* (USENIX Security 2019):
  SDKs bypassing Android permissions.
- **Fingerprinting** — Laperdrix et al., *Browser Fingerprinting: A Survey* (ACM TWEB, 2020).

**How to detect/defend.** Delete the advertising ID (Android 12+), turn off personalized ads,
deny location to apps that don't need it ("only while using", approximate location), remove apps
with many trackers, use tracker blocking.

**In this app:** tracker DNS blocking (bundled + EasyList/EasyPrivacy/Peter Lowe/StevenBlack),
Exodus SDK detection in the app scanner, ad-ID reminder.

---

## What no app can do (honest limits)

- Stop a zero-click exploit in the OS, a messenger or a chip firmware — only vendor patches can.
- See inside other apps' WebViews or disable their JavaScript (without root).
- Detect a well-hidden implant reliably. Use MVT/AndroidQF from a computer and contact
  Access Now's Digital Security Helpline (https://www.accessnow.org/help/).

## Feed sources used by the app (threat-feed feature)

| Feed | Purpose | URL |
|---|---|---|
| mvt-indicators index (all STIX2) | spyware domains + package names | https://github.com/mvt-project/mvt-indicators |
| Amnesty Tech investigations | NSO, Cytrox domains | https://github.com/AmnestyTech/investigations |
| Citizen Lab Report 195 (bundled) | AdFection domains | see §1 |
| URLhaus (mirror; direct with key) | malware URLs' hosts | https://urlhaus.abuse.ch |
| ThreatFox (key) | C2/payload domains | https://threatfox.abuse.ch |
| phishing-filter (PhishTank, OpenPhish) | phishing | https://gitlab.com/malware-filter/phishing-filter |
| Google Safe Browsing (user key) | link lookups | https://developers.google.com/safe-browsing |

Note: Citizen Lab's GitHub IOC repository (citizenlab/malware-indicators) has not been updated
since 2020, so recent Citizen Lab IOCs arrive via the MVT index or are bundled by hand.
abuse.ch has required a free Auth-Key for exports since 21 Oct 2026.
