"""The matched anchor: ordinary comprehension items from the blind set, run on the same reader.

Set A of the blind question file: 32 items, each with its own paragraph, the question a careful reader
would ask, the answer as the paragraph states it, and the answering sentence verbatim. This runs the
reader head-off (the null comparison removed) and head-on over those paragraphs, so the elliptical
class has an exact-phrase ceiling measured on ordinary questions at the same instrument.

Scoring, and why it is two metrics:
  inside_sentence  the span falls inside the answering sentence. This is the analogue of the elliptical
                   "right_span" location class.
  exact_answer     the span, normalised, equals the stated answer. This is the analogue of span-exact
                   on the elliptical class, and it is the strict one.

Usage:
    python3 docs/eval/matched_anchor.py --models . --set /path/to/set-a.md --out out.json
"""
import argparse, hashlib, json, math, os, re, sys

import numpy as np
import onnxruntime as ort
from transformers import AutoTokenizer

HERE = os.path.dirname(os.path.abspath(__file__))
MAX_ANSWER, MAXLEN = 30, 384


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)


def norm(s):
    s = flat(s).strip()
    s = re.sub(r"^[-*\u2013\u2014]\s*", "", s)
    return s.strip(" \t\"'()[].,;:!?")


def contains(hay, needle):
    return flat(needle) in flat(hay)


def wilson(k, n, z=1.96):
    if not n:
        return (0.0, 0.0)
    p = k / n
    d = 1 + z * z / n
    c = p + z * z / (2 * n)
    m = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n))
    return ((c - m) / d, (c + m) / d)


def parse_set_a(path):
    txt = open(path, encoding="utf-8").read()
    i = txt.index("## Set A")
    j = txt.find("\n## Set B", i)
    block = txt[i:j if j > 0 else len(txt)]
    items, cur = [], None
    for line in block.split("\n"):
        m = re.match(r"^###\s+(A\d+)\s*[·:]\s*(.+)$", line.strip())
        if m:
            cur = {"id": m.group(1), "title": m.group(2).strip(), "para": []}
            items.append(cur)
            continue
        if cur is None:
            continue
        s = line.strip()
        if s.startswith("**Question.**"):
            cur["question"] = s.split("**Question.**", 1)[1].strip()
        elif s.startswith("**Answer.**"):
            cur["answer"] = s.split("**Answer.**", 1)[1].strip()
        elif s.startswith("**Answering sentence"):
            body = re.sub(r"^\*\*Answering sentence[^*]*\*\*\s*", "", s)
            cur["sent_raw"] = body
            mm = re.search(r"position\s+(\d+)\s+of\s+(\d+)", s)
            if mm:
                cur["pos"], cur["n_sent"] = int(mm.group(1)), int(mm.group(2))
        elif s and not s.startswith("**") and not s.startswith("#"):
            cur["para"].append(s)
    out = []
    for it in items:
        if not all(k in it for k in ("question", "answer", "sent_raw")):
            continue
        it["para"] = " ".join(it["para"]).strip()
        it["sentence"] = re.sub(r"\s*\(?position[^)]*\)?$", "", it["sent_raw"]).strip()
        out.append(it)
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--models", default=os.getcwd())
    ap.add_argument("--onnx", default="mobilebert-qa-int8.onnx")
    ap.add_argument("--tok", default="mb-tok")
    ap.add_argument("--set", default="")
    ap.add_argument("--out", default="")
    args = ap.parse_args()

    items = parse_set_a(args.set)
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
        ctx_start, ctx_end = first, last + 1
        best = (ctx_start, ctx_start, -1e9)
        for i in range(ctx_start, ctx_end):
            for j in range(i, min(i + MAX_ANSWER, ctx_end)):
                if st[0][i] + en[0][j] > best[2]:
                    best = (i, j, st[0][i] + en[0][j])
        null = float(st[0][0] + en[0][0])
        off = enc["offset_mapping"][0]
        return {"span": tok.decode(ids[best[0]:best[1] + 1]).strip(),
                "char": (int(off[best[0]][0]), int(off[best[1]][1])),
                "tok_len": best[1] - best[0] + 1, "score": float(best[2]), "null": null,
                "answered": best[2] > null, "ctx_tokens": ctx_end - ctx_start}

    rows = []
    for it in items:
        para, q = it["para"], it["question"]
        r = read(q, para)
        s_idx = para.find(it["sentence"])
        s_char = (s_idx, s_idx + len(it["sentence"])) if s_idx >= 0 else None
        inside = bool(s_char and r["char"][0] >= s_char[0] and r["char"][1] <= s_char[1])
        S = len(tok(it["sentence"])["input_ids"]) - 2
        P = r["ctx_tokens"]
        rows.append({"id": it["id"], "title": it["title"], "question": q, "answer": it["answer"],
                     "sentence": it["sentence"], "sentence_verbatim": s_idx >= 0,
                     "pos": it.get("pos"), "n_sent": it.get("n_sent"),
                     "para_chars": len(para), "paragraph_tokens": P,
                     "span": r["span"], "tok_len": r["tok_len"], "score": r["score"], "null": r["null"],
                     "answered_head_on": r["answered"],
                     "inside_sentence": inside,
                     "exact_answer": norm(r["span"]) == norm(it["answer"]),
                     "span_contains_answer": contains(r["span"], it["answer"]),
                     "chance_inside": max(0.0, (S - r["tok_len"] + 1) / P) if P else 0.0})

    n = len(rows)
    ins = sum(1 for r in rows if r["inside_sentence"])
    ex = sum(1 for r in rows if r["exact_answer"])
    hon = sum(1 for r in rows if r["answered_head_on"])
    hon_ins = sum(1 for r in rows if r["answered_head_on"] and r["inside_sentence"])
    lo_i, hi_i = wilson(ins, n)
    lo_e, hi_e = wilson(ex, n)
    lines = []
    A = lines.append
    A("# Matched anchor: the blind ordinary-comprehension set, head-off")
    A("")
    A("Reader `%s`, %d bytes, sha256 `%s`." % (args.onnx, os.path.getsize(os.path.join(args.models, args.onnx)),
                                               hashlib.sha256(open(os.path.join(args.models, args.onnx), "rb").read()).hexdigest()))
    A("Items: %d of set A, all with the answering sentence found verbatim in the paragraph: %d of %d."
      % (n, sum(1 for r in rows if r["sentence_verbatim"]), n))
    A("Paragraph length: median %d chars, range %d to %d. Answering sentence median position %s of %s."
      % (sorted(r["para_chars"] for r in rows)[n // 2], min(r["para_chars"] for r in rows),
         max(r["para_chars"] for r in rows),
         sorted(r["pos"] for r in rows if r["pos"])[n // 2], sorted(r["n_sent"] for r in rows if r["n_sent"])[n // 2]))
    A("")
    A("| metric | count |")
    A("| --- | --- |")
    A("| span inside the answering sentence (the analogue of right_span) | %d/%d = %.1f%% (95%% CI %.0f-%.0f) |" % (ins, n, 100 * ins / n, 100 * lo_i, 100 * hi_i))
    A("| span exactly the stated answer | %d/%d = %.1f%% (95%% CI %.0f-%.0f) |" % (ex, n, 100 * ex / n, 100 * lo_e, 100 * hi_e))
    A("| span contains the stated answer | %d/%d |" % (sum(1 for r in rows if r["span_contains_answer"]), n))
    A("| head-on: answered / answered and inside | %d/%d / %d |" % (hon, n, hon_ins))
    A("")
    A("Chance floor for the inside-sentence metric, from token geometry: mean %.3f, median %.3f."
      % (sum(r["chance_inside"] for r in rows) / n, sorted(r["chance_inside"] for r in rows)[n // 2]))
    A("")
    A("| # | q | span | inside | exact | score | null |")
    A("| --- | --- | --- | --- | --- | --- | --- |")
    for r in rows:
        A("| %s | %s | %s | %s | %s | %.2f | %.2f |" % (r["id"], r["question"].replace("|", "/"),
                                                        (r["span"] or "")[:50].replace("|", "/"),
                                                        "Y" if r["inside_sentence"] else "",
                                                        "Y" if r["exact_answer"] else "", r["score"], r["null"]))
    text = "\n".join(lines) + "\n"
    print(text)
    if args.out:
        json.dump({"set": os.path.basename(args.set), "model": args.onnx, "rows": rows}, open(args.out, "w"), indent=1, ensure_ascii=False)


if __name__ == "__main__":
    main()
