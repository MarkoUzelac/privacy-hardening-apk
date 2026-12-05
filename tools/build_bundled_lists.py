#!/usr/bin/env python3
"""Regenerates the offline blocklists bundled in app/src/main/assets/.

Sources (all public):
  * Citizen Lab Report 195 "Exposing AdFection" (15 Oct 2026) - domains named in the report,
    hand-verified against the report text (see SPYWARE_REPORT195 below).
  * mvt-project/mvt-indicators index -> every referenced STIX2 bundle (Amnesty Tech, Citizen Lab,
    Google TAG, Lookout, ...): domain-name and app:id indicators.
  * AmnestyTech/investigations domains.txt for NSO (2021) and Cytrox (2021).
  * Exodus Privacy tracker network signatures (simple domains only), ODbL 1.0.
  * EasyPrivacy pure domain rules ("||domain^"), GPLv3 / CC BY-SA 3.0.

Usage: python3 tools/build_bundled_lists.py   (needs internet)
"""
import json, re, sys, urllib.request, datetime, os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
UA = {"User-Agent": "privacy-hardening-apk build script"}

# Domains named in Citizen Lab Report 195 (AdFection), 15 Oct 2026. Each one was checked against
# the report text on 5 Dec 2026; the role is the report's own description.
SPYWARE_REPORT195 = {
    "discover-tech.io": "Discover-Tech Ltd website / DSP privacy policy domain",
    "mtrtb.com": "Discover-Tech DSP provider domain (Google providers.csv ID 3036); noas/infinoas/ppv2/tracker subdomains served ad tags",
    "mydsp.io": "Discover-Tech DSP provider domain (Google providers.csv ID 3036)",
    "controlium.net": "Controlium platform (logger.controlium.net event tracking)",
    "powerium.net": "Controlium platform mirror (noas/imp/logger subdomains)",
    "adtimizer.co": "dtech.adtimizer.co getAd loader / impression logger (Adtimizer Ltd)",
    "myweb3id.io": "events.myweb3id.io getAd loader",
    "fearevolve.com": "Candiru C&C, Fingerprint C1, hard-coded in sample 255869de...",
    "jobmarcher.com": "Candiru C&C, Fingerprint C1, hard-coded in sample 255869de...",
    "insightenterprisells.com": "Candiru C&C, Fingerprint C1",
    "plasticbells.com": "Candiru C&C, Fingerprint C1",
}

# Exact domains that must never be blocked as a whole (only their tracking subdomains may be).
# Mirrors DomainMatcher.PROTECTED in the app.
PROTECTED = {l.strip() for l in open(os.path.join(ROOT, "app", "src", "main", "assets", "protected_domains.txt")) if l.strip() and not l.startswith("#")}

LABEL = re.compile(r"^[a-z0-9_]([a-z0-9_-]{0,61}[a-z0-9_])?$")
IP = re.compile(r"^\d{1,3}(\.\d{1,3}){3}$")

def norm(d):
    d = d.strip().lower().replace("[.]", ".").lstrip("*.").rstrip(".")
    if len(d) < 3 or "." not in d or IP.match(d) or ":" in d:
        return None
    return d if all(LABEL.match(l) for l in d.split(".")) else None

def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=60) as r:
        return r.read().decode("utf-8", "replace")

def stix(text):
    doms = {norm(m) for m in re.findall(r"domain-name:value\s*=\s*'([^']+)'", text)}
    pk = set(re.findall(r"app:id\s*=\s*'([^']+)'", text))
    return {d for d in doms if d}, pk

def main():
    today = datetime.date.today().isoformat()
    out = {}  # domain -> source tag
    pkgs = {}
    for d, why in SPYWARE_REPORT195.items():
        out[d] = "citizenlab-195"
    idx = get("https://raw.githubusercontent.com/mvt-project/mvt-indicators/main/indicators.yaml")
    cur = {}
    for line in idx.splitlines():
        s = line.strip()
        for k in ("owner", "repo", "branch", "path"):
            if s.startswith(k + ":"):
                cur[k] = s.split(":", 1)[1].strip()
        if s.startswith("path:") and all(k in cur for k in ("owner", "repo", "branch")):
            url = "https://raw.githubusercontent.com/{owner}/{repo}/{branch}/{path}".format(**cur)
            try:
                d, p = stix(get(url))
                tag = "mvt:" + cur["path"].split("/")[-1]
                for x in d: out.setdefault(x, tag)
                for x in p: pkgs.setdefault(x, tag)
                print("ok", url, len(d), len(p))
            except Exception as e:
                print("FAIL", url, e, file=sys.stderr)
            cur = {}
    for name, url in [("amnesty:2021-07-18_nso", "https://raw.githubusercontent.com/AmnestyTech/investigations/master/2021-07-18_nso/domains.txt"),
                      ("amnesty:2021-12-16_cytrox", "https://raw.githubusercontent.com/AmnestyTech/investigations/master/2021-12-16_cytrox/domains.txt")]:
        for l in get(url).splitlines():
            d = norm(l.split("#")[0])
            if d: out.setdefault(d, name)
    for l in get("https://raw.githubusercontent.com/AmnestyTech/investigations/master/2024-12-16_serbia_novispy/package_names.txt").splitlines():
        if l.strip(): pkgs.setdefault(l.strip(), "amnesty:2024-12-16_serbia_novispy")

    with open(os.path.join(ASSETS, "blocklists", "spyware_ioc_bundled.txt"), "w") as f:
        f.write(f"# Mercenary spyware IOC domains bundled for offline use. Generated {today} by tools/build_bundled_lists.py\n")
        f.write("# Sources: Citizen Lab Report 195 (AdFection, 2026-10-15); mvt-project/mvt-indicators STIX2 index; AmnestyTech/investigations.\n")
        f.write("# Format: domain  # source. A DNS hit is NOT proof of infection.\n")
        for d in sorted(set(out) - PROTECTED):
            f.write(f"{d}  # {out[d]}\n")
    with open(os.path.join(ASSETS, "blocklists", "spyware_packages.txt"), "w") as f:
        f.write(f"# Android package names published as spyware/stalkerware IOCs. Generated {today}.\n")
        for p in sorted(pkgs):
            f.write(f"{p}  # {pkgs[p]}\n")

    # Trackers: Exodus network signatures (simple alternatives only) + EasyPrivacy pure domain rules.
    ex = json.loads(get("https://reports.exodus-privacy.eu.org/api/trackers"))["trackers"]
    trk = set()
    for t in ex.values():
        for alt in (t.get("network_signature") or "").split("|"):
            a = alt.replace("\\.", ".").replace("\\-", "-").strip()
            if re.fullmatch(r"[a-z0-9.-]+\.[a-z]{2,}", a):
                d = norm(a)
                if d: trk.add(d)
    ep = get("https://easylist.to/easylist/easyprivacy.txt")
    for l in ep.splitlines():
        m = re.fullmatch(r"\|\|([a-z0-9._-]+)\^(\$third-party)?", l.strip().lower())
        if m:
            d = norm(m.group(1))
            if d: trk.add(d)
    with open(os.path.join(ASSETS, "blocklists", "trackers_bundled.txt"), "w") as f:
        f.write(f"# Ad/tracker domains bundled for offline use. Generated {today}.\n")
        f.write("# Sources: Exodus Privacy tracker network signatures (ODbL 1.0); EasyPrivacy pure domain rules (GPLv3 / CC BY-SA 3.0, https://easylist.to).\n")
        for d in sorted(trk - PROTECTED):
            f.write(d + "\n")

    # Exodus code signatures, condensed for the app scanner.
    rows = [{"id": t["id"], "n": t["name"], "c": t.get("code_signature") or "", "cat": t.get("categories") or []}
            for t in sorted(ex.values(), key=lambda t: t["id"])]
    with open(os.path.join(ASSETS, "exodus_trackers.json"), "w") as f:
        f.write('{"source": "https://reports.exodus-privacy.eu.org/api/trackers", "retrieved": "%s", "license": "ODbL 1.0 / DbCL 1.0, (c) Exodus Privacy", "trackers": [' % today)
        f.write(", ".join(json.dumps(r, ensure_ascii=False) for r in rows))
        f.write("]}\n")
    print("spyware domains", len(out), "packages", len(pkgs), "trackers", len(trk), "exodus", len(rows))

if __name__ == "__main__":
    main()
