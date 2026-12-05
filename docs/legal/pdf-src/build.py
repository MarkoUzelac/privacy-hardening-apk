import re, subprocess, sys, pathlib, markdown
D = pathlib.Path('/workspace/spyware-docs/petition')
LBL = {'hr': {'CAUTION':'Upozorenje','WARNING':'Za provjeru odvjetnika','IMPORTANT':'Važno','NOTE':'Napomena'},
       'en': {'CAUTION':'Caution','WARNING':'For lawyer review','IMPORTANT':'Important','NOTE':'Note'}}
CSS = """
@page { size: A4; margin: 18mm 16mm 18mm 16mm; }
body { font-family: 'Noto Sans','DejaVu Sans',sans-serif; font-size: 10pt; line-height: 1.45; color:#1a1a1a; }
h1 { font-size: 18pt; color:#7a0e0e; border-bottom: 2px solid #7a0e0e; padding-bottom:4px; }
h2 { font-size: 14pt; color:#7a0e0e; margin-top: 18pt; border-bottom:1px solid #ccc; page-break-after: avoid; }
h3 { font-size: 11.5pt; color:#333; page-break-after: avoid; }
table { border-collapse: collapse; width:100%; margin: 6pt 0; font-size: 8.6pt; page-break-inside: auto; }
tr { page-break-inside: avoid; }
th, td { border: 1px solid #999; padding: 3px 5px; vertical-align: top; text-align:left; }
th { background:#eee; }
code { font-family: 'DejaVu Sans Mono', monospace; font-size: 8.5pt; background:#f3f3f3; padding: 0 2px; word-break: break-all; }
pre { background:#f3f3f3; border:1px solid #ddd; padding:6px; white-space: pre-wrap; font-size:8.2pt; }
pre code { background:none; }
blockquote { border-left: 4px solid #888; margin: 8pt 0; padding: 4pt 10pt; background:#fafafa; }
a { color:#0b4f8a; word-break: break-all; }
.alert { border: 2px solid; border-radius: 4px; padding: 6pt 10pt; margin: 10pt 0; page-break-inside: avoid; }
.alert .t { font-weight:bold; text-transform: uppercase; font-size: 9pt; margin-bottom: 3pt; }
.alert p { margin: 3pt 0; }
.CAUTION { border-color:#b00020; background:#fdecee; } .CAUTION .t { color:#b00020; }
.WARNING { border-color:#c77700; background:#fff6e5; } .WARNING .t { color:#9a5b00; }
.IMPORTANT { border-color:#6a3fb5; background:#f3eefc; } .IMPORTANT .t { color:#6a3fb5; }
.NOTE { border-color:#1f6feb; background:#eaf2ff; } .NOTE .t { color:#1f6feb; }
.banner { border:3px solid #b00020; background:#fdecee; color:#b00020; font-weight:bold; text-align:center; padding:6pt; margin-bottom:10pt; font-size:11pt; }
"""
def convert_alerts(md, lang):
    lines = md.split('\n'); out=[]; i=0
    while i < len(lines):
        m = re.match(r'^> \[!(CAUTION|WARNING|IMPORTANT|NOTE)\]\s*$', lines[i])
        if m:
            kind = m.group(1); body=[]; i+=1
            while i < len(lines) and lines[i].startswith('>'):
                body.append(re.sub(r'^> ?','',lines[i])); i+=1
            inner = markdown.markdown('\n'.join(body), extensions=['tables','fenced_code','sane_lists'])
            out.append(f'<div class="alert {kind}"><div class="t">{LBL[lang][kind]}</div>{inner}</div>\n')
            continue
        out.append(lines[i]); i+=1
    return '\n'.join(out)
for name in sys.argv[1:]:
    p = D/name; lang = 'hr' if name.endswith('_HR.md') else 'en'
    md = convert_alerts(p.read_text(), lang)
    html = markdown.markdown(md, extensions=['tables','fenced_code','sane_lists','md_in_html'])
    html = re.sub(r'(?<!["=>])(https?://[^\s<)]+)', r'<a href="\1">\1</a>', html)
    banner = 'NIJE PRAVNI SAVJET — POTREBNA PROVJERA ODVJETNIKA' if lang=='hr' else 'NOT LEGAL ADVICE — REVIEW BY A LAWYER REQUIRED („Nije pravni savjet — potrebna provjera odvjetnika”)'
    doc = f'<!doctype html><html lang="{lang}"><head><meta charset="utf-8"><style>{CSS}</style></head><body><div class="banner">{banner}</div>{html}</body></html>'
    h = D/'pdf-src'/(p.stem+'.html'); h.write_text(doc)
    pdf = D/(p.stem+'.pdf')
    subprocess.run(['google-chrome','--headless=new','--no-sandbox','--disable-gpu','--no-pdf-header-footer',f'--print-to-pdf={pdf}',h.as_uri()],check=True,capture_output=True)
    print(pdf, pdf.stat().st_size)
