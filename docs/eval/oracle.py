"""The oracle-paragraph control: hand each arm the paragraph that actually contains the gold phrase.

Section 6 of the report reports this and nothing else in the repository produced those numbers, so
they are regenerated here rather than asserted in prose. Two things are measured:

  * whether the retriever put that paragraph on top on its own, by the same BM25 the app uses, and
  * what each of the three arms does when retrieval is taken out of the picture.

Run it from a directory holding the two model exports, or point --models at one:

    cd <dir with mobilebert-qa-int8.onnx, mb-tok/, and potion-base-8M available to model2vec>
    python3 <repo>/docs/eval/oracle.py --models .

The battery, the pages and the scorer are read from this repository, not from the working directory.
"""
import argparse
import hashlib
import json
import math
import os
import re

import numpy as np
import onnxruntime as ort
from model2vec import StaticModel
from transformers import AutoTokenizer

from appextract import passages, readable

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CLIPS = os.path.join(HERE, "pages")
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
TITLES = {"rust": "What Is Ownership?", "vault": "Obsidian vault", "work": "How to Do Great Work"}
THRESHOLD = 0.40  # the published study's abstention threshold, fixed before the run
CRITERIA_SHA256 = "c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65"
STATS = {"calls": 0, "outside": 0}  # spans that landed outside the context, for the run record
PARAGRAPH = 700  # the app's own passage size

# The same BM25 as battery_run.py: same stop list, same stemmer, same constants, same header bonus.
STOP = set("""a an the and or but if of to in on for with without is are was were be been being it its this that these those as at by from into than then so such not no do does did can could should would will shall may might must about what when where which who whom whose how why i you he she we they my your his her our their me him us them there here just also more most some any all one two get got make made use used using like really very much many s t say says said according note notes clip clips thing things stuff""".split())
K1, B = 1.2, 0.75
HEADER_BONUS = 1.5


def stem(w):
    if len(w) <= 4:
        return w
    if w.endswith("ies") and len(w) > 5:
        return w[:-3] + "y"
    if w.endswith("ing") and len(w) > 5:
        return w[:-3]
    if w.endswith("ed") and len(w) > 5:
        return w[:-2]
    if w.endswith("es") and len(w) > 5:
        return w[:-2]
    if w.endswith("s") and not w.endswith("ss") and len(w) > 4:
        return w[:-1]
    return w


def terms(t):
    return [stem(w) for w in re.findall(r"[0-9a-zA-Z]+", t.lower()) if len(w) > 1 and w not in STOP]


class Bm25:
    """One index over every paragraph of every page, exactly as battery_run.py builds it."""

    def __init__(self, paras, titles):
        self.paras = paras
        self.titles = titles
        self.tf = [dict((x, ts.count(x)) for x in set(ts)) for ts in (terms(p) for p in paras)]
        self.len = [len(terms(p)) for p in paras]
        self.df = {}
        for tf in self.tf:
            for x in tf:
                self.df[x] = self.df.get(x, 0) + 1
        self.avg = sum(self.len) / max(len(self.len), 1)

    def top(self, query, limit=1):
        qt = list(dict.fromkeys(terms(query)))
        scored = []
        for i, _ in enumerate(self.paras):
            s = 0.0
            for t in qt:
                f = self.tf[i].get(t)
                if not f:
                    continue
                d = self.df.get(t, 0)
                s += math.log(1.0 + (len(self.paras) - d + 0.5) / (d + 0.5)) * (f * (K1 + 1)) / (
                    f + K1 * (1 - B + B * self.len[i] / self.avg))
            if s <= 0:
                continue
            s += sum(1 for t in qt if t in set(terms(self.titles[i]))) * HEADER_BONUS
            scored.append((s, i))
        scored.sort(reverse=True)
        return scored[:limit]


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)


def contains(hay, needle):
    return flat(needle) in flat(hay)


def sentences(text):
    return [s.strip() for s in re.split(r"(?<=[.!?])\s+", text) if s.strip()]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--models", default=os.getcwd(), help="directory holding mobilebert-qa-int8.onnx and mb-tok/")
    ap.add_argument("--out", default="", help="write every arm's answer to this JSON, for a blind score")
    ap.add_argument("--unmasked", action="store_true",
                    help="search the whole sequence as the published run did, to reproduce it; the default masks to the context")
    args = ap.parse_args()

    text = {k: readable(open(os.path.join(CLIPS, f), encoding="utf-8", errors="replace").read()) for k, f in DOCS.items()}
    paras = {k: passages(text[k], PARAGRAPH) for k in DOCS}
    items = json.load(open(os.path.join(HERE, "paraphrase.json"), encoding="utf-8"))["items"]

    flat_paras, flat_titles = [], []
    for k in DOCS:
        for p in paras[k]:
            flat_paras.append(p)
            flat_titles.append(TITLES[k])
    index = Bm25(flat_paras, flat_titles)

    m2v = StaticModel.from_pretrained("minishlab/potion-base-8M")
    tok = AutoTokenizer.from_pretrained(os.path.join(args.models, "mb-tok"))
    sess = ort.InferenceSession(os.path.join(args.models, "mobilebert-qa-int8.onnx"), providers=["CPUExecutionProvider"])

    def context_span(enc, n):
        """Token range of the context. The question comes first, so the answer cannot start before it.

        Without this the argmax can land inside the question, on a [SEP] or on padding; with the
        no-answer comparison on, the null hides the consequence. 35 of the 40 best spans in the first
        published run were inside the question.
        """
        ids = enc["input_ids"][0]
        tt = enc.get("token_type_ids")
        if tt is not None and (tt[0] == 1).any():
            first = int(np.argmax(tt[0] == 1))
            last = int(len(tt[0]) - 1 - np.argmax((tt[0] == 1)[::-1]))
        else:
            first = int(np.argmax(ids == tok.sep_token_id)) + 1
            last = n - 1
        if ids[last] == tok.sep_token_id: # the trailing [SEP] is not context
            last -= 1
        return first, last + 1

    def reader(q, chunk):
        enc = tok(q, chunk, return_tensors="np", max_length=384, truncation=True, padding="max_length")
        feed = {i.name: enc[i.name].astype(np.int64) for i in sess.get_inputs()}
        st, en = sess.run(None, feed)
        n = int(enc["attention_mask"][0].sum())
        ctx_start, ctx_end = context_span(enc, n)
        if args.unmasked: # the published path, kept only so the difference can be reproduced
            lo, hi = 0, n
        else:
            lo, hi = ctx_start, ctx_end
        best = (lo, lo, -1e9)
        for i in range(lo, hi):
            for j in range(i, min(i + 30, hi)):
                if st[0][i] + en[0][j] > best[2]:
                    best = (i, j, st[0][i] + en[0][j])
        STATS["calls"] += 1
        if best[0] < ctx_start or best[1] >= ctx_end:
            STATS["outside"] += 1
        assert lo <= best[0] and best[1] < hi, "span outside the search range: %r" % (best,)
        null = float(st[0][0] + en[0][0])
        return tok.decode(enc["input_ids"][0][best[0]:best[1] + 1]).strip() if best[2] > null else None

    def best_sentence(q, chunk):
        sents = sentences(chunk)
        if not sents:
            return ""
        qv = m2v.encode([q])[0]
        return sents[int(np.argmax(m2v.encode(sents) @ qv))]

    def arm_a(q, chunk):
        if float(m2v.encode([q])[0] @ m2v.encode([chunk])[0]) < THRESHOLD:
            return None
        return best_sentence(q, chunk)

    def arm_b(q, chunk):
        if reader(q, chunk) is None:
            return None
        return best_sentence(q, chunk)

    def arm_c(q, chunk):
        span = reader(q, chunk)
        if span is None:
            return None
        for s in sentences(chunk):
            if contains(s, span):
                return s
        return span

    arms = (("a", arm_a), ("b", arm_b), ("c", arm_c))
    rows = []
    tally = {name: {"answered": 0, "right": 0, "wrong": 0, "abstained": 0} for name, _ in arms}
    retrieved = 0

    print("Oracle paragraph: the passage containing the gold phrase, handed to each arm directly.")
    print("Thresholds as published and as fixed before the run: arm a cosine >= %.2f, arms b and c the" % THRESHOLD)
    print("reader's no-answer head. Passage unit: the app's %d characters, then sentences within it.\n" % PARAGRAPH)

    for n, item in enumerate(items, 1):
        doc = item["doc"]
        chunk = next((p for p in paras[doc] if contains(p, item["gold_phrase"])), None)
        if chunk is None:
            print("%2d. NO PASSAGE CONTAINS THE GOLD PHRASE: %s" % (n, item["question"]))
            continue
        # Does the retriever find it unaided? BM25 top-1 over every passage, no gold phrase involved.
        top = index.top(item["question"], 1)
        if top and flat_paras[top[0][1]] == chunk:
            retrieved += 1
        row = {"question": item["question"], "gold_phrase": item["gold_phrase"], "answers": {}}
        print("%2d. %s" % (n, item["question"]))
        print("    gold: %s" % item["gold_phrase"])
        for name, arm in arms:
            got = arm(item["question"], chunk)
            row["answers"][name] = got if got is not None else ""
            if got is None:
                tally[name]["abstained"] += 1
                print("    %s: abstained" % name)
            elif contains(got, item["gold_phrase"]):
                tally[name]["answered"] += 1
                tally[name]["right"] += 1
                print("    %s: RIGHT  %s" % (name, got[:100]))
            else:
                tally[name]["answered"] += 1
                tally[name]["wrong"] += 1
                print("    %s: %s" % (name, got[:100]))
        rows.append(row)
        print()

    print("Per arm, over %d items: answered / right / wrong / abstained" % len(items))
    for name, _ in arms:
        t = tally[name]
        print("  arm %s: %d / %d / %d / %d" % (name, t["answered"], t["right"], t["wrong"], t["abstained"]))
    print("\nBM25 put the gold passage on top for %d of %d items." % (retrieved, len(items)))
    print("Spans outside the context: %d of %d reader calls%s." % (
        STATS["outside"], STATS["calls"], " (--unmasked: the published path)" if args.unmasked else ""))
    if args.out:
        json.dump({"criteria_sha256": CRITERIA_SHA256,
                   "condition": "oracle paragraph, the passage containing the gold phrase, handed to each arm",
                   "model_sha256": sha256_file(os.path.join(args.models, "mobilebert-qa-int8.onnx")),
                   "reader": "csarron/mobilebert-uncased-squad-v2 rev 6d49c30d06c6042041039f6fe076b011f0c2053c, ONNX opset 14, int8 dynamic",
                   "unmasked_search": bool(args.unmasked),
                   "spans_outside_context": STATS["outside"], "reader_calls": STATS["calls"],
                   "rows": rows},
                  open(args.out, "w"), indent=1, ensure_ascii=False)
        print("answers written to", args.out)


if __name__ == "__main__":
    main()

