import re
STRIP = ["script","style","noscript","svg","nav","header","footer","aside","form","iframe","template","button","select"]
def decode(s):
    if '&' not in s: return s
    out = s
    for a, b in (("&nbsp;"," "),("&amp;","&"),("&lt;","<"),("&gt;",">"),("&quot;",'"'),("&apos;","'"),
                 ("&#39;","'"),("&#x27;","'"),("&hellip;","..."),("&mdash;","-"),("&ndash;","-"),
                 ("&rsquo;","'"),("&lsquo;","'"),("&ldquo;",'"'),("&rdquo;",'"')):
        out = out.replace(a, b)
    out = re.sub(r'&#(\d{1,7});', lambda m: chr(int(m.group(1))) if 1 <= int(m.group(1)) <= 0x10FFFF else m.group(0), out)
    out = re.sub(r'&#[xX]([0-9a-fA-F]{1,6});', lambda m: chr(int(m.group(1), 16)) if 1 <= int(m.group(1), 16) <= 0x10FFFF else m.group(0), out)
    return out
def readable(html):
    body = re.sub(r'(?is)<!--.*?-->', ' ', html)
    for tag in STRIP:
        body = re.sub(r'(?is)<%s\b[^>]*>.*?</%s>' % (tag, tag), ' ', body)
    art = re.search(r'(?is)<article\b[^>]*>(.*?)</article>', body)
    main = re.search(r'(?is)<main\b[^>]*>(.*?)</main>', body)
    root = art.group(1) if art and len(art.group(1)) > 600 else None
    if root is None and main and len(main.group(1)) > 600:
        root = main.group(1)
    if root is None:
        b = re.search(r'(?is)<body\b[^>]*>(.*?)</body>', body)
        root = b.group(1) if b else body
    t = root
    t = re.sub(r'(?i)<br\s*/?>', '\n', t)
    t = re.sub(r'(?i)<li\b[^>]*>', '\n- ', t)
    t = re.sub(r'(?i)</(p|div|li|h[1-6]|blockquote|tr|section|article|pre|ul|ol|table|figure|figcaption)>', '\n', t)
    t = re.sub(r'(?is)<[^>]+>', '', t)
    t = decode(t)
    lines = []
    for line in t.split('\n'):
        line = re.sub(r'[ \t\u00a0]+', ' ', line).strip()
        if line: lines.append(line)
    return '\n'.join(lines)
def passages(text, size=700):
    clean = re.sub(r'\s+', ' ', text).strip()
    if not clean: return []
    if len(clean) <= size: return [clean]
    sents = []
    for s in re.split(r'(?<=[.!?])\s+', clean):
        sents.extend([s] if len(s) <= size else [s[i:i+size] for i in range(0, len(s), size)])
    out, cur = [], ''
    for s in sents:
        if len(cur) + len(s) > size and cur:
            out.append(cur.strip()); cur = ''
        cur += s + ' '
    if cur.strip(): out.append(cur.strip())
    return out

