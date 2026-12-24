#!/usr/bin/env python3
"""Independent replication of the no-answer-removed run, from the weights.

Runs the 40 oracle paragraphs of docs/eval/paraphrase.json through an int8 ONNX MobileBERT SQuAD 2
reader, head on and head off, with the span search restricted to the context, and scores each item with
the paper's own scorer. Prints the counts to compare against the committed record.

    python3 replicate_reader.py <repo>/docs/eval <dir with model_int8.onnx, tokenizer.json>

Nothing here reads the committed per-item files. The only inputs are the item bank, the pages and the
model, so the numbers are independent of the experimenter's run.
"""
import json
import os
import re
import sys

import numpy as np
import onnxruntime as ort
from tokenizers import Tokenizer

MAXLEN = 384
SPAN_WINDOW = 30


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)


def norm(s):
    s = flat(s)
    s = re.sub(r"\s*-\s*", "-", s)
    return re.sub(r"\s*'\s*", "'", s)


def sents(t):
    return [x.strip() for x in re.split(r"(?<=[.!?])\s+", t) if x.strip()]


def main():
    evaldir, modeldir = sys.argv[1], sys.argv[2]
    sys.path.insert(0, evaldir)
    from appextract import passages, readable

    docs = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
    paras = {}
    for k, v in docs.items():
        html = open(os.path.join(evaldir, "pages", v), encoding="utf-8", errors="replace").read()
        paras[k] = passages(readable(html), 700)

    items = json.load(open(os.path.join(evaldir, "paraphrase.json"), encoding="utf-8"))["items"]

    tok = Tokenizer.from_file(os.path.join(modeldir, "tokenizer.json"))
    tok.enable_truncation(max_length=MAXLEN)
    model_file = os.path.join(modeldir, "model_int8.onnx")
    if not os.path.exists(model_file):
        model_file = os.path.join(modeldir, "model.onnx")
    sess = ort.InferenceSession(model_file, providers=["CPUExecutionProvider"])
    need_types = any(i.name == "token_type_ids" for i in sess.get_inputs())
    no_null = "--no-null" in sys.argv

    def encode(q, chunk):
        enc = tok.encode(q, chunk)
        ids = enc.ids[:MAXLEN]
        n = len(ids)
        pad = MAXLEN - n
        input_ids = np.array([ids + [0] * pad], dtype=np.int64)
        mask = np.array([[1] * n + [0] * pad], dtype=np.int64)
        types = np.array([[0] * MAXLEN], dtype=np.int64)
        # context starts after the question and its [SEP]; find the second [SEP]-delimiter position
        sep = tok.token_to_id("[SEP]")
        first_sep = ids.index(sep) if sep in ids else 0
        return input_ids, mask, types, n, first_sep + 1, enc.tokens

    def run(q, chunk, head_off, masked=True):
        input_ids, mask, types, n, ctx_start, tokens = encode(q, chunk)
        feed = {"input_ids": input_ids, "attention_mask": mask}
        if need_types:
            feed["token_type_ids"] = types
        st, en = sess.run(None, feed)
        st, en = st[0], en[0]
        best = (0, 0, -1e9)
        lo = ctx_start if masked else 0
        for i in range(lo, n):
            for j in range(i, min(i + SPAN_WINDOW, n)):
                s = st[i] + en[j]
                if s > best[2]:
                    best = (i, j, s)
        null = float(st[0] + en[0])
        if no_null:
            pass
        elif not head_off and best[2] <= null:
            return None, best[2], null, tokens
        ids = input_ids[0][best[0]:best[1] + 1].tolist()
        return tok.decode(ids, skip_special_tokens=True).strip(), best[2], null, tokens

    rows = []
    tally = {"head_on": 0, "head_off_sent": 0, "head_off_exact": 0, "answered": 0, "n": 0}
    for idx, item in enumerate(items, 1):
        para = next((p for p in paras[item["doc"]] if flat(item["gold_phrase"]) in flat(p)), None)
        if para is None:
            continue
        span_on, s_on, null, _ = run(item["question"], para, head_off=False)
        span_off, s_off, _, _ = run(item["question"], para, head_off=True)
        ans = span_on is not None
        right_on = False
        if ans:
            got = None
            for s in sents(para):
                if flat(span_on) in flat(s):
                    got = s
                    break
            if got is None:
                got = span_on
            right_on = flat(item["gold_phrase"]) in flat(got)
        got_off = None
        for s in sents(para):
            if flat(span_off) in flat(s):
                got_off = s
                break
        if got_off is None:
            got_off = span_off
        sent_off = flat(item["gold_phrase"]) in flat(got_off)
        exact_off = flat(span_off) == flat(item["gold_phrase"])
        exact_norm = norm(span_off) == norm(item["gold_phrase"])
        if not item.get("excluded_broken_gold", idx == 1):
            tally["n"] += 1
            tally["answered"] += ans
            tally["head_on"] += right_on
            tally["head_off_sent"] += sent_off
            tally["head_off_exact"] += exact_off
            tally["norm"] = tally.get("norm", 0) + exact_norm
            if exact_off or exact_norm:
                tally.setdefault("hits", []).append((idx, bool(exact_off), bool(exact_norm)))
        rows.append((idx, item["question"][:48], span_on, span_off, sent_off, exact_off))
        print("%2d ans=%d right=%d | off_sent=%d off_exact=%d | %s"
              % (idx, ans, right_on, sent_off, exact_off, (span_off or "")[:60]))

    n = tally["n"]
    print("\nprimary n = %d (item 1 excluded)" % n)
    print("head on: answered %d/%d, right %d/%d" % (tally["answered"], n, tally["head_on"], n))
    print("head off, sentence metric %d/%d = %.1f%%" % (tally["head_off_sent"], n, 100.0 * tally["head_off_sent"] / n))
    print("head off, exact phrase    %d/%d = %.1f%%  (punctuation-normalised %d/%d)"
          % (tally["head_off_exact"], n, 100.0 * tally["head_off_exact"] / n, tally.get("norm", 0), n))
    print("exact hits, item numbers: %s" % [h[0] for h in tally.get("hits", [])])
    run_anchor(evaldir, modeldir, run)
    run_factalone(evaldir, modeldir, run)


def run_anchor(evaldir, modeldir, run):
    """The well-formed ceiling: the 30 in-corpus items, head off, gold paragraph."""
    sys.path.insert(0, evaldir)
    from appextract import passages, readable

    docs = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
    paras = {}
    for k, v in docs.items():
        html = open(os.path.join(evaldir, "pages", v), encoding="utf-8", errors="replace").read()
        paras[k] = passages(readable(html), 700)
    items = json.load(open(os.path.join(evaldir, "battery.json"), encoding="utf-8"))["in_corpus"]
    sent = 0
    exact = 0
    n = 0
    for item in items:
        para = next((p for p in paras[item["doc"]] if flat(item["gold_phrase"]) in flat(p)), None)
        if para is None:
            continue
        span, _, _, _ = run(item["question"], para, head_off=True)
        got = None
        for s in sents(para):
            if flat(span) in flat(s):
                got = s
                break
        if got is None:
            got = span
        n += 1
        sent += flat(item["gold_phrase"]) in flat(got)
        exact += flat(span) == flat(item["gold_phrase"])
    print("\nanchor, head off, gold paragraph, n=%d: sentence %d/%d = %.1f%%, exact %d/%d = %.1f%%"
          % (n, sent, n, 100.0 * sent / n, exact, n, 100.0 * exact / n))


def run_factalone(evaldir, modeldir, run):
    """A harder ceiling: the 30 fact-alone questions, written from the fact and never shown the page."""
    sys.path.insert(0, evaldir)
    from appextract import passages, readable

    docs = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
    paras = {}
    for k, v in docs.items():
        html = open(os.path.join(evaldir, "pages", v), encoding="utf-8", errors="replace").read()
        paras[k] = passages(readable(html), 700)
    base = json.load(open(os.path.join(evaldir, "battery.json"), encoding="utf-8"))["in_corpus"]
    items = json.load(open(os.path.join(evaldir, "fact-alone.json"), encoding="utf-8"))
    sent = 0
    exact = 0
    n = 0
    for it in items:
        src = base[it["rewrite_of"] - 1]
        doc = src["doc"]
        phrase = it["fact"]
        para = next((p for p in paras[doc] if flat(phrase) in flat(p)), None)
        if para is None:
            continue
        span, _, _, _ = run(it["rewrite"], para, head_off=True)
        got = None
        for s2 in sents(para):
            if flat(span) in flat(s2):
                got = s2
                break
        if got is None:
            got = span
        n += 1
        sent += flat(phrase) in flat(got)
        exact += flat(span) == flat(phrase)
    print("fact-alone ceiling, head off, gold paragraph, n=%d: sentence %d/%d = %.1f%%, exact %d/%d = %.1f%%"
          % (n, sent, n, 100.0 * sent / n, exact, n, 100.0 * exact / n))


if __name__ == "__main__":
    main()
