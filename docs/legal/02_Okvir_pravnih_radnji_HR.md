# Okvir pravnih radnji: kaznena prijava, tužba za naknadu štete i očuvanje forenzičkih dokaza kod sumnje na plaćenički špijunski softver

**Verzija 1.0 · stanje propisa i činjenica: 5. prosinca 2026.**
Jezik: hrvatski (engleska verzija: `02_Legal_action_framework_EN.md`)

> [!CAUTION]
> **NIJE PRAVNI SAVJET — POTREBNA PROVJERA ODVJETNIKA.**
> Ovaj dokument sadrži ogledne predloške i opće informacije. Ne zamjenjuje savjet odvjetnika i ne zasniva odnos odvjetnik–stranka. Prije podnošenja bilo kojeg podneska potrebno je s odvjetnikom u Republici Hrvatskoj provjeriti pravnu kvalifikaciju, nadležnost, rokove i dokaze. Mjesta na kojima je pravna procjena nesigurna označena su okvirom **„Potrebna provjera odvjetnika”**. Dokument ne sadrži upute za napad na uređaje niti za izradu ili uporabu špijunskog softvera.

Dokument je usklađen s dokumentima *Pravni okvir za zabranu komercijalnog spywarea u Republici Hrvatskoj* (stanje 30. 11. 2026.; sadrži i predloške zahtjeva AZOP-u i dopisa zastupnicima) i *Komercijalni spyware 2026* (tehničko-forenzičko izvješće). Do 5. 12. 2026. nije javno potvrđen nijedan slučaj zaraze plaćeničkim špijunskim softverom u Hrvatskoj; predlošci su pripremljeni za slučaj da do toga dođe.

---

## Sadržaj

0. Redoslijed postupanja i rokovi
1. Dio A – Kaznena prijava protiv nepoznatog počinitelja
2. Dio B – Tužba radi naknade štete (ZOO i čl. 82. GDPR-a)
3. Dio C – Očuvanje forenzičkih dokaza radi dopuštenosti
4. Ispravci i stanje provjere
5. Izvori

---

## 0. Redoslijed postupanja i rokovi

**Preporučeni redoslijed:** (1) očuvati dokaze (Dio C) → (2) savjetovati se s odvjetnikom → (3) kaznena prijava i prijedlog za progon (Dio A) → (4) prema potrebi zahtjev AZOP-u (privatni počinitelj) ili Vijeću za građanski nadzor sigurnosno-obavještajnih agencija (sumnja na SOA-u/VSOA-u) – predlošci u *Pravnom okviru* → (5) tužba za naknadu štete kad je tuženik poznat (Dio B).

| Rok | Trajanje | Propis |
|---|---|---|
| Prijedlog za progon za djela iz čl. 142., 143., 144. i 266. st. 1. KZ-a | **3 mjeseca** od dana kad je ovlaštena osoba saznala za djelo i počinitelja; kaznena prijava žrtve smatra se i prijedlogom za progon | čl. 47. ZKP-a [2] |
| Obavijest o poduzetim radnjama | može se tražiti nakon **2 mjeseca** od podnošenja prijave | čl. 206.a ZKP-a [2] |
| Pritužba višem državnom odvjetniku | ako odluka nije donesena u **6 mjeseci** od upisa prijave | čl. 206.b ZKP-a [2] |
| Preuzimanje progona nakon odbačaja | **8 dana** od primitka obavijesti | čl. 55. ZKP-a [2] |
| Zastara tražbine naknade štete | **3 godine** od saznanja za štetu i štetnika; najkasnije **5 godina** od nastanka štete; dulje ako je šteta prouzročena kaznenim djelom s duljim rokom zastare kaznenog progona | čl. 230. i 231. ZOO-a [5] |
| Zahtjev za mirno rješenje spora prije tužbe protiv RH | tužba tek nakon odluke ili isteka **3 mjeseca**; podnošenjem zahtjeva zastara zastaje | čl. 186.a ZPP-a [6] |
| Ustavna tužba / zahtjev ESLJP-u | 30 dana od primitka odluke / 4 mjeseca od konačne domaće odluke | čl. 64. UZUS-a; Protokol br. 15 uz EKLJP (vidjeti *Pravni okvir*) |

---

## 1. Dio A – Kaznena prijava protiv nepoznatog počinitelja

### A.1. Kome se podnosi

- **Nadležno državno odvjetništvo** – u pravilu općinsko državno odvjetništvo prema mjestu počinjenja. Prema čl. 9. KZ-a kazneno djelo počinjeno je i u mjestu gdje je posljedica u cijelosti ili djelomično nastupila, pa se u obzir uzima mjesto gdje se nalazio zaraženi uređaj [1].
- Prijava se može podnijeti i **policiji** ili **sudu**, koji je prosljeđuju nadležnom državnom odvjetniku (čl. 205. ZKP-a) [2]. Ako nadležnost nije jasna, prijava se može uputiti Državnom odvjetništvu Republike Hrvatske (Gajeva 30a, 10000 Zagreb) radi prosljeđivanja [4].
- **USKOK** je nadležan samo za kaznena djela iz čl. 21. Zakona o Uredu za suzbijanje korupcije i organiziranog kriminaliteta (NN 76/09 … 136/25), među ostalim: zločinačko udruženje i djela počinjena u njegovu sastavu (čl. 328.–329. KZ-a); djela počinjena u vezi s djelovanjem zločinačkog udruženja za koja je propisana kazna zatvora dulja od tri godine ako su počinjena na području dviju ili više država; zlouporaba položaja i ovlasti (čl. 291. KZ-a) ako ju je počinila službena osoba iz čl. 87. st. 3. KZ-a [3]. Za „obična” računalna kaznena djela USKOK u pravilu **nije** nadležan.

> [!WARNING]
> **Potrebna provjera odvjetnika – nadležnost.** Stvarnu i mjesnu nadležnost (ODO, ŽDO, USKOK) treba procijeniti prema kvalifikaciji djela, propisanoj kazni i indicijama o organiziranom kriminalu ili sudjelovanju službenih osoba. Pogrešno upućena prijava neće biti odbačena zbog nenadležnosti (prosljeđuje se), ali gubi se vrijeme. Ako je osumnjičenik pripadnik sigurnosne službe, treba procijeniti i pravila o tajnosti podataka.

### A.2. Sadržaj prijave

Zakon o kaznenom postupku ne propisuje oblik prijave. Prema uputi DORH-a prijava treba sadržavati [4]:
1. podatke o počinitelju ako su poznati – kod nepoznatog počinitelja: „NN počinitelj”;
2. što detaljniji opis događaja, **mjesto i vrijeme** počinjenja i druge okolnosti;
3. naziv i članak kaznenog djela (nije nužno; kvalifikacija ne veže državnog odvjetnika);
4. dokaze i činjenice iz kojih proizlazi osnovanost prijave (svjedoci, isprave, nalazi);
5. podatke o oštećenoj osobi;
6. podatke o podnositelju.
Preporučuje se dodati: izričit **prijedlog za progon**, prijedlog dokaznih radnji, pridržaj imovinskopravnog zahtjeva i zahtjev za pisanu potvrdu o podnesenoj prijavi (čl. 205. st. 3. ZKP-a).

> [!NOTE]
> DORH upozorava na kazneno djelo lažnog prijavljivanja kaznenog djela (čl. 304. KZ-a) [4]. Prijava treba iznositi samo činjenice koje podnositelj zna ili koje proizlaze iz dokaza te jasno razlikovati utvrđeno od pretpostavljenog.

### A.3. Kaznena djela koja dolaze u obzir

| Članak KZ-a | Kazneno djelo | Kazna (osnovni oblik) | Progon |
|---|---|---|---|
| 142. | Povreda tajnosti pisama i drugih pošiljaka | zatvor do 1 godine (st. 1.); do 3 godine ako počini službena osoba | po prijedlogu |
| 143. | Neovlašteno zvučno snimanje i prisluškivanje | zatvor do 3 godine; od 6 mjeseci do 5 godina ako počini službena osoba | po prijedlogu |
| 144. | Neovlašteno slikovno snimanje (osoba u stanu ili prostoru posebno zaštićenom od pogleda) | zatvor do 1 godine; do 3 godine ako počini službena osoba | po prijedlogu (st. 1.) |
| 146. | Nedozvoljena uporaba osobnih podataka | zatvor do 1 godine; teži oblici do 3 godine | po službenoj dužnosti |
| 266. | Neovlašteni pristup | zatvor do 2 godine; do 3 godine za sustave državnih tijela i sl.; kažnjiv pokušaj | st. 1. po prijedlogu |
| 268. | Oštećenje računalnih podataka | zatvor do 3 godine | po službenoj dužnosti |
| 269. | Neovlašteno presretanje računalnih podataka | zatvor do 3 godine; kažnjiv pokušaj | po službenoj dužnosti |
| 272. | Zlouporaba naprava | zatvor do 3 godine (st. 1.) | po službenoj dužnosti |
| 273. | Teška kaznena djela protiv računalnih sustava | zatvor od 6 mjeseci do 5 godina, odnosno od 1 do 8 godina | po službenoj dužnosti |
| 291. | Zlouporaba položaja i ovlasti | zatvor od 6 mjeseci do 5 godina | po službenoj dužnosti |

Izvor: Kazneni zakon, pročišćeni tekst NN 125/11 … 136/25, provjereno 5. 12. 2026. [1]; sažetak kazni prema *Pravnom okviru*, odjeljak 3.2.

> [!NOTE]
> **Ispravak naziva.** Čl. 143. i 144. ne nose naziv „povreda tajnosti komunikacija”: čl. 143. je *neovlašteno zvučno snimanje i prisluškivanje*, a čl. 144. *neovlašteno slikovno snimanje*. Čl. 144. treba navesti samo ako postoje indicije da je prikriveno uključena kamera dok je osoba bila u stanu ili prostoru zaštićenom od pogleda.

### A.4. Predložak kaznene prijave

> **PREDLOŽAK – prilagoditi konkretnom slučaju; nije pravni savjet**
>
> **[NADLEŽNO] OPĆINSKO DRŽAVNO ODVJETNIŠTVO U [GRAD]**  
> [adresa]  
> (ili: Državno odvjetništvo Republike Hrvatske, Gajeva 30a, 10000 Zagreb – radi prosljeđivanja nadležnom državnom odvjetništvu)
>
> **PRIJAVITELJ / ŽRTVA:** [ime i prezime], OIB [broj], [adresa prebivališta], [e-pošta, telefon za kontakt – po mogućnosti s drugog, neugroženog uređaja]  
> **PUNOMOĆNIK:** [odvjetnik, adresa] (ako postoji; prilaže se punomoć)  
> **PRIJAVLJENI:** NN počinitelj (nepoznata osoba ili osobe)
>
> ## KAZNENA PRIJAVA I PRIJEDLOG ZA PROGON  
> zbog osnovane sumnje na počinjenje kaznenih djela iz čl. 266. (neovlašteni pristup), čl. 269. (neovlašteno presretanje računalnih podataka), čl. 272. (zlouporaba naprava), čl. 142. (povreda tajnosti pisama i drugih pošiljaka), čl. 143. (neovlašteno zvučno snimanje i prisluškivanje), [čl. 144. (neovlašteno slikovno snimanje) – samo ako postoje indicije], [čl. 268. (oštećenje računalnih podataka) – ako su podaci mijenjani ili brisani] i čl. 146. (nedozvoljena uporaba osobnih podataka) Kaznenog zakona (NN 125/11 i dalje)
>
> **I. Činjenični opis**  
> 1. Korisnik/ca sam mobilnog uređaja [proizvođač, model, serijski broj/IMEI], s pozivnim brojem [broj], koji koristim od [datum].  
> 2. Dana [datum, sat, vremenska zona] [opis: primio/la sam obavijest o prijetnji od tvrtke Apple / Meta (WhatsApp) / Google; sumnjivu poruku ili poveznicu; uočio/la neobično ponašanje uređaja].  
> 3. Dana [datum] [organizacija / sudski vještak] provela je forenzičku analizu [sigurnosne kopije / podataka] uređaja i u pisanom nalazu od [datum] utvrdila [opis nalaza, npr. tragove koji odgovaraju javno objavljenim indikatorima kompromitacije za špijunski softver [naziv], s procijenjenim razdobljem zaraze od … do …].  
> 4. Nisam dao/la pristanak za instalaciju bilo kakvog programa za nadzor niti za pristup sadržaju uređaja. [Navesti koje su vrste podataka bile dostupne na uređaju: privatne i poslovne poruke, e-pošta, fotografije, lokacija, podaci trećih osoba – bez otkrivanja samog sadržaja.]  
> 5. [Ako je relevantno: obavljam novinarsku djelatnost / odvjetničku djelatnost / dužnost …, pa su na uređaju i podaci zaštićeni profesionalnom tajnom ili podaci o novinarskim izvorima (čl. 4. Uredbe (EU) 2024/1083).]  
> 6. Za kazneno djelo i mogućnost da je počinitelj [nepoznata osoba] saznao/la sam dana [datum].
>
> **II. Dokazi (prilozi)**  
> Popis u odjeljku A.5. Izvorni uređaj pohranjen je [gdje, kod koga], zapečaćen [broj plombe], i dostupan je za vještačenje. Priložen je zapisnik o lancu čuvanja dokaza sa SHA-256 sažecima.
>
> **III. Prijedlog dokaznih radnji**  
> 1. vještačenje uređaja i forenzičkih preslika po stalnom sudskom vještaku informatičke struke;  
> 2. pribavljanje podataka o prometu i lokaciji od operatora [naziv] za razdoblje [od – do], u skladu sa zakonom;  
> 3. utvrđivanje infrastrukture (domene, IP adrese) navedene u forenzičkom nalazu i, prema potrebi, međunarodna pravna pomoć i suradnja preko Europola/Eurojusta;  
> 4. zatraživanje podataka od tvrtke [Apple/Meta/Google] o obavijesti o prijetnji, u granicama koje omogućuje pravo;  
> 5. ispitivanje svjedoka [imena], ako postoje.
>
> **IV. Prijedlog za progon**  
> Za kaznena djela koja se progone po prijedlogu (čl. 142., 143., [144.] i 266. st. 1. KZ-a) ovime izrijekom podnosim prijedlog za progon (čl. 47. ZKP-a).
>
> **V. Imovinskopravni zahtjev**  
> Pridržavam pravo istaknuti imovinskopravni zahtjev u kaznenom postupku ili u posebnoj parnici.
>
> **VI. Zahtjevi**  
> Molim pisanu potvrdu o podnesenoj kaznenoj prijavi (čl. 205. st. 3. ZKP-a) te obavijest o poduzetim radnjama (čl. 206.a ZKP-a). Molim da se moji kontaktni podaci i podaci s uređaja koji se ne odnose na predmet postupka štite kao povjerljivi.
>
> Prilozi: [popis]
>
> [mjesto, datum]                [vlastoručni potpis / kvalificirani elektronički potpis]

### A.5. Popis dokaza (prilozi prijavi)

| # | Dokaz | Napomena |
|---|---|---|
| 1 | Pisani forenzički nalaz (organizacija ili vještak, datum, metodologija, korištene verzije alata i indikatora) | izvornik ili ovjerena preslika |
| 2 | Obavijest o prijetnji (Apple / Meta-WhatsApp / Google) | e-poruka izvezena kao `.eml` s punim zaglavljima + fotografija zaslona snimljena drugim uređajem |
| 3 | Snimke zaslona sumnjivih poruka, poveznica, poziva | s vidljivim datumom i vremenom; ne otvarati poveznice |
| 4 | Zapisnik o lancu čuvanja dokaza | predložak u Dijelu C, odjeljak C.8. |
| 5 | Popis forenzičkih preslika sa SHA-256 sažecima | npr. šifrirana sigurnosna kopija iOS-a, izlaz AndroidQF-a, bugreport, sysdiagnose |
| 6 | Podaci o uređaju | račun, IMEI/serijski broj, verzija operativnog sustava u trenutku akvizicije |
| 7 | Dokaz o svojstvu (npr. novinarska iskaznica, ugovor s medijem) | kad je relevantno zbog čl. 4. EMFA-e |
| 8 | Kronologija događaja | datumi, vremena (s vremenskom zonom), svjedoci |
| 9 | Punomoć odvjetniku | ako je angažiran |

### A.6. Načini podnošenja

- **Poštom**, preporučenom pošiljkom s povratnicom, na adresu nadležnog državnog odvjetništva (sačuvati potvrdu o predaji).
- **Osobno** u pisarnici državnog odvjetništva – zatražiti potvrdu primitka (prijamni štambilj na primjerku).
- **Usmeno na zapisnik** u državnom odvjetništvu ili policiji [4]; prijavitelj će biti upozoren na posljedice lažnog prijavljivanja.
- Preko **policije** ili **suda**, koji prijavu prosljeđuju nadležnom državnom odvjetniku (čl. 205. ZKP-a) [2].
- DORH, Gajeva 30a, 10000 Zagreb; tel. +385 1 4591 888; faks +385 1 4591 816 [4].

> [!WARNING]
> **Potrebna provjera odvjetnika – elektroničko podnošenje.** Na službenoj stranici DORH-a nismo pronašli opću adresu e-pošte za podnošenje kaznenih prijava. Prije slanja e-poštom ili kvalificiranim e-potpisom treba provjeriti prihvaća li nadležno državno odvjetništvo takav način i kako se dokazuje primitak. Forenzičke preslike ne slati e-poštom; predati ih na zapečaćenom nosaču uz zapisnik.

### A.7. Nakon podnošenja

- Nakon 2 mjeseca: zahtjev za obavijest o poduzetim radnjama (čl. 206.a ZKP-a).
- Nakon 6 mjeseci bez odluke: pritužba višem državnom odvjetniku (čl. 206.b ZKP-a).
- Kod odbačaja: rok od **8 dana** za preuzimanje progona (čl. 55. ZKP-a) – odmah kontaktirati odvjetnika [2].
- Paralelno: zahtjev AZOP-u ako postoje indicije da je počinitelj privatni subjekt; zahtjev Vijeću za građanski nadzor sigurnosno-obavještajnih agencija ako postoji sumnja na SOA-u ili VSOA-u (čl. 112. ZSOS-a) – vidjeti *Pravni okvir*, odjeljci 7.1. i 7.3.

---

## 2. Dio B – Tužba radi naknade štete (ZOO i čl. 82. GDPR-a)

### B.1. Pravna osnova

| Propis | Sadržaj | Primjena |
|---|---|---|
| **čl. 19. ZOO-a** | Svaka fizička i pravna osoba ima pravo na zaštitu prava osobnosti; ona uključuju pravo na „privatnost osobnog i obiteljskog života”, ugled, čast, dostojanstvo i dr. | prikriveni nadzor uređaja povređuje pravo na privatnost |
| **čl. 1045. ZOO-a** | Tko drugome prouzroči štetu, dužan ju je naknaditi ako ne dokaže da je šteta nastala bez njegove krivnje; predmnijeva se obična nepažnja | opća osnova odgovornosti za štetu |
| **čl. 1046. ZOO-a** | Šteta je umanjenje imovine (obična šteta), sprječavanje njezina povećanja (izmakla korist) i **povreda prava osobnosti (neimovinska šteta)** | povreda privatnosti je neimovinska šteta |
| **čl. 1048. ZOO-a** | Pravo zahtijevati od suda da naredi prestanak radnje kojom se povređuje pravo osobnosti i uklanjanje posljedica | zahtjev za prestanak nadzora i uništenje podataka |
| **čl. 1099. ZOO-a** | Objava presude ili ispravka na trošak štetnika | dodatni zahtjev |
| **čl. 1100. ZOO-a** | **Pravična novčana naknada** za povredu prava osobnosti ako to opravdavaju težina povrede i okolnosti; sud vodi računa o jačini i trajanju duševnih boli i straha | glavni novčani zahtjev |
| **čl. 1103. ZOO-a** | Obveza pravične novčane naknade dospijeva danom podnošenja pisanog zahtjeva ili tužbe | početak tijeka zateznih kamata |
| **čl. 230.–231. ZOO-a** | Zastara 3/5 godina; dulja ako je šteta prouzročena kaznenim djelom | rokovi |
| **čl. 82. GDPR-a** | Svaka osoba koja je pretrpjela materijalnu ili nematerijalnu štetu zbog kršenja GDPR-a ima pravo na naknadu od voditelja ili izvršitelja obrade | kad je počinitelj voditelj/izvršitelj obrade u smislu GDPR-a (npr. privatni subjekt) |
| **čl. 79. st. 2. GDPR-a** | Postupak protiv voditelja ili izvršitelja obrade može se pokrenuti pred sudom države članice u kojoj ispitanik ima uobičajeno boravište (osim protiv tijela javne vlasti koje djeluje u izvršavanju javnih ovlasti) | međunarodna nadležnost hrvatskog suda |

Izvori: ZOO, NN 35/05, 41/08, 125/11, 78/15, 29/18, 126/21, 114/22, 156/22, 155/23, 69/26 (pročišćeni tekst na snazi od 7. 7. 2026.) [5]; GDPR [7].

> [!WARNING]
> **Potrebna provjera odvjetnika – GDPR i država.** GDPR se ne primjenjuje na obradu u području nacionalne sigurnosti ni na obradu koju nadležna tijela provode radi sprječavanja i progona kaznenih djela (čl. 2. st. 2.). Protiv države (npr. zbog nezakonitog nadzora) zahtjev se u pravilu temelji na ZOO-u i pravilima o odgovornosti države za štetu koju prouzroče njezina tijela, a ne na čl. 82. GDPR-a. Pasivnu legitimaciju, osnovu odgovornosti države i dokazivanje treba procijeniti odvjetnik.

### B.2. Ključno ograničenje: nepoznati tuženik ne može se tužiti

Tužba mora sadržavati podatke koje mora imati svaki podnesak, uključujući **ime i prebivalište odnosno boravište stranaka** (čl. 186. u vezi s čl. 106. ZPP-a) [6]. Tužba protiv „NN tuženika” nije moguća. Praktični put:
1. **najprije kaznena prijava** (Dio A) – istraga može identificirati počinitelja, proizvođača ili operatera;
2. **imovinskopravni zahtjev** može se istaknuti u kaznenom postupku kad počinitelj bude poznat;
3. **parnica** nakon identifikacije, uz pozivanje na nalaze iz kaznenog postupka;
4. ako postoje indicije da je nadzor proveo državni organ: prije tužbe protiv Republike Hrvatske obvezan je **zahtjev za mirno rješenje spora** nadležnom državnom odvjetništvu (čl. 186.a ZPP-a); tužba podnesena prije odluke ili isteka roka od 3 mjeseca bit će odbačena [6].

### B.3. Nadležnost suda

- **Stvarna nadležnost:** općinski sud – općinski sudovi sude u prvom stupnju u svim sporovima koji nisu u nadležnosti trgovačkih ili drugih sudova (čl. 34. ZPP-a) [6]. Ako su obje stranke pravne osobe, treba provjeriti nadležnost trgovačkog suda.
- **Mjesna nadležnost:** sud općemjesno nadležan za tuženika (čl. 46. ZPP-a) **ili** – za izvanugovornu odgovornost za štetu – sud na čijem je području štetna radnja počinjena ili je **štetna posljedica nastupila** (čl. 52. ZPP-a) [6]; to može biti sud prema mjestu gdje se nalazio zaraženi uređaj.
- **Tuženik iz druge države članice EU-a:** Uredba (EU) br. 1215/2012 (Bruxelles I.a), čl. 7. t. 2. – sud mjesta gdje je nastupio ili bi mogao nastupiti štetni događaj [9]; za zahtjeve iz GDPR-a i čl. 79. st. 2. GDPR-a.
- **Tuženik izvan EU-a** (npr. proizvođač u Izraelu ili SAD-u): nadležnost prema Zakonu o međunarodnom privatnom pravu (NN 101/17) – uz praktične probleme dostave u inozemstvo i priznanja i ovrhe presude.

> [!WARNING]
> **Potrebna provjera odvjetnika – međunarodna nadležnost.** Točne odredbe Zakona o međunarodnom privatnom pravu i ugovore o pravnoj pomoći s državom tuženika treba provjeriti odvjetnik. U predmetu WhatsApp protiv NSO-a sporna su bila i pitanja nadležnosti i imuniteta; NSO je tvrdio da djeluje u ime država, ali je sud utvrdio odgovornost.

### B.4. Formalni elementi tužbe (ZPP)

- **čl. 106. ZPP-a** – podnesak mora biti razumljiv i sadržavati: oznaku suda; ime, prebivalište odnosno boravište stranaka, njihovih zakonskih zastupnika i punomoćnika; **OIB stranke koja podnosi podnesak**; predmet spora; sadržaj izjave i potpis podnositelja [6].
- **čl. 186. ZPP-a** – tužba mora sadržavati **određen tužbeni zahtjev** (glavna stvar i sporedna traženja), **činjenice** na kojima se zahtjev temelji, **dokaze** i druge podatke iz čl. 106.; kad tužbeni zahtjev nije novčani iznos, treba naznačiti **vrijednost predmeta spora**; pravna osnova nije obvezna i ne veže sud [6].
- **čl. 106.a ZPP-a** – podnesci se mogu podnositi elektronički (s kvalificiranim elektroničkim potpisom); **odvjetnici su dužni** podnositi podneske elektronički [6].
- **čl. 89.a ZPP-a** – punomoćnik u pravilu može biti samo odvjetnik (uz iznimke za srodnike i zaposlenike) [6].
- Sudska pristojba plaća se prema Zakonu o sudskim pristojbama; mogućnost oslobođenja ili besplatne pravne pomoći treba provjeriti.

### B.5. Predložak tužbe

> **PREDLOŽAK – prilagoditi konkretnom slučaju; nije pravni savjet**
>
> **OPĆINSKI [GRAĐANSKI] SUD U [GRAD]**  
> [adresa suda]
>
> **TUŽITELJ:** [ime i prezime], OIB [broj], [adresa prebivališta]  
> zastupan po punomoćniku [ime i prezime odvjetnika], odvjetniku u [grad], [adresa], OIB [broj]
>
> **TUŽENIK:** [ime i prezime / naziv], OIB ili matični broj [broj, ako postoji], [adresa prebivališta / sjedišta] *(tuženik mora biti poznat – vidjeti B.2.)*
>
> **radi:** naknade neimovinske i imovinske štete te prestanka povrede prava osobnosti  
> **Vrijednost predmeta spora:** [iznos] EUR
>
> ## TUŽBA
>
> **I. Činjenice**  
> 1. Tužitelj je korisnik mobilnog uređaja [model, IMEI/serijski broj], broj [broj].  
> 2. U razdoblju od [datum] do [datum] tuženik je bez znanja i pristanka tužitelja na uređaj instalirao [ili: naručio, isporučio, upravljao] program za prikriveni nadzor [naziv, ako je poznat], kojim je pristupao porukama, e-pošti, fotografijama, lokaciji [i mikrofonu/kameri] tužitelja.  
> 3. To je utvrđeno [forenzičkim nalazom od …, nalazom i mišljenjem sudskog vještaka u kaznenom predmetu br. …, pravomoćnom presudom br. … / rješenjem …].  
> 4. Zbog povrede tužitelj trpi duševne boli i strah [opis: posljedice za profesionalni rad, izvore, obitelj, zdravlje – potkrijepiti dokazima, npr. medicinskom dokumentacijom], a imao je i imovinsku štetu: [trošak forenzičke analize, zamjene uređaja, odvjetnički troškovi izvan parnice, izgubljena zarada – specificirati].  
> 5. Tužitelj je tuženiku dana [datum] uputio pisani zahtjev za naknadu štete, na koji tuženik [nije odgovorio / je odgovorio odbijanjem].
>
> **II. Pravna osnova**  
> Tuženik je povrijedio tužiteljevo pravo osobnosti na privatnost osobnog i obiteljskog života (čl. 19. ZOO-a), čime je prouzročio neimovinsku štetu (čl. 1046. ZOO-a) za koju odgovara prema čl. 1045. ZOO-a; tužitelju pripada pravična novčana naknada (čl. 1100. ZOO-a), naknada imovinske štete te pravo zahtijevati prestanak povrede i uklanjanje posljedica (čl. 1048. ZOO-a). [Ako je tuženik voditelj ili izvršitelj obrade u smislu GDPR-a: podredno i čl. 82. Uredbe (EU) 2016/679, uz čl. 5. st. 1. t. (a) i (f), čl. 6. i čl. 32.] Tuženikova radnja ostvaruje i obilježja kaznenih djela iz čl. 266., 269. i 143. KZ-a, pa se primjenjuje zastarni rok iz čl. 231. ZOO-a. (Sud nije vezan navedenom pravnom osnovom – čl. 186. ZPP-a.)
>
> Kao primjer građanskopravne odgovornosti proizvođača špijunskog softvera tužitelj upućuje na predmet *WhatsApp LLC i Meta Platforms, Inc. protiv NSO Group* (N.D. Cal., br. 4:19-cv-07123-PJH), u kojem je sud utvrdio odgovornost proizvođača Pegasusa, izrekao trajnu zabranu i 12. 11. 2025. donio konačnu presudu na 4.447.190 USD (žalba u tijeku) [10, 11, 12]. Ta presuda nije obvezujuća za hrvatske sudove, ali pokazuje da se proizvođač može smatrati izravno odgovornim neovisno o tvrdnji da alat prodaje isključivo državama.
>
> **III. Dokazi**  
> 1. forenzički nalaz [organizacija/vještak, datum]; 2. zapisnik o lancu čuvanja dokaza i popis SHA-256 sažetaka; 3. obavijest o prijetnji [pošiljatelj, datum]; 4. spis kaznenog predmeta [broj] – predlaže se pribavljanje; 5. saslušanje tužitelja kao stranke; 6. svjedoci [imena]; 7. **vještačenje po stalnom sudskom vještaku informatičke struke**; 8. vještačenje po vještaku medicinske struke (psihijatar/psiholog) o duševnim bolima i strahu, ako je potrebno; 9. računi i dokazi o imovinskoj šteti; 10. ostalo prema potrebi.
>
> **IV. Tužbeni zahtjev**  
> 1. Nalaže se tuženiku da tužitelju isplati iznos od [iznos] EUR na ime pravične novčane naknade neimovinske štete, zajedno sa zakonskom zateznom kamatom od dana podnošenja tužbe [ili: od dana podnošenja pisanog zahtjeva, čl. 1103. ZOO-a] do isplate, u roku od 15 dana.  
> 2. Nalaže se tuženiku da tužitelju isplati iznos od [iznos] EUR na ime naknade imovinske štete, sa zakonskom zateznom kamatom od [datum] do isplate, u roku od 15 dana.  
> 3. Nalaže se tuženiku da prestane s pristupom, uporabom i daljnjom obradom podataka pribavljenih s tužiteljeva uređaja te da ih uništi i o tome dostavi dokaz, u roku od 15 dana.  
> 4. [Po potrebi:] Nalaže se objava presude u [medij] na trošak tuženika (čl. 1099. ZOO-a).  
> 5. Nalaže se tuženiku da tužitelju naknadi troškove parničnog postupka sa zakonskom zateznom kamatom od dana donošenja presude do isplate, u roku od 15 dana.
>
> Prilozi: punomoć; dokazi pod I.–III.; dokaz o uplati sudske pristojbe [ili zahtjev za oslobođenje].
>
> [mjesto, datum]                [potpis punomoćnika / kvalificirani elektronički potpis]

> [!WARNING]
> **Potrebna provjera odvjetnika – visina naknade i dokazivanje.** Visina pravične novčane naknade određuje se prema težini povrede i okolnostima slučaja te jačini i trajanju duševnih boli i straha (čl. 1100. st. 1.–2. ZOO-a); odvjetnik treba provjeriti relevantnu sudsku praksu o povredi prava na privatnost. Dokazivanje uzročne veze između zaraze i konkretnog tuženika najteži je dio spora i u pravilu zahtijeva sudsko vještačenje i rezultate kaznenog postupka.

### B.6. Zašto je WhatsApp protiv NSO-a važan primjer

| Datum | Događaj |
|---|---|
| 20. 12. 2024. | djelomična presuda bez suđenja o odgovornosti NSO-a |
| 6. 5. 2025. | porota: 444.719 USD naknade štete i 167.254.000 USD kaznene odštete |
| 17. 10. 2025. | trajna zabrana ciljanja WhatsAppa; kaznena odšteta smanjena na 4.002.471 USD |
| 12. 11. 2025. | konačna presuda: 4.447.190 USD, uključujući trajnu zabranu |
| 19. 11. 2025. | žalba NSO-a (9. okrug, br. 25-7380) |
| 28. 1. 2026. | 9. okrug odbio odgodu trajne zabrane do odluke o žalbi |
| 16. 10. 2026. | okružni sud odbio zahtjev za utvrđivanje nepoštovanja suda (contempt) zbog nedostatnih dokaza |
| 5. 12. 2026. | žalba nije riješena |

Izvori: [10]–[13]. Sekundarni izvori navode i dosuđenih 15.914.095 USD odvjetničkih troškova (30. 1. 2026.); to nije provjereno u izvornom sudskom dokumentu [14]. Pravni temelj u SAD-u (Computer Fraud and Abuse Act, kalifornijsko pravo, povreda uvjeta korištenja) razlikuje se od hrvatskog; analogija vrijedi za načelo odgovornosti proizvođača, ne za iznose.

---

## 3. Dio C – Očuvanje forenzičkih dokaza radi dopuštenosti

> [!IMPORTANT]
> **Cilj je očuvati dokaze tako da ih sud može prihvatiti:** neizmijenjeni (dokazivo SHA-256 sažecima), s dokumentiranim lancem čuvanja, prikupljeni zakonito i analizirani provjerljivom metodom. Ako postoji izgled za sudski postupak, **akviziciju i analizu prepustiti stručnjaku** i sve bilježiti. Negativan rezultat analize ne dokazuje da uređaj nije bio zaražen – alati pronalaze samo poznate tragove [15].

### C.1. Prvih 24 sata – kontrolni popis

| # | Radnja | Zašto |
|---|---|---|
| 1 | **Ne resetirati** uređaj na tvorničke postavke, ne brisati poruke, aplikacije ni profile | reset briše dokaze |
| 2 | **Ne otvarati** sumnjive poveznice i privitke, ne prosljeđivati ih | može pokrenuti ili ponoviti napad i upozoriti napadača |
| 3 | Za osjetljive razgovore odmah koristiti **drugi, čisti uređaj**; o sumnji ne razgovarati preko sumnjivog uređaja | uređaj može snimati |
| 4 | Fotografirati zaslon obavijesti/poruka **drugim uređajem**; zabilježiti datum, sat i vremensku zonu | dokaz bez mijenjanja stanja uređaja |
| 5 | Otvoriti zapisnik o lancu čuvanja (C.8.) i zapisati svako rukovanje uređajem | dopuštenost dokaza |
| 6 | Kontaktirati stručnu službu (C.9.) i odvjetnika | odluke o izolaciji, ponovnom pokretanju i akviziciji |
| 7 | Uređaj držati napunjenim, na sigurnom mjestu, s poznatim kodom za otključavanje | gašenje baterije znači ponovno pokretanje |
| 8 | Ne ažurirati operativni sustav prije akvizicije, osim ako stručnjak savjetuje drukčije | ažuriranje može prebrisati tragove; nakon akvizicije ažurirati odmah |

### C.2. Izolacija i rizici ponovnog pokretanja

| Mjera | Prednost | Rizik |
|---|---|---|
| **Način rada u zrakoplovu** + isključen Wi-Fi i Bluetooth | prekida daljnje izvlačenje podataka i daljinske naredbe | prekida mrežne tragove „uživo”; neki alati mogu imati mehanizme samouklanjanja nakon dulje nedostupnosti – dokumentirati vrijeme |
| **Faradayeva vrećica** | potpuna radijska izolacija bez promjene postavki | uređaj troši bateriju tražeći signal – držati na punjaču |
| **Ponovno pokretanje / gašenje** | mnogi implantati na iOS-u nisu trajni i uklanjaju se ponovnim pokretanjem (zaštitna mjera) [16] | **gubitak tragova u radnoj memoriji i samog implantata** prije akvizicije; s druge strane ponovno pokretanje upisuje zapise (npr. iOS `Shutdown.log`) koji mogu otkriti anomalije [16, 17] |
| **Uključivanje Lockdown Modea / Advanced Protectiona** | smanjuje površinu napada | mijenja stanje uređaja – zabilježiti vrijeme; preporučljivo tek nakon početne akvizicije, osim kod akutne prijetnje |

**Preporuka:** ne ponovno pokretati i ne gasiti uređaj dok stručnjak ne odluči ili dok se ne napravi početna akvizicija (C.4.–C.5.); svaku iznimku (npr. akutna sigurnosna prijetnja) zabilježiti u zapisnik s točnim vremenom.

### C.3. Obavijesti o prijetnjama (Apple, Meta, Google)

- **Apple:** obavijest se prikazuje na zaključanom zaslonu i u Postavkama iPhonea, šalje se e-poštom (od 2026. s adrese `threat-notifications@email.apple.com`) i prikazuje kao natpis na vrhu stranice account.apple.com nakon prijave. Apple **nikada** ne traži klik na poveznicu, otvaranje datoteka, instalaciju aplikacija ili profila ni lozinku – autentičnost se provjerava prijavom na account.apple.com [18].
- **Meta/WhatsApp:** WhatsApp je 31. 1. 2025. u slučaju Paragona izravno obavijestio oko 90 korisnika da su bili meta [Peticija, izvor 16a].
- **Google:** šalje upozorenja o napadima koje podupiru vlade; u prosincu 2025. upozorio je nekoliko stotina računa povezanih s korisnicima Intellexe [19].
**Kako sačuvati:** (1) e-poruku izvesti kao `.eml` (ili „Prikaži izvornik” → spremi) s **punim zaglavljima**; (2) natpis na account.apple.com i obavijest na uređaju fotografirati drugim uređajem; (3) zabilježiti datum i vrijeme primitka; (4) izračunati SHA-256 izvezenih datoteka (C.7.); (5) ne brisati izvornu poruku iz sandučića.

### C.4. iOS – šifrirana sigurnosna kopija i dijagnostika

- **Šifrirana lokalna sigurnosna kopija** sadrži više podataka od nešifrirane i preporučuje je dokumentacija MVT-a [15b]. Načini: Finder (macOS) ili iTunes (Windows) uz uključeno „Encrypt local backup”; ili na Linuxu alat **pymobiledevice3** (`pymobiledevice3 backup2 encryption on '<lozinka>'`, zatim `pymobiledevice3 backup2 backup --full /put/do/nove/mape/`), koji dokumentacija MVT-a sada preporučuje umjesto libimobiledevicea [15c].
- **Lozinku sigurnosne kopije** zapisati i pohraniti u zapečaćenu omotnicu; bez nje se kopija ne može analizirati. Ne resetirati postavke radi zaboravljene lozinke – time se brišu tragovi [15c].
- Sigurnosnu kopiju **ne raditi u iCloud** umjesto lokalne; ne koristiti računalo za koje se sumnja da je kompromitirano.
- **sysdiagnose** (dijagnostička arhiva iOS-a koja sadrži i `Shutdown.log`) može se izraditi na uređaju i predati stručnjaku; postupak izrade prepustiti stručnjaku [16, 17].

### C.5. Android – AndroidQF, bugreport i (zastarjeli) adb backup

- **AndroidQF** (Android Quick Forensics) – alat koji dokumentacija MVT-a preporučuje za akviziciju: prikuplja Android sigurnosnu kopiju, **bugreport**, sistemske zapise i popis paketa; analiza se zatim provodi naredbom `mvt-android check-androidqf` [15d].
- **bugreport** se može izraditi i zasebno (`adb bugreport <datoteka>.zip`, uz uključeno USB otklanjanje pogrešaka) [20].
- **`adb backup` je zastario** i daje ograničen skup podataka; MVT ga može analizirati (`mvt-android check-backup`), ali je **izravna analiza preko ADB-a uklonjena iz MVT-a** [15d].
- Uključivanje razvojnih opcija i USB otklanjanja pogrešaka mijenja stanje uređaja – zabilježiti vrijeme i osobu u zapisnik; nakon akvizicije isključiti.
- Ako je uključena značajka **Intrusion Logging** (Advanced Protection), AndroidQF može prikupiti i te šifrirane zapise [15d].

### C.6. Analiza: MVT i indikatori kompromitacije (STIX)

**Mobile Verification Toolkit (MVT)** je besplatan alat otvorenog koda koji je Amnesty International Security Lab objavio u srpnju 2021. za *suglasnu* forenzičku analizu uređaja [15a]. Uspoređuje podatke s indikatorima kompromitacije u formatu **STIX2** (Amnesty, Citizen Lab i drugi) [15e, 21]:

```bash
# preuzimanje javnih indikatora (repozitorij mvt-indicators)
mvt download-iocs

# iOS: provjera (šifrirane) sigurnosne kopije uz zadane STIX2 datoteke
mvt-ios check-backup --iocs pegasus.stix2 --output /analiza/ios_rezultat /put/do/kopije/<UDID>

# Android: provjera akvizicije AndroidQF-a
mvt-android check-androidqf --iocs predator.stix2 --output /analiza/android_rezultat /put/do/androidqf_izlaza

# naknadna ponovna provjera izvučenih podataka novim indikatorima
mvt-ios check-iocs --iocs novi.stix2 /analiza/ios_rezultat
```

- Analizu provoditi **samo na radnoj preslici**, nikada na izvorniku.
- Postaviti `MVT_NETWORK_ACCESS_ALLOWED=false` kako MVT ne bi slao HTTP zahtjeve za razrješavanje skraćenih poveznica (time se izbjegava kontakt s infrastrukturom napadača) [15e].
- Zabilježiti **verziju MVT-a i datum/verziju indikatora** – rezultat se mora moći ponoviti.
- Repozitorij Amnesty International `AmnestyTech/investigations` sadrži STIX2 indikatore za Pegasus, Predator (Cytrox) i druge kampanje [15e, 21].

### C.7. SHA-256 sažeci

Odmah nakon svake akvizicije izračunati sažetak svake datoteke i zapisati ga u zapisnik:

```bash
# Linux
sha256sum datoteka.zip > datoteka.zip.sha256
find /put/do/kopije -type f -print0 | sort -z | xargs -0 sha256sum > manifest.sha256
sha256sum -c manifest.sha256          # provjera prije svake analize
# macOS
shasum -a 256 datoteka.zip
# Windows (PowerShell / cmd)
Get-FileHash .\datoteka.zip -Algorithm SHA256
certutil -hashfile datoteka.zip SHA256
```

- Izvornik pohraniti na **nosač samo za čitanje** ili jednokratno zapisiv medij (npr. BD-R) i u šifriranu arhivu; izraditi **dvije** neovisne preslike.
- `manifest.sha256` potpisati (npr. kvalificiranim e-potpisom) ili ispisati i vlastoručno potpisati s datumom.

### C.8. Predložak zapisnika o lancu čuvanja dokaza

**Podaci o dokazu**

| Polje | Unos |
|---|---|
| Oznaka dokaza | [npr. D-001] |
| Opis | [mobilni uređaj / sigurnosna kopija / izvoz e-poruke] |
| Proizvođač, model, boja | |
| IMEI / serijski broj | |
| Broj telefona / SIM (ICCID) | |
| Verzija OS-a u trenutku zaprimanja | |
| Stanje pri zaprimanju | [uključen/isključen; način rada u zrakoplovu; baterija %; zaključan] |
| Vlasnik / korisnik | |
| Broj plombe / vrećice | |

**Dnevnik rukovanja**

| # | Datum i vrijeme (sa zonom, npr. CET) | Radnja (zaprimanje, izolacija, akvizicija, izračun sažetka, predaja, analiza, pohrana) | Predao (ime, uloga, potpis) | Preuzeo (ime, uloga, potpis) | Mjesto | SHA-256 (za datoteke) | Napomena |
|---|---|---|---|---|---|---|---|
| 1 | | | | | | | |
| 2 | | | | | | | |
| 3 | | | | | | | |

**Popis forenzičkih preslika**

| Oznaka | Naziv datoteke | Veličina (bajtovi) | SHA-256 | Alat i verzija | Izradio | Datum i vrijeme | Nosač / lokacija |
|---|---|---|---|---|---|---|---|
| D-001-A | | | | | | | |

Izjava: *„Potvrđujem da su gore navedeni podaci točni te da dokaz u razdoblju u kojem je bio kod mene nije mijenjan.”* – [ime, potpis, datum]

### C.9. Kome se obratiti

| Organizacija | Što nudi | Kontakt |
|---|---|---|
| **Access Now – Digital Security Helpline** | besplatna pomoć 0–24 za civilno društvo, novinare i aktiviste; Apple je izričito preporučuje primateljima obavijesti o prijetnji | help@accessnow.org; https://www.accessnow.org/help/ [18, 22] |
| **Amnesty International Security Lab** | forenzička analiza za branitelje ljudskih prava, novinare i civilno društvo | https://securitylab.amnesty.org (odjeljak „Get Help”) [23] |
| **Citizen Lab** (Sveučilište u Torontu) | istraživanje slučajeva ciljanog nadzora civilnog društva | https://citizenlab.ca [24] |
| **Nacionalni CERT (CARNET)** | nacionalno tijelo za računalnu sigurnost; materijali na hrvatskom (npr. dokument o Pegasusu, 2022.) | https://www.cert.hr [25] |

Nalazi tih organizacija stručni su dokazi koje sud ocjenjuje slobodno; nisu nalaz sudskog vještaka.

### C.10. Sudski vještak

- U **kaznenom postupku** vještačenje određuje državni odvjetnik ili sud; u prijavi treba predložiti vještačenje i ponuditi izvorni uređaj i preslike (A.4., t. III.).
- U **parnici** stranka predlaže vještačenje, a sud imenuje vještaka; privatno naručeni nalaz u pravilu ne zamjenjuje sudsko vještačenje.
- **Stalni sudski vještaci** informatičke i računarske struke navedeni su na jedinstvenom popisu koji vodi Ministarstvo pravosuđa, uprave i digitalne transformacije i objavljuje na e-Oglasnoj ploči sudova; uvjete i postupak uređuje Pravilnik o stalnim sudskim vještacima (NN 38/14 i izmjene) [26].
- Vještaku dostaviti: zapisnik o lancu čuvanja, manifest SHA-256, lozinku šifrirane kopije (zapečaćeno), raniji forenzički nalaz i popis korištenih alata i indikatora.

> [!WARNING]
> **Potrebna provjera odvjetnika – zakonitost i podaci trećih osoba.** Forenzička preslika sadrži i podatke trećih osoba (dopisivanje, fotografije) te eventualno podatke zaštićene profesionalnom tajnom. Prije predaje dokaza trebalo bi s odvjetnikom procijeniti opseg predaje, zaštitu tajnosti i rizik da se dokaz pribavljen protivno pravilima osporava. Ne pristupati tuđim uređajima ili računima radi „prikupljanja dokaza” – to može biti kazneno djelo (čl. 266. KZ-a).

### C.11. Što ne činiti

- ne javno objavljivati indikatore, snimke ili nalaze prije savjetovanja (upozorava napadača i može ugroziti istragu);
- ne suočavati osumnjičene osobe;
- ne instalirati nasumične „antispyware” aplikacije prije akvizicije;
- ne slati uređaj poštom bez zapisnika i plombe;
- ne analizirati izvornik – samo preslike.

---

## 4. Ispravci i stanje provjere

| Navod iz zadatka | Utvrđeno (5. 12. 2026.) |
|---|---|
| „čl. 143.–144. KZ-a – povreda tajnosti komunikacija” | Netočan naziv: čl. 143. = neovlašteno zvučno snimanje i prisluškivanje; čl. 144. = neovlašteno slikovno snimanje; čl. 142. = povreda tajnosti pisama i drugih pošiljaka [1] |
| ZOO čl. 19., 1045., 1100. | Potvrđeno; dopunjeno čl. 1046. (neimovinska šteta = povreda prava osobnosti), 1048. (prestanak povrede), 1099. (objava presude), 1103. (dospijeće) i 230.–231. (zastara) [5] |
| ZPP čl. 106., 186. | Potvrđeno (sadržaj podneska; sadržaj tužbe); dopunjeno čl. 34., 46., 52. (nadležnost), 89.a (punomoćnik), 106.a (e-podnesci) i **186.a (obvezni zahtjev za mirno rješenje prije tužbe protiv RH)** [6] |
| USKOK kao adresat | Samo za djela iz čl. 21. ZUSKOK-a (organizirani kriminal, korupcija, čl. 291. za određene službene osobe); za računalna djela u pravilu nadležno općinsko DO [3] |
| „adb backup” | Zastario i ograničen; MVT je uklonio izravnu analizu preko ADB-a; preporučuje se AndroidQF (koji uključuje bugreport i backup) [15d] |
| iOS kopija | MVT sada preporučuje pymobiledevice3 umjesto libimobiledevicea; šifrirana kopija sadrži više podataka [15b, 15c] |
| WhatsApp protiv NSO-a | Potvrđeno: konačna presuda 4.447.190 USD (12. 11. 2025.), smanjenje kaznene odštete i trajna zabrana (17. 10. 2025.), žalba u tijeku [10–13] |
| Slučajevi u Hrvatskoj | Nema javno potvrđene zaraze (stanje 5. 12. 2026.) |

---

## 5. Izvori

Svi mrežni izvori pregledani su između 30. 11. i 5. 12. 2026., osim ako je navedeno drukčije.

1. Kazneni zakon, NN 125/11, 144/12, 56/15, 61/15, 101/17, 118/18, 126/19, 84/21, 114/22, 114/23, 36/24, 136/25 (pročišćeni tekst na snazi od 13. 11. 2025.); čl. 9., 81., 142.–146., 266.–273. provjereni 5. 12. 2026. https://www.zakon.hr/z/98/kazneni-zakon
2. Zakon o kaznenom postupku, NN 152/08 … 13/26; čl. 47., 55., 204.–206.b (provjereno 30. 11. 2026. u *Pravnom okviru*). https://www.zakon.hr/z/174/zakon-o-kaznenom-postupku
3. Zakon o Uredu za suzbijanje korupcije i organiziranog kriminaliteta, NN 76/09, 116/10, 145/10, 57/11, 136/12, 148/13, 70/17, 136/25 (na snazi od 13. 11. 2025.), čl. 21. https://www.zakon.hr/z/166/zakon-o-uredu-za-suzbijanje-korupcije-i-organiziranog-kriminaliteta ; USKOK, „Nadležnost”. https://uskok.hr/hr/nadleznost
4. Državno odvjetništvo Republike Hrvatske, „Kaznena prijava” (sadržaj prijave, upozorenje o lažnom prijavljivanju, adresa, telefon, faks), pregledano 5. 12. 2026. https://dorh.hr/hr/kaznena-prijava
5. Zakon o obveznim odnosima, NN 35/05, 41/08, 125/11, 78/15, 29/18, 126/21, 114/22, 156/22, 155/23, 69/26 (pročišćeni tekst na snazi od 7. 7. 2026.); čl. 19., 230., 231., 1045., 1046., 1048., 1099., 1100., 1103. provjereni 5. 12. 2026. https://www.zakon.hr/z/75/zakon-o-obveznim-odnosima
6. Zakon o parničnom postupku, NN 53/91 … 155/23, 146/25 (pročišćeni tekst na snazi od 11. 12. 2025.); čl. 34., 46., 52., 89.a, 106., 106.a, 186., 186.a provjereni 5. 12. 2026. https://www.zakon.hr/z/134/zakon-o-parnicnom-postupku
7. Uredba (EU) 2016/679 (GDPR), čl. 2., 5., 6., 32., 79., 82., SL L 119, 4. 5. 2016. https://eur-lex.europa.eu/eli/reg/2016/679/oj
8. Zakon o provedbi Opće uredbe o zaštiti podataka, NN 42/18. https://narodne-novine.nn.hr/clanci/sluzbeni/full/2018_05_42_805.html
9. Uredba (EU) br. 1215/2012 o nadležnosti, priznavanju i izvršenju sudskih odluka u građanskim i trgovačkim stvarima (preinaka), SL L 351, 20. 12. 2012. https://eur-lex.europa.eu/eli/reg/2012/1215/oj
10. WhatsApp LLC i Meta Platforms, Inc. protiv NSO Group Technologies Ltd. i Q Cyber Technologies Ltd., br. 4:19-cv-07123-PJH (N.D. Cal.), Final Judgment, dok. 810, 12. 11. 2025. https://cases.justia.com/federal/district-courts/california/candce/4%3A2019cv07123/350613/810/0.pdf
11. Žalbeni sud SAD-a za deveti okrug, br. 25-7380 (spis). https://www.courtlistener.com/docket/72225369/whatsapp-et-al-v-nso-group-technologies-limited-et-al/ ; Knight First Amendment Institute, „WhatsApp v. NSO Group”, pregledano 5. 12. 2026. https://knightcolumbia.org/litigation/whatsapp-v-nso-group
12. Reuters, „US court orders spyware company NSO to stop targeting WhatsApp, reduces damages”, 18. 10. 2025. https://www.reuters.com/sustainability/society-equity/us-court-orders-spyware-company-nso-stop-targeting-whatsapp-reduces-damages-2025-10-18/
13. WhatsApp protiv NSO Group, Order Denying Motion for Contempt, dok. 884, 16. 10. 2026. https://storage.courtlistener.com/recap/gov.uscourts.cand.350613/gov.uscourts.cand.350613.884.0.pdf
14. Triple Frontiers, „WhatsApp v NSO: Pegasus verdict, injunction and appeal” (stanje 18. 11. 2026.; sekundarni izvor). https://www.triplefrontiers.com/crime/nso-whatsapp-pegasus-verdict/
15. Mobile Verification Toolkit – dokumentacija: (a) početna stranica https://docs.mvt.re/en/latest/ ; (b) „Backup with iTunes app” https://docs.mvt.re/en/latest/ios/backup/itunes/ ; (c) „Backup with pymobiledevice3” https://docs.mvt.re/en/latest/ios/backup/pymobiledevice3/ ; (d) „Methodology for Android forensic” (AndroidQF; uklonjena analiza preko ADB-a) https://docs.mvt.re/en/latest/android/methodology/ ; (e) „Indicators of Compromise (IOCs)” https://docs.mvt.re/en/latest/iocs/ – sve pregledano 5. 12. 2026.
16. *Komercijalni spyware 2026* (tehničko-forenzičko izvješće, stanje 30. 11. 2026.), poglavlja 8. i 10.; Amnesty International, „Forensic Methodology Report: How to catch NSO Group’s Pegasus”, 18. 7. 2021. https://www.amnesty.org/en/latest/research/2021/07/forensic-methodology-report-how-to-catch-nso-groups-pegasus/
17. Kaspersky / Securelist, „Detecting iOS malware via Shutdown.log file” (iShutdown), siječanj 2024. https://securelist.com/shutdown-log-lightweight-ios-malware-detection-method/111734/
18. Apple Support, „About Apple threat notifications and protecting against mercenary spyware” (objavljeno 13. 8. 2026.), pregledano 5. 12. 2026. https://support.apple.com/en-us/102174
19. Google Threat Intelligence Group, „Sanctioned but Still Spying: Intellexa’s Prolific Zero-Day Exploits Continue”, 3. 12. 2025. https://cloud.google.com/blog/topics/threat-intelligence/intellexa-zero-day-exploits-continue
20. Android Developers, „Capture and read bug reports”. https://developer.android.com/studio/debug/bug-report
21. Amnesty International, repozitorij „investigations” (STIX2 indikatori). https://github.com/AmnestyTech/investigations ; MVT, repozitorij „mvt-indicators”. https://github.com/mvt-project/mvt-indicators
22. Access Now, „Digital Security Helpline”. https://www.accessnow.org/help/
23. Amnesty International Security Lab. https://securitylab.amnesty.org
24. Citizen Lab, Sveučilište u Torontu. https://citizenlab.ca
25. Nacionalni CERT (CARNET), „Pegasus” (CERT.hr-PUBDOC-2022-3-407), ožujak 2022. https://www.cert.hr/wp-content/uploads/2022/03/Pegasus.pdf
26. e-Oglasna ploča sudova, „Stalni sudski vještaci”. https://e-oglasna.pravosudje.hr/sudski-vjestaci ; Sudovi RH, „Popis stalnih sudskih vještaka i stalnih sudskih procjenitelja”. https://sudovi.hr/hr/tsst/o-sudovima/popis-stalnih-sudskih-vjestaka-i-stalnih-sudskih-procjenitelja ; Pravilnik o stalnim sudskim vještacima, NN 38/14. https://narodne-novine.nn.hr/clanci/sluzbeni/2014_03_38_677.html

---
*Nije pravni savjet — potrebna provjera odvjetnika.*
