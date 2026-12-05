## Privacy Hardening 1.0.0 — Zaštita privatnosti 1.0.0

**HR:** Prvo izdanje obrambene Android aplikacije za zaštitu privatnosti. **EN:** First release of a defensive Android privacy-hardening app.

> ⚠ **Nije jamstvo / Not a guarantee.** Ova aplikacija NE MOŽE jamčiti zaštitu od naprednog zero-click spywarea (Pegasus, Predator, Graphite, Candiru…). Ključni su ažuriranja sustava, Napredna zaštita (Android 16+) i operativna sigurnost. / This app CANNOT guarantee protection against sophisticated zero-click mercenary spyware. OS updates, Advanced Protection (Android 16+) and operational security are what matter there.

### Downloads / Preuzimanje
| File | For whom |
|---|---|
| `privacy-hardening-1.0.0.apk` | **Standard** build – minimal permissions (recommended / preporučeno) |
| `privacy-hardening-1.0.0-smsguard.apk` | Sideload-only build that also reads incoming SMS to warn about dangerous links (adds RECEIVE_SMS, optional READ_CONTACTS) |
| `SHA256SUMS.txt`, `SIGNING-CERTS.txt` | Checksums and signing certificate fingerprints |

Android 8.0+ (API 26), targets Android 15 (API 35). Install: download the APK on the phone → open → allow "install unknown apps" for your browser just for this install, then turn it off again (Checklist item).

### Features / Značajke
- One-tap **HARDEN / ZAŠTITI** with status log and blocked counter
- Local DNS blocker (VpnService, DNS-only routing) with bundled + auto-updating lists and a separate **spyware IOC** list (Citizen Lab Report 195, MVT/Amnesty STIX2)
- Threat feeds screen ("Feedovi prijetnji") with last-refresh times and last-good fallback
- Installed-app scanner: Exodus tracker signatures, sideload + dangerous permission flags, WebView-heavy heuristic, IOC package names; install-time checks
- MVT-compatible JSON export, link/SMS checker, guided privacy checklist, browser cookie shortcuts, ad-ID reset reminder
- Paranoia mode (Pro; free in this open-source build): per-app DNS firewall (Android 10+), guided background restrictions
- OSINT research screen (vendor IOC domains, documents, public registries only)

### Signing
If the repository has no `RELEASE_KEYSTORE_B64` secret, APKs are signed with the CI runner's debug key, which changes between builds: to update, uninstall the old version first. Compare fingerprints in `SIGNING-CERTS.txt`.
