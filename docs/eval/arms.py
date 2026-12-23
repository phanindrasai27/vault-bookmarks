import os, json, re, math
WORKDIR = os.environ.get('EVAL_WORKDIR', os.path.dirname(os.path.abspath(__file__)))
os.chdir(WORKDIR)
exec(open('matched.py').read().split('def evaluate')[0])
para = json.load(open('paraphrase.json'))["items"]

def m2v_sentence(q, chunk):
    sents = [s.strip() for s in re.split(r'(?<=[.!?])\s+', chunk) if s.strip()]
    if not sents: return None, 0.0
    qv = m2v.encode([q])[0]
    sims = m2v.encode(sents) @ qv
    return sents[int(np.argmax(sims))], float(np.max(sims))

def mb_scores(q, chunk):
    enc = tok(q, chunk, return_tensors="np", max_length=384, truncation=True, padding="max_length")
    feed = {i.name: enc[i.name].astype(np.int64) for i in sess.get_inputs()}
    st, en = sess.run(None, feed)
    n = int(enc["attention_mask"][0].sum())
    best = (0, 0, -1e9)
    for i in range(n):
        for j in range(i, min(i+30, n)):
            if st[0][i] + en[0][j] > best[2]: best = (i, j, st[0][i]+en[0][j])
    null = float(st[0][0] + en[0][0])
    span = tok.decode(enc["input_ids"][0][best[0]:best[1]+1]).strip() if best[2] > null else None
    return span, float(best[2]), null

def chunk_for(q):
    top = bm25(q, 1)
    return top[0][1][1] if top else ""

def arm_a(q):
    chunk = chunk_for(q)
    if not chunk: return None
    if float(m2v.encode([q])[0] @ m2v.encode([chunk])[0]) < 0.40: return None
    s, _ = m2v_sentence(q, chunk)
    return s

def arm_b(q):
    chunk = chunk_for(q)
    if not chunk: return None
    s, _ = m2v_sentence(q, chunk)
    span, best, null = mb_scores(q, chunk)
    if span is None: return None
    return s

def arm_c(q):
    chunk = chunk_for(q)
    if not chunk: return None
    span, best, null = mb_scores(q, chunk)
    if span is None: return None
    for s in [x.strip() for x in re.split(r'(?<=[.!?])\s+', chunk) if x.strip()]:
        if contains(s, span): return s
    return span

ROWS = []

def score(arm, items, gold_key="gold_phrase", label=""):
    ans = hits = 0
    for it in items:
        s = arm(it["question"])
        ROWS.append({"set": label, "question": it["question"], "gold": it[gold_key],
                     "answer": s if s is not None else "", "answered": s is not None,
                     "right": bool(s is not None and contains(s, it[gold_key]))})
        if s is None: continue
        ans += 1
        if contains(s, it[gold_key]): hits += 1
    return ans, hits

def refusals(arm, qs, label=""):
    n = 0
    for q in qs:
        a = arm(q)
        ROWS.append({"set": label, "question": q, "gold": "", "answer": a if a is not None else "",
                     "answered": a is not None, "right": None})
        n += 1 if a is None else 0
    return n

def line(label, arm):
    named_ans, named_hit = score(arm, battery["in_corpus"], label="arm_" + label + "_in_corpus")
    par_ans, par_hit = score(arm, para, label="arm_" + label + "_elliptical")
    all_ans, all_hit = named_ans + par_ans, named_hit + par_hit
    n_named, n_par, n_all = len(battery["in_corpus"]), len(para), len(battery["in_corpus"]) + len(para)
    def pct(k, n): return "%.1f%% (%d/%d)" % (100*k/n, k, n) if n else "n/a"
    def ci(k, n):
        lo, hi = wilson(k, n); return "%.0f-%.0f" % (100*lo, 100*hi)
    print("   %-6s named: cov %-14s cond %-22s e2e %-18s [%s]" % (
        label, pct(named_ans, n_named), pct(named_hit, named_ans) + " [" + ci(named_hit, named_ans) + "]",
        pct(named_hit, n_named), ci(named_hit, n_named)))
    print("   %-6s para : cov %-14s cond %-22s e2e %-18s [%s]" % (
        "", pct(par_ans, n_par), pct(par_hit, par_ans) + " [" + ci(par_hit, par_ans) + "]",
        pct(par_hit, n_par), ci(par_hit, n_par)))
    print("   %-6s all  : cov %-14s cond %-22s e2e %-18s [%s]" % (
        "", pct(all_ans, n_all), pct(all_hit, all_ans) + " [" + ci(all_hit, all_ans) + "]",
        pct(all_hit, n_all), ci(all_hit, n_all)))
    outs = [i["question"] for i in battery["out_of_corpus"]]
    near = [i["question"] for i in battery["near_miss"]]
    print("   %-6s refused: out %-14s near %-14s traps %s" % (
        "", pct(refusals(arm, outs, label + "_out_of_corpus"), len(outs)),
        pct(refusals(arm, near, label + "_near_miss"), len(near)),
        pct(refusals(arm, VOCAB_TRAPS, label + "_vocab_traps"), len(VOCAB_TRAPS))))

print("Same chunk fed to every arm (our BM25 top paragraph). Thresholds fixed before the run:")
print("  arm a  cosine(q, chunk) >= 0.40 as published; sentence = embedder's best sentence")
print("  arm b  sentence = embedder's best sentence; gate = MobileBERT no-answer head only")
print("  arm c  full pipeline: MobileBERT span, sentence around the span, no-answer gate")
print()
print("THEIR METHOD, END TO END (embedder for chunk, sentence and gate)")
line("a", arm_a)
print("SPLIT: EMBEDDER PICKS THE SENTENCE, MOBILEBERT ONLY JUDGES")
line("b", arm_b)
print("FULL CURRENT PIPELINE (reference)")
line("c", arm_c)

import argparse
_ap = argparse.ArgumentParser()
_ap.add_argument("--out", default="")
_args = _ap.parse_args()
if _args.out:
 import hashlib, os
 h = hashlib.sha256()
 with open("mobilebert-qa-int8.onnx", "rb") as f:
  for b in iter(lambda: f.read(1 << 20), b""):
   h.update(b)
 json.dump({"criteria_sha256": "c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65",
 "condition": "each arm its own retrieval, then the same chunk fed to both",
 "model_sha256": h.hexdigest(), "rows": ROWS}, open(_args.out, "w"), indent=1, ensure_ascii=False)
 print("answers written to", _args.out)
