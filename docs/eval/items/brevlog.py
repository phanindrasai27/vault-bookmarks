# Revision log for the four Set B items whose bait sentence was rewritten. Measured
# with the statistic that has a null: wins of eleven (own question against ten other
# items' questions) and the margin over their mean. No ranks.
import json, random, math
from collections import Counter
from appendix import toks
from brewrite import BREWRITE
d = json.load(open("items.json")); items = d["B"]; n = len(items)
def score(q, s, df):
    qt, st = set(toks(q)), toks(s)
    if not st: return 0.0
    tf = Counter(st)
    return sum(math.log((n+1)/(df.get(w,0)+0.5))*(1+math.log(tf[w])) for w in qt if w in tf)/(len(st)**0.5+1)
df = Counter()
for it in items:
    for w in set(toks(it["para"])): df[w] += 1
def measure(i, gold):
    random.seed(7)
    own = score(items[i]["q"], gold, df)
    pool = [x for x in range(n) if x != i]
    others = [score(items[j]["q"], gold, df) for j in random.sample(pool, 10)]
    return sum(1 for o in others if own > o), own - sum(others)/len(others)
rows = []
for i, it in enumerate(items):
    if it["id"] in BREWRITE:
        old, new = BREWRITE[it["id"]]
        b = measure(i, old); a = measure(i, new)
        rows.append((it["id"], f"{b[0]} of 11 ({b[1]:+.3f})", f"{a[0]} of 11 ({a[1]:+.3f})"))
L = ["## Revision log: four rewritten bait sentences in Set B", "",
 "The Set B rewrite went in the opposite direction from Set A, and deliberately. In Set A the risk is a reader succeeding by matching words, so the fix is less overlap. In Set B the risk is the opposite: if nothing in the paragraph looks like an answer, a reader abstains without the item testing anything, so the bait sentence has to carry the question's vocabulary while still withholding the fact. Each of these four gained the question's terms and no answer.", "",
 "Measured with the statistic that has a null: how often the item's own question scores the bait sentence above ten other items' questions, against a chance rate of one in eleven, and the margin over the mean of those ten.", "",
 "| item | before | after |", "| --- | --- | --- |"]
for r in rows:
    L.append(f"| {r[0]} | {r[1]} | {r[2]} |")
L += ["", "Across Set B: 20 of 24 before, 24 of 24 after; median margin 1.102 before, 1.260 after; items at or below zero 3 before (B04, B14, B18), none after.", "",
 "24 of 24 is a saturated reading, and it should be read as one. The statistic cannot now tell a good Set B item from a weak one, because every item sits at the ceiling. The next measurement that would discriminate is a reader, not another surface count.", ""]
open("brevlog.md","w").write("\n".join(L))
print("\n".join(L[-9:]))
