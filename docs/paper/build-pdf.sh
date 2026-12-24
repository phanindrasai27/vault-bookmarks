#!/bin/sh
# Renders elliptical-questions.md to PDF. Needs pandoc, python3 and wkhtmltopdf.
# Pandoc's table columns come out badly proportioned in wkhtmltopdf, so this sets a width per column from the
# longest cell in it before rendering.
set -e
cd "$(dirname "$0")"
pandoc -f markdown -t html5 -s --css style.css -o /tmp/eq.html elliptical-questions.md
python3 - <<'PY'
import re
html = open('/tmp/eq.html', encoding='utf-8').read()
def widths(m):
    table = m.group(0)
    rows = re.findall(r'<tr[^>]*>(.*?)</tr>', table, re.S)
    cols = 0
    for r in rows:
        cols = max(cols, len(re.findall(r'<t[hd][^>]*>', r)))
    sizes = [0] * cols
    for r in rows:
        for i, cell in enumerate(re.findall(r'<t[hd][^>]*>(.*?)</t[hd]>', r, re.S)):
            text = re.sub(r'<[^>]+>', '', cell)
            sizes[i] = max(sizes[i], min(len(text), 90))
    if not cols:
        return table
    total = sum(sizes) or 1
    pct = [max(6, round(100 * s / total)) for s in sizes]
    # In the reader table only, the sentence column holds a count and an interval and must fit both on one
    # line: "22 of 39, 56.4% (41-71)" wraps at the hyphen otherwise, and a confidence interval split across two
    # lines reads as two numbers. Scoped to that table because widening it everywhere squeezed the class names
    # in section 2 until "natural-rewritten" broke mid-word.
    header = re.findall(r'<t[hd][^>]*>(.*?)</t[hd]>', rows[0], re.S) if rows else []
    if len(pct) > 1 and header and re.sub(r'<[^>]+>', '', header[0]).strip() == "reader":
        pct[1] = max(pct[1], 24)
    scale = 100 / sum(pct)
    pct = [round(p * scale, 1) for p in pct]
    cols_html = ''.join('<col style="width:%.1f%%">' % p for p in pct)
    return table.replace('<table>', '<table><colgroup>%s</colgroup>' % cols_html, 1)
html = re.sub(r'<table>.*?</table>', widths, html, flags=re.S)
open('/tmp/eq.html', 'w', encoding='utf-8').write(html)
PY
wkhtmltopdf --enable-local-file-access -q \
  -T 18mm -B 18mm -L 18mm -R 18mm \
  --footer-font-size 8 --footer-center '[page]' \
  /tmp/eq.html elliptical-questions.pdf
echo "wrote elliptical-questions.pdf"

