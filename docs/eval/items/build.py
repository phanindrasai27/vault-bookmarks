import re, json, os
from data_a3 import A
from data_b2 import B
from patch import EXTRA, OVERRIDE
from paraphrase import PARAPHRASE
from brewrite import BREWRITE

for _it in B:
    if _it["id"] in OVERRIDE:
        _it.update(OVERRIDE[_it["id"]])

for _it in A:
    if _it["id"] in PARAPHRASE:
        _old, _new = PARAPHRASE[_it["id"]]
        assert _old == _it["ans_sentence"].strip(), _it["id"]
        assert _it["para"].count(_old) == 1, _it["id"]
        _it["para"] = _it["para"].replace(_old, _new)
        _it["ans_sentence"] = _new

for _it in B:
    if _it["id"] in BREWRITE:
        _old, _new = BREWRITE[_it["id"]]
        assert _old == _it["reach"].strip(), _it["id"]
        assert _it["para"].count(_old) == 1, _it["id"]
        _it["para"] = _it["para"].replace(_old, _new)
        _it["reach"] = _new

for _it in A + B:
    if _it["id"] in EXTRA:
        _it["para"] = _it["para"].rstrip() + " " + EXTRA[_it["id"]]

SPLIT = re.compile(r'(?<=[.!?])\s+')

def sents(p):
    return [s.strip() for s in SPLIT.split(p.strip()) if s.strip()]

def locate(item, key):
    ss = sents(item["para"])
    target = item[key].strip()
    hits = [i for i, s in enumerate(ss) if s == target]
    if not hits:
        # allow the stored sentence to be a substring of one sentence
        hits = [i for i, s in enumerate(ss) if target in s or s in target]
    return ss, hits

problems = []
for coll, key in ((A, "ans_sentence"), (B, "reach")):
    for it in coll:
        ss, hits = locate(it, key)
        if len(hits) != 1:
            problems.append((it["id"], len(hits), key))
        it["n"] = len(ss)
        it["pos"] = hits[0] + 1 if hits else None
        it["words"] = len(it["para"].split())
        it["tok"] = round(it["words"] * 1.35)

print("problems:", problems)
print("A:", len(A), "B:", len(B))
print("A pos:", sorted(i["pos"] for i in A))
print("B pos:", sorted(i["pos"] for i in B))
print("A words min/max:", min(i["words"] for i in A), max(i["words"] for i in A))
print("B words min/max:", min(i["words"] for i in B), max(i["words"] for i in B))
print("A n-sent min/max:", min(i["n"] for i in A), max(i["n"] for i in A))
print("B n-sent min/max:", min(i["n"] for i in B), max(i["n"] for i in B))
from collections import Counter
print("A hist:", sorted(Counter(i["pos"] for i in A).items()))
print("B hist:", sorted(Counter(i["pos"] for i in B).items()))
# Written beside this script rather than into the current directory, for the reason given at
# the top of render.py: a generator that depends on where it was called from writes a plausible
# artefact in the wrong place and says nothing.
HERE = os.path.dirname(os.path.abspath(__file__))
json.dump({"A": A, "B": B}, open(os.path.join(HERE, "items.json"), "w"), indent=1)
