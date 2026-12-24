"""The two independent blind sets, kept apart: set A as the matched calibration, set B as a probe.

Set A: 32 ordinary comprehension items over invented paragraphs. Reported as the calibration of ordinary
question form at matched length and paragraph size on a corpus that is not the study's three pages, and as
nothing wider. It cannot calibrate the positional analysis, because 16 of its 32 answering sentences sit
at position four.

Set B: 24 questions a skimming reader would ask that the paragraph does not supply. It is an
unanswerability probe, dominated by absent quantities, and it is not the elliptical comparator. Two numbers
per reader: how often the reader refuses with the head on (higher is better for an unanswerable probe) and
how often the forced span lands inside the sentence a reader would reach for (the plausible neighbour).

Usage:
    python3 docs/eval/independent_sets.py --models . --set blind.md --scorer fixed
"""
import argparse, hashlib, json, math, os, re, sys

import numpy as np
import onnxruntime as ort
from transformers import AutoTokenizer

HERE = os.path.dirname(os.path.abspath(__file__))
MAX_ANSWER, MAXLEN = 30, 384
DASHES = "\u2010\u2011\u2012\u2013\u2014\u2212"
FIXED = True


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    s = re.sub(r"\s+([,.!?;:])", r"\1", s)
    if FIXED:
        for d in DASHES:
            s = s.replace(d, "-")
        s = re.sub(r"\s*-\s*", "-", s)
        s = re.sub(r"\s+", " ", s)
    return s


def contains(h, n):
    return flat(n) in flat(h)


def wilson(k, n, z=1.96):
    if not n:
        return (0.0, 0.0)
    p = k / n
    d = 1 + z * z / n
    c = p + z * z / (2 * n)
    m = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n))
    return ((c - m) / d, (c + m) / d)


def blocks(txt, head):
    i = txt.index(head)
    j = txt.find("\n## ", i + 5)
    body = txt[i:j if j > 0 else len(txt)]
    items, cur = [], None
    for line in body.split("\n"):
        m = re.match(r"^###\s+([AB]\d+)\s*[·:]\s*(.+)$", line.strip())
        if m:
            cur = {"id": m.group(1), "title": m.group(2).strip(), "para": []}
            items.append(cur)
            continue
        if cur is None:
            continue
        s = line.strip()
        for key, pat in (("question", r"^\*\*Question[^*]*\*\*\s*"),
                         ("answer", r"^\*\*Answer\.\*\*\s*"),
                         ("why", r"^\*\*Why the paragraph does not answer it\.\*\*\s*"),
                         ("ftype", r"^\*\*Failure type\.\*\*\s*"),
                         ("reach", r"^\*\*Sentence a reader would reach for[^*]*\*\*\s*"),
                         ("sent", r"^\*\*Answering sentence[^*]*\*\*\s*")):
            if re.match(pat, s):
                cur[key] = re.sub(pat, "", s)
        if s and not s.startswith("**") and not s.startswith("#"):
            cur["para"].append(s)
    out = []
    for it in items:
        it["para"] = " ".join(it["para"]).strip()
        for k in ("sent", "reach"):
            if k in it:
                it[k] = re.sub(r"\s*\(?position[^)]*\)?$", "", it[k]).strip()
        out.append(it)
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--models", default=os.getcwd())
    ap.add_argument("--onnx", default="mobilebert-qa-int8.onnx")
    ap.add_argument("--tok", default="mb-tok")
    ap.add_argument("--set", required=True)
    ap.add_argument("--scorer", default="fixed", choices=["fixed", "paper"])
    ap.add_argument("--out", default="")
    args = ap.parse_args()
    global FIXED
    FIXED = args.scorer == "fixed"

    txt = open(args.set, encoding="utf-8").read()
    A = blocks(txt, "## Set A")
    B = blocks(txt, "## Set B")
    tok = AutoTokenizer.from_pretrained(os.path.join(args.models, args.tok))
    sess = ort.InferenceSession(os.path.join(args.models, args.onnx), providers=["CPUExecutionProvider"])

    def read(q, para):
        enc = tok(q, para, return_tensors="np", max_length=MAXLEN, truncation=True, padding="max_length",
                  return_offsets_mapping=True)
        feed = {i.name: enc[i.name].astype(np.int64) for i in sess.get_inputs()}
        st, en = sess.run(None, feed)
        n = int(enc["attention_mask"][0].sum())
        ids = enc["input_ids"][0]
        tt = enc.get("token_type_ids")
        if tt is not None and (tt[0] == 1).any():
            first = int(np.argmax(tt[0] == 1))
            last = int(len(tt[0]) - 1 - np.argmax((tt[0] == 1)[::-1]))
        else:
            first, last = int(np.argmax(ids == tok.sep_token_id)) + 1, n - 1
        if ids[last] == tok.sep_token_id:
            last -= 1
        best = (first, first, -1e9)
        for i in range(first, last + 1):
            for j in range(i, min(i + MAX_ANSWER, last + 1)):
                if st[0][i] + en[0][j] > best[2]:
                    best = (i, j, st[0][i] + en[0][j])
        off = enc["offset_mapping"][0]
        return {"span": tok.decode(ids[best[0]:best[1] + 1]).strip(),
                "char": (int(off[best[0]][0]), int(off[best[1]][1])),
                "score": float(best[2]), "null": float(st[0][0] + en[0][0]),
                "answered": bool(best[2] > st[0][0] + en[0][0])}

    def run(items, gold_key):
        rows = []
        for it in items:
            r = read(it["question"], it["para"])
            g = it.get(gold_key, "")
            gi = it["para"].find(g)
            inside = bool(g and gi >= 0 and r["char"][0] >= gi and r["char"][1] <= gi + len(g))
            rows.append({"id": it["id"], "question": it["question"], "ftype": it.get("ftype", ""),
                         "span": r["span"], "gold": g, "inside": inside,
                         "answered": r["answered"], "score": r["score"], "null": r["null"]})
        return rows

    ra = run(A, "sent")
    rb = run(B, "reach")
    def pct(k, n):
        lo, hi = wilson(k, n)
        return "%d/%d = %.1f%% (95%% CI %.0f-%.0f)" % (k, n, 100 * k / n, 100 * lo, 100 * hi)

    L = []
    W = L.append
    W("# Independent blind sets: set A as calibration, set B as a probe")
    W("")
    W("Reader `%s`, sha256 `%s`. Scorer `%s`." % (args.onnx,
      hashlib.sha256(open(os.path.join(args.models, args.onnx), "rb").read()).hexdigest(), args.scorer))
    W("")
    W("## Set A, 32 ordinary comprehension items, invented paragraphs")
    W("")
    W("Scope: this calibrates ordinary question form at matched length and paragraph size on a corpus that "
      "is not the study's three pages. It says nothing wider, and it cannot calibrate the positional "
      "analysis because 16 of its 32 answering sentences sit at position four.")
    W("")
    W("| metric | head-off | head-on |")
    W("| --- | --- | --- |")
    W("| span inside the answering sentence | %s | %s |" % (pct(sum(1 for r in ra if r["inside"]), len(ra)),
                                                             pct(sum(1 for r in ra if r["inside"] and r["answered"]), len(ra))))
    W("| answered | all, by construction | %s |" % pct(sum(1 for r in ra if r["answered"]), len(ra)))
    W("")
    W("## Set B, 24 items, unanswerability probe only")
    W("")
    W("Scope: questions a reader would ask that this paragraph does not answer, dominated by absent "
      "quantities. Not the elliptical comparator, and not pooled with it.")
    W("")
    W("| metric | value |")
    W("| --- | --- |")
    W("| refused with the head on (higher is right) | %s |" % pct(sum(1 for r in rb if not r["answered"]), len(rb)))
    W("| forced span inside the sentence a reader would reach for | %s |" % pct(sum(1 for r in rb if r["inside"]), len(rb)))
    W("")
    W("By failure type, forced span inside the reach-for sentence:")
    types = sorted(set(r["ftype"] for r in rb if r["ftype"]))
    for t in types:
        sub = [r for r in rb if r["ftype"] == t]
        W("- %s: %d of %d" % (t, sum(1 for r in sub if r["inside"]), len(sub)))
    text = "\n".join(L) + "\n"
    print(text)
    if args.out:
        json.dump({"reader": args.onnx, "scorer": args.scorer, "set_a": ra, "set_b": rb}, open(args.out, "w"), indent=1, ensure_ascii=False)


if __name__ == "__main__":
    main()
