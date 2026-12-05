# Store listing (Google Play / F-Droid) — HR & EN

Package: `com.markouzelac.privacyhardening` (standard build only; the `.smsguard` build is
GitHub-only because of the SMS permission policy). Category: Tools. Content rating: Everyone.
Price: free. Contains ads: **No**. In-app purchases: **No** (v1.0.0).

---

## Hrvatski (hr-HR)

**Naziv (≤30):** Zaštita privatnosti

**Kratki opis (≤80):** Blokira spyware i trackere, provjerava aplikacije. Bez praćenja, bez roota.

**Puni opis:**

Zaštita privatnosti smanjuje izloženost praćenju i poznatim prijetnjama na Androidu — jednim gumbom.

🛡️ OJAČAJ JEDNIM DODIROM
Pokreće lokalni DNS blokator, osvježava popise prijetnji, provjerava aplikacije i otvara kontrolnu listu.

🌐 LOKALNI DNS BLOKATOR
Blokira poznate spyware (Amnesty, MVT, Citizen Lab), malware, phishing i tracker domene. Koristi
Androidovo VPN sučelje samo na uređaju: promet ne ide na vanjske poslužitelje.

🔎 PROVJERA APLIKACIJA
Pronalazi tracker SDK-ove (Exodus Privacy), aplikacije instalirane izvan trgovine, opasna
dopuštenja i poznata imena spyware/stalkerware paketa. Izvoz u JSON-u kompatibilnom s MVT-om.

🧭 VOĐENA KONTROLNA LISTA
19 važnih postavki s izravnim prečacima: oglasni ID, personalizirani oglasi, Napredna zaštita,
2G, nepoznati izvori, pristupačnost, Play Protect…

🔗 PROVJERA POVEZNICA · 🍪 BRISANJE KOLAČIĆA · ⏰ PODSJETNIK ZA OGLASNI ID · 🌙 TAMNI NAČIN

🔒 PRIVATNOST
Bez računa, bez oglasa, bez analitike. Otvoreni kod (MIT): github.com/MarkoUzelac/privacy-hardening-apk

⚠️ VAŽNO
Nijedna aplikacija ne može jamčiti zaštitu od sofisticiranog plaćeničkog spywarea (Pegasus,
Predator i sl.), osobito od zero-click napada. Redovito ažurirajte sustav. Ako sumnjate da ste
meta, obratite se Access Now Digital Security Helplineu.

---

## English (en-US)

**Title (≤30):** Privacy Hardening

**Short description (≤80):** Blocks spyware & trackers, scans your apps. No tracking, no root.

**Full description:**

Privacy Hardening reduces your exposure to tracking and known threats on Android — with one button.

🛡️ HARDEN IN ONE TAP
Starts the local DNS blocker, refreshes threat lists, scans apps and opens the checklist.

🌐 LOCAL DNS BLOCKER
Blocks known spyware (Amnesty, MVT, Citizen Lab), malware, phishing and tracker domains. Uses
Android's VPN interface on-device only: your traffic is not sent to any external server.

🔎 APP SCANNER
Finds tracker SDKs (Exodus Privacy signatures), apps installed outside a store, risky permissions
and known spyware/stalkerware package names. MVT-compatible JSON export.

🧭 GUIDED CHECKLIST
19 key settings with direct shortcuts: ad ID, personalized ads, Advanced Protection, 2G, unknown
sources, accessibility, Play Protect…

🔗 LINK CHECK · 🍪 COOKIE CLEANUP · ⏰ AD-ID REMINDER · 🌙 DARK MODE

🔒 PRIVACY
No account, no ads, no analytics. Open source (MIT): github.com/MarkoUzelac/privacy-hardening-apk

⚠️ IMPORTANT
No app can guarantee protection against sophisticated mercenary spyware (Pegasus, Predator and
similar), especially zero-click attacks. Keep your phone updated. If you think you are targeted,
contact the Access Now Digital Security Helpline.

---

## Play Console declarations (draft)

- **VpnService declaration:** core functionality is device security — on-device DNS filtering of
  known spyware, malware and phishing domains; no traffic is routed to a remote server; no data
  collected. Play's VpnService policy lists device-security tools as a permitted use but prohibits
  using VpnService to manipulate other apps' ads; **ad/tracker blocking may therefore draw review
  objections** — if so, ship the Play build with tracker lists off by default and keep them as an
  opt-in, or distribute via F-Droid/GitHub only.
- **Foreground service type `specialUse`:** subtype "Local DNS-based ad/tracker/malware blocker".
- **Package visibility:** uses `<queries>` intents, not `QUERY_ALL_PACKAGES`.
- **Data safety:** No data collected. No data shared. (Note: forwarded DNS queries go unencrypted to
  the user-chosen resolver, as with normal system DNS; feeds are fetched over HTTPS.)
- **Ads:** none. **Target audience:** 18+ / general.

## Screenshots to capture (1080×2400, dark theme)

1. Home with "Harden" button and status card · 2. Threat feeds screen · 3. App scan results ·
4. Checklist · 5. Link check warning · 6. Paranoia (per-app firewall).
