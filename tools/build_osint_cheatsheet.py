#!/usr/bin/env python3
"""Generate OSINT_CHEATSHEET.md (and optionally OSINT_CHEATSHEET.pdf) from the app's
assets/osint_queries.json, so the app screen and the cheat sheet never drift apart.

PDF rendering uses headless Chrome/Chromium if available:  python3 tools/build_osint_cheatsheet.py --pdf
Requires: python3, `markdown` package (pip install markdown) for the PDF step only."""
import json, pathlib, shutil, subprocess, sys, tempfile, urllib.parse

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "app/src/main/assets/osint_queries.json"
MD = ROOT / "OSINT_CHEATSHEET.md"
PDF = ROOT / "OSINT_CHEATSHEET.pdf"


def link(item):
    if item["type"] == "url":
        return item["q"]
    return "https://www.google.com/search?q=" + urllib.parse.quote(item["q"])


def build_md(d):
    o = []
    o.append("# OSINT cheat sheet — commercial spyware (defensive research)\n")
    o.append(f"*Generated from `app/src/main/assets/osint_queries.json` (version {d['version']}). "
             "Same queries as the app's OSINT screen.*\n")
    o.append("> **HR:** " + d["intro"]["hr"] + "\n>\n> **EN:** " + d["intro"]["en"] + "\n")
    o.append("## ⛔ Isključeno / Excluded\n")
    o.append("**HR:** " + d["exclusion"]["hr"] + "\n\n**EN:** " + d["exclusion"]["en"] + "\n")
    o.append("## Etika / Ethics\n")
    o.append("**HR:** " + d["ethics"]["hr"] + "\n\n**EN:** " + d["ethics"]["en"] + "\n")
    for c in d["categories"]:
        o.append(f"## {c['title_en']}\n")
        o.append(f"*{c['title_hr']}*\n")
        o.append(f"{c['desc_en']}\n\n*{c['desc_hr']}*\n")
        o.append("| # | Query / URL | Purpose (EN) | Svrha (HR) |\n|---|---|---|---|")
        for i, it in enumerate(c["items"], 1):
            q = it["q"].replace("|", "\\|")
            o.append(f"| {i} | [`{q}`]({link(it)}) | {it['purpose_en']} | {it['purpose_hr']} |")
        o.append("")
    o.append("---\n")
    o.append("If you find something new, **do not contact or probe the infrastructure**. Report it to "
             "Citizen Lab (info@citizenlab.ca), Amnesty Security Lab, or the Access Now Digital Security "
             "Helpline (https://www.accessnow.org/help/).\n")
    return "\n".join(o)


def build_pdf(md_text):
    import markdown  # noqa
    chrome = next((c for c in ("google-chrome", "chromium", "chromium-browser") if shutil.which(c)), None)
    if not chrome:
        sys.exit("No Chrome/Chromium found for PDF rendering")
    css = """@page{size:A4 landscape;margin:12mm}body{font-family:'Noto Sans','DejaVu Sans',sans-serif;font-size:8.6pt;line-height:1.35}
h1{font-size:16pt;color:#0b3d6b;border-bottom:2px solid #0b3d6b}h2{font-size:12pt;color:#0b3d6b;margin-top:12pt;page-break-after:avoid}
table{border-collapse:collapse;width:100%;font-size:7.8pt}tr{page-break-inside:avoid}th,td{border:1px solid #aaa;padding:2px 4px;vertical-align:top}
th{background:#e8eef5}code{font-family:'DejaVu Sans Mono',monospace;font-size:7.4pt;word-break:break-all}a{color:#0b4f8a;text-decoration:none}
blockquote{border-left:4px solid #0b3d6b;background:#f3f6fa;margin:6pt 0;padding:4pt 8pt}"""
    body = markdown.markdown(md_text, extensions=["tables"])
    with tempfile.TemporaryDirectory() as t:
        h = pathlib.Path(t) / "c.html"
        h.write_text(f"<!doctype html><meta charset='utf-8'><style>{css}</style>{body}", encoding="utf-8")
        subprocess.run([chrome, "--headless=new", "--no-sandbox", "--disable-gpu", "--no-pdf-header-footer",
                        f"--print-to-pdf={PDF}", h.as_uri()], check=True, capture_output=True)


if __name__ == "__main__":
    data = json.loads(SRC.read_text(encoding="utf-8"))
    text = build_md(data)
    MD.write_text(text, encoding="utf-8")
    print("wrote", MD)
    if "--pdf" in sys.argv:
        build_pdf(text)
        print("wrote", PDF)
