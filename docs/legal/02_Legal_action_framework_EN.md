# Legal Action Framework: Criminal Complaint, Damages Claim and Forensic Evidence Preservation in Suspected Mercenary Spyware Cases

*(Croatian title: Okvir pravnih radnji)*

**Version 1.0 · law and facts as of 5 December 2026**
Language: English (Croatian version: `02_Okvir_pravnih_radnji_HR.md`). The templates are intended to be filed in Croatian; the English text is a working translation.

> [!CAUTION]
> **NOT LEGAL ADVICE — REVIEW BY A LAWYER REQUIRED ("Nije pravni savjet — potrebna provjera odvjetnika").**
> This document contains model templates and general information. It does not replace advice from a lawyer and does not create a lawyer–client relationship. Before filing anything, the legal qualification, jurisdiction, deadlines and evidence must be checked with a lawyer admitted in Croatia. Points where the legal assessment is uncertain are marked **"Lawyer review required"**. The document contains no instructions for attacking devices or for building or using spyware.

It is consistent with *Pravni okvir za zabranu komercijalnog spywarea u Republici Hrvatskoj* (legal framework, status 30 Nov 2026, which also contains templates for a complaint to the data protection authority AZOP and a letter to MPs) and *Komercijalni spyware 2026* (technical-forensic report). As of 5 Dec 2026 there is no publicly confirmed case of a mercenary spyware infection in Croatia; the templates are prepared in case one occurs.

---

## Contents

0. Order of steps and deadlines
1. Part A – Criminal complaint against an unknown perpetrator
2. Part B – Civil action for damages (Obligations Act and Art. 82 GDPR)
3. Part C – Forensic evidence preservation for admissibility
4. Corrections and verification status
5. Sources

---

## 0. Order of steps and deadlines

**Recommended sequence:** (1) preserve evidence (Part C) → (2) consult a lawyer → (3) criminal complaint and request for prosecution (Part A) → (4) where appropriate, a complaint to AZOP (private perpetrator) or to the Council for Civilian Oversight of Security and Intelligence Agencies (suspected SOA/VSOA involvement) – templates in the *Legal framework* → (5) civil action once the defendant is known (Part B).

| Deadline | Length | Provision |
|---|---|---|
| Request for prosecution for offences under Arts 142, 143, 144 and 266(1) Criminal Code (KZ) | **3 months** from the day the entitled person learned of the offence and the perpetrator; a victim's criminal complaint also counts as a request for prosecution | Art. 47 Criminal Procedure Act (ZKP) [2] |
| Information on actions taken | may be requested **2 months** after filing | Art. 206.a ZKP [2] |
| Complaint to the higher State Attorney | if no decision within **6 months** of registration | Art. 206.b ZKP [2] |
| Taking over prosecution after dismissal | **8 days** from receipt of notice | Art. 55 ZKP [2] |
| Limitation of damages claims | **3 years** from learning of the damage and the tortfeasor; at the latest **5 years** from occurrence; longer if caused by a criminal offence with a longer limitation period for prosecution | Arts 230 and 231 Obligations Act (ZOO) [5] |
| Request for amicable settlement before suing the Republic of Croatia | action only after a decision or after **3 months**; filing the request suspends limitation | Art. 186.a Civil Procedure Act (ZPP) [6] |
| Constitutional complaint / ECtHR application | 30 days from receipt of decision / 4 months from final domestic decision | Art. 64 Constitutional Act on the Constitutional Court; Protocol No. 15 ECHR (see *Legal framework*) |

---

## 1. Part A – Criminal complaint against an unknown perpetrator (kaznena prijava protiv NN počinitelja)

### A.1 Where to file

- **Competent State Attorney's Office** – as a rule the municipal State Attorney's Office (općinsko državno odvjetništvo) for the place of commission. Under Art. 9 KZ an offence is also committed where its consequence occurred in whole or in part, so the place where the infected device was located is relevant [1].
- The complaint may also be filed with the **police** or a **court**, which forward it to the competent State Attorney (Art. 205 ZKP) [2]. Where jurisdiction is unclear, it may be sent to the State Attorney's Office of the Republic of Croatia (DORH, Gajeva 30a, 10000 Zagreb) for forwarding [4].
- **USKOK** (Office for the Suppression of Corruption and Organised Crime) has jurisdiction only for offences listed in Art. 21 of the USKOK Act (NN 76/09 … 136/25), including: criminal association and offences committed within it (Arts 328–329 KZ); offences connected with a criminal association punishable by more than three years' imprisonment committed in two or more states; and abuse of position and authority (Art. 291 KZ) committed by an official listed in Art. 87(3) KZ [3]. For "ordinary" computer offences USKOK is as a rule **not** competent.

> [!WARNING]
> **Lawyer review required – jurisdiction.** Subject-matter and territorial jurisdiction (municipal/county State Attorney, USKOK) depend on the legal qualification, the prescribed penalty and indications of organised crime or involvement of officials. A misdirected complaint is forwarded, but time is lost. If a member of a security service is suspected, classified-information rules must also be assessed.

### A.2 Contents of the complaint

The ZKP does not prescribe a form. According to DORH guidance a complaint should contain [4]:
1. details of the perpetrator if known – for an unknown perpetrator: "NN počinitelj" (unknown perpetrator);
2. as detailed a description of events as possible, including **place and time** and other circumstances;
3. the name and article of the offence (optional; the qualification does not bind the State Attorney);
4. evidence and facts showing the complaint is well-founded (witnesses, documents, reports);
5. details of the injured person;
6. details of the complainant.
Recommended additions: an express **request for prosecution**, proposed investigative steps, reservation of the property claim, and a request for written confirmation of filing (Art. 205(3) ZKP).

> [!NOTE]
> DORH warns of the offence of false reporting of a criminal offence (Art. 304 KZ) [4]. State only facts known to the complainant or shown by evidence, and clearly separate what is established from what is suspected.

### A.3 Offences to consider

| KZ Article | Offence (Croatian title – translation) | Penalty (basic form) | Prosecution |
|---|---|---|---|
| 142 | *Povreda tajnosti pisama i drugih pošiljaka* – violation of the secrecy of letters and other consignments | up to 1 year (para 1); up to 3 years if by an official | on request (po prijedlogu) |
| 143 | *Neovlašteno zvučno snimanje i prisluškivanje* – unauthorised audio recording and eavesdropping | up to 3 years; 6 months–5 years if by an official | on request |
| 144 | *Neovlašteno slikovno snimanje* – unauthorised visual recording (person in a dwelling or space specially protected from view) | up to 1 year; up to 3 years if by an official | on request (para 1) |
| 146 | *Nedozvoljena uporaba osobnih podataka* – unlawful use of personal data | up to 1 year; aggravated forms up to 3 years | ex officio |
| 266 | *Neovlašteni pristup* – unauthorised access | up to 2 years; up to 3 years for state systems etc.; attempt punishable | para 1 on request |
| 268 | *Oštećenje računalnih podataka* – damaging computer data | up to 3 years | ex officio |
| 269 | *Neovlašteno presretanje računalnih podataka* – unauthorised interception of computer data | up to 3 years; attempt punishable | ex officio |
| 272 | *Zlouporaba naprava* – misuse of devices | up to 3 years (para 1) | ex officio |
| 273 | *Teška kaznena djela protiv računalnih sustava* – aggravated offences against computer systems | 6 months–5 years, or 1–8 years | ex officio |
| 291 | *Zlouporaba položaja i ovlasti* – abuse of position and authority | 6 months–5 years | ex officio |

Source: Criminal Code, consolidated text NN 125/11 … 136/25, checked 5 Dec 2026 [1]; penalty summary per the *Legal framework*, section 3.2.

> [!NOTE]
> **Correction of names.** Arts 143 and 144 are not called "violation of the secrecy of communications": Art. 143 is *unauthorised audio recording and eavesdropping* and Art. 144 *unauthorised visual recording*. Cite Art. 144 only where there are indications that the camera was covertly activated while the person was in a dwelling or a space protected from view.

### A.4 Criminal complaint template (English working translation – file in Croatian, see HR version)

> **TEMPLATE – adapt to the specific case; not legal advice**
>
> **MUNICIPAL STATE ATTORNEY'S OFFICE IN [CITY] [COMPETENT]**  
> [address]  
> (or: State Attorney's Office of the Republic of Croatia, Gajeva 30a, 10000 Zagreb – for forwarding to the competent office)
>
> **COMPLAINANT / VICTIM:** [full name], OIB [number], [residential address], [email, phone – preferably from a separate, uncompromised device]  
> **ATTORNEY:** [lawyer, address] (if any; power of attorney attached)  
> **REPORTED PERSON:** NN – unknown perpetrator(s)
>
> ## CRIMINAL COMPLAINT AND REQUEST FOR PROSECUTION  
> on grounds of reasonable suspicion of the offences under Art. 266 (unauthorised access), Art. 269 (unauthorised interception of computer data), Art. 272 (misuse of devices), Art. 142 (violation of the secrecy of letters and other consignments), Art. 143 (unauthorised audio recording and eavesdropping), [Art. 144 (unauthorised visual recording) – only if indicated], [Art. 268 (damaging computer data) – if data were altered or deleted] and Art. 146 (unlawful use of personal data) of the Criminal Code (NN 125/11 et seq.)
>
> **I. Facts**  
> 1. I am the user of the mobile device [make, model, serial number/IMEI], number [number], used since [date].  
> 2. On [date, time, time zone] [description: I received a threat notification from Apple / Meta (WhatsApp) / Google; a suspicious message or link; I noticed unusual device behaviour].  
> 3. On [date] [organisation / court expert] carried out a forensic analysis of [the backup / data] of the device and in a written report of [date] found [description, e.g. traces matching publicly published indicators of compromise for spyware [name], with an estimated infection period from … to …].  
> 4. I did not consent to the installation of any surveillance program or to access to the device's content. [State what categories of data were on the device: private and work messages, email, photos, location, third-party data – without disclosing content.]  
> 5. [If relevant: I work as a journalist / lawyer / hold office …, so the device also held data covered by professional secrecy or about journalistic sources (Art. 4 Regulation (EU) 2024/1083).]  
> 6. I learned of the offence and that the perpetrator is [unknown] on [date].
>
> **II. Evidence (annexes)** – see list in A.5. The original device is stored [where, with whom], sealed [seal no.], and available for expert examination. A chain-of-custody log with SHA-256 hashes is attached.
>
> **III. Proposed investigative steps**  
> 1. expert examination of the device and forensic copies by a permanent court expert in IT;  
> 2. obtaining traffic and location data from operator [name] for [period], in accordance with the law;  
> 3. identifying the infrastructure (domains, IP addresses) listed in the forensic report and, where needed, international legal assistance and cooperation via Europol/Eurojust;  
> 4. requesting information from [Apple/Meta/Google] about the threat notification, to the extent the law allows;  
> 5. hearing witnesses [names], if any.
>
> **IV. Request for prosecution** – For offences prosecuted on request (Arts 142, 143, [144] and 266(1) KZ) I hereby expressly request prosecution (Art. 47 ZKP).
>
> **V. Property claim** – I reserve the right to file a property claim in the criminal proceedings or in separate civil proceedings.
>
> **VI. Requests** – I request written confirmation of the filing of this complaint (Art. 205(3) ZKP) and information on actions taken (Art. 206.a ZKP). I ask that my contact details and device data unrelated to the case be treated as confidential.
>
> Annexes: [list]
>
> [place, date]                [handwritten signature / qualified electronic signature]

### A.5 Evidence list (annexes)

| # | Evidence | Note |
|---|---|---|
| 1 | Written forensic report (organisation or expert, date, methodology, tool and indicator versions used) | original or certified copy |
| 2 | Threat notification (Apple / Meta-WhatsApp / Google) | email exported as `.eml` with full headers + photo of the screen taken with another device |
| 3 | Screenshots of suspicious messages, links, calls | with visible date and time; do not open links |
| 4 | Chain-of-custody log | template in Part C, section C.8 |
| 5 | List of forensic copies with SHA-256 hashes | e.g. encrypted iOS backup, AndroidQF output, bugreport, sysdiagnose |
| 6 | Device details | invoice, IMEI/serial number, OS version at acquisition |
| 7 | Proof of status (e.g. press card, contract with a media outlet) | where relevant under Art. 4 EMFA |
| 8 | Chronology | dates, times (with time zone), witnesses |
| 9 | Power of attorney | if a lawyer is engaged |

### A.6 Methods of filing

- **By post**, registered with return receipt, to the competent State Attorney's Office (keep the postal receipt).
- **In person** at the registry of the State Attorney's Office – ask for an acknowledgment stamp on your copy.
- **Orally on the record** at the State Attorney's Office or police [4]; the complainant will be warned of the consequences of false reporting.
- Via the **police** or a **court**, which forward it to the competent State Attorney (Art. 205 ZKP) [2].
- DORH, Gajeva 30a, 10000 Zagreb; tel. +385 1 4591 888; fax +385 1 4591 816 [4].

> [!WARNING]
> **Lawyer review required – electronic filing.** We found no general email address for criminal complaints on DORH's official site. Before filing by email or with a qualified e-signature, check whether the competent office accepts it and how receipt is proven. Do not email forensic copies; hand them over on a sealed medium with the log.

### A.7 After filing

- After 2 months: request information on actions taken (Art. 206.a ZKP).
- After 6 months without a decision: complaint to the higher State Attorney (Art. 206.b ZKP).
- On dismissal: **8 days** to take over prosecution (Art. 55 ZKP) – contact a lawyer immediately [2].
- In parallel: complaint to AZOP if a private actor is suspected; request to the Council for Civilian Oversight of Security and Intelligence Agencies if SOA or VSOA is suspected (Art. 112 ZSOS) – see *Legal framework*, sections 7.1 and 7.3.

---

## 2. Part B – Civil action for damages (tužba radi naknade štete)

### B.1 Legal basis

| Provision | Content | Application |
|---|---|---|
| **Art. 19 ZOO** | Every natural and legal person has the right to protection of personality rights, which include "privacy of personal and family life", reputation, honour, dignity etc. | covert device surveillance violates the right to privacy |
| **Art. 1045 ZOO** | Whoever causes damage to another must compensate it unless they prove it arose without their fault; ordinary negligence is presumed | general basis of tort liability |
| **Art. 1046 ZOO** | Damage is a reduction of assets (ordinary damage), prevention of their increase (lost profit) and **violation of personality rights (non-pecuniary damage)** | violation of privacy = non-pecuniary damage |
| **Art. 1048 ZOO** | Right to ask the court to order cessation of the act violating personality rights and removal of its consequences | cessation of surveillance, destruction of data |
| **Art. 1099 ZOO** | Publication of the judgment or correction at the tortfeasor's expense | additional claim |
| **Art. 1100 ZOO** | **Just monetary compensation** for violation of personality rights if the severity and circumstances justify it; the court considers the intensity and duration of mental suffering and fear | main monetary claim |
| **Art. 1103 ZOO** | The obligation to pay just compensation falls due on the date of the written claim or the action | start of default interest |
| **Arts 230–231 ZOO** | Limitation 3/5 years; longer where caused by a criminal offence | deadlines |
| **Art. 82 GDPR** | Any person who has suffered material or non-material damage as a result of a GDPR infringement has the right to compensation from the controller or processor | where the perpetrator is a controller/processor within the GDPR (e.g. a private actor) |
| **Art. 79(2) GDPR** | Proceedings against a controller or processor may be brought before the courts of the Member State of the data subject's habitual residence (except against a public authority acting in the exercise of public powers) | international jurisdiction of Croatian courts |

Sources: ZOO, NN 35/05, 41/08, 125/11, 78/15, 29/18, 126/21, 114/22, 156/22, 155/23, 69/26 (consolidated text in force from 7 Jul 2026) [5]; GDPR [7].

> [!WARNING]
> **Lawyer review required – GDPR and the State.** The GDPR does not apply to national security or to processing by competent authorities for the prevention and prosecution of crime (Art. 2(2)). A claim against the State (e.g. for unlawful surveillance) is generally based on the ZOO and the rules on State liability for damage caused by its bodies, not on Art. 82 GDPR. Standing of the defendant, the basis of State liability and proof must be assessed by a lawyer.

### B.2 Key limitation: an unknown defendant cannot be sued

An action must contain the particulars of every submission, including the **name and domicile or residence of the parties** (Art. 186 in conjunction with Art. 106 ZPP) [6]. An action against "NN defendant" is not possible. Practical route:
1. **criminal complaint first** (Part A) – the investigation may identify the perpetrator, vendor or operator;
2. a **property claim** may be raised in the criminal proceedings once the perpetrator is known;
3. **civil action** after identification, relying on findings from the criminal case;
4. if there are indications that a State body carried out the surveillance: before suing the Republic of Croatia, a **request for amicable settlement** to the competent State Attorney's Office is mandatory (Art. 186.a ZPP); an action filed before a decision or before the 3-month period expires will be dismissed [6].

### B.3 Court jurisdiction

- **Subject-matter:** municipal court – municipal courts hear at first instance all disputes not within the jurisdiction of commercial or other courts (Art. 34 ZPP) [6]. If both parties are legal persons, check commercial-court jurisdiction.
- **Territorial:** the court of the defendant's general jurisdiction (Art. 46 ZPP) **or** – for non-contractual liability – the court where the harmful act was committed or where the **harmful consequence occurred** (Art. 52 ZPP) [6]; this can be the court for the place where the infected device was.
- **Defendant domiciled in another EU Member State:** Regulation (EU) No 1215/2012 (Brussels I bis), Art. 7(2) – courts of the place where the harmful event occurred or may occur [9]; for GDPR claims also Art. 79(2) GDPR.
- **Defendant outside the EU** (e.g. a vendor in Israel or the US): jurisdiction under the Croatian Private International Law Act (NN 101/17), with practical problems of service abroad and recognition/enforcement.

> [!WARNING]
> **Lawyer review required – international jurisdiction.** The precise provisions of the Private International Law Act and any legal-assistance treaties with the defendant's state must be checked. In WhatsApp v. NSO, jurisdiction and immunity were contested; NSO argued it acted on behalf of states, yet the court found it liable.

### B.4 Formal elements of the action (ZPP)

- **Art. 106 ZPP** – a submission must be comprehensible and contain: designation of the court; name and domicile/residence of the parties, their legal representatives and attorneys; the **OIB of the filing party**; the subject of the dispute; the content of the statement and the filer's signature [6].
- **Art. 186 ZPP** – the action must contain a **specific claim** (main claim and ancillary claims), the **facts** on which it is based, the **evidence**, and the other particulars under Art. 106; where the claim is not a sum of money, the **value of the dispute** must be stated; the legal basis is optional and does not bind the court [6].
- **Art. 106.a ZPP** – submissions may be filed electronically (with a qualified electronic signature); **lawyers must** file electronically [6].
- **Art. 89.a ZPP** – as a rule only a lawyer may act as attorney (with exceptions for relatives and employees) [6].
- Court fees are payable under the Court Fees Act; check eligibility for exemption or free legal aid.

### B.5 Template action for damages (English working translation – file in Croatian, see HR version)

> **TEMPLATE – adapt to the specific case; not legal advice**
>
> **MUNICIPAL [CIVIL] COURT IN [CITY]**  
> [court address]
>
> **PLAINTIFF:** [full name], OIB [number], [residential address], represented by attorney [name], lawyer in [city], [address], OIB [number]
>
> **DEFENDANT:** [full name / company name], OIB or registration number [if any], [address / registered office] *(the defendant must be known – see B.2)*
>
> **re:** compensation for non-pecuniary and pecuniary damage and cessation of the violation of personality rights  
> **Value of the dispute:** EUR [amount]
>
> ## STATEMENT OF CLAIM
>
> **I. Facts**  
> 1. The plaintiff uses the mobile device [model, IMEI/serial], number [number].  
> 2. Between [date] and [date] the defendant, without the plaintiff's knowledge or consent, installed [or: ordered, supplied, operated] a covert surveillance program [name, if known] on the device, through which it accessed the plaintiff's messages, email, photos, location [and microphone/camera].  
> 3. This was established by [forensic report of …, the court expert's findings in criminal case no. …, final judgment no. … / decision …].  
> 4. As a result the plaintiff suffers mental distress and fear [description: impact on professional work, sources, family, health – supported by evidence, e.g. medical records], and suffered pecuniary damage: [cost of forensic analysis, device replacement, out-of-court legal costs, lost earnings – itemise].  
> 5. On [date] the plaintiff sent the defendant a written claim for compensation, which the defendant [ignored / rejected].
>
> **II. Legal basis**  
> The defendant violated the plaintiff's personality right to privacy of personal and family life (Art. 19 ZOO), causing non-pecuniary damage (Art. 1046 ZOO) for which it is liable under Art. 1045 ZOO; the plaintiff is entitled to just monetary compensation (Art. 1100 ZOO), compensation for pecuniary damage, and cessation of the violation and removal of its consequences (Art. 1048 ZOO). [If the defendant is a GDPR controller or processor: in the alternative, Art. 82 of Regulation (EU) 2016/679, with Arts 5(1)(a) and (f), 6 and 32.] The defendant's conduct also meets the elements of offences under Arts 266, 269 and 143 KZ, so the limitation period under Art. 231 ZOO applies. (The court is not bound by the stated legal basis – Art. 186 ZPP.)
>
> As an example of civil liability of a spyware vendor, the plaintiff refers to *WhatsApp LLC and Meta Platforms, Inc. v. NSO Group* (N.D. Cal., No. 4:19-cv-07123-PJH), in which the court found the maker of Pegasus liable, issued a permanent injunction and on 12 Nov 2025 entered final judgment for USD 4,447,190 (appeal pending) [10, 11, 12]. That judgment does not bind Croatian courts but shows that a vendor can be held directly liable irrespective of its claim to sell only to states.
>
> **III. Evidence**  
> 1. forensic report [organisation/expert, date]; 2. chain-of-custody log and list of SHA-256 hashes; 3. threat notification [sender, date]; 4. criminal case file [number] – request to obtain; 5. hearing of the plaintiff as a party; 6. witnesses [names]; 7. **expert examination by a permanent court expert in IT**; 8. medical expert (psychiatrist/psychologist) on mental suffering and fear, if needed; 9. invoices and proof of pecuniary damage; 10. other as needed.
>
> **IV. Relief sought**  
> 1. The defendant is ordered to pay the plaintiff EUR [amount] as just monetary compensation for non-pecuniary damage, with statutory default interest from the date of filing [or: from the date of the written claim, Art. 1103 ZOO] until payment, within 15 days.  
> 2. The defendant is ordered to pay the plaintiff EUR [amount] as compensation for pecuniary damage, with statutory default interest from [date] until payment, within 15 days.  
> 3. The defendant is ordered to cease accessing, using and further processing data obtained from the plaintiff's device, to destroy them and provide proof thereof, within 15 days.  
> 4. [If needed:] Publication of the judgment in [outlet] at the defendant's expense is ordered (Art. 1099 ZOO).  
> 5. The defendant is ordered to reimburse the plaintiff's costs of proceedings with statutory default interest from the date of judgment until payment, within 15 days.
>
> Annexes: power of attorney; evidence under I–III; proof of payment of court fee [or request for exemption].
>
> [place, date]                [attorney's signature / qualified electronic signature]

> [!WARNING]
> **Lawyer review required – amount and proof.** The amount of just compensation depends on the severity of the violation and the circumstances, and on the intensity and duration of mental suffering and fear (Art. 1100(1)–(2) ZOO); a lawyer should check relevant case law on violations of the right to privacy. Proving the causal link between the infection and a specific defendant is the hardest part of such a case and normally requires a court-appointed expert and the results of the criminal proceedings.

### B.6 Why WhatsApp v. NSO is a relevant example

| Date | Event |
|---|---|
| 20 Dec 2024 | partial summary judgment on NSO's liability |
| 6 May 2025 | jury: USD 444,719 compensatory and USD 167,254,000 punitive damages |
| 17 Oct 2025 | permanent injunction against targeting WhatsApp; punitive damages reduced to USD 4,002,471 |
| 12 Nov 2025 | final judgment: USD 4,447,190, including the permanent injunction |
| 19 Nov 2025 | NSO appeal (9th Cir. No. 25-7380) |
| 28 Jan 2026 | 9th Circuit denied a stay of the injunction pending appeal |
| 16 Oct 2026 | district court denied a motion for contempt for insufficient evidence |
| 5 Dec 2026 | appeal undecided |

Sources: [10]–[13]. Secondary sources also report USD 15,914,095 in attorneys' fees awarded on 30 Jan 2026; not verified in the original court document [14]. The US legal basis (Computer Fraud and Abuse Act, California law, breach of terms of service) differs from Croatian law; the analogy holds for the principle of vendor liability, not for amounts.

---

## 3. Part C – Forensic evidence preservation for admissibility

> [!IMPORTANT]
> **The aim is to preserve evidence in a way a court can accept:** unaltered (provable by SHA-256 hashes), with a documented chain of custody, lawfully collected and analysed with a verifiable method. Where court proceedings are possible, **leave acquisition and analysis to an expert** and record everything. A negative result does not prove the device was not infected – tools find only known traces [15].

### C.1 First 24 hours – checklist

| # | Action | Why |
|---|---|---|
| 1 | **Do not factory-reset** the device; do not delete messages, apps or profiles | a reset destroys evidence |
| 2 | **Do not open** suspicious links or attachments, do not forward them | may trigger or repeat the attack and alert the attacker |
| 3 | Move sensitive conversations to a **separate, clean device** immediately; do not discuss the suspicion via the suspect device | the device may be recording |
| 4 | Photograph notifications/messages with **another device**; record date, time and time zone | evidence without changing device state |
| 5 | Open the chain-of-custody log (C.8) and record every handling | admissibility |
| 6 | Contact an expert service (C.9) and a lawyer | decisions on isolation, reboot and acquisition |
| 7 | Keep the device charged, in a secure place, with a known unlock code | a dead battery means a reboot |
| 8 | Do not update the OS before acquisition unless an expert advises otherwise | updates can overwrite traces; update immediately after acquisition |

### C.2 Isolation and reboot risks

| Measure | Benefit | Risk |
|---|---|---|
| **Airplane mode** + Wi-Fi and Bluetooth off | stops further exfiltration and remote commands | stops "live" network traces; some tools may self-remove after prolonged loss of contact – record the time |
| **Faraday bag** | full radio isolation without changing settings | battery drains while searching for signal – keep on a charger |
| **Reboot / power off** | many iOS implants are non-persistent and are removed by a reboot (protective measure) [16] | **loss of in-memory traces and of the implant itself** before acquisition; on the other hand, a reboot writes records (e.g. the iOS `Shutdown.log`) that may reveal anomalies [16, 17] |
| **Enabling Lockdown Mode / Advanced Protection** | reduces attack surface | changes device state – record the time; preferably after initial acquisition, unless the threat is acute |

**Recommendation:** do not reboot or power off until an expert decides or an initial acquisition (C.4–C.5) is made; record any exception (e.g. an acute security threat) in the log with the exact time.

### C.3 Threat notifications (Apple, Meta, Google)

- **Apple:** the notification appears on the iPhone Lock Screen and in Settings, is sent by email (as of 2026 from `threat-notifications@email.apple.com`) and appears as a banner at the top of account.apple.com after sign-in. Apple **never** asks users to click links, open files, install apps or profiles, or provide a password – authenticity is verified by signing in at account.apple.com [18].
- **Meta/WhatsApp:** on 31 Jan 2025, in the Paragon case, WhatsApp directly notified around 90 users that they had been targeted [Petition document, source 16a].
- **Google:** sends government-backed attack warnings; in December 2025 it warned several hundred accounts linked to Intellexa's customers [19].
**How to preserve:** (1) export the email as `.eml` (or "Show original" → save) with **full headers**; (2) photograph the account.apple.com banner and the on-device notification with another device; (3) record date and time of receipt; (4) compute SHA-256 of exported files (C.7); (5) do not delete the original message from the mailbox.

### C.4 iOS – encrypted backup and diagnostics

- An **encrypted local backup** contains more data than an unencrypted one and is recommended by the MVT documentation [15b]. Methods: Finder (macOS) or iTunes (Windows) with "Encrypt local backup" enabled; or on Linux **pymobiledevice3** (`pymobiledevice3 backup2 encryption on '<password>'`, then `pymobiledevice3 backup2 backup --full /path/to/new/folder/`), which the MVT documentation now recommends instead of libimobiledevice [15c].
- Record the **backup password** and keep it in a sealed envelope; without it the backup cannot be analysed. Do not reset settings to recover a forgotten password – this removes traces [15c].
- Do **not** use an iCloud backup instead of a local one; do not use a computer suspected of compromise.
- A **sysdiagnose** (iOS diagnostic archive that also contains `Shutdown.log`) can be generated on the device and handed to an expert; leave its generation to the expert [16, 17].

### C.5 Android – AndroidQF, bugreport and (deprecated) adb backup

- **AndroidQF** (Android Quick Forensics) – the acquisition tool recommended by the MVT documentation: it collects an Android backup, a **bugreport**, system logs and package lists; analysis is then run with `mvt-android check-androidqf` [15d].
- A **bugreport** can also be created separately (`adb bugreport <file>.zip`, with USB debugging enabled) [20].
- **`adb backup` is deprecated** and yields limited data; MVT can analyse it (`mvt-android check-backup`), but **direct ADB analysis has been removed from MVT** [15d].
- Enabling developer options and USB debugging changes device state – record the time and person in the log; disable after acquisition.
- If **Intrusion Logging** (Advanced Protection) is enabled, AndroidQF can also collect those encrypted logs [15d].

### C.6 Analysis: MVT and STIX indicators of compromise

The **Mobile Verification Toolkit (MVT)** is a free, open-source tool released by Amnesty International's Security Lab in July 2021 for *consensual* forensic analysis of devices [15a]. It compares data against **STIX2** indicators of compromise (Amnesty, Citizen Lab and others) [15e, 21]:

```bash
# download public indicators (mvt-indicators repository)
mvt download-iocs

# iOS: check an (encrypted) backup against given STIX2 files
mvt-ios check-backup --iocs pegasus.stix2 --output /analysis/ios_out /path/to/backup/<UDID>

# Android: check an AndroidQF acquisition
mvt-android check-androidqf --iocs predator.stix2 --output /analysis/android_out /path/to/androidqf_output

# later re-check of extracted data against new indicators
mvt-ios check-iocs --iocs new.stix2 /analysis/ios_out
```

- Analyse **only a working copy**, never the original.
- Set `MVT_NETWORK_ACCESS_ALLOWED=false` so MVT does not send HTTP requests to resolve shortened URLs (avoids contacting attacker infrastructure) [15e].
- Record the **MVT version and indicator date/version** – the result must be reproducible.
- Amnesty International's `AmnestyTech/investigations` repository contains STIX2 indicators for Pegasus, Predator (Cytrox) and other campaigns [15e, 21].

### C.7 SHA-256 hashes

Immediately after each acquisition, compute the hash of every file and record it in the log:

```bash
# Linux
sha256sum file.zip > file.zip.sha256
find /path/to/backup -type f -print0 | sort -z | xargs -0 sha256sum > manifest.sha256
sha256sum -c manifest.sha256          # verify before every analysis
# macOS
shasum -a 256 file.zip
# Windows (PowerShell / cmd)
Get-FileHash .\file.zip -Algorithm SHA256
certutil -hashfile file.zip SHA256
```

- Store the original on **read-only** or write-once media (e.g. BD-R) and in an encrypted archive; make **two** independent copies.
- Sign `manifest.sha256` (e.g. with a qualified e-signature) or print, sign and date it by hand.

### C.8 Chain-of-custody log template

**Evidence details**

| Field | Entry |
|---|---|
| Evidence ID | [e.g. D-001] |
| Description | [mobile device / backup / exported email] |
| Make, model, colour | |
| IMEI / serial number | |
| Phone number / SIM (ICCID) | |
| OS version at intake | |
| Condition at intake | [on/off; airplane mode; battery %; locked] |
| Owner / user | |
| Seal / bag number | |

**Handling log**

| # | Date and time (with zone, e.g. CET) | Action (intake, isolation, acquisition, hashing, transfer, analysis, storage) | Released by (name, role, signature) | Received by (name, role, signature) | Location | SHA-256 (for files) | Notes |
|---|---|---|---|---|---|---|---|
| 1 | | | | | | | |
| 2 | | | | | | | |
| 3 | | | | | | | |

**Forensic copies**

| ID | File name | Size (bytes) | SHA-256 | Tool and version | Made by | Date and time | Medium / location |
|---|---|---|---|---|---|---|---|
| D-001-A | | | | | | | |

Statement: *"I confirm that the above information is accurate and that the evidence was not altered while in my custody."* – [name, signature, date]

### C.9 Whom to contact

| Organisation | What it offers | Contact |
|---|---|---|
| **Access Now – Digital Security Helpline** | free 24/7 help for civil society, journalists and activists; Apple expressly recommends it to recipients of threat notifications | help@accessnow.org; https://www.accessnow.org/help/ [18, 22] |
| **Amnesty International Security Lab** | forensic analysis for human rights defenders, journalists and civil society | https://securitylab.amnesty.org ("Get Help") [23] |
| **Citizen Lab** (University of Toronto) | research into targeted surveillance of civil society | https://citizenlab.ca [24] |
| **Croatian National CERT (CARNET)** | national computer-security body; materials in Croatian (e.g. a document on Pegasus, 2022) | https://www.cert.hr [25] |

These organisations' findings are expert evidence that the court assesses freely; they are not a court expert's report.

### C.10 Court-appointed expert (sudski vještak)

- In **criminal proceedings** the State Attorney or court orders the expert examination; the complaint should propose it and offer the original device and copies (A.4, III).
- In **civil proceedings** the party proposes an expert examination and the court appoints the expert; a privately commissioned report generally does not replace a court-ordered one.
- **Permanent court experts** in IT and computing appear on the single list kept by the Ministry of Justice, Public Administration and Digital Transformation and published on the courts' e-Notice Board (e-Oglasna ploča sudova); conditions and procedure are governed by the Ordinance on Permanent Court Experts (NN 38/14 as amended) [26].
- Give the expert: the chain-of-custody log, the SHA-256 manifest, the encrypted-backup password (sealed), the earlier forensic report and the list of tools and indicators used.

> [!WARNING]
> **Lawyer review required – lawfulness and third-party data.** A forensic copy also contains third-party data (correspondence, photos) and possibly data covered by professional secrecy. Before handing over evidence, assess with a lawyer the scope of disclosure, protection of confidentiality and the risk that evidence obtained irregularly is challenged. Never access other people's devices or accounts to "gather evidence" – that may itself be an offence (Art. 266 KZ).

### C.11 What not to do

- do not publish indicators, screenshots or findings before taking advice (alerts the attacker and may jeopardise the investigation);
- do not confront suspects;
- do not install random "anti-spyware" apps before acquisition;
- do not post the device without a log and seal;
- do not analyse the original – only copies.

---

## 4. Corrections and verification status

| Claim in the brief | Finding (5 Dec 2026) |
|---|---|
| "KZ Arts 143–144 – violation of the secrecy of communications" | Incorrect title: Art. 143 = unauthorised audio recording and eavesdropping; Art. 144 = unauthorised visual recording; Art. 142 = violation of the secrecy of letters and other consignments [1] |
| ZOO Arts 19, 1045, 1100 | Confirmed; supplemented with Arts 1046 (non-pecuniary damage = violation of personality rights), 1048 (cessation), 1099 (publication), 1103 (due date) and 230–231 (limitation) [5] |
| ZPP Arts 106, 186 | Confirmed (contents of submissions; contents of an action); supplemented with Arts 34, 46, 52 (jurisdiction), 89.a (attorney), 106.a (e-filing) and **186.a (mandatory amicable-settlement request before suing the State)** [6] |
| USKOK as addressee | Only for offences under Art. 21 USKOK Act (organised crime, corruption, Art. 291 for certain officials); for computer offences, as a rule the municipal State Attorney [3] |
| "adb backup" | Deprecated and limited; MVT removed direct ADB analysis; AndroidQF (which includes bugreport and backup) is recommended [15d] |
| iOS backup | MVT now recommends pymobiledevice3 instead of libimobiledevice; an encrypted backup contains more data [15b, 15c] |
| WhatsApp v. NSO | Confirmed: final judgment USD 4,447,190 (12 Nov 2025), punitive damages reduced and permanent injunction (17 Oct 2025), appeal pending [10–13] |
| Cases in Croatia | No publicly confirmed infection (as of 5 Dec 2026) |

---

## 5. Sources

All online sources were consulted between 30 Nov and 5 Dec 2026 unless stated otherwise. Numbering is identical to the Croatian version.

1. Kazneni zakon (Criminal Code), NN 125/11, 144/12, 56/15, 61/15, 101/17, 118/18, 126/19, 84/21, 114/22, 114/23, 36/24, 136/25 (consolidated text in force from 13 Nov 2025); Arts 9, 81, 142–146, 266–273 checked 5 Dec 2026. https://www.zakon.hr/z/98/kazneni-zakon
2. Zakon o kaznenom postupku (Criminal Procedure Act), NN 152/08 … 13/26; Arts 47, 55, 204–206.b (checked 30 Nov 2026 in the *Legal framework*). https://www.zakon.hr/z/174/zakon-o-kaznenom-postupku
3. Act on the Office for the Suppression of Corruption and Organised Crime (ZUSKOK), NN 76/09, 116/10, 145/10, 57/11, 136/12, 148/13, 70/17, 136/25 (in force from 13 Nov 2025), Art. 21. https://www.zakon.hr/z/166/zakon-o-uredu-za-suzbijanje-korupcije-i-organiziranog-kriminaliteta ; USKOK, "Nadležnost". https://uskok.hr/hr/nadleznost
4. State Attorney's Office of the Republic of Croatia, "Kaznena prijava" (contents, false-reporting warning, address, phone, fax), consulted 5 Dec 2026. https://dorh.hr/hr/kaznena-prijava
5. Zakon o obveznim odnosima (Obligations Act), NN 35/05, 41/08, 125/11, 78/15, 29/18, 126/21, 114/22, 156/22, 155/23, 69/26 (consolidated text in force from 7 Jul 2026); Arts 19, 230, 231, 1045, 1046, 1048, 1099, 1100, 1103 checked 5 Dec 2026. https://www.zakon.hr/z/75/zakon-o-obveznim-odnosima
6. Zakon o parničnom postupku (Civil Procedure Act), NN 53/91 … 155/23, 146/25 (consolidated text in force from 11 Dec 2025); Arts 34, 46, 52, 89.a, 106, 106.a, 186, 186.a checked 5 Dec 2026. https://www.zakon.hr/z/134/zakon-o-parnicnom-postupku
7. Regulation (EU) 2016/679 (GDPR), Arts 2, 5, 6, 32, 79, 82, OJ L 119, 4 May 2016. https://eur-lex.europa.eu/eli/reg/2016/679/oj
8. GDPR Implementation Act, NN 42/18. https://narodne-novine.nn.hr/clanci/sluzbeni/full/2018_05_42_805.html
9. Regulation (EU) No 1215/2012 on jurisdiction and the recognition and enforcement of judgments in civil and commercial matters (recast), OJ L 351, 20 Dec 2012. https://eur-lex.europa.eu/eli/reg/2012/1215/oj
10. WhatsApp LLC & Meta Platforms, Inc. v. NSO Group Technologies Ltd. & Q Cyber Technologies Ltd., No. 4:19-cv-07123-PJH (N.D. Cal.), Final Judgment, Dkt. 810, 12 Nov 2025. https://cases.justia.com/federal/district-courts/california/candce/4%3A2019cv07123/350613/810/0.pdf
11. US Court of Appeals for the Ninth Circuit, No. 25-7380 (docket). https://www.courtlistener.com/docket/72225369/whatsapp-et-al-v-nso-group-technologies-limited-et-al/ ; Knight First Amendment Institute, "WhatsApp v. NSO Group", consulted 5 Dec 2026. https://knightcolumbia.org/litigation/whatsapp-v-nso-group
12. Reuters, "US court orders spyware company NSO to stop targeting WhatsApp, reduces damages", 18 Oct 2025. https://www.reuters.com/sustainability/society-equity/us-court-orders-spyware-company-nso-stop-targeting-whatsapp-reduces-damages-2025-10-18/
13. WhatsApp v. NSO Group, Order Denying Motion for Contempt, Dkt. 884, 16 Oct 2026. https://storage.courtlistener.com/recap/gov.uscourts.cand.350613/gov.uscourts.cand.350613.884.0.pdf
14. Triple Frontiers, "WhatsApp v NSO: Pegasus verdict, injunction and appeal" (status 18 Nov 2026; secondary source). https://www.triplefrontiers.com/crime/nso-whatsapp-pegasus-verdict/
15. Mobile Verification Toolkit documentation: (a) home https://docs.mvt.re/en/latest/ ; (b) "Backup with iTunes app" https://docs.mvt.re/en/latest/ios/backup/itunes/ ; (c) "Backup with pymobiledevice3" https://docs.mvt.re/en/latest/ios/backup/pymobiledevice3/ ; (d) "Methodology for Android forensic" (AndroidQF; ADB analysis removed) https://docs.mvt.re/en/latest/android/methodology/ ; (e) "Indicators of Compromise (IOCs)" https://docs.mvt.re/en/latest/iocs/ – all consulted 5 Dec 2026.
16. *Komercijalni spyware 2026* (technical-forensic report, status 30 Nov 2026), chapters 8 and 10; Amnesty International, "Forensic Methodology Report: How to catch NSO Group's Pegasus", 18 Jul 2021. https://www.amnesty.org/en/latest/research/2021/07/forensic-methodology-report-how-to-catch-nso-groups-pegasus/
17. Kaspersky / Securelist, "Detecting iOS malware via Shutdown.log file" (iShutdown), January 2024. https://securelist.com/shutdown-log-lightweight-ios-malware-detection-method/111734/
18. Apple Support, "About Apple threat notifications and protecting against mercenary spyware" (published 13 Aug 2026), consulted 5 Dec 2026. https://support.apple.com/en-us/102174
19. Google Threat Intelligence Group, "Sanctioned but Still Spying: Intellexa's Prolific Zero-Day Exploits Continue", 3 Dec 2025. https://cloud.google.com/blog/topics/threat-intelligence/intellexa-zero-day-exploits-continue
20. Android Developers, "Capture and read bug reports". https://developer.android.com/studio/debug/bug-report
21. Amnesty International, "investigations" repository (STIX2 indicators). https://github.com/AmnestyTech/investigations ; MVT, "mvt-indicators" repository. https://github.com/mvt-project/mvt-indicators
22. Access Now, "Digital Security Helpline". https://www.accessnow.org/help/
23. Amnesty International Security Lab. https://securitylab.amnesty.org
24. Citizen Lab, University of Toronto. https://citizenlab.ca
25. Croatian National CERT (CARNET), "Pegasus" (CERT.hr-PUBDOC-2022-3-407), March 2022. https://www.cert.hr/wp-content/uploads/2022/03/Pegasus.pdf
26. Courts' e-Notice Board, "Stalni sudski vještaci". https://e-oglasna.pravosudje.hr/sudski-vjestaci ; Croatian courts, "Popis stalnih sudskih vještaka i stalnih sudskih procjenitelja". https://sudovi.hr/hr/tsst/o-sudovima/popis-stalnih-sudskih-vjestaka-i-stalnih-sudskih-procjenitelja ; Ordinance on Permanent Court Experts, NN 38/14. https://narodne-novine.nn.hr/clanci/sluzbeni/2014_03_38_677.html

---
*Not legal advice — review by a Croatian lawyer required.*
