#!/usr/bin/env python3
"""Offset-based sentence metric for a reader, independent of the first-match lookup.

For each item: tokenise (paragraph, question) with offset mapping, take the argmax
start/end over context positions, convert the winning tokens to character offsets in
the paragraph, and ask whether that character range falls inside the character range of
the gold sentence. This is the arbiter the audit uses when the text-based methods
disagree.

usage: offsets_reader.py MODELDIR [--no-null] [--tag NAME]
"""
import json
import os
import re
import sys

import numpy as np
import onnxruntime as ort
from tokenizers import Tokenizer

EVAL = "/tmp/vb3/docs/eval"
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html",
        "work": "paulgraham-greatwork.html"}
MAXLEN = 384
MAXANS = 30


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    s = re.sub(r"\s+([,.!?;:])", r"\1", s)
    return re.sub(r"\s*'\s*", "'", s)


def load_paras():
    sys.path.insert(0, EVAL)
    from appextract import passages, readable
    out = {}
    for k, v in DOCS.items():
        html = open(os.path.join(EVAL, "pages", v), encoding="utf-8", errors="replace").read()
        for p in passages(readable(html), 700):
            out[p] = k
    return out


def find_para(paras, phrase):
    for p in paras:
        if flat(phrase) in flat(p):
            return p
    return None


def gold_sentence_span(para, phrase):
    """character range of the sentence in para that contains the phrase"""
    f = flat(para)
    ph = flat(phrase)
    # map: build a normalised string with an index map back to original positions
    idx = []
    buf = []
    prev_space = False
    for i, ch in enumerate(para):
        c = ch
        if c in "\u2019\u2018":
            c = "'"
        elif c in "\u201c\u201d":
            c = '"'
        if c.isspace():
            if prev_space:
                continue
            c = " "
            prev_space = True
        else:
            prev_space = False
        buf.append(c.lower())
        idx.append(i)
    norm = "".join(buf)
    hit = norm.find(ph)
    if hit < 0:
        return None
    # sentence boundaries on the normalised string
    starts = [0] + [m.end() for m in re.finditer(r"[.!?]\s+", norm)]
    ends = [m.start() for m in re.finditer(r"[.!?]\s+", norm)] + [len(norm)]
    for s, e in zip(starts, ends):
        if s <= hit < e + 1:
            return idx[s], idx[min(e, len(idx) - 1)] + 1
    return None


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    model_dir = args[0]
    no_null = "--no-null" in sys.argv
    tag = model_dir.rstrip("/").split("/")[-1]

    tok = Tokenizer.from_file(os.path.join(model_dir, "tokenizer.json"))
    sess = ort.InferenceSession(os.path.join(model_dir, "model_int8.onnx")
                                if os.path.exists(os.path.join(model_dir, "model_int8.onnx"))
                                else os.path.join(model_dir, "model.onnx"),
                                providers=["CPUExecutionProvider"])
    names = [i.name for i in sess.get_inputs()]

    paras = load_paras()
    byhash = {}
    for p in paras:
        import hashlib
        byhash[hashlib.sha256(p.encode()).hexdigest()] = p

    def run(para, question):
        enc = tok.encode(question, para)
        ids = enc.ids[:MAXLEN]
        offs = enc.offsets[:MAXLEN]
        seq = enc.sequence_ids[:MAXLEN]
        n = len(ids)
        feed = {"input_ids": np.array([ids], dtype=np.int64),
                "attention_mask": np.ones((1, n), dtype=np.int64),
                "token_type_ids": np.array([[0 if s == 0 else 1 for s in seq]], dtype=np.int64)}
        feed = {k: v for k, v in feed.items() if k in names}
        out = sess.run(None, feed)
        start, end = out[0][0], out[1][0]
        ctx = [i for i in range(n) if seq[i] == 1]
        best = None
        for i in ctx:
            hi = min(i + MAXANS, n)
            for j in range(i, hi):
                if seq[j] != 1:
                    break
                sc = start[i] + end[j]
                if best is None or sc > best[0]:
                    best = (sc, i, j)
        if best is None:
            return None
        _, i, j = best
        cs, ce = offs[i][0], offs[j][1]
        return para[cs:ce], cs, ce

    def score(items, key_para, key_phrase, cond=None):
        sent = exact = 0
        rows = []
        for x in items:
            cond_d = x[cond] if cond else x
            para = key_para(x)
            if para is None:
                continue
            got = run(para, x["question"])
            if got is None:
                rows.append((x["n"], False, False))
                continue
            span, cs, ce = got
            gs = gold_sentence_span(para, x["gold_phrase"])
            in_sent = bool(gs) and cs >= gs[0] and ce <= gs[1]
            ex = flat(span) == flat(x["gold_phrase"])
            sent += in_sent
            exact += ex
            rows.append((x["n"], in_sent, ex))
        return sent, exact, rows

    ell = json.load(open(os.path.join(EVAL, "runs", "falsifier-elliptical-per-item.json")))
    ell = [x for x in ell if not x.get("excluded_broken_gold")]
    anch = json.load(open(os.path.join(EVAL, "runs", "falsifier-anchor-per-item.json")))

    s1, e1, r1 = score(ell, lambda x: byhash[x["paragraph_sha256"]], "gold_phrase")
    s2, e2, r2 = score(anch, lambda x: find_para(paras, x["gold_phrase"]), "gold_phrase")
    n1, n2 = len(r1), len(r2)
    print("%s  no_null=%s" % (tag, no_null))
    print("  elliptical  n=%d  sentence(offsets) %d = %.1f%%   exact %d = %.1f%%"
          % (n1, s1, 100.0 * s1 / n1, e1, 100.0 * e1 / n1))
    print("  anchor      n=%d  sentence(offsets) %d = %.1f%%   exact %d = %.1f%%"
          % (n2, s2, 100.0 * s2 / n2, e2, 100.0 * e2 / n2))
    print("  elliptical sentence hits: %s" % [n for n, s, _ in r1 if s])
    print("  elliptical exact hits:    %s" % [n for n, _, e in r1 if e])
    print("  anchor sentence misses:   %s" % [n for n, s_, _ in r2 if not s_])
    print("  anchor exact hits:        %s" % [n for n, _, e in r2 if e])


if __name__ == "__main__":
    main()
