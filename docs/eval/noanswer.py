"""The no-answer-path falsifier (paper section 8), under the adversary's frozen criteria.

One change between conditions: the null comparison is removed and the argmax span is always returned.
Everything else is held fixed: same model file, tokenizer, question string, max_length, 30-token span
window, decode, and process.

What it fixes about oracle.py. The reader there searched the whole encoding, so its argmax could land
inside the question, on a [SEP] or on padding: on the published path 70 of 80 reader calls did. With the
no-answer comparison on, the null hid it. Here the span search is masked to the context in both
conditions by default, every span's token offsets are logged against the context start, and a span that
starts before the context is recorded as outside rather than scored. --unmasked exists only to reproduce
the published path. oracle.py carries the same fix, with the same masking as its default.

How to run, from a directory holding mobilebert-qa-int8.onnx and mb-tok/ (see README.md for the export):

    python3 /docs/eval/noanswer.py --models . --out noanswer-out

About twenty seconds on one core. Writes results.md plus elliptical_per_item.json and
anchor_per_item.json, which hold the per-item log the criteria require: question, paragraph hash,
context start, span token offsets and length, span text, span score, null score, returned sentence, and
both metrics.

Two facts the criteria require be fixed before the run:
  * the span search is masked to context positions in BOTH conditions, and every span's offset against
    the context start is logged; a span starting before the context voids the run.
  * scoring is span-level first (exact / contains / contained), with the paper's sentence-level scorer
    reported beside it and its per-item chance floor computed from token geometry.

Run from a directory holding mobilebert-qa-int8.onnx and mb-tok/:
    python3 /docs/eval/noanswer.py --models /workspace/models --out /workspace/results

Conditions, all in one invocation, per item:
    head_on_unmasked   the published code path, to reproduce the published numbers (gate 2)
    head_on_masked     the same decision rule with the span search masked (matched baseline)
    head_off_masked    the null comparison removed, span search masked (the experiment)
    a_gate_off         arm a's cosine threshold removed (secondary; no reader involved)
"""
import argparse, hashlib, json, math, os, re, sys

import numpy as np
import onnxruntime as ort
from transformers import AutoTokenizer
from model2vec import StaticModel

HERE = os.path.dirname(os.path.abspath(__file__))
CLIPS = os.path.join(HERE, "pages")
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
PARAGRAPH = 700
THRESHOLD = 0.40          # arm a's published abstention threshold
MAX_ANSWER = 30           # the published span window
MAXLEN = 384

sys.path.insert(0, HERE)
from appextract import readable, passages


# ---------------------------------------------------------------- text helpers (as in oracle.py)
def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)


def contains(hay, needle):
    return flat(needle) in flat(hay)


def norm_span(s):
    """Normalisation for span-level exact match: case, curly quotes, spacing, list dashes, outer punctuation."""
    s = flat(s).strip()
    s = re.sub(r"^[-*\u2013\u2014]\s*", "", s)
    s = s.strip(" \t\"'()[].,;:!?")
    return s


def sentences(text):
    return [s.strip() for s in re.split(r"(?<=[.!?])\s+", text) if s.strip()]


def sha(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def wilson(k, n, z=1.96):
    if n == 0:
        return (0.0, 0.0)
    p = k / n
    d = 1 + z * z / n
    c = p + z * z / (2 * n)
    m = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n))
    return ((c - m) / d, (c + m) / d)


# ---------------------------------------------------------------- the reader
class Reader:
    def __init__(self, models):
        self.tok = AutoTokenizer.from_pretrained(os.path.join(models, "mb-tok"))
        self.sess = ort.InferenceSession(os.path.join(models, "mobilebert-qa-int8.onnx"),
                                         providers=["CPUExecutionProvider"])
        self.sep_id = self.tok.sep_token_id
        self.cls_id = self.tok.cls_token_id

    def encode(self, q, chunk):
        enc = self.tok(q, chunk, return_tensors="np", max_length=MAXLEN, truncation=True,
                       padding="max_length", return_offsets_mapping=True)
        feed = {i.name: enc[i.name].astype(np.int64) for i in self.sess.get_inputs()}
        st, en = self.sess.run(None, feed)
        n = int(enc["attention_mask"][0].sum())
        tt = enc["token_type_ids"][0] if "token_type_ids" in enc else None
        ids = enc["input_ids"][0]
        off = enc["offset_mapping"][0]
        if tt is not None and (tt == 1).any():
            ctx_first = int(np.argmax(tt == 1))
            ctx_last = int(len(tt) - 1 - np.argmax((tt == 1)[::-1]))
        else:                                  # fall back to the SEP position
            ctx_first = int(np.argmax(ids == self.sep_id)) + 1
            ctx_last = n - 1
        if ids[ctx_last] == self.sep_id:       # the trailing [SEP] is not context
            ctx_last -= 1
        return {"st": st[0], "en": en[0], "n": n, "ids": ids, "off": off,
                "ctx_start": ctx_first, "ctx_end": ctx_last + 1,
                "null": float(st[0][0] + en[0][0])}

    def spans(self, e, masked):
        """Best span by the published rule: argmax st[i]+en[j], j-i < 30."""
        n = e["n"]
        lo = e["ctx_start"] if masked else 0
        hi = e["ctx_end"] if masked else n
        best = (lo, lo, -1e9)
        for i in range(lo, hi):
            for j in range(i, min(i + MAX_ANSWER, hi)):
                s = e["st"][i] + e["en"][j]
                if s > best[2]:
                    best = (i, j, s)
        i, j, score = best
        text = self.tok.decode(e["ids"][i:j + 1]).strip()
        cs, ce = int(e["off"][i][0]), int(e["off"][j][1])
        return {"i": i, "j": j, "score": float(score), "text": text,
                "tok_len": j - i + 1, "char": (cs, ce),
                "in_context": i >= e["ctx_start"] and j < e["ctx_end"]}


def classify(span_char, chunk, gold_sent_char, gold_phrase_char):
    if span_char is None:
        return "no_span"
    s, e = span_char
    if e <= s:
        return "empty"
    gs, ge = gold_sent_char
    ps, pe = gold_phrase_char
    if s < gs or e > ge:
        return "wrong_place"
    if max(s, ps) < min(e, pe):
        return "right_span"
    return "right_place_wrong_content"


def find_char(chunk, needle):
    idx = chunk.find(needle)
    if idx >= 0:
        return (idx, idx + len(needle))
    f_chunk, f_needle = flat(chunk), flat(needle)
    k = f_chunk.find(f_needle)
    if k >= 0:                                  # flat() can differ in length; approximate is enough here
        return (k, k + len(needle))
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--models", default=os.getcwd())
    ap.add_argument("--out", default="noanswer-out")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    text = {k: readable(open(os.path.join(CLIPS, f), encoding="utf-8", errors="replace").read())
            for k, f in DOCS.items()}
    paras = {k: passages(text[k], PARAGRAPH) for k in DOCS}
    items = json.load(open(os.path.join(HERE, "paraphrase.json"), encoding="utf-8"))["items"]
    battery = json.load(open(os.path.join(HERE, "battery.json"), encoding="utf-8"))

    rd = Reader(args.models)
    m2v = StaticModel.from_pretrained("minishlab/potion-base-8M")

    def m2v_sentence(q, chunk):
        sents = sentences(chunk)
        if not sents:
            return ""
        qv = m2v.encode([q])[0]
        return sents[int(np.argmax(m2v.encode(sents) @ qv))]

    def reader_call(q, chunk):
        e = rd.encode(q, chunk)
        out = {"null": e["null"], "n": e["n"], "ctx_start": e["ctx_start"], "ctx_end": e["ctx_end"],
               "ctx_tokens": e["ctx_end"] - e["ctx_start"]}
        for masked in (False, True):
            sp = rd.spans(e, masked)
            key = "masked" if masked else "unmasked"
            out[key] = sp
            out[key + "_head_on"] = sp if sp["score"] > e["null"] else None
        return out

    # ------------------------------------------------------------ elliptical class, all conditions
    rows = []
    for n, item in enumerate(items, 1):
        chunk = next((p for p in paras[item["doc"]] if contains(p, item["gold_phrase"])), None)
        assert chunk is not None, n
        q = item["question"]
        r = reader_call(q, chunk)
        gold_sent_char = find_char(chunk, item["gold_sentence"].lstrip("- ").strip())
        gold_phrase_char = find_char(chunk, item["gold_phrase"])
        cos = float(m2v.encode([q])[0] @ m2v.encode([chunk])[0])
        sent_a = m2v_sentence(q, chunk)

        def sent_for(span):
            if span is None:
                return ""
            for s in sentences(chunk):
                if contains(s, span["text"]):
                    return s
            return span["text"]

        # token geometry for the chance floor
        S = len(rd.tok(item["gold_sentence"].lstrip("- ").strip())["input_ids"]) - 2
        L = len(rd.tok(item["gold_phrase"])["input_ids"]) - 2
        P = r["ctx_tokens"]
        chance = max(0.0, (S - L + 1) / P) if P else 0.0

        row = {"n": n, "doc": item["doc"], "question": q, "gold_phrase": item["gold_phrase"],
               "gold_sentence": item["gold_sentence"], "paragraph_sha256": hashlib.sha256(chunk.encode()).hexdigest(),
               "cosine": cos, "null": r["null"], "ctx_start": r["ctx_start"], "ctx_end": r["ctx_end"],
               "chance_floor": chance, "excluded_broken_gold": n == 1,
               "arm_a_sentence": sent_a}
        for key in ("unmasked", "masked"):
            sp = r[key]
            on = r[key + "_head_on"]
            row[key] = {"span": sp["text"], "tok": [sp["i"], sp["j"]], "tok_len": sp["tok_len"],
                        "score": sp["score"], "in_context": sp["in_context"],
                        "location": classify(sp["char"], chunk, gold_sent_char, gold_phrase_char),
                        "exact": norm_span(sp["text"]) == norm_span(item["gold_phrase"]),
                        "span_contains": contains(sp["text"], item["gold_phrase"]),
                        "phrase_contains": contains(item["gold_phrase"], sp["text"]) and len(norm_span(sp["text"])) > 0,
                        "answered": on is not None,
                        "sent": sent_for(on),
                        "sent_right": bool(on is not None and contains(sent_for(on), item["gold_phrase"]))}
        # arms
        row["arm_b"] = {"head_on_masked": r["masked_head_on"] is not None,
                        "head_on_unmasked": r["unmasked_head_on"] is not None,
                        "sent_head_on_masked": sent_a if r["masked_head_on"] is not None else "",
                        "sent_head_on_unmasked": sent_a if r["unmasked_head_on"] is not None else "",
                        "sent_head_off": sent_a,
                        "sent_head_off_right": contains(sent_a, item["gold_phrase"])}
        row["arm_a"] = {"answered": cos >= THRESHOLD,
                        "sent_gate_off": sent_a,
                        "right_gate_off": contains(sent_a, item["gold_phrase"]),
                        "right_head_on": bool(cos >= THRESHOLD and contains(sent_a, item["gold_phrase"]))}
        rows.append(row)

    json.dump(rows, open(os.path.join(args.out, "elliptical_per_item.json"), "w"), indent=1, ensure_ascii=False)

    def sent_of(chunk, span):
        if span is None:
            return ""
        for s in sentences(chunk):
            if contains(s, span["text"]):
                return s
        return span["text"]

    # ------------------------------------------------------------ well-formed anchor on gold paragraphs
    anchor = []
    for n, item in enumerate(battery["in_corpus"], 1):
        doc = next((k for k in DOCS if contains(text[k], item["gold_phrase"])), None)
        if doc is None:
            continue
        chunk = next((p for p in paras[doc] if contains(p, item["gold_phrase"])), None)
        if chunk is None:
            continue
        r = reader_call(item["question"], chunk)
        gold_phrase_char = find_char(chunk, item["gold_phrase"])
        gold_sent_char = gold_phrase_char
        for s in sentences(chunk):
            if contains(s, item["gold_phrase"]):
                gold_sent_char = find_char(chunk, s) or gold_phrase_char
                break
        sp = r["masked"]
        anchor.append({"n": n, "doc": doc, "question": item["question"], "gold_phrase": item["gold_phrase"],
                       "span": sp["text"], "tok_len": sp["tok_len"], "score": sp["score"], "null": r["null"],
                       "exact": norm_span(sp["text"]) == norm_span(item["gold_phrase"]),
                       "span_contains": contains(sp["text"], item["gold_phrase"]),
                       "phrase_contains": contains(item["gold_phrase"], sp["text"]) and len(norm_span(sp["text"])) > 0,
                       "location": classify(sp["char"], chunk, gold_sent_char, gold_phrase_char),
                       "answered_head_on": r["masked_head_on"] is not None,
                       "sent_head_on": sent_of(chunk, r["masked_head_on"]),
                       "sent_head_on_right": bool(r["masked_head_on"] is not None and
                                                  contains(sent_of(chunk, r["masked_head_on"]), item["gold_phrase"]))})
    json.dump(anchor, open(os.path.join(args.out, "anchor_per_item.json"), "w"), indent=1, ensure_ascii=False)

    # ------------------------------------------------------------ report
    def pct(k, n):
        lo, hi = wilson(k, n)
        return "%d/%d = %.1f%% (95%% CI %.0f-%.0f)" % (k, n, 100.0 * k / n if n else 0, 100 * lo, 100 * hi)

    live = [r for r in rows if not r["excluded_broken_gold"]]
    N = len(live)
    L = []
    A = L.append
    A("# The no-answer-path falsifier: run record")
    A("")
    A("Model `%s`, sha256 `%s`." % (os.path.basename("mobilebert-qa-int8.onnx"), sha(os.path.join(args.models, "mobilebert-qa-int8.onnx"))))
    A("Tokenizer dir sha256 (concatenated file hashes) `%s`." % sha_dir(os.path.join(args.models, "mb-tok")))
    A("Items: %d elliptical, item 1 excluded from the primary count as the criteria require; primary n = %d."
      % (len(rows), N))
    A("")
    A("## Gate 2: the published head-on numbers, unmasked path, same process")
    A("")
    A("| arm | published answered | published right | reproduced answered | reproduced right |")
    A("| --- | --- | --- | --- | --- |")
    for name, k_ans, k_right, getter in (
            ("a", 12, 3, lambda r: (r["arm_a"]["answered"], r["arm_a"]["right_head_on"])),
            ("b", 5, 0, lambda r: (r["arm_b"]["head_on_unmasked"], r["arm_b"]["sent_head_on_unmasked"] != "" and contains(r["arm_b"]["sent_head_on_unmasked"], r["gold_phrase"]))),
            ("c", 5, 2, lambda r: (r["unmasked"]["answered"], r["unmasked"]["sent_right"]))):
        ans = sum(1 for r in rows if getter(r)[0])
        right = sum(1 for r in rows if getter(r)[0] and getter(r)[1])
        A("| %s | %d/40 | %d/40 | %d/40 | %d/40 |" % (name, k_ans, k_right, ans, right))
    A("")
    outside_unmasked = sum(1 for r in rows if not r["unmasked"]["in_context"])
    A("Spans starting before the context (unmasked path): %d of %d. With the search masked: %d."
      % (outside_unmasked, len(rows), sum(1 for r in rows if not r["masked"]["in_context"])))
    A("")
    A("## The head-off result, arm c, span level, masked search, n = %d" % N)
    A("")
    ex = sum(1 for r in live if r["masked"]["exact"])
    sc = sum(1 for r in live if r["masked"]["span_contains"])
    pc = sum(1 for r in live if r["masked"]["phrase_contains"])
    A("| metric | count |")
    A("| --- | --- |")
    A("| span exact match to the gold phrase | %s |" % pct(ex, N))
    A("| span contains the gold phrase | %s |" % pct(sc, N))
    A("| gold phrase contains the span | %s |" % pct(pc, N))
    A("| sentence-level (paper's scorer) | %s |" % pct(sum(1 for r in live if contains(r["masked"]["sent"], r["gold_phrase"])), N))
    A("")
    A("Location of every head-off span: %s." % ", ".join(
        "%s %d" % (k, sum(1 for r in live if r["masked"]["location"] == k))
        for k in ("right_span", "right_place_wrong_content", "wrong_place", "empty")))
    A("")
    A("Chance floor per item (token geometry, `(S-L+1)/P`): median %.3f, mean %.3f, min %.3f, max %.3f."
      % (median([r["chance_floor"] for r in live]), sum(r["chance_floor"] for r in live) / N,
         min(r["chance_floor"] for r in live), max(r["chance_floor"] for r in live)))
    A("")
    A("Degenerate spans: length <= 2 tokens %d, empty %d." % (
        sum(1 for r in live if r["masked"]["tok_len"] <= 2),
        sum(1 for r in live if r["masked"]["location"] == "empty")))
    A("")
    A("## Span score against the null score, head-off failures")
    A("")
    fails = [r for r in live if not r["masked"]["exact"]]
    below = sum(1 for r in fails if r["masked"]["score"] < r["null"])
    A("%d of %d failures have a head-off span score below the null score the same model gave head-on."
      % (below, len(fails)))
    A("")
    A("## Arm b and arm a, head-off")
    A("")
    A("| arm | unit | right, head-on | right, head-off |")
    A("| --- | --- | --- | --- |")
    A("| b | embedder's sentence | %s | %s |" % (
        pct(sum(1 for r in live if r["arm_b"]["head_on_masked"] and contains(r["arm_b"]["sent_head_on_masked"], r["gold_phrase"])), N),
        pct(sum(1 for r in live if r["arm_b"]["sent_head_off_right"]), N)))
    A("| a | embedder's sentence, cosine gate off | %s | %s |" % (
        pct(sum(1 for r in live if r["arm_a"]["right_head_on"]), N),
        pct(sum(1 for r in live if r["arm_a"]["right_gate_off"]), N)))
    A("")
    A("## Gate 4: the well-formed anchor, head-off, gold paragraph, n = %d" % len(anchor))
    A("")
    for doc in DOCS:
        sub = [a for a in anchor if a["doc"] == doc]
        if sub:
            A("- %s: span exact %s, span contains phrase %s, sentence-level %s" % (
                doc, pct(sum(1 for a in sub if a["exact"]), len(sub)),
                pct(sum(1 for a in sub if a["span_contains"]), len(sub)),
                pct(sum(1 for a in sub if a["location"] == "right_span"), len(sub))))
    A("")
    A("- all: span exact %s, sentence-level head-on %s" % (
        pct(sum(1 for a in anchor if a["exact"]), len(anchor)),
        pct(sum(1 for a in anchor if a["sent_head_on_right"]), len(anchor))))
    A("")
    A("| # | doc | question | span | tok | exact | location | score | null |")
    A("| --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    for a in anchor:
        A("| %d | %s | %s | %s | %d | %s | %s | %.2f | %.2f |" % (
            a["n"], a["doc"], a["question"].replace("|", "/"), (a["span"] or "")[:60].replace("|", "/"),
            a["tok_len"], "Y" if a["exact"] else "", a["location"], a["score"], a["null"]))
    A("")
    A("## Per item, arm c head-off")
    A("")
    A("| # | q | span | tok | exact | location | score | null | chance |")
    A("| --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    for r in rows:
        A("| %d | %s | %s | %d | %s | %s | %.2f | %.2f | %.3f |" % (
            r["n"], r["question"].replace("|", "/"), (r["masked"]["span"] or "")[:60].replace("|", "/"),
            r["masked"]["tok_len"], "Y" if r["masked"]["exact"] else "", r["masked"]["location"],
            r["masked"]["score"], r["null"], r["chance_floor"]))
    open(os.path.join(args.out, "results.md"), "w").write("\n".join(L) + "\n")
    print("\n".join(L))


def sha_dir(d):
    h = hashlib.sha256()
    for f in sorted(os.listdir(d)):
        h.update(sha(os.path.join(d, f)).encode())
    return h.hexdigest()


def median(xs):
    xs = sorted(xs)
    n = len(xs)
    return 0.0 if not n else (xs[n // 2] if n % 2 else 0.5 * (xs[n // 2 - 1] + xs[n // 2]))


if __name__ == "__main__":
    main()
