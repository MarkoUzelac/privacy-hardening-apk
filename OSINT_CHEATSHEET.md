# OSINT cheat sheet — commercial spyware (defensive research)

*Generated from `app/src/main/assets/osint_queries.json` (version 2026-12-05). Same queries as the app's OSINT screen.*

> **HR:** Gotovi upiti za istraživanje javno dostupnih informacija o komercijalnom spywareu: objavljene IOC domene, javni dokumenti i vlasnički registri. Upiti se otvaraju u vašem pregledniku; aplikacija ništa ne dohvaća sama.
>
> **EN:** Ready-made queries for researching publicly available information on commercial spyware: published IOC domains, public documents and ownership registries. Queries open in your browser; the app fetches nothing itself.

## ⛔ Isključeno / Excluded

**HR:** Namjerno izostavljeno: općeniti dorkovi tipa "index of", admin/login paneli i krivo konfigurirani poslužitelji. Oni pronalaze ranjive sustave nepovezanih trećih strana i nisu potrebni za obrambeno istraživanje. Ne pokušavajte se prijaviti, skenirati ni pristupati sustavima bez dopuštenja (Kazneni zakon RH, čl. 266.).

**EN:** Deliberately excluded: generic "index of", admin/login-panel and misconfigured-server dorks. They find vulnerable systems of unrelated third parties and are not needed for defensive research. Never try to log in to, scan or access systems without permission (Croatian Criminal Code art. 266; similar laws everywhere).

## Etika / Ethics

**HR:** Etika: koristite samo javne izvore, ne preuzimajte procurjele osobne podatke, provjerite svaki nalaz u dva neovisna izvora i razlikujte potvrđene činjenice od navoda. Objavljivanje IOC-a koordinirajte s Citizen Labom, Amnesty Security Labom ili Access Now.

**EN:** Ethics: use public sources only, don't download leaked personal data, confirm every finding in two independent sources and separate confirmed facts from allegations. Coordinate publishing IOCs with Citizen Lab, Amnesty Security Lab or Access Now.

## 1. Published vendor infrastructure (IOC domains)

*1. Objavljena infrastruktura vendora (IOC domene)*

What has been published about domains researchers already released as IOCs. Passive: search engines, certificates and public databases, without contacting the servers themselves.

*Što je javno napisano o domenama koje su istraživači već objavili kao IOC. Pasivno: pretraživači, certifikati i javne baze, bez kontaktiranja samih poslužitelja.*

| # | Query / URL | Purpose (EN) | Svrha (HR) |
|---|---|---|---|
| 1 | [`"mtrtb.com" OR "mydsp.io" OR "controlium.net" OR "powerium.net" -site:mtrtb.com`](https://www.google.com/search?q=%22mtrtb.com%22%20OR%20%22mydsp.io%22%20OR%20%22controlium.net%22%20OR%20%22powerium.net%22%20-site%3Amtrtb.com) | Reports and mentions of Discover-Tech/Controlium ad-tech domains (Citizen Lab 195). | Izvještaji i spomeni Discover-Tech/Controlium ad-tech domena (Citizen Lab 195). |
| 2 | [`"fearevolve.com" OR "jobmarcher.com" OR "insightenterprisells.com" OR "plasticbells.com"`](https://www.google.com/search?q=%22fearevolve.com%22%20OR%20%22jobmarcher.com%22%20OR%20%22insightenterprisells.com%22%20OR%20%22plasticbells.com%22) | Threat-intel mentions of Candiru C&C domains from the AdFection report. | Threat-intel spomeni Candiru C&C domena iz izvještaja AdFection. |
| 3 | [`site:citizenlab.ca "Discover-Tech" OR "Controlium" OR "AdFection"`](https://www.google.com/search?q=site%3Acitizenlab.ca%20%22Discover-Tech%22%20OR%20%22Controlium%22%20OR%20%22AdFection%22) | Original Citizen Lab material on AdFection. | Izvorni Citizen Lab materijali o AdFectionu. |
| 4 | [`site:citizenlab.ca Pegasus OR Predator OR Candiru OR Graphite 2026`](https://www.google.com/search?q=site%3Acitizenlab.ca%20Pegasus%20OR%20Predator%20OR%20Candiru%20OR%20Graphite%202026) | Latest Citizen Lab research on mercenary spyware. | Najnovija Citizen Lab istraživanja o plaćeničkom spywareu. |
| 5 | [`site:amnesty.org "Security Lab" spyware 2026`](https://www.google.com/search?q=site%3Aamnesty.org%20%22Security%20Lab%22%20spyware%202026) | Amnesty Security Lab investigations. | Amnesty Security Lab istraživanja. |
| 6 | [`https://crt.sh/?q=%25.controlium.net`](https://crt.sh/?q=%25.controlium.net) | Public Certificate Transparency records for subdomains of a published IOC domain. | Certificate Transparency zapisi (javni) za poddomene objavljene IOC domene. |
| 7 | [`https://crt.sh/?q=%25.mtrtb.com`](https://crt.sh/?q=%25.mtrtb.com) | CT records for mtrtb.com (Discover-Tech). | CT zapisi za mtrtb.com (Discover-Tech). |
| 8 | [`https://urlscan.io/search/#domain:mtrtb.com`](https://urlscan.io/search/#domain:mtrtb.com) | Public urlscan.io results for an IOC domain (scans already made by others). | Javni urlscan.io rezultati za IOC domenu (tuđa, već obavljena skeniranja). |
| 9 | [`https://www.virustotal.com/gui/domain/fearevolve.com`](https://www.virustotal.com/gui/domain/fearevolve.com) | VirusTotal domain view (free login for details). | VirusTotal pregled domene (zahtijeva besplatnu prijavu za detalje). |
| 10 | [`https://github.com/mvt-project/mvt-indicators`](https://github.com/mvt-project/mvt-indicators) | Official MVT IOC repository (STIX2) that the app also downloads. | Službeni repozitorij MVT IOC-ova (STIX2) koje aplikacija i sama preuzima. |
| 11 | [`https://github.com/AmnestyTech/investigations`](https://github.com/AmnestyTech/investigations) | Amnesty Tech IOCs per investigation (NSO, Cytrox, NoviSpy…). | Amnesty Tech IOC-ovi po istragama (NSO, Cytrox, NoviSpy…). |

## 2. Public and leaked documents

*2. Javni i procurjeli dokumenti*

Contracts, procurement, parliamentary reports and court filings. Look for original institutional documents.

*Ugovori, javne nabave, saborska i europarlamentarna izvješća, sudski spisi. Tražite izvorne dokumente institucija.*

| # | Query / URL | Purpose (EN) | Svrha (HR) |
|---|---|---|---|
| 1 | [`filetype:pdf "NSO Group" "Pegasus" contract OR ugovor OR licence`](https://www.google.com/search?q=filetype%3Apdf%20%22NSO%20Group%22%20%22Pegasus%22%20contract%20OR%20ugovor%20OR%20licence) | Publicly released Pegasus contracts or licences. | Javno objavljeni ugovori ili licence za Pegasus. |
| 2 | [`filetype:pdf site:europarl.europa.eu PEGA spyware report`](https://www.google.com/search?q=filetype%3Apdf%20site%3Aeuroparl.europa.eu%20PEGA%20spyware%20report) | European Parliament PEGA committee reports and minutes. | Izvješća i zapisnici odbora PEGA Europskog parlamenta. |
| 3 | [`filetype:pdf "Intellexa" OR "Cytrox" OR "Predator" export licence OR "dual-use"`](https://www.google.com/search?q=filetype%3Apdf%20%22Intellexa%22%20OR%20%22Cytrox%22%20OR%20%22Predator%22%20export%20licence%20OR%20%22dual-use%22) | Documents on Predator export licences. | Dokumenti o izvoznim dozvolama za Predator. |
| 4 | [`filetype:pdf OR filetype:xlsx "Candiru" OR "Saito Tech" OR "Integrity Labs"`](https://www.google.com/search?q=filetype%3Apdf%20OR%20filetype%3Axlsx%20%22Candiru%22%20OR%20%22Saito%20Tech%22%20OR%20%22Integrity%20Labs%22) | Documents mentioning Candiru and its company names. | Dokumenti koji spominju Candiru i njegove nazive tvrtki. |
| 5 | [`filetype:pdf "Paragon" "Graphite" spyware`](https://www.google.com/search?q=filetype%3Apdf%20%22Paragon%22%20%22Graphite%22%20spyware) | Documents on Paragon Graphite. | Dokumenti o Paragon Graphite. |
| 6 | [`site:sabor.hr nadzor OR špijunski OR "presretanje komunikacija"`](https://www.google.com/search?q=site%3Asabor.hr%20nadzor%20OR%20%C5%A1pijunski%20OR%20%22presretanje%20komunikacija%22) | Croatian Parliament documents on surveillance and interception. | Saborski dokumenti o nadzoru i presretanju komunikacija. |
| 7 | [`site:gov.hr filetype:pdf "tajni nadzor" OR "špijunski softver"`](https://www.google.com/search?q=site%3Agov.hr%20filetype%3Apdf%20%22tajni%20nadzor%22%20OR%20%22%C5%A1pijunski%20softver%22) | Croatian government documents on covert surveillance. | Vladini dokumenti o tajnom nadzoru. |
| 8 | [`site:eojn.nn.hr OR site:nn.hr "nadzor telekomunikacija" OR "forenzički softver"`](https://www.google.com/search?q=site%3Aeojn.nn.hr%20OR%20site%3Ann.hr%20%22nadzor%20telekomunikacija%22%20OR%20%22forenzi%C4%8Dki%20softver%22) | Public procurement and Official Gazette: purchases of surveillance/forensic tools. | Javna nabava i Narodne novine: nabava nadzornih/forenzičkih alata. |
| 9 | [`site:courtlistener.com "WhatsApp" "NSO Group"`](https://www.google.com/search?q=site%3Acourtlistener.com%20%22WhatsApp%22%20%22NSO%20Group%22) | Court filings in WhatsApp v. NSO (N.D. Cal.). | Spisi predmeta WhatsApp protiv NSO (N.D. Cal.). |
| 10 | [`site:eppo.europa.eu spyware OR Intellexa`](https://www.google.com/search?q=site%3Aeppo.europa.eu%20spyware%20OR%20Intellexa) | European Public Prosecutor's Office (EPPO) releases. | Priopćenja Ureda europskog javnog tužitelja (EPPO). |

## 3. Ownership structures and public registries

*3. Vlasničke strukture i javni registri*

Official company, sanctions and lobbying registries. The data is public by law.

*Službeni registri tvrtki, sankcija i lobiranja. Podaci su javni po zakonu.*

| # | Query / URL | Purpose (EN) | Svrha (HR) |
|---|---|---|---|
| 1 | [`https://sudreg.pravosudje.hr/`](https://sudreg.pravosudje.hr/) | Croatian court registry: owners and representatives of Croatian companies. | Sudski registar RH: vlasnici i osobe ovlaštene za zastupanje hrvatskih tvrtki. |
| 2 | [`https://www.fina.hr/`](https://www.fina.hr/) | FINA: public annual financial statements (RGFI). | FINA: javne objave financijskih izvještaja (RGFI). |
| 3 | [`https://transparency-register.europa.eu/`](https://transparency-register.europa.eu/) | EU Transparency Register: surveillance vendors lobbying in the EU. | EU registar transparentnosti: lobiranje vendora nadzora u EU. |
| 4 | [`https://opencorporates.com/companies?q=Intellexa`](https://opencorporates.com/companies?q=Intellexa) | OpenCorporates: Intellexa-linked companies across jurisdictions. | OpenCorporates: tvrtke povezane s Intellexom u više jurisdikcija. |
| 5 | [`https://opencorporates.com/companies?q=Discover-Tech`](https://opencorporates.com/companies?q=Discover-Tech) | OpenCorporates: Discover-Tech and related entities. | OpenCorporates: Discover-Tech i povezani subjekti. |
| 6 | [`https://sanctionssearch.ofac.treas.gov/`](https://sanctionssearch.ofac.treas.gov/) | US OFAC sanctions list (Intellexa, Tal Dilian sanctioned in 2024). | OFAC popis sankcija SAD-a (Intellexa, Tal Dilian sankcionirani 2024.). |
| 7 | [`site:federalregister.gov "Entity List" "NSO Group" OR "Candiru" OR "Intellexa" OR "Cytrox"`](https://www.google.com/search?q=site%3Afederalregister.gov%20%22Entity%20List%22%20%22NSO%20Group%22%20OR%20%22Candiru%22%20OR%20%22Intellexa%22%20OR%20%22Cytrox%22) | US Entity List rules (NSO and Candiru, Nov 2021; Intellexa and Cytrox, Jul 2023). | US Entity List odluke (NSO i Candiru, studeni 2021.; Intellexa i Cytrox, srpanj 2023.). |
| 8 | [`https://www.sanctionsmap.eu/`](https://www.sanctionsmap.eu/) | EU sanctions map (check for any EU measures). | EU karta sankcija (provjera eventualnih EU mjera). |
| 9 | [`https://find-and-update.company-information.service.gov.uk/search?q=Paragon`](https://find-and-update.company-information.service.gov.uk/search?q=Paragon) | UK Companies House: company search (e.g. Paragon). | UK Companies House: pretraga tvrtki (npr. Paragon). |
| 10 | [`"Intellexa" site:businessregistry.gr OR site:gemi.gov.gr`](https://www.google.com/search?q=%22Intellexa%22%20site%3Abusinessregistry.gr%20OR%20site%3Agemi.gov.gr) | Greek GEMI registry (Predatorgate). | Grčki registar GEMI (Predatorgate). |

## 4. Context, verdicts and attack notifications

*4. Kontekst, presude i obavijesti o napadima*

Replaces the excluded admin-panel category: reliable sources on cases, verdicts and victim notifications.

*Zamjena za izostavljenu kategoriju admin-panela: pouzdani izvori o slučajevima, presudama i obavijestima žrtvama.*

| # | Query / URL | Purpose (EN) | Svrha (HR) |
|---|---|---|---|
| 1 | [`"Predatorgate" presuda OR verdict 2026 Athens`](https://www.google.com/search?q=%22Predatorgate%22%20presuda%20OR%20verdict%202026%20Athens) | Athens court verdict in the Predatorgate case (2026). | Presuda atenskog suda u slučaju Predatorgate (2026.). |
| 2 | [`"Apple threat notification" mercenary spyware 2026`](https://www.google.com/search?q=%22Apple%20threat%20notification%22%20mercenary%20spyware%202026) | Apple threat notifications (indicator of targeting). | Apple obavijesti o prijetnjama (pokazatelj ciljanja). |
| 3 | [`site:accessnow.org spyware Serbia OR Croatia OR Balkans`](https://www.google.com/search?q=site%3Aaccessnow.org%20spyware%20Serbia%20OR%20Croatia%20OR%20Balkans) | Access Now reports on the region. | Access Now izvještaji o regiji. |
| 4 | [`site:sharefoundation.info Pegasus OR spyware`](https://www.google.com/search?q=site%3Asharefoundation.info%20Pegasus%20OR%20spyware) | SHARE Foundation (Serbia): spyware cases in the region. | SHARE Foundation (Srbija): slučajevi spywarea u regiji. |
| 5 | [`site:azop.hr nadzor OR spyware OR "povreda osobnih podataka"`](https://www.google.com/search?q=site%3Aazop.hr%20nadzor%20OR%20spyware%20OR%20%22povreda%20osobnih%20podataka%22) | Croatian DPA (AZOP) decisions and opinions relevant to surveillance. | AZOP odluke i mišljenja relevantni za nadzor. |

---

If you find something new, **do not contact or probe the infrastructure**. Report it to Citizen Lab (info@citizenlab.ca), Amnesty Security Lab, or the Access Now Digital Security Helpline (https://www.accessnow.org/help/).
