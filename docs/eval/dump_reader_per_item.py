#!/usr/bin/env python3
"""Per-item dump for the DistilBERT SQuAD 1 reader, in the format of the committed records.

Produces elliptical_per_item.json and anchor_per_item.json with the same field names as
docs/eval/noanswer-out/mobilebert-fixed/, so the DistilBERT row in section 7 can be checked
item by item rather than only counted.

Model: Xenova/distilbert-base-uncased-distilled-squad_onnx-quantized, revision
2887f9bbe69e2424162045d8e1ed468e2bf58b45, model.onnx sha256
22f2b002449269feea05c5675b9c387b423a2154dedb2c9d127e6ffdeef7004a, 67,004,982 bytes.
The reader has no null token and no token_type_ids: it cannot refuse, by construction.

    python3 dump_distilbert.py <repo>/docs/eval <model dir> <out dir>
"""
import hashlib
import json
import os
import re
import sys

import numpy as np
import onnxruntime as ort
from tokenizers import Tokenizer

MAXLEN = 384
MAXANS = 30
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html",
        "work": "paulgraham-greatwork.html"}


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    s = re.sub(r"\s+([,.!?;:])", r"\1", s)
    return re.sub(r"\s*'\s*", "'", s)


def norm(s):
    return re.sub(r"\s*-\s*", "-", flat(s))


def sents(t):
    return [x.strip() for x in re.split(r"(?<=[.!?])\s+", t) if x.strip()]


def norm_with_map(para):
    """lowercased/whitespace-collapsed string plus index map back to para offsets"""
    buf, idx, prev_space = [], [], False
    for i, ch in enumerate(para):
        c = ch
        if c in "\u2019\u2018":
            c = "'"
        elif c in "\u201c\u201d":
            c = '"'
        if c.isspace():
            if prev_space:
                continue
            c, prev_space = " ", True
        else:
            prev_space = False
        buf.append(c.lower())
        idx.append(i)
    return "".join(buf), idx


def gold_sentence_char(para, phrase):
    norm_s, idx = norm_with_map(para)
    hit = norm_s.find(flat(phrase))
    if hit < 0:
        return None
    starts = [0] + [m.end() for m in re.finditer(r"[.!?]\s+", norm_s)]
    ends = [m.start() for m in re.finditer(r"[.!?]\s+", norm_s)] + [len(norm_s)]
    for s, e in zip(starts, ends):
        if s <= hit < e + 1:
            return (idx[s], idx[min(e, len(idx) - 1)] + 1), (hit, hit + len(flat(phrase)))
    return None


def find_char(para, needle):
    i = para.find(needle)
    if i >= 0:
        return (i, i + len(needle))
    n, idx = norm_with_map(para)
    k = n.find(flat(needle))
    if k >= 0:
        return (idx[k], idx[min(k + len(flat(needle)) - 1, len(idx) - 1)] + 1)
    return None


def main():
    evaldir, modeldir, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
    sys.path.insert(0, evaldir)
    from appextract import passages, readable

    paras = {}
    byhash = {}
    for k, v in DOCS.items():
        html = open(os.path.join(evaldir, "pages", v), encoding="utf-8", errors="replace").read()
        paras[k] = passages(readable(html), 700)
        for p in paras[k]:
            byhash[hashlib.sha256(p.encode()).hexdigest()] = p

    tok = Tokenizer.from_file(os.path.join(modeldir, "tokenizer.json"))
    model_file = os.path.join(modeldir, "model_int8.onnx")
    if not os.path.exists(model_file):
        model_file = os.path.join(modeldir, "model.onnx")
    sess = ort.InferenceSession(model_file, providers=["CPUExecutionProvider"])
    names = [i.name for i in sess.get_inputs()]

    def decode(para, question):
        enc = tok.encode(question, para)
        ids = enc.ids[:MAXLEN]
        offs = enc.offsets[:MAXLEN]
        seq = enc.sequence_ids[:MAXLEN]
        n = len(ids)
        feed = {"input_ids": np.array([ids], dtype=np.int64),
                "attention_mask": np.ones((1, n), dtype=np.int64),
                "token_type_ids": np.array([[0 if s == 0 else 1 for s in seq]], dtype=np.int64)}
        feed = {k: v for k, v in feed.items() if k in names}
        st, en = sess.run(None, feed)
        st, en = st[0], en[0]
        ctx = [i for i in range(n) if seq[i] == 1]
        ctx_start, ctx_end = (ctx[0], ctx[-1] + 1) if ctx else (0, n)
        best = None
        for i in ctx:
            for j in range(i, min(i + MAXANS, n)):
                if seq[j] != 1:
                    break
                sc = st[i] + en[j]
                if best is None or sc > best[0]:
                    best = (sc, i, j)
        if best is None:
            return None
        score, i, j = best
        cs, ce = int(offs[i][0]), int(offs[j][1])
        return {"span": para[cs:ce], "tok": [i, j], "tok_len": j - i + 1, "score": float(score),
                "char": (cs, ce), "in_context": True, "null": float(st[0] + en[0]),
                "ctx_start": ctx_start, "ctx_end": ctx_end, "n_tokens": n}

    def classify(span_char, gs_char, ph_char):
        s, e = span_char
        if e <= s:
            return "empty"
        if s < gs_char[0] or e > gs_char[1]:
            return "wrong_place"
        if max(s, ph_char[0]) < min(e, ph_char[1]):
            return "right_span"
        return "right_place_wrong_content"

    def annotate(span, para, phrase, gs, ph):
        d = dict(span=span["span"], tok=span["tok"], tok_len=span["tok_len"],
                 score=span["score"], in_context=True,
                 location=classify(span["char"], gs, ph),
                 exact=norm(span["span"]) == norm(phrase),
                 span_contains=flat(phrase) in flat(span["span"]),
                 phrase_contains=flat(span["span"]) in flat(phrase),
                 answered=True)
        got = None
        for s_ in sents(para):
            if flat(span["span"]) in flat(s_):
                got = s_
                break
        d["sent"] = got or ""
        d["sent_right"] = bool(got) and flat(phrase) in flat(got)
        d["sent_head_off"] = True
        d["sent_head_off_right"] = d["sent_right"]
        return d

    # elliptical
    ell = json.load(open(os.path.join(evaldir, "runs", "falsifier-elliptical-per-item.json")))
    out_e = []
    for x in ell:
        para = byhash[x["paragraph_sha256"]]
        phrase = x["gold_phrase"]
        g = gold_sentence_char(para, phrase)
        if g is None:
            continue
        gs, ph = g
        span = decode(para, x["question"])
        if span is None:
            continue
        masked = annotate(span, para, phrase, gs, ph)
        row = {k: x.get(k) for k in ("n", "doc", "question", "gold_phrase", "gold_sentence",
                                     "paragraph_sha256", "cosine", "excluded_broken_gold",
                                     "arm_a_sentence", "chance_floor")}
        row["gold_sent_offset"] = gs[0]
        row["gold_sent_frac"] = round(gs[0] / max(len(para), 1), 6)
        row["gold_sent_index"] = [i for i, s_ in enumerate(sents(para)) if flat(phrase) in flat(s_)][0] + 1
        row["n_sentences"] = len(sents(para))
        row["paragraph_tokens"] = span["n_tokens"]
        row["null"] = span["null"]
        row["ctx_start"] = span["ctx_start"]
        row["ctx_end"] = span["ctx_end"]
        row["masked"] = masked
        row["unmasked"] = dict(masked, sent_head_off=False, sent_head_off_right=False)
        row["arm_a"] = x.get("arm_a")
        row["arm_b"] = x.get("arm_b")
        out_e.append(row)

    # anchor
    anch = json.load(open(os.path.join(evaldir, "runs", "falsifier-anchor-per-item.json")))
    out_a = []
    for x in anch:
        para = next((p for p in paras[x["doc"]] if flat(x["gold_phrase"]) in flat(p)), None)
        if para is None:
            continue
        phrase = x["gold_phrase"]
        g = gold_sentence_char(para, phrase)
        if g is None:
            continue
        gs, ph = g
        span = decode(para, x["question"])
        if span is None:
            continue
        d = annotate(span, para, phrase, gs, ph)
        out_a.append({"n": x["n"], "doc": x["doc"], "question": x["question"],
                      "gold_phrase": phrase, "span": d["span"], "tok_len": d["tok_len"],
                      "score": d["score"], "null": span["null"],
                      "exact": d["exact"], "span_contains": d["span_contains"],
                      "phrase_contains": d["phrase_contains"], "location": d["location"],
                      "answered_head_on": True, "sent_head_on": d["sent"],
                      "sent_head_on_right": d["sent_right"],
                      "gold_sent_offset": gs[0],
                      "gold_sent_frac": round(gs[0] / max(len(para), 1), 6),
                      "gold_sent_index": [i for i, s_ in enumerate(sents(para)) if flat(phrase) in flat(s_)][0] + 1,
                      "n_sentences": len(sents(para)), "paragraph_tokens": span["n_tokens"]})

    os.makedirs(outdir, exist_ok=True)
    json.dump(out_e, open(os.path.join(outdir, "elliptical_per_item.json"), "w"), indent=1)
    json.dump(out_a, open(os.path.join(outdir, "anchor_per_item.json"), "w"), indent=1)

    prim = [r for r in out_e if not r["excluded_broken_gold"]]
    def cnt(rows, key, val=True):
        return sum(1 for r in rows if r["masked"][key] == val)
    sent_loc = sum(1 for r in prim if r["masked"]["location"] in ("right_span", "right_place_wrong_content"))
    print("elliptical n=%d  sentence(location)=%d  exact=%d  sent_head_off_right=%d"
          % (len(prim), sent_loc, cnt(prim, "exact"), cnt(prim, "sent_head_off_right")))
    print("anchor n=%d  sentence(location)=%d  exact=%d"
          % (len(out_a), sum(1 for r in out_a if r["location"] in ("right_span", "right_place_wrong_content")),
             sum(1 for r in out_a if r["exact"])))
    print("anchor misses:", [r["n"] for r in out_a if r["location"] not in ("right_span", "right_place_wrong_content")])
    print("elliptical sentence hits:", [r["n"] for r in prim if r["masked"]["location"] in ("right_span", "right_place_wrong_content")])


if __name__ == "__main__":
    main()
