"""Coverage across the whole battery, on the metric the app ships.

The question this answers: does lexical coverage carry any usable signal for the gate's decision, or is
it only the case that one threshold (0.75) failed? One operating point cannot show that a signal fails;
two distributions can.

The metric is the shipped one, not an approximation of it: the three pages are the app's three clips
with their titles, lines and topics, passages are 700 characters, BM25 is the app's (K1 1.2, B 0.75,
header bonus 1.5, highlight bonus 0.75, best passage per clip, top five hits), and coverage is the share
of the question's terms that the top three passages carry, which is what the card shows. A question
whose top score is under the app's MIN_SCORE of 1.2 is refused before coverage is looked at, and is
reported as such rather than scored as 0.0.

    python3 <repo>/docs/eval/coverage_sweep.py
"""
import json
import math
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CLIPS = os.path.join(HERE, "pages")
sys.path.insert(0, HERE)
from appextract import readable  # noqa: E402

# The app's three clips, as the app's own fixture list names them; the pages are in pages/.
DOCS = [
    ("c1", "stephango-vault.html", "How I use Obsidian", "the vault is the file system, the app is disposable", ["obsidian", "note-taking"]),
    ("c2", "paulgraham-greatwork.html", "How to do great work", "curiosity, then a pile of notes", ["career", "writing"]),
    ("c3", "rust-ownership.html", "What is ownership?", "the borrow checker rules", ["rust", "software"]),
]
PASSAGE = 700
K1, B = 1.2, 0.75
HEADER_BONUS = 1.5
HIGHLIGHT_BONUS = 0.75
MIN_SCORE = 1.2
SHOWN = 3  # EXTRACT_HITS: the card shows three passages, and coverage is over those
LIMIT = 5  # the gate asks retrieval for five

NATURAL_HARNESS = [
    "What does the Rust book say about ownership?",
    "What does Steph Ango keep his notes in?",
    "What does Paul Graham say about curiosity?",
    "How does the Rust book describe memory management?",
    "Do the notes mention how a vault is laid out and how a program manages memory?",
]

STOP = set("""a an the and or but if of to in on for with without is are was were be been being it its this that these those as at by from into than then so such not no do does did can could should would will shall may might must about what when where which who whom whose how why i you he she we they my your his her our their me him us them there here just also more most some any all one two get got make made use used using like really very much many s t say says said according note notes clip clips thing things stuff""".split())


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


def passages(text):
    clean = re.sub(r"\s+", " ", text).strip()
    if not clean:
        return []
    if len(clean) <= PASSAGE:
        return [clean]
    out, current = [], ""
    for sentence in re.split(r"(?<=[.!?])\s+", clean):
        for piece in ([sentence] if len(sentence) <= PASSAGE else [sentence[i:i + PASSAGE] for i in range(0, len(sentence), PASSAGE)]):
            if len(current) + len(piece) > PASSAGE and current:
                out.append(current.strip())
                current = ""
            current += piece + " "
    if current.strip():
        out.append(current.strip())
    return out


class Index:
    def __init__(self, clips):
        self.docs = []
        for clip in clips:
            for p in passages(clip.text):
                ts = terms(p)
                if ts:
                    self.docs.append((clip.id, p, dict((x, ts.count(x)) for x in set(ts)), len(ts)))
        self.df = {}
        for _, _, tf, _ in self.docs:
            for x in tf:
                self.df[x] = self.df.get(x, 0) + 1
        self.avg = sum(d[3] for d in self.docs) / max(len(self.docs), 1)
        self.headers = {c.id: set(terms(c.title + " " + c.line + " " + " ".join(c.topics) + " " + c.note)) for c in clips}
        self.highlights = {c.id: set(terms(c.highlight)) for c in clips}

    def coverage(self, question, with_provenance=False, with_passage=False):
        qt = list(dict.fromkeys(terms(question)))
        if not qt or not self.docs:
            return (0.0, 0.0, []) if (with_provenance or with_passage) else (0.0, 0.0)
        best = {}
        for cid, p, tf, length in self.docs:
            score = 0.0
            for t in qt:
                f = tf.get(t)
                if not f:
                    continue
                d = self.df.get(t, 0)
                score += math.log(1.0 + (len(self.docs) - d + 0.5) / (d + 0.5)) * (f * (K1 + 1)) / (
                    f + K1 * (1 - B + B * length / self.avg))
            if score <= 0:
                continue
            score += sum(1 for t in qt if t in self.headers[cid]) * HEADER_BONUS
            score += sum(1 for t in qt if t in self.highlights[cid]) * HIGHLIGHT_BONUS
            if score <= 0:
                continue
            if cid not in best or best[cid][0] < score:
                best[cid] = (score, p)
        if not best:
            return (0.0, 0.0, []) if (with_provenance or with_passage) else (0.0, 0.0)
        ordered = sorted(best.items(), key=lambda kv: -kv[1][0])[:LIMIT]
        hits = [v for _, v in ordered]
        top = hits[0][0]
        shown = [set(terms(p)) for _, p in hits[:SHOWN]]
        covered = sum(1 for t in qt if any(t in s for s in shown))
        if with_provenance:
            return covered / len(qt), top, [cid for cid, _ in ordered[:SHOWN]]
        if with_passage:
            return covered / len(qt), top, [p for _, p in ordered[:SHOWN]]
        return covered / len(qt), top


class Clip:
    def __init__(self, cid, title, line, topics, text, note):
        self.id, self.title, self.line, self.topics, self.text, self.note = cid, title, line, topics, text, note
        self.highlight = ""


def fragment(clips):
    """One clip per passage, which is the shape the product has: a vault is many notes, so the three
    shown passages are a slice of the corpus rather than one from each document."""
    out = []
    for clip in clips:
        for n, p in enumerate(passages(clip.text)):
            piece = Clip("%s#%d" % (clip.id, n), clip.title, clip.line, clip.topics, p, clip.note)
            out.append(piece)
    return out


def load():
    clips = []
    for cid, f, title, line, topics in DOCS:
        text = readable(open(os.path.join(CLIPS, f), encoding="utf-8", errors="replace").read())
        clips.append(Clip(cid, title, line, topics, text, title + ".md"))
    battery = json.load(open(os.path.join(HERE, "battery.json"), encoding="utf-8"))
    para = json.load(open(os.path.join(HERE, "paraphrase.json"), encoding="utf-8"))["items"]
    traps = json.load(open(os.path.join(HERE, "traps.json"), encoding="utf-8"))["questions"]
    rewritten = [i["question"] for i in
                 json.load(open(os.path.join(HERE, "natural.json"), encoding="utf-8"))["items"]]
    globals()["NATURAL_REWRITTEN"] = rewritten
    globals()["NATURAL_TYPED"] = NATURAL_HARNESS
    fa_path = os.path.join(HERE, "fact-alone.json")
    if os.path.exists(fa_path):
        globals()["FACT_ALONE"] = [r["rewrite"] for r in json.load(open(fa_path, encoding="utf-8"))]
    return clips, battery, para, traps


BATTERY = PARA = TRAPS = None
NATURAL_REWRITTEN = []
NATURAL_TYPED = []
FACT_ALONE = []


def sweep(label, clips, pinned, pinned71=None):
    print("=" * 100)
    print("CORPUS SHAPE: %s (%d clips)" % (label, len(clips)))
    print("=" * 100)
    index = Index(clips)
    classes = {
        "in-corpus": [i["question"] for i in BATTERY["in_corpus"]],
        # The five questions a person would actually type, which the harness carries and the battery
        # does not: every in-corpus item was written around a phrase from its page, so the in-corpus
        # class is phrased in the corpus's own words and is the easy half of this decision.
        # Two rows, not one. The thirty rewrites inherit the in-corpus question's vocabulary, which was
        # chosen from the page, so they are natural in word order and in-corpus in vocabulary; the five
        # harness questions were typed without the corpus's phrasing in front of the writer. Pooling them
        # gives a weighted average of two different difficulties, which is what the first version of this
        # sweep did.
        "natural-rewritten": NATURAL_REWRITTEN,
        "natural-typed": NATURAL_TYPED,
        # The discriminating class: the same thirty facts rewritten by a model given only the fact and the
        # original question, never the passage, and told nothing about coverage or thresholds. If this
        # matches the page-aware rewrites, the author seeing the page is not what produced the difference.
        "natural-fact-alone": FACT_ALONE,
        "elliptical": [i["question"] for i in PARA],
        "out-of-corpus": [i["question"] for i in BATTERY["out_of_corpus"]],
        "near-miss": [i["question"] for i in BATTERY["near_miss"]],
        "traps": TRAPS,
    }
    scores = {name: [] for name in classes}
    gated = {name: 0 for name in classes}
    for name, questions in classes.items():
        for q in questions:
            cov, top = index.coverage(q)
            if top < MIN_SCORE:
                gated[name] += 1
                continue
            scores[name].append(cov)

    print("Coverage on the shipped metric, %d questions over %d classes." % (sum(len(v) for v in classes.values()), len(classes)))
    print("Refused before coverage by the score gate (top score < %.1f): %s\n" % (
        MIN_SCORE, ", ".join("%s %d/%d" % (k, gated[k], len(classes[k])) for k in classes)))
    print("%-14s %5s %6s %6s %6s   distribution" % ("class", "n", "min", "med", "max"))
    for name in classes:
        v = sorted(scores[name])
        if not v:
            print("%-14s %5d   (all refused by the score gate)" % (name, 0))
            continue
        med = v[len(v) // 2]
        print("%-14s %5d %6.2f %6.2f %6.2f   %s" % (name, len(v), v[0], med, v[-1], " ".join("%.2f" % x for x in v)))

    def ok(x, t):
        # Rounded to the precision the table prints. Without this a coverage of 4/6 = 0.6667 prints as
        # 0.67 and is then dropped by a comparison against the float 0.67, so every class in the 0.67 row
        # reads low and the row disagrees with the sentence beside it.
        return round(x, 2) >= t

    def at(t):
        return {name: sum(1 for x in scores[name] if ok(x, t)) for name in classes}

    print("\nFor each candidate threshold: how many of each class the gate would let through.")
    print("%-6s %s" % ("t", " ".join("%-14s" % name for name in classes)))
    for t in (0.20, 0.30, 0.34, 0.40, 0.50, 0.60, 0.67, 0.70, 0.71, 0.75, 0.80, 0.90):
        p = at(t)
        print("%-6.2f %s" % (t, " ".join("%-14s" % ("%d/%d" % (p[name], len(scores[name]))) for name in classes)))

    # Balanced accuracy for the decision the gate makes: let an in-corpus question through, refuse an
    # elliptical one. Every distinct coverage value is a candidate threshold.
    candidates = sorted({round(x, 2) for name in classes for x in scores[name]})
    best = None
    for t in candidates:
        tpr = sum(1 for x in scores["in-corpus"] if ok(x, t)) / max(len(scores["in-corpus"]), 1)
        tnr = sum(1 for x in scores["elliptical"] if not ok(x, t)) / max(len(scores["elliptical"]), 1)
        ba = (tpr + tnr) / 2
        if best is None or ba > best[0]:
            best = (ba, t, tpr, tnr)
    ba, t, tpr, tnr = best
    # PINNED: the row this script prints at 0.67, as a literal. The comparison used to be on the raw
    # float while the table prints two decimals, so every coverage that prints as 0.67 was dropped and
    # every class in that row read low. A table that disagrees with the sentence beside it is the one
    # defect this sweep has already produced once, so the row is asserted rather than eyeballed.
    # The numbers a reader is asked to trust are asserted, not only the row that happened to break before:
    # 0.71 is the shipped threshold and the row the prose quotes.
    for threshold, expected_row in ((0.67, pinned), (0.71, pinned71)):
        got = at(threshold)
        if expected_row is None:
            print("\n%.2f row: %s" % (threshold, got))
            continue
        for name, expected in expected_row.items():
            assert got[name] == expected, "the %.2f row moved for %s: %d, expected %d" % (
                threshold, name, got[name], expected)

    print("\nBalanced accuracy over in-corpus (should pass) against elliptical (should be refused):")
    print("  best threshold %.2f -> balanced accuracy %.2f (in-corpus let through %.2f, elliptical refused %.2f)" % (t, ba, tpr, tnr))
    p = at(t)
    print("  at that threshold the other classes cost: out-of-corpus let through %d/%d, near-miss %d/%d, traps %d/%d" % (
        p["out-of-corpus"], len(scores["out-of-corpus"]), p["near-miss"], len(scores["near-miss"]),
        p["traps"], len(scores["traps"])))
    # The decision the gate actually has to make is the one between a question a person typed and an
    # elliptical one, not between two classes that were constructed to sit at opposite ends.
    best = None
    for t in candidates:
        tpr = sum(1 for x in scores["natural-typed"] if ok(x, t)) / max(len(scores["natural-typed"]), 1)
        tnr = sum(1 for x in scores["elliptical"] if not ok(x, t)) / max(len(scores["elliptical"]), 1)
        ba2 = (tpr + tnr) / 2
        if best is None or ba2 > best[0]:
            best = (ba2, t, tpr, tnr)
    ba2, t2, tpr2, tnr2 = best
    # The thirty rewrites, measured against the same elliptical class, so the two natural groups can be
    # compared rather than pooled.
    best = None
    for t in candidates:
        tpr = sum(1 for x in scores["natural-rewritten"] if ok(x, t)) / max(len(scores["natural-rewritten"]), 1)
        tnr = sum(1 for x in scores["elliptical"] if not ok(x, t)) / max(len(scores["elliptical"]), 1)
        ba3 = (tpr + tnr) / 2
        if best is None or ba3 > best[0]:
            best = (ba3, t, tpr, tnr)
    ba3, t3, tpr3, tnr3 = best
    print("\nBalanced accuracy over natural-rewritten (should pass) against elliptical (should be refused):")
    print("  best threshold %.2f -> balanced accuracy %.2f (rewrites let through %.2f, elliptical refused %.2f)" % (t3, ba3, tpr3, tnr3))

    print("\nBalanced accuracy over natural-typed (should pass) against elliptical (should be refused):")
    print("  best threshold %.2f -> balanced accuracy %.2f (natural let through %.2f, elliptical refused %.2f)" % (t2, ba2, tpr2, tnr2))
    print("  n is 5 typed questions: this is a pilot number, not an estimate.")
    for name in ("natural-rewritten", "natural-typed", "natural-fact-alone"):
        v = scores[name]
        if v:
            print("  %-18s mean %.2f median %.2f, %d of %d at or above 0.71" % (
                name, sum(v) / len(v), sorted(v)[len(v) // 2], sum(1 for x in v if ok(x, 0.71)), len(v)))

    # Provenance, not coverage, is the signature that fragmentation worked: with one clip per passage all
    # three shown passages come from a single document for some questions, which cannot happen with three
    # document-clips. Printed so the check is a measurement rather than an assumption.
    one_doc = {name: 0 for name in classes}
    for name, questions in classes.items():
        for q in questions:
            _, _, docs = index.coverage(q, with_provenance=True)
            if docs and len({d.split("#")[0] for d in docs}) == 1:
                one_doc[name] += 1
    print("\nQuestions whose three shown passages all come from a single document: %s" % (
        ", ".join("%s %d/%d" % (k, one_doc[k], len(classes[k])) for k in classes)))

    both = sorted(set(scores["in-corpus"]) & set(scores["elliptical"]))
    print("\nCoverage values that occur in both classes: %s" % (", ".join("%.2f" % x for x in both) or "none"))
    print("Elliptical at or above the in-corpus minimum (%.2f): %d of %d" % (
        min(scores["in-corpus"]),
        sum(1 for x in scores["elliptical"] if x >= min(scores["in-corpus"])),
        len(scores["elliptical"])))


def guard(clips):
    """The five questions the harness asks in the corpus's own words, on three clips.

    A Kotlin test used to pin the same five against the app's own coverage function, so that the Python
    metric and the shipped one could be compared line for line. That test is not in this repository, so
    this is a printed record of what the harness asks rather than a cross-check, and it is printed on
    three clips because that is the shape the app's own test used.
    """
    index = Index(clips)
    print("\nGUARD: the five questions the harness asks in the corpus's own words, on three clips")
    for q in NATURAL_HARNESS:
        cov, _ = index.coverage(q)
        print("GUARD %.2f | %s" % (round(cov, 2), q))


def main():
    global BATTERY, PARA, TRAPS
    clips, BATTERY, PARA, TRAPS = load()
    sweep("three documents, one clip each", clips,
          {"in-corpus": 30, "natural-rewritten": 27, "natural-typed": 3, "natural-fact-alone": 19,
           "elliptical": 22, "out-of-corpus": 5, "near-miss": 7, "traps": 4},
          {"in-corpus": 29, "natural-rewritten": 26, "natural-typed": 3, "natural-fact-alone": 15,
           "elliptical": 14, "out-of-corpus": 2, "near-miss": 6, "traps": 1})
    guard(clips)
    print()
    sweep("one clip per passage, which is the product's shape", fragment(clips),
          {"in-corpus": 30, "natural-rewritten": 24, "natural-typed": 3, "natural-fact-alone": 17,
           "elliptical": 20, "out-of-corpus": 5, "near-miss": 8, "traps": 3},
          {"in-corpus": 29, "natural-rewritten": 24, "natural-typed": 1, "natural-fact-alone": 12,
           "elliptical": 12, "out-of-corpus": 4, "near-miss": 7, "traps": 0})


if __name__ == "__main__":
    main()

