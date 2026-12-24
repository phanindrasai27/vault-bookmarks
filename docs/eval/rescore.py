"""The sentence scorer, restated: the paper's own rule, and the same rule with punctuation normalised.

The artefact this fixes: the reader decodes "nested sub-folders" as "nested sub - folders", because the
tokenizer splits the hyphen. `flat()` in battery_run.py and oracle.py lowercases and collapses whitespace
but leaves that spacing alone, so a span that is literally the answer fails containment. The same
normalisation is missing from the exact-match test.

Two modes, both computed here so the old numbers can be kept beside the new ones:
  paper   flat() as committed: curly quotes, whitespace, spacing before punctuation
  fixed   paper, plus: hyphen and dash spacing collapsed, unicode dashes unified, spaces dropped before
          punctuation and after an opening bracket

The returned unit is oracle.py's arm c: the sentence containing the span, or the raw span when no
sentence contains it.

Usage:
    python3 docs/eval/rescore.py --items out/elliptical_per_item.json --passages-from pages
"""
import argparse, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}

DASHES = "\u2010\u2011\u2012\u2013\u2014\u2212"


def flat(s, fixed=False):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    s = re.sub(r"\s+([,.!?;:])", r"\1", s)
    if fixed:
        for d in DASHES:
            s = s.replace(d, "-")
        s = re.sub(r"\s*-\s*", "-", s)          # "sub - folders" -> "sub-folders"
        s = re.sub(r"\(\s+", "(", s)
        s = re.sub(r"\s+\)", ")", s)
        s = re.sub(r"\s+", " ", s)
    return s


def contains(hay, needle, fixed=False):
    return flat(needle, fixed) in flat(hay, fixed)


def norm_span(s, fixed=False):
    s = flat(s, fixed).strip()
    s = re.sub(r"^[-*\u2013\u2014]\s*", "", s)
    return s.strip(" \t\"'()[].,;:!?")


def sentences(text):
    return [x.strip() for x in re.split(r"(?<=[.!?])\s+", text) if x.strip()]


def returned_unit(chunk, span, fixed=False):
    """oracle.py's arm c: the sentence containing the span, else the span itself."""
    for s in sentences(chunk):
        if contains(s, span, fixed):
            return s
    return span


def score(items, passages, mode="paper", condition="head_off"):
    fixed = mode == "fixed"
    n = sent = exact = 0
    hits = []
    for it in items:
        if it.get("excluded_broken_gold"):
            continue
        chunk = next((p for p in passages[it["doc"]] if contains(p, it["gold_phrase"])), None)
        if chunk is None:
            continue
        span = (it["masked"]["span"] or "")
        if condition == "head_on" and not it["masked"]["answered"]:
            unit = ""
        else:
            unit = returned_unit(chunk, span, fixed)
        ok = contains(unit, it["gold_phrase"], fixed) if unit else False
        ex = norm_span(span, fixed) == norm_span(it["gold_phrase"], fixed)
        n += 1
        sent += 1 if ok else 0
        exact += 1 if ex else 0
        hits.append((it["n"], ok, ex, span, it["gold_phrase"]))
    return n, sent, exact, hits


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--items", required=True, nargs="+")
    ap.add_argument("--pages", default=os.path.join(HERE, "pages"))
    ap.add_argument("--condition", default="head_off", choices=["head_off", "head_on"])
    args = ap.parse_args()
    sys.path.insert(0, HERE)
    from appextract import readable, passages as mk

    text = {k: readable(open(os.path.join(args.pages, f), encoding="utf-8", errors="replace").read())
            for k, f in DOCS.items()}
    passages = {k: mk(text[k], 700) for k in DOCS}
    print("| file | mode | sentence-level | span exact |")
    print("| --- | --- | --- | --- |")
    for path in args.items:
        items = json.load(open(path))
        for mode in ("paper", "fixed"):
            n, sent, exact, hits = score(items, passages, mode, args.condition)
            print("| %s | %s | %d/%d = %.1f%% | %d/%d = %.1f%% |" % (
                os.path.basename(path), mode, sent, n, 100 * sent / n, exact, n, 100 * exact / n))
        n, sent_p, exact_p, _ = score(items, passages, "paper", args.condition)
        _, sent_f, exact_f, hits = score(items, passages, "fixed", args.condition)
        moved = [(h[0], h[3], h[4]) for h in hits if h[1] and h[3] != ""]
        print("")
    # item-level movement, mobilebert only
    path = args.items[0]
    items = json.load(open(path))
    _, s_p, e_p, hp = score(items, passages, "paper", args.condition)
    _, s_f, e_f, hf = score(items, passages, "fixed", args.condition)
    moved = [h for h, g in zip(hf, hp) if (h[1] and not g[1]) or (h[2] and not g[2])]
    print("Items that move under the fix (first file):")
    for n, ok, ex, span, gold in moved:
        print("- item %d: sentence %s, exact %s | span `%s` | gold `%s`" % (
            n, "right" if ok else "not", "right" if ex else "not", span[:70], gold))


if __name__ == "__main__":
    main()
