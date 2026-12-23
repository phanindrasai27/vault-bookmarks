import os, json, re, time, math
WORKDIR = os.environ.get('EVAL_WORKDIR', os.path.dirname(os.path.abspath(__file__)))
os.chdir(WORKDIR)
from appextract import readable, passages as mkp
import onnxruntime as ort, numpy as np
from transformers import AutoTokenizer

base = os.environ.get('EVAL_CLIPS', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..',
                                                     'app', 'src', 'test', 'resources', 'clips')) + os.sep
DOCS = {'rust':'rust-ownership.html', 'vault':'stephango-vault.html', 'work':'paulgraham-greatwork.html'}
text = {k: readable(open(base + f, encoding='utf-8', errors='replace').read()) for k, f in DOCS.items()}
TITLES = {'rust':'What Is Ownership?', 'vault':'Obsidian vault', 'work':'How to Do Great Work'}
PARAS = [(k, p) for k in DOCS for p in mkp(text[k])]
battery = json.load(open('battery.json'))

STOP = set("""a an the and or but if of to in on for with without is are was were be been being it its this that these those as at by from into than then so such not no do does did can could should would will shall may might must about what when where which who whom whose how why i you he she we they my your his her our their me him us them there here just also more most some any all one two get got make made use used using like really very much many s t say says said according note notes clip clips thing things stuff""".split())
def stem(w):
    if len(w) <= 4: return w
    if w.endswith("ies") and len(w) > 5: return w[:-3] + "y"
    if w.endswith("ing") and len(w) > 5: return w[:-3]
    if w.endswith("ed") and len(w) > 5: return w[:-2]
    if w.endswith("es") and len(w) > 5: return w[:-2]
    if w.endswith("s") and not w.endswith("ss") and len(w) > 4: return w[:-1]
    return w
def terms(t):
    return [stem(w) for w in re.findall(r'[0-9a-zA-Z]+', t.lower()) if len(w) > 1 and w not in STOP]

TF = [dict((x, ts.count(x)) for x in set(ts)) for ts in (terms(p) for _, p in PARAS)]
LEN = [len(terms(p)) for _, p in PARAS]
DF = {}
for tf in TF:
    for x in tf: DF[x] = DF.get(x, 0) + 1
AVG = sum(LEN)/len(LEN); K1, B = 1.2, 0.75

def bm25(q, limit=3):
    qt = list(dict.fromkeys(terms(q)))
    scored = []
    for i, (k, p) in enumerate(PARAS):
        s = 0.0
        for t in qt:
            f = TF[i].get(t)
            if not f: continue
            d = DF.get(t, 0)
            s += math.log(1.0 + (len(PARAS) - d + 0.5)/(d + 0.5)) * (f*(K1+1))/(f + K1*(1-B+B*LEN[i]/AVG))
        if s <= 0: continue
        s += sum(1 for t in qt if t in set(terms(TITLES[k]))) * 1.5
        scored.append((s, i))
    scored.sort(reverse=True)
    return [(s, PARAS[i]) for s, i in scored[:limit]]

tok = AutoTokenizer.from_pretrained("mb-tok")
sess = ort.InferenceSession("mobilebert-qa-int8.onnx", providers=["CPUExecutionProvider"])

def ask(question, passage, max_len=384):
    enc = tok(question, passage, return_tensors="np", max_length=max_len, truncation=True, padding="max_length")
    feed = {i.name: enc[i.name].astype(np.int64) for i in sess.get_inputs()}
    t0 = time.time(); st, en = sess.run(None, feed); dt = time.time()-t0
    n = int(enc["attention_mask"][0].sum())
    best = (0, 0, -1e9)
    for i in range(n):
        for j in range(i, min(i+30, n)):
            if st[0][i] + en[0][j] > best[2]: best = (i, j, st[0][i]+en[0][j])
    null = st[0][0] + en[0][0]
    if best[2] <= null: return None, None, dt, (best[2], null)
    ids = enc["input_ids"][0]
    return tok.decode(ids[best[0]:best[1]+1]).strip(), (best[0], best[1]), dt, (best[2], null)

def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    s = re.sub(r"\s+([,.!?;:])", r"\1", s)
    return s

def sentence_with(passage, span_text):
    """The sentence the span sits in. Case, curly quotes and stray spaces are not allowed to decide a hit."""
    if not span_text: return ""
    target = flat(span_text)
    sents = [s.strip() for s in re.split(r'(?<=[.!?])\s+', passage) if s.strip()]
    for s in sents:
        if target in flat(s): return s
    for s in sents:
        words = [w for w in target.split() if len(w) > 3]
        if words and sum(1 for w in words if w in flat(s)) >= max(1, len(words) - 1): return s
    return ""

def contains(haystack, needle):
    return flat(needle) in flat(haystack)

def run(label, sentence_unit=False):
    answered = 0; hit = 0; retr_hit = 0; passes = 0; total_ms = 0.0
    rows = []
    for item in battery["in_corpus"]:
        q, gold = item["question"], item["gold_phrase"]
        top = bm25(q, 3)
        if not top:
            rows.append((q, "in", gold, "(refused: nothing retrieved)", 0)); continue
        if sentence_unit:
            best = (None, None, -1e9, None)
            for _, (doc, para) in top:
                for s in [x.strip() for x in re.split(r'(?<=[.!?])\s+', para) if x.strip()]:
                    span, _, dt, scores = ask(q, s, 160)
                    passes += 1; total_ms += dt*1000
                    if scores[0] > best[2]: best = (span, s, scores[0], scores)
            span, s, score, scores = best
            ok_retr = any(gold.lower() in para.lower() for _, (doc, para) in top)
            retr_hit += 1 if ok_retr else 0
            if span is None:
                rows.append((q, "in", gold, "(no answer)", 0)); continue
            answered += 1
            got = s
            hit += 1 if contains(s, gold) else 0
            rows.append((q, "in", gold, got[:90], 1 if contains(s, gold) else 0))
        else:
            doc, para = top[0][1]
            retr_hit += 1 if gold.lower() in para.lower() else 0
            span, _, dt, scores = ask(q, para)
            passes += 1; total_ms += dt*1000
            if span is None:
                rows.append((q, "in", gold, "(no answer)", 0)); continue
            answered += 1
            s = sentence_with(para, span)
            good = contains(s, gold)
            hit += 1 if good else 0
            rows.append((q, "in", gold, s[:90] or span, 1 if good else 0))
    refusals = {"out": 0, "near": 0}
    for cls in ("out_of_corpus", "near_miss"):
        for item in battery[cls]:
            q = item["question"]
            top = bm25(q, 1)
            if not top:
                refusals["out" if cls == "out_of_corpus" else "near"] += 1; continue
            doc, para = top[0][1]
            span, _, dt, scores = ask(q, para)
            passes += 1; total_ms += dt*1000
            if span is None: refusals["out" if cls == "out_of_corpus" else "near"] += 1
    n_in = len(battery["in_corpus"])
    print("== %s" % label)
    print("   in-corpus answered %d/%d | sentence contained the gold phrase %d/%d answered = %.1f%% | retrieval had the gold paragraph %d/%d" % (
        answered, n_in, hit, answered, 100.0*hit/max(answered, 1), retr_hit, n_in))
    print("   refusals: out-of-corpus %d/%d | near-miss %d/%d | reader passes %d | %.0f ms/passage" % (
        refusals["out"], len(battery["out_of_corpus"]), refusals["near"], len(battery["near_miss"]), passes, total_ms/max(passes,1)))
    return rows

rows = run("paragraph unit, 384 tokens")
rows_s = run("sentence unit, 160 tokens", sentence_unit=True)
print("\n== per item, paragraph unit (in-corpus)")
for q, cls, gold, got, ok in rows:
    print("   %-62s | %-4s | gold: %-45s | got: %-60s | %s" % (q[:62], cls, gold[:45], str(got)[:60], "HIT" if ok else "miss"))
json.dump(rows, open("battery_rows.json", "w"), indent=1)

