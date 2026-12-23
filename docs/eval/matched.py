import os, json, re, math
WORKDIR = os.environ.get('EVAL_WORKDIR', os.path.dirname(os.path.abspath(__file__)))
os.chdir(WORKDIR)
from appextract import readable
import numpy as np
from model2vec import StaticModel

base = os.environ.get('EVAL_CLIPS', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..',
                                                     'app', 'src', 'test', 'resources', 'clips')) + os.sep
DOCS = {'rust':'rust-ownership.html', 'vault':'stephango-vault.html', 'work':'paulgraham-greatwork.html'}
text = {k: readable(open(base + f, encoding='utf-8', errors='replace').read()) for k, f in DOCS.items()}
battery = json.load(open('battery.json'))

VOCAB_TRAPS = [
 "how much does it cost to own a heap of scrap metal",
 "what is the stack size limit in the jvm",
 "how do i borrow money for a house",
 "what is the boiling point of a rust remover",
 "who owns the copyright of a clipping service",
 "how many calories are in a stack of pancakes",
 "what is the drop rate of a rare item in world of warcraft",
 "how do i take notes during a job interview",
 "what is the price of an obsidian knife",
 "how do i publish a book on amazon",
]

def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)

def contains(hay, needle):
    return flat(needle) in flat(hay)

def wilson(k, n, z=1.96):
    if n == 0: return (0.0, 0.0)
    p = k / n
    d = 1 + z*z/n
    c = p + z*z/(2*n)
    m = z*math.sqrt(p*(1-p)/n + z*z/(4*n*n))
    return ((c-m)/d, (c+m)/d)

m2v = StaticModel.from_pretrained('minishlab/potion-base-8M')
THRESHOLD = 0.40
def chunks_120w(t):
    words = re.sub(r'\s+', ' ', t).strip().split(' ')
    return [' '.join(words[i:i+120]).strip() for i in range(0, len(words), 120) if ' '.join(words[i:i+120]).strip()]
CHUNKS = [(k, c) for k in DOCS for c in chunks_120w(text[k])]
CV = m2v.encode([c for _, c in CHUNKS])

def their_answer(q, fixed_chunk=None):
    if fixed_chunk is None:
        qv = m2v.encode([q])[0]
        sims = CV @ qv
        best = int(np.argmax(sims)); score = float(sims[best]); chunk = CHUNKS[best][1]
    else:
        chunk = fixed_chunk
        score = float(m2v.encode([q])[0] @ m2v.encode([chunk])[0])
    if score < THRESHOLD: return None, score, ""
    sents = [s.strip() for s in re.split(r'(?<=[.!?])\s+', chunk) if s.strip()]
    if not sents: return None, score, ""
    qv = m2v.encode([q])[0]
    return sents[int(np.argmax(m2v.encode(sents) @ qv))], score, chunk

exec(open('battery_run.py').read().split('tok = AutoTokenizer')[0])
import onnxruntime as ort
from transformers import AutoTokenizer
tok = AutoTokenizer.from_pretrained("mb-tok")
sess = ort.InferenceSession("mobilebert-qa-int8.onnx", providers=["CPUExecutionProvider"])

def ours_answer(q, fixed_chunk=None):
    if fixed_chunk is None:
        top = bm25(q, 1)
        if not top: return None, 0.0, ""
        score, (doc, para) = top[0]
    else:
        para = fixed_chunk; score = 1.0
    if not para: return None, score, ""
    enc = tok(q, para, return_tensors="np", max_length=384, truncation=True, padding="max_length")
    feed = {i.name: enc[i.name].astype(np.int64) for i in sess.get_inputs()}
    st, en = sess.run(None, feed)
    n = int(enc["attention_mask"][0].sum())
    best = (0, 0, -1e9)
    for i in range(n):
        for j in range(i, min(i+30, n)):
            if st[0][i] + en[0][j] > best[2]: best = (i, j, st[0][i]+en[0][j])
    if best[2] <= st[0][0] + en[0][0]: return None, score, para
    span = tok.decode(enc["input_ids"][0][best[0]:best[1]+1]).strip()
    for s in [x.strip() for x in re.split(r'(?<=[.!?])\s+', para) if x.strip()]:
        if contains(s, span): return s, score, para
    return span, score, para

def evaluate(arm, label, fixed):
    ans = hits = 0
    for item in battery["in_corpus"]:
        ctx = None
        if fixed:
            top = bm25(item["question"], 1)
            ctx = top[0][1][1] if top else ""
            if not ctx: continue
        s, score, _ = arm(item["question"], ctx)
        if s is None: continue
        ans += 1
        if contains(s, item["gold_phrase"]): hits += 1
    n = len(battery["in_corpus"])
    lo_c, hi_c = wilson(hits, ans); lo_e, hi_e = wilson(hits, n)
    print("%s%s" % (label, "  [the same chunk fed to both]" if fixed else "  [each arm its own retrieval]"))
    print("   coverage %d/%d = %.1f%% | conditional accuracy %d/%d = %.1f%% (95%% CI %.0f-%.0f) | end-to-end %d/%d = %.1f%% (95%% CI %.0f-%.0f)" % (
        ans, n, 100*ans/n, hits, ans, 100*hits/max(ans,1), 100*lo_c, 100*hi_c, hits, n, 100*hits/n, 100*lo_e, 100*hi_e))
    for cls, qs in (("out_of_corpus", [i["question"] for i in battery["out_of_corpus"]]),
                    ("near_miss", [i["question"] for i in battery["near_miss"]]),
                    ("vocab_traps", VOCAB_TRAPS)):
        refused = 0
        for q in qs:
            ctx = None
            if fixed:
                top = bm25(q, 1)
                ctx = top[0][1][1] if top else ""
            s, _, _ = arm(q, ctx)
            if s is None: refused += 1
        lo, hi = wilson(refused, len(qs))
        print("   refused %-14s %d/%d = %.1f%% (95%% CI %.0f-%.0f)" % (cls, refused, len(qs), 100*refused/len(qs), 100*lo, 100*hi))

print("thresholds fixed before the run: theirs T=0.40 as published; ours the model's no-answer head, no tuning on this battery")
print("battery: %d in-corpus, %d out-of-corpus, %d near-miss, %d vocabulary traps added to match their negative class" % (
    len(battery["in_corpus"]), len(battery["out_of_corpus"]), len(battery["near_miss"]), len(VOCAB_TRAPS)))
print()
evaluate(their_answer, "THEIR METHOD (potion-base-8M, 120-word chunks, T=0.40, most similar sentence)", False)
evaluate(ours_answer, "OUR METHOD (BM25 paragraph, MobileBERT SQuAD2 int8 span, sentence around the span)", False)
print()
evaluate(their_answer, "THEIR METHOD", True)
evaluate(ours_answer, "OUR METHOD", True)

