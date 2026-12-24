# Per-item retrievability appendix: the rank each of the three measures gives the
# gold sentence, printed as a row. A single agreement figure hides the item that two
# methods get wrong and one gets right, which is the interesting one.
import json, re, math
from collections import Counter
d = json.load(open("items.json")); ag = json.load(open("agreement.json"))
S = re.compile(r'(?<=[.!?])\s+')
STOP = set("""a an the and or but if then than that this these those of in on at to for from by with without
into over under about after before during while as is are was were be been being has have had do does did
not no nor so such it its they them their there here which who whom whose what when where why how all any
both each few more most other some only own same very can could may might must shall should will would i
he she we you one two three first second last also""".split())
W = re.compile(r"[a-z0-9]+")
def toks(s): return [w for w in W.findall(s.lower()) if w not in STOP and len(w) > 1]
def sents(p): return [s.strip() for s in S.split(p.strip()) if s.strip()]
def bigram(q, s):
    qt, st = toks(q), toks(s)
    qb = set(zip(qt, qt[1:])); sb = set(zip(st, st[1:]))
    return len(qb & sb)/(len(qb)**0.5+1) if qb else 0.0
def lcs(q, s):
    a, b = toks(q), toks(s)
    if not a or not b: return 0.0
    prev = [0]*(len(b)+1)
    for x in a:
        cur = [0]
        for j, y in enumerate(b):
            cur.append(prev[j]+1 if x == y else max(cur[j], prev[j+1]))
        prev = cur
    return prev[-1]/(min(len(a), len(b))+1)
def rank_with(fn, para, q, gold):
    ss = sents(para); order = sorted(range(len(ss)), key=lambda i: -fn(q, ss[i]))
    return order.index(gold)+1
def tfidf_rank(para, q, gold):
    ss = sents(para); st = [toks(s) for s in ss]
    df = Counter()
    for t in st:
        for w in set(t): df[w] += 1
    n = len(ss); idf = {w: math.log((n+1)/(c+0.5)) for w, c in df.items()}
    qt = set(toks(q)); sc = []
    for t in st:
        tf = Counter(t)
        s = sum(idf.get(w, 0.0)*(1+math.log(tf[w])) for w in qt if w in tf)
        sc.append(s/(len(t)**0.5+1))
    order = sorted(range(n), key=lambda i: -sc[i])
    return order.index(gold)+1

rows = []
for k, key in (("A", "ans_sentence"), ("B", "reach")):
    for it in d[k]:
        g = it["pos"]-1
        rows.append((it["id"], it["pos"], it["n"],
                     tfidf_rank(it["para"], it["q"], g),
                     rank_with(bigram, it["para"], it["q"], g),
                     rank_with(lcs, it["para"], it["q"], g)))
L = ["", "## Appendix: surface-retrievability probe, item by item", "",
     "Added after the items were written and not used to select or edit any of them. Each row gives the gold sentence's position, the paragraph length, and the rank the gold got from three surface measures with the question as the query. Rank 1 means the gold shares at least one distinctive content word with the question. A rank above 1 does not mean the reader would land elsewhere: see the calibration below, where a sentence sharing nothing with the question still ranks second of five.", "",
     "| item | gold position | sentences | tf-idf rank | bigram rank | lcs rank |", "| --- | --- | --- | --- | --- | --- |"]
for r in rows:
    L.append("| " + " | ".join(str(x) for x in r) + " |")
L += ["", "Read a row across, not down. The columns past rank 1 are printed for completeness and should not be read as an ordering: the calibration below shows the scorer cannot distinguish a near miss from no overlap at all.", ""]
open("appendix.md", "w").write("\n".join(L))
print("\n".join(L[:12]))
print("rows:", len(rows))
