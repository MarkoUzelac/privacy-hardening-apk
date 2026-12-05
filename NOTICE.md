# NOTICE — third-party data and licenses

The app's own source code is MIT-licensed (see [LICENSE](LICENSE)). **No code from NetGuard,
personalDNSfilter, MVT or other GPL projects is included**; they were used as design references only.

The data files below are bundled in `app/src/main/assets/` or downloaded at runtime. They keep
their original licenses; the MIT license does not apply to them.

| Data | Where | Origin | License / terms |
|---|---|---|---|
| `blocklists/spyware_ioc_bundled.txt` | bundled | Amnesty Tech `investigations` repo; mvt-project `mvt-indicators` STIX2 files; Citizen Lab Report 195 (domains hand-copied from the public report, 15 Oct 2026). Each line is tagged with its source. | Facts/indicators from public reports; see each source's terms |
| `blocklists/spyware_packages.txt` | bundled | mvt-indicators STIX2 (`app:id`), Amnesty Tech, Echap `stalkerware-indicators` | Echap: CC BY 4.0 (© Echap, attribution required); mvt-indicators: MIT; others per source |
| `blocklists/trackers_bundled.txt` | bundled | Exodus Privacy tracker network signatures; EasyPrivacy pure-domain rules | Exodus: ODbL 1.0 (database) / DbCL 1.0 (contents); EasyPrivacy: GPLv3 or CC BY-SA 3.0, © The EasyList authors |
| `exodus_trackers.json` | bundled | Exodus Privacy tracker API (`/api/trackers`) | ODbL 1.0 / DbCL 1.0 — attribution: "Contains information from Exodus Privacy, made available under ODbL" |
| `protected_domains.txt`, `osint_queries.json` | bundled | this project | MIT |
| MVT indicators | download | github.com/mvt-project/mvt-indicators | repository MIT; underlying research per STIX2 file |
| Amnesty NSO / Cytrox domains | download | github.com/AmnestyTech/investigations | see repository |
| URLhaus / phishing hosts | download | gitlab.com/malware-filter (curbengh) | urlhaus-filter: MIT, URLhaus data CC0; phishing-filter: see repository (sources OpenPhish, PhishTank, IPThreat have their own terms) |
| URLhaus / ThreatFox direct | download, user key | abuse.ch | CC0; abuse.ch terms of service; requires free Auth-Key since 21 Oct 2026 |
| PhishTank | download (off) | Cisco Talos PhishTank | PhishTank terms of use |
| EasyList / EasyPrivacy | download | easylist.to | GPLv3 or CC BY-SA 3.0 |
| Peter Lowe's list | download | pgl.yoyo.org/adservers | see site terms |
| StevenBlack hosts | download (off) | github.com/StevenBlack/hosts | MIT (sources vary) |
| Google Safe Browsing | API, user key | Google | Google APIs Terms; Safe Browsing attribution: "Advisory provided by Google" |

Brand and vendor names are used descriptively. Inclusion of a domain means it appeared in the cited
public research as infrastructure; it is not an independent allegation by this project.
