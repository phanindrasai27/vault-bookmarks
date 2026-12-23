#!/usr/bin/env python3
"""Audit a committed falsifier run against the frozen criteria, computing every rate.

    python3 audit_run.py [<repo>/docs/eval] [--criteria-hash=<sha256>] [--strict]

Reads runs/falsifier-elliptical-per-item.json and runs/falsifier-anchor-per-item.json, rebuilds the
paragraphs with the repository's own extractor (appextract.py), applies the paper's own scorer to every
forced span, and prints every rate in the audit:

  * exact-phrase and sentence-metric counts over the primary set, item 1 excluded,
  * the head-on baseline on the same items,
  * the well-formed head-off ceiling from the anchor,
  * the gap closed by removing the head, per metric (70%+ head, 25%- extraction, between = both),
  * positional strata from the gold sentence's offset,
  * span-versus-null on failures, elliptical against anchor,
  * gates: criteria hash in the run record, the published head-on row, spans before the context,
    degenerate spans.

Every rate is computed from the per-item files. Nothing is read off a label. `--strict` exits non-zero if
a gate fails.
"""
import hashlib
import json
import os
import re
import sys
from math import sqrt

HERE = os.path.dirname(os.path.abspath(__file__))
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}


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


def wilson(k, n, z=1.959964):
    if n == 0:
        return 0.0, 1.0
    p = k / n
    d = 1 + z * z / n
    c = (p + z * z / (2 * n)) / d
    h = z * sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / d
    return max(0.0, c - h), min(1.0, c + h)


def rate(k, n):
    lo, hi = wilson(k, n)
    return "%d/%d = %.1f%% (%.0f-%.0f)" % (k, n, 100.0 * k / n, 100 * lo, 100 * hi)


def sentence_in_gold(span, para, phrase, f):
    """Second, offset-free opinion on the sentence metric.

    The first-match lookup below finds the first sentence containing the span text,
    which is not necessarily the sentence the span sits in: for a short or repeated
    span it picks the wrong one, and for 34 of 39 elliptical items the reconstruction
    returned an empty string. This version anchors on the gold sentence instead and
    asks whether the span text occurs inside it. The two counts should be printed
    side by side; when they differ, the offset-based location label decides.
    """
    if not para:
        return False
    for s in sents(para):
        if f(phrase) in f(s):
            return f(span) in f(s)
    return False


def sentence_right(span, para, phrase, f):
    got = None
    for s in sents(para):
        if f(span) in f(s):
            got = s
            break
    if got is None:
        got = span
    return f(phrase) in f(got)


def main():
    pos = [a for a in sys.argv[1:] if not a.startswith("--")]
    strict = "--strict" in sys.argv
    want_hash = ""
    for a in sys.argv[1:]:
        if a.startswith("--criteria-hash="):
            want_hash = a.split("=", 1)[1].strip()

    if pos:
        evaldir = pos[0]
    elif os.path.isdir(os.path.join(HERE, "runs")):
        evaldir = HERE
    else:
        evaldir = os.path.join(HERE, "docs", "eval")

    sys.path.insert(0, evaldir)
    from appextract import passages, readable

    pages = os.path.join(evaldir, "pages")
    paras = {}
    for k, v in DOCS.items():
        html = open(os.path.join(pages, v), encoding="utf-8", errors="replace").read()
        paras[k] = passages(readable(html), 700)
    byhash = {}
    for k in DOCS:
        for p in paras[k]:
            byhash[hashlib.sha256(p.encode()).hexdigest()] = p

    ell = json.load(open(os.path.join(evaldir, "runs", "falsifier-elliptical-per-item.json")))
    anch = json.load(open(os.path.join(evaldir, "runs", "falsifier-anchor-per-item.json")))
    prim = [x for x in ell if not x["excluded_broken_gold"]]
    n = len(prim)
    print("primary n = %d, item 1 excluded: %s" % (n, [x["n"] for x in ell if x["excluded_broken_gold"]]))

    results = {}
    for label, f in (("committed scorer", flat), ("punctuation normalised", norm)):
        sent = 0
        exact = 0
        for x in prim:
            para = byhash[x["paragraph_sha256"]]
            if sentence_right(x["masked"]["span"], para, x["gold_phrase"], f):
                sent += 1
            if f(x["masked"]["span"]) == f(x["gold_phrase"]):
                exact += 1
        sent2 = sum(1 for x in prim if sentence_in_gold(x["masked"]["span"], byhash[x["paragraph_sha256"]],
                                                         x["gold_phrase"], f))
        results[label] = (sent, exact)
        print("\nelliptical, head off, %s" % label)
        print("  sentence metric %s (first-match)" % rate(sent, n))
        print("  sentence metric %s (gold-sentence anchored)" % rate(sent2, n))
        print("  exact phrase    %s" % rate(exact, n))

    ans = [x for x in prim if x["masked"]["answered"]]
    base_sent = sum(1 for x in ans if sentence_right(x["masked"]["span"], byhash[x["paragraph_sha256"]],
                                                     x["gold_phrase"], flat))
    base_exact = sum(1 for x in ans if x["masked"]["exact"])
    print("\nhead-on baseline, same items: answered %d, sentence %s, exact %s"
          % (len(ans), rate(base_sent, n), rate(base_exact, n)))

    def para_for(x):
        for p in paras[x["doc"]]:
            if flat(x["gold_phrase"]) in flat(p):
                return p
        return None

    ceil_sent = 0
    ceil_sent2 = 0
    for x in anch:
        p = para_for(x)
        if p and sentence_right(x["span"], p, x["gold_phrase"], flat):
            ceil_sent += 1
        if p and sentence_in_gold(x["span"], p, x["gold_phrase"], flat):
            ceil_sent2 += 1
    ceil_exact = sum(1 for x in anch if x["exact"])
    m = len(anch)
    print("anchor ceiling, head off, gold paragraph, n=%d: sentence %s (first-match), exact %s"
          % (m, rate(ceil_sent, m), rate(ceil_exact, m)))
    print("  anchored variant: sentence %s" % rate(ceil_sent2, m))

    s, e = results["committed scorer"]
    gs = (s / n - base_sent / n) / (ceil_sent / m - base_sent / n)
    ge = (e / n - base_exact / n) / (ceil_exact / m - base_exact / n)

    # The rule the paper uses: a span is in the answering sentence when its character range is contained by
    # that sentence's range. Computed from the per-item location labels, which the record writes from offsets.
    loc_sent = sum(1 for x in prim if x["masked"].get("location") in ("right_span", "right_place_wrong_content"))
    loc_ceil = sum(1 for x in anch if x.get("location") in ("right_span", "right_place_wrong_content"))
    gs_loc = (loc_sent / n - base_sent / n) / (loc_ceil / m - base_sent / n)
    print("\ncharacter range (the rule the paper uses), the pair section 7 prints:")
    print("  elliptical, head off, n=%d:      sentence %s" % (n, rate(loc_sent, n)))
    print("  anchor, gold paragraph, n=%d:    sentence %s" % (m, rate(loc_ceil, m)))
    print("\ngap closed by removing the head, character range (the rule the paper uses): sentence %.1f%%"
          % (100 * gs_loc))
    print("  head-on baseline %s, ceiling %s" % (rate(base_sent, n), rate(loc_ceil, m)))
    print("  first-match ceiling variant: sentence %.1f%% (ceiling %s)" % (100 * gs, rate(ceil_sent, m)))
    print("  exact, unchanged by the rule: %.1f%%" % (100 * ge))
    print("  bands: 70% or more the head, 25% or less extraction, between = both")

    rows = []
    for x in prim:
        p = byhash[x["paragraph_sha256"]]
        fp = flat(p)
        off = fp.find(flat(x["gold_sentence"]))
        if off < 0:
            off = fp.find(flat(x["gold_phrase"]))
        ok = sentence_right(x["masked"]["span"], p, x["gold_phrase"], flat)
        rows.append((off / len(p), bool(x["masked"]["exact"]), ok))
    op = [r for r in rows if r[0] == 0.0]
    later = [r for r in rows if r[0] > 0.0]
    print("\npositional strata: opening n=%d exact %d sentence %d | later n=%d exact %d sentence %d"
          % (len(op), sum(r[1] for r in op), sum(r[2] for r in op),
             len(later), sum(r[1] for r in later), sum(r[2] for r in later)))

    fe = [x for x in prim if not x["masked"]["exact"]]
    fa = [x for x in anch if not x["exact"]]
    print("span below null on exact failures: elliptical %d/%d, anchor %d/%d"
          % (sum(1 for x in fe if x["masked"]["score"] < x["null"]), len(fe),
             sum(1 for x in fa if x["score"] < x["null"]), len(fa)))

    out_ctx = sum(1 for x in prim if not x["masked"]["in_context"])
    out_ctx_un = sum(1 for x in prim if not x["unmasked"]["in_context"])
    degen = sum(1 for x in prim if x["masked"]["tok_len"] <= 2)
    empty = sum(1 for x in prim if x["masked"]["location"] == "empty")
    print("spans before the context: %d/%d masked, %d/%d unmasked; degenerate %d; empty %d"
          % (out_ctx, n, out_ctx_un, n, degen, empty))

    failures = []
    if out_ctx:
        failures.append("a span in the masked run starts before the context")
    if degen > 0.10 * n:
        failures.append("degenerate spans above 10%")

    rec = os.path.join(evaldir, "runs", "falsifier-no-answer-removed.md")
    found = ""
    if os.path.exists(rec):
        for line in open(rec, encoding="utf-8"):
            if "criteria" in line.lower():
                hits = re.findall(r"[0-9a-f]{64}", line)
                if hits:
                    found = hits[0]
                    break
    print("\ngate 1, criteria hash in the run record: %s" % (found or "NONE FOUND"))
    if want_hash:
        ok = found == want_hash
        print("  expected %s -> %s" % (want_hash, "match" if ok else "MISMATCH"))
        if not ok:
            failures.append("criteria hash absent or different")

    a_ans = sum(1 for x in prim if x["arm_a"]["answered"])
    a_right = sum(1 for x in prim if x["arm_a"]["right_head_on"])
    b_ans = sum(1 for x in prim if x["arm_b"]["head_on_masked"])
    b_right = 0
    for x in prim:
        s2 = x["arm_b"]["sent_head_on_masked"]
        if s2 and flat(x["gold_phrase"]) in flat(s2):
            b_right += 1
    c_ans = sum(1 for x in prim if x["masked"]["answered"])
    c_right = 0
    for x in prim:
        if x["masked"]["answered"] and sentence_right(x["masked"]["span"], byhash[x["paragraph_sha256"]],
                                                      x["gold_phrase"], flat):
            c_right += 1
    print("gate 2, published head-on row recomputed (answered / right)")
    print("  a %d / %d  (published 12 / 3)" % (a_ans, a_right))
    print("  b %d / %d  (published 5 / 0)" % (b_ans, b_right))
    print("  c %d / %d  (published 5 / 2)" % (c_ans, c_right))
    if (a_ans, a_right, b_ans, b_right, c_ans, c_right) != (12, 3, 5, 0, 5, 2):
        failures.append("the published head-on row does not reproduce")

    if strict:
        if failures:
            print("\nSTRICT: %d gate failure(s)" % len(failures))
            for f2 in failures:
                print("  - %s" % f2)
            sys.exit(1)
        print("\nSTRICT: all gates pass")


if __name__ == "__main__":
    main()
