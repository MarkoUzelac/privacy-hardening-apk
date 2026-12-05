#!/usr/bin/env python3
"""Cross-check a Privacy Hardening JSON export against MVT STIX2 indicator files.

Usage:
  python3 tools/check_export.py export.json                 # fetch all files listed in mvt-indicators
  python3 tools/check_export.py export.json a.stix2 b.stix2 # use local STIX2 files

Checks: package names (app:id), APK SHA-256 hashes (file:hashes.sha256), and domains that the
app's DNS blocker recorded as spyware-IOC hits (domain-name:value, matched as suffix).
Read-only, standard library only. A clean result does NOT prove a device is clean: run a full
MVT / AndroidQF acquisition from a computer for that.
"""
import json, re, sys, urllib.request

INDEX = "https://raw.githubusercontent.com/mvt-project/mvt-indicators/main/indicators.yaml"
PAT = re.compile(r"\[(app:id|domain-name:value|file:hashes\.(?:sha256|'SHA-256'))\s*=\s*'([^']+)'\]")


def fetch(url):
    with urllib.request.urlopen(url, timeout=60) as r:
        return r.read().decode("utf-8", "replace")


def index_urls():
    # indicators.yaml: entries with github owner/repo/branch/path; avoid a YAML dependency.
    text, urls, cur = fetch(INDEX), [], {}
    for line in text.splitlines():
        m = re.match(r"\s*-?\s*(owner|repo|branch|path|download_url):\s*(\S+)", line)
        if not m:
            continue
        k, v = m.group(1), m.group(2).strip("'\"")
        if k == "download_url":
            urls.append(v); cur = {}; continue
        cur[k] = v
        if all(x in cur for x in ("owner", "repo", "branch", "path")):
            urls.append(f"https://raw.githubusercontent.com/{cur['owner']}/{cur['repo']}/{cur['branch']}/{cur['path']}")
            cur = {}
    return urls


def load_iocs(sources):
    iocs = {"app": {}, "domain": {}, "sha256": {}}
    for src in sources:
        text = fetch(src) if src.startswith("http") else open(src, encoding="utf-8").read()
        try:
            objs = json.loads(text).get("objects", [])
        except ValueError:
            print(f"! skipping unparsable {src}", file=sys.stderr); continue
        names = {o["id"]: o.get("name", "?") for o in objs if o.get("type") == "malware"}
        rels = {o.get("source_ref"): o.get("target_ref") for o in objs if o.get("type") == "relationship"}
        for o in objs:
            if o.get("type") != "indicator":
                continue
            fam = names.get(rels.get(o["id"]), src.rsplit("/", 1)[-1])
            for kind, val in PAT.findall(o.get("pattern", "")):
                key = "app" if kind == "app:id" else "domain" if kind.startswith("domain") else "sha256"
                iocs[key][val.lower()] = fam
    return iocs


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    exp = json.load(open(sys.argv[1], encoding="utf-8"))
    sources = sys.argv[2:] or index_urls()
    iocs = load_iocs(sources)
    print(f"Loaded {len(iocs['app'])} package, {len(iocs['domain'])} domain, {len(iocs['sha256'])} hash IOCs "
          f"from {len(sources)} file(s)")
    hits = []
    for p in exp.get("packages", []):
        name = p.get("package_name", "").lower()
        if name in iocs["app"]:
            hits.append(("package", name, iocs["app"][name]))
        for f in p.get("files", []):
            h = (f.get("sha256") or "").lower()
            if h and h in iocs["sha256"]:
                hits.append(("apk sha256", f"{name} {h}", iocs["sha256"][h]))
    for d in exp.get("dns_spyware_ioc_hits", []):
        dom = d.get("domain", "").lower().rstrip(".")
        parts = dom.split(".")
        for i in range(len(parts) - 1):
            cand = ".".join(parts[i:])
            if cand in iocs["domain"]:
                hits.append(("dns", dom, iocs["domain"][cand])); break
    print(f"Checked {len(exp.get('packages', []))} packages, {len(exp.get('dns_spyware_ioc_hits', []))} DNS IOC hits")
    if not hits:
        print("No matches. (This does not prove the device is clean.)")
        return 0
    print(f"\n{len(hits)} MATCH(ES) — contact https://www.accessnow.org/help/ before acting on the device:")
    for kind, what, fam in hits:
        print(f"  [{kind}] {what}  ->  {fam}")
    return 1


if __name__ == "__main__":
    sys.exit(main())
