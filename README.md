# Zaštita privatnosti · Privacy Hardening (Android)

[![Android CI](https://github.com/MarkoUzelac/privacy-hardening-apk/actions/workflows/android.yml/badge.svg)](https://github.com/MarkoUzelac/privacy-hardening-apk/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**[Hrvatski](#hrvatski) · [English](#english) · [Preuzimanje / Download](https://github.com/MarkoUzelac/privacy-hardening-apk/releases/latest)**

> ## ⚠️ VAŽNO / IMPORTANT
> **HR:** Ova aplikacija **NE MOŽE jamčiti zaštitu** od sofisticiranog plaćeničkog spywarea
> (Pegasus, Predator, Candiru/„Integrity Labs”, Graphite i sl.), posebno od *zero-click*
> napada koji iskorištavaju nepoznate ranjivosti u sustavu, preglednicima ili porukama. Ona
> smanjuje površinu napada i izloženost praćenju te pomaže uočiti *poznate* pokazatelje.
> Ako sumnjate da ste meta, **ne oslanjajte se na ovu aplikaciju**: obratite se
> [Access Now Digital Security Helpline](https://www.accessnow.org/help/) ili Amnesty Security Lab
> i provjerite uređaj alatom [MVT](https://docs.mvt.re) s računala.
>
> **EN:** This app **CANNOT guarantee protection** against sophisticated mercenary spyware
> (Pegasus, Predator, Candiru/"Integrity Labs", Graphite and similar), especially zero-click
> attacks exploiting unknown vulnerabilities in the OS, browsers or messengers. It reduces attack
> surface and tracking exposure and helps spot *known* indicators. If you think you are targeted,
> **do not rely on this app**: contact the [Access Now Digital Security Helpline](https://www.accessnow.org/help/)
> or Amnesty's Security Lab and check the device with [MVT](https://docs.mvt.re) from a computer.

No root. No telemetry. No accounts. No exploit code. Open source (MIT).

---

## Hrvatski

### Što aplikacija radi

| Značajka | Opis |
|---|---|
| **Veliki gumb „Ojačaj”** | U 6 koraka: VPN DNS blokator → osvježavanje feedova → podsjetnik za oglasni ID → provjera aplikacija → kontrolna lista → zapisnik. Prikazuje status, zapisnik i brojač blokiranih upita. |
| **Lokalni DNS blokator (VpnService)** | Lokalni „VPN” koji presreće **samo DNS** (ne sav promet). Blokirane domene dobivaju NXDOMAIN; ostali upiti idu vašem resolveru (zadano Quad9 9.9.9.9). Ništa ne napušta uređaj osim samog DNS upita. |
| **Popisi za blokiranje** | Ugrađeni: spyware IOC (6.548 domena, s oznakom izvora), trackeri (47.915 domena: Exodus + EasyPrivacy), plus preuzimljivi feedovi. Vlastiti popis i popis dopuštenih. |
| **Feedovi prijetnji** | Automatsko ažuriranje (WorkManager, kad je mreža dostupna), ETag, zadnja ispravna verzija ostaje ako preuzimanje ne uspije. Zaslon „Feedovi prijetnji”. Vidi tablicu izvora ispod. |
| **Podsjetnik za oglasni ID** | Periodična obavijest (WorkManager) koja otvara Postavke → Privatnost → Oglasi (`ADS_PRIVACY`) da obrišete/resetirate oglasni ID. |
| **Vođena kontrolna lista** | 19 stavki s izravnim prečacima: oglasni ID, personalizirani oglasi, aktivnost na webu, ažuriranja sustava i WebViewa, Napredna zaštita (Android 16+), privatni DNS, uvijek-uključen VPN, nepoznati izvori, Play Protect, pristupačnost, pristup obavijestima, administratori uređaja, dopuštenja, 2G, Bluetooth, zaključavanje, Chrome postavke… |
| **Kolačići** | Prečaci za brisanje kolačića u Chromeu, Firefoxu, Samsung Internetu, Braveu itd. + brisanje kolačića vlastitog WebViewa aplikacije. |
| **Provjera aplikacija** | Tracker SDK-ovi (Exodus potpisi u DEX-u), sideload, opasna dopuštenja (pristupačnost, administrator, obavijesti, SMS…), poznata spyware/stalkerware imena paketa (MVT/Amnesty/Echap), „WebView-teške” aplikacije. Provjera novoinstaliranih aplikacija. |
| **MVT izvoz** | JSON izvoz popisa paketa (polja kompatibilna s MVT `packages`) + IOC rezultati za daljnju analizu na računalu. |
| **Provjera poveznica** | „Podijeli” poveznicu u aplikaciju: skraćivači, zloupotrebljavane TLD domene, lažne hrvatske marke (banke, HP, Fina…), APK preuzimanja, IP adrese, punycode, trik s „@”; po izboru Google Safe Browsing s **vašim** ključem. |
| **SMS upozorenja (posebna verzija)** | Samo u `-smsguard` APK-u, isključeno dok ga ne uključite. Vidi „Google Play i SMS”. |
| **Paranoja način (Pro)** | Vatrozid po aplikaciji (DNS razina, Android 10+), vođena ograničenja rada u pozadini, strože postavke. Pro je trenutno besplatan prekidač. |
| **OSINT** | Kopiraj / otvori u pregledniku upite isključivo za IOC domene proizvođača, dokumente i javne registre. |
| **Tamni način, HR + EN** | Slijedi sustav; jezik prema sustavu ili ručno (Android 13+). |

### Što aplikacija NE radi (iskreno)

- **Ne može** zaustaviti zero-click exploit u sustavu, porukama ili čipovima – to rade samo zakrpe proizvođača.
- **Bez roota ne može** isključiti JavaScript ili kontrolirati WebView unutar drugih aplikacija, niti prisilno zaustaviti njihov rad u pozadini. Paranoja način vas samo **vodi** do odgovarajućih postavki.
- DNS blokiranje **zaobilaze** tvrdo kodirane IP adrese, DNS-over-HTTPS (npr. Chrome „Sigurni DNS”) i Privatni DNS s vlastitim poslužiteljem. Blokira samo IPv4 DNS.
- Vatrozid po aplikaciji je „najbolji pokušaj” (Android 10+, `getConnectionOwnerUid`).
- Provjera ne vidi skrivene aplikacije bez ikone koje se ne deklariraju kao usluga koju aplikacija smije upitati (nema `QUERY_ALL_PACKAGES`).
- Ne šalje nikakve podatke autoru. Nema analitike ni izvještaja o rušenju.

### Dopuštenja i zašto

| Dopuštenje | Zašto |
|---|---|
| `INTERNET` | Preuzimanje feedova; prosljeđivanje DNS upita vašem resolveru. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | DNS blokator radi kao VpnService u prednjem planu (Android 14+ zahtijeva tip usluge). |
| `POST_NOTIFICATIONS` | Status VPN-a, upozorenja o IOC pogocima, podsjetnici. |
| `RECEIVE_BOOT_COMPLETED` | Ponovno planiranje podsjetnika/feedova i (ako ste uključili) pokretanje blokatora nakon ponovnog pokretanja. |
| `WAKE_LOCK`, `ACCESS_NETWORK_STATE` | Dodaje ih WorkManager (uvjet dostupne mreže). |
| `BIND_VPN_SERVICE` (zaštita usluge) | Sustav traži vašu potvrdu prije pokretanja VPN-a. |
| *Samo smsguard:* `RECEIVE_SMS`, `READ_CONTACTS` | Provjera poveznica u dolaznim SMS-ovima; kontakti samo da se nepoznati pošiljatelji označe. Ništa se ne sprema ni šalje. |

**Ne traži:** lokaciju, kameru, mikrofon, pohranu, `QUERY_ALL_PACKAGES` (koristi `<queries>`), pristupačnost, administratora uređaja.

### Google Play i SMS (kompromis)

Googleova pravila dopuštaju SMS dopuštenja samo zadanim SMS aplikacijama i uskom popisu iznimaka,
pa bi verzija sa SMS-om vjerojatno bila odbijena. Zato postoje dvije verzije:
`privacy-hardening-1.0.0.apk` (standardna, bez SMS-a, prikladna za Play) i
`privacy-hardening-1.0.0-smsguard.apk` (samo izravna instalacija). U standardnoj verziji poveznicu
iz SMS-a provjerite opcijom „Podijeli → Zaštita privatnosti”.

### Pravni dokumenti i peticija

U [`docs/legal/`](docs/legal/) su peticija za zabranu plaćeničkog spywarea (HR/EN), okvir pravnih
radnji, dva istraživačka izvještaja i statična stranica [`docs/legal/site/index.html`](docs/legal/site/index.html).
**Prije objave zamijenite rezervirana mjesta** `[POVEZNICA-NA-GOOGLE-OBRAZAC]` (poveznica na
obrazac za potpis) i `[E-ADRESA-ORGANIZATORA]` (kontakt organizatora) – namjerno su ostavljena.

---

## English

### What it does

| Feature | Details |
|---|---|
| **Big "Harden" button** | 6 steps: VPN DNS blocker → feed refresh → ad-ID reminder → app scan → checklist → log. Shows status, log and a blocked-queries counter. |
| **Local DNS blocker (VpnService)** | A local "VPN" that captures **DNS only** (only the virtual DNS address 10.111.222.2/32 is routed into the tunnel). Blocked names get NXDOMAIN; other queries are forwarded over a protected socket to your resolver (default Quad9 9.9.9.9). |
| **Blocklists** | Bundled: spyware IOCs (6,548 domains, tagged by source) and trackers (47,915 domains: Exodus network signatures + EasyPrivacy domain rules), plus downloadable feeds, a custom list and an allowlist. Priority: spyware IOC > malware > custom > tracker. A protected list (google.com, facebook.com…) prevents whole-site breakage from overly broad tracker entries. |
| **Threat feeds** | Auto-update via WorkManager (when a network is available), ETag, 16 MB cap, **last-good fallback** if a download or parse fails. "Threat feeds" screen with per-feed status. |
| **Ad-ID reset reminder** | Periodic notification opening Settings → Privacy → Ads (`android.settings.ADS_PRIVACY`, with fallbacks). |
| **Guided settings checklist** | 19 items with direct shortcuts (see HR list above), including Android 16 Advanced Protection (falls back to Security settings; there is no public intent) and "Allow 2G" off. |
| **Cookies** | Shortcuts to clear cookies in Chrome, Firefox, Samsung Internet, Brave, Edge, DuckDuckGo; clears the app's own WebView cookies. |
| **Installed-app scanner** | Exodus tracker code signatures (matched against DEX class names), sideload source, dangerous/powerful permissions, known spyware/stalkerware package names (MVT/Amnesty/Echap), WebView-heavy heuristic. New/updated apps are checked in the background. |
| **MVT-compatible export** | JSON via the system file picker: package list in MVT `packages` field naming plus findings, for analysis on a computer. `tools/check_export.py` cross-checks an export against MVT STIX2 files. |
| **Link checker** | Share a link to the app: shorteners, abused TLDs, Croatian brand look-alikes, APK downloads, IP literals, punycode, the "@" trick, blocklist hits; optional Google Safe Browsing Lookup v4 with **your own** API key. |
| **SMS link alerts (opt-in, separate build)** | Only in the `-smsguard` APK and off until enabled. |
| **Paranoia mode (Pro flag)** | Per-app firewall at DNS level (block-list or allow-list mode; Android 10+, best effort; system UIDs are never cut), guided background restrictions, stricter defaults. |
| **OSINT screen** | Copy / open-in-browser queries limited to vendor IOC domains, documents and public registries. |
| **Dark mode, Croatian + English** | Follows the system; per-app language on Android 13+. |

### What it does NOT do

- It cannot stop zero-click exploits in the OS, messengers or chip firmware — only vendor patches can.
- **Without root, no app can control another app's WebView JavaScript** or force-stop its background work. Paranoia mode guides you to the relevant system settings instead.
- Hard-coded IPs, DNS-over-HTTPS (e.g. Chrome Secure DNS) and Private DNS with a custom provider bypass DNS filtering. IPv4 DNS only.
- The per-app firewall is best effort (Android 10+, `getConnectionOwnerUid`).
- The scanner cannot see hidden apps that have no launcher icon and do not declare a queryable component (no `QUERY_ALL_PACKAGES`).
- No telemetry, analytics or crash reporting; the only network traffic is feed downloads, forwarded DNS queries, and (if you add a key) Safe Browsing lookups.

### Permissions justification

| Permission | Why |
|---|---|
| `INTERNET` | Feed downloads; forwarding DNS queries to your resolver. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | The DNS blocker runs as a foreground VpnService (Android 14+ requires a type). |
| `POST_NOTIFICATIONS` | VPN status, IOC-hit alerts, reminders. |
| `RECEIVE_BOOT_COMPLETED` | Re-schedule reminders/feeds and (if enabled) restart the blocker after reboot. |
| `WAKE_LOCK`, `ACCESS_NETWORK_STATE` | Merged from WorkManager (network constraints). |
| `BIND_VPN_SERVICE` (service guard) | The system asks for your consent before the VPN starts. |
| *smsguard only:* `RECEIVE_SMS`, `READ_CONTACTS` | Check links in incoming SMS; contacts only to flag unknown senders. Nothing is stored or sent. |

**Not requested:** location, camera, microphone, storage, `QUERY_ALL_PACKAGES` (uses `<queries>`), accessibility, device admin.

### Google Play and SMS: the trade-off

Google Play's SMS/Call Log policy restricts `RECEIVE_SMS` to default SMS handlers and a few
exceptions, so an SMS-reading build would likely be rejected. Hence two builds: the **standard**
APK (no SMS permissions, Play-compatible; check SMS links via *Share → Privacy Hardening*) and the
**smsguard** APK (direct install only).

### Threat feeds: sources and licenses

| Feed | Default | Source | License |
|---|---|---|---|
| MVT indicators (follows `indicators.yaml`, all STIX2 files) | on | mvt-project/mvt-indicators: Amnesty, Citizen Lab, Google TAG, Lookout… | per file |
| Amnesty NSO domains (2021) | on | AmnestyTech/investigations | see repo |
| Amnesty Cytrox/Predator domains (2021) | on | AmnestyTech/investigations | see repo |
| URLhaus hosts (mirror, no key) | on | malware-filter/urlhaus-filter | CC0 / MIT |
| Phishing hosts | on | malware-filter/phishing-filter | see repo |
| URLhaus direct | needs abuse.ch Auth-Key | abuse.ch | CC0 |
| ThreatFox (7 days) | needs abuse.ch Auth-Key | abuse.ch | CC0 |
| PhishTank direct (~8 MB) | off | PhishTank | terms of use |
| EasyPrivacy, EasyList | on | easylist.to | GPLv3 / CC BY-SA 3.0 |
| Peter Lowe | on | pgl.yoyo.org | see site |
| StevenBlack unified (large) | off | StevenBlack/hosts | MIT |
| Exodus tracker signatures | on | Exodus Privacy | ODbL 1.0 |
| Google Safe Browsing | your key | Google | Google ToS |

Since 21 Oct 2026 abuse.ch requires a free Auth-Key for exports (old hostfile URLs return HTTP
410), so the key-less default uses the malware-filter mirror. See [NOTICE.md](NOTICE.md).

### Spyware IOC list: verification

All seven domains supplied for the AdFection case were verified against **Citizen Lab Report 195**
(*Exposing AdFection*, 15 Oct 2026): `discover-tech.io` (company), `mtrtb.com` and `mydsp.io`
(Discover-Tech DSP domains, Google RTB provider ID 3036), `controlium.net` and `powerium.net`
(Controlium platform), `fearevolve.com` and `jobmarcher.com` (Candiru C&C, hard-coded in the
analysed sample). Also added from the same report: `insightenterprisells.com`,
`plasticbells.com` (Candiru C&C), `adtimizer.co`, `myweb3id.io`. **No unverified domains are
shipped.** `bindecy.com` is a company website only and is deliberately not blocked.

### WebView-heavy heuristic

Score per app, flagged at **≥ 3**: +2 references `@JavascriptInterface` (exposes native code to
page JavaScript); +2 contains a hybrid framework (Cordova, Capacitor, Ionic, Flutter/React Native
WebView plugins…); +2 ships an embedded browser engine (Crosswalk, Tencent X5, UC); +1 uses
`android.webkit.WebView` and has `INTERNET`. A flag means "larger web attack surface — keep it and
Android System WebView updated", **not** "malicious".

### OSINT module: what is excluded

The OSINT screen and [OSINT_CHEATSHEET.md](OSINT_CHEATSHEET.md) contain **only** searches for
vendor IOC domains in public reports, vendor documents/filings and public company registries
(sanctions, export controls, court records). **Generic "dorks" for admin panels, `index of`
directory listings, login pages, exposed cameras or credentials are intentionally excluded** —
they are attack-reconnaissance tools, not defensive research.

### Research basis

The design follows public research; see [docs/android-remote-infection-vectors.md](docs/android-remote-infection-vectors.md) for the full threat model.

- Citizen Lab, *Exposing AdFection* (Report 195), 15 Oct 2026 — ad-delivered Candiru spyware.
- Amnesty Security Lab, *To Catch a Predator* (Intellexa Leaks), 4 Dec 2025; GTIG, Intellexa zero-days, 3 Dec 2025.
- Palo Alto Networks Unit 42, *LANDFALL*, Nov 2025 — Samsung image-library zero-click (CVE-2025-21042).
- Amnesty, *A Digital Prison* (NoviSpy), 16 Dec 2024; Amnesty, *Forensic Methodology Report*, 18 Jul 2021.
- Google TAG: Cytrox Android 0-days (May 2022), RCS Lab Hermit (Jun 2022), spyware 0/n-days (Mar 2023).
- Citizen Lab: *Predator in the Wires* (Sep 2023), *Running in Circles* (Dec 2020).
- Google, *Advancing protection in Chrome on Android* (8 Jul 2025) — disabling V8 optimizers would have mitigated ~50% of exploited V8 bugs.
- Vines, Roesner, Kohno, *ADINT* (WPES 2017); Reardon et al., *50 Ways to Leak Your Data* (USENIX Security 2019).
- Tools/data: [MVT](https://github.com/mvt-project/mvt), [mvt-indicators](https://github.com/mvt-project/mvt-indicators), [Exodus Privacy](https://exodus-privacy.eu.org), [Echap stalkerware-indicators](https://github.com/AssoEchap/stalkerware-indicators), [abuse.ch](https://abuse.ch), [NetGuard](https://github.com/M66B/NetGuard) and [personalDNSfilter](https://github.com/IngoZenz/personaldnsfilter) (design inspiration only; no code reused, hence MIT).

### Legal docs and petition

[`docs/legal/`](docs/legal/) contains the petition to ban mercenary spyware (HR/EN), a legal-action
framework (HR/EN), two research reports (PDF), a static site
[`docs/legal/site/index.html`](docs/legal/site/index.html) and the PDF generator `pdf-src/build.py`.
**Placeholders left on purpose — replace before publishing:** `[POVEZNICA-NA-GOOGLE-OBRAZAC]`
(link to the signature form) and `[E-ADRESA-ORGANIZATORA]` (organiser's e-mail).

### Install

Download `privacy-hardening-1.0.0.apk` from [Releases](https://github.com/MarkoUzelac/privacy-hardening-apk/releases/latest),
check it against `SHA256SUMS.txt`, allow the install for that one file, then turn "Install unknown
apps" back off. Android 8.0+ (minSdk 26).

**Signing:** if the repository has no release-keystore secrets, CI signs with the runner's
*debug* key. The certificate fingerprint is in `SIGNING-CERTS.txt` on each release. Debug keys
differ between CI runs, so **an update may require uninstalling first**. To sign properly add the
secrets `RELEASE_KEYSTORE_B64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

### Build

```bash
# JDK 17, Android SDK 35 (build-tools 35.0.0), Gradle 8.11.1
echo "sdk.dir=$ANDROID_HOME" > local.properties
gradle testStandardDebugUnitTest assembleStandardRelease assembleSmsguardRelease
python3 tools/build_bundled_lists.py   # regenerate bundled lists (optional)
```

CI: [.github/workflows/android.yml](.github/workflows/android.yml) builds, runs unit tests and, on a
`v*` tag or `workflow_dispatch` with `release_tag`, publishes a GitHub Release.

### More docs

[MONETIZATION.md](MONETIZATION.md) · [LANDING.md](LANDING.md) · [STORE_LISTING.md](STORE_LISTING.md) ·
[OSINT_CHEATSHEET.md](OSINT_CHEATSHEET.md) ([PDF](OSINT_CHEATSHEET.pdf)) · [NOTICE.md](NOTICE.md) ·
[docs/android-remote-infection-vectors.md](docs/android-remote-infection-vectors.md)

### License

MIT © 2026 Marko Uzelac. Bundled/downloaded lists keep their own licenses — see [NOTICE.md](NOTICE.md).
