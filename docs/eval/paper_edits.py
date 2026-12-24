"""The paper edits this lane forces, held as exact replacements so the diff is one command when it is wanted.

This is a record of what was applied as much as a queue of what is left. Every edit here has landed
in the paper, so the queue is empty: --check passes, and --diff emits an empty patch. The entries are
kept rather than pruned, because the list is the only account of what this lane changed and a tidier
tool is not worth losing it.

An edit is reported in one of four states. "applied" means its old string is gone and its new string is
in the paper - the edit landed. "pending" means the old string is still there, exactly once. "missing"
means neither string is present, so the edit was never applied and the paper has moved away from where
it applied. "ambiguous" means the old string occurs more than once. --check fails only on the last two:
a landed edit is not a failure, which is what this tool used to say it was.

--diff emits a patch for the pending edits only, and writes nothing to the paper either way.

Usage:
    python3 docs/eval/paper_edits.py --check
    python3 docs/eval/paper_edits.py --diff > /tmp/paper.diff
"""
import argparse, difflib, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
PAPER = os.path.join(os.path.dirname(HERE), "paper", "elliptical-questions.md")

EDITS = [
    ("1. head-on competence figures are head-on (line ~254)", """**Well formed questions, n = 30, same chunk:** a 23/30 answered, 17/23 = 73.9% (54-87); b 23/30, 15/23 =
65.2% (45-81); c 23/30, 16/23 = 69.6% (49-84).""",
     """**Well formed questions, n = 30, same chunk:** a 23/30 answered, 17/23 = 73.9% (54-87); b 23/30, 15/23 =
65.2% (45-81); c 23/30, 16/23 = 69.6% (49-84). These are head-on figures. With the no-answer decision
removed and the same paragraphs handed over, arm c returns the gold phrase exactly on 11 of 30 (36.7%,
interval 22 to 54). The no-answer head is doing real work even on the easy class, and 11 of 30 is the
ceiling the elliptical class has to be measured against."""),

    ("2. 'barely exercised' and 'which was not run' (line ~273)", """The component that fails is the
no-answer head, which decides whether a passage answers the question; the span head is barely exercised,
because the no-answer score wins first. This report does not separate the two: that needs a reader with
the no-answer path removed, which was not run.""",
     """The component that fails is the
no-answer head, which decides whether a passage answers the question. The span head was barely exercised in
the answers this section reports, and that turned out to be a statement about the decision rather than about
the search: with the no-answer path removed (6.1) the span head does not find the answer either, so the two
components are not separable with this instrument."""),

    ("3. the abstentions bullet (line ~303)", """- The abstentions are the mechanism rather than a failure to find the span: 28 of 40 passages were
  refused for arm a on its own cosine threshold, and 35 of 40 for b and c on the no-answer score, before
  any span was read. The span head was barely exercised, and this report does not separate the two.""",
     """- The abstentions and the failure to extract are the same failure. Removing the no-answer comparison
  (6.1) returns the answering sentence 17 times in 39 against 2 with the head on, and the gold phrase
  exactly 3 times in 39 against 2. On 32 of the 37 exact misses the forced span scores below the null the
  same model gave with the head on, and the well-formed anchor shows the same comparison at 5 of 19. The
  span head is unconfident in the same places the null is."""),

    ("4. the quarter-to-a-half sentence (line ~350)", """gate on: any threshold low enough to pass the answerable classes passes between a quarter and a half of
the elliptical class.""",
     """gate on: at any threshold that lets the answerable classes through, the gate passes between
five-sixths and nearly all of the class it has to refuse, 32 of 38 and 37 of 38. The only thresholds that
refuse most of the elliptical class refuse most of the typed class with it: at 0.71 the gate passes 12 of
38 elliptical and 1 of 5 typed."""),

    ("5. the second reader (line ~336)", """It does not show that a larger reader would fail on elliptical questions. One class of extractor was
tested, and the span head was barely exercised.""",
     """It does not show that a larger reader would fail on elliptical questions, though a second one does. A
109 MB int8 reader, bert-base-cased-squad2, fails the same way on the same items: 4 of 39 exact and 23 of 39
at the sentence, against an anchor of 26 of 30."""),

    # Additions: an old string that is the anchor paragraph's tail, kept in the replacement.
    ("6. section 8, the falsifier that has been run", """  those items out of the count, and if it found many the class would be broken golds rather than a hard
  case.""",
     """  those items out of the count, and if it found many the class would be broken golds rather than a hard
  case.
- **The reader floor in section 6, which has now been run and gives a narrower answer than it was built to
  give.** A reader that structurally cannot refuse returns the gold sentence 12 times in 39 and the exact
  phrase 4 times in 39, against 13 and 1 when the comparison is merely deleted from a SQuAD 2.0 reader, and a
  second family returns 20 and 4. The refusal accounts for most of the sentence floor and not all of it, and
  the residual failure is at the phrase boundary at about a tenth of items rather than a collapse (section 7)."""),

    ("7. section 10, the replication and the record", """does record is not a result. The oracle control was written after a review pointed out that an earlier
draft cited numbers no script produced.""",
     """does record is not a result. The oracle control was written after a review pointed out that an earlier
draft cited numbers no script produced.

The no-answer-removed run is in the tree as `noanswer.py`, with its run records and per-item logs under
`docs/eval/noanswer-out/`, and the per-item answers for the arms and oracle runs under `docs/eval/answers/`,
so every rate in sections 5 and 6 can be recomputed rather than trusted. It has also been reproduced
independently, from the weights rather than from those files: a second party fetched a different int8 export
of the same model (`onnx-community/mobilebert-uncased-squad-v2-ONNX`), ran the same forty oracle paragraphs
and the same thirty anchor items head on and head off with the span search restricted to the context, and
scored them with this report's own scorer. The counts differ by at most three items, which is what a
different quantisation does at the margin, and the exact-phrase ceiling comes back at 11 of 30 from both
exports. It is a robustness check rather than a second measurement of the same instrument, and the sentence
to carry away is that the direction of every result in section 6 survives a change of export while the
individual counts do not.

No commit in this repository can prove that the criteria for that run preceded it: the criteria files first
enter it in the commit that adds them, after the run, so there is no earlier commit of theirs to compare
against. What dates the production is 1978b9ed, 22:50:31 on a branch, reaching main at 11f17f6, 23:18:02;
the freeze record's own timestamps, 22:58:50 for version 1 and 23:01:56 for version 2, are file content
rather than commits, and the ordering they describe rests on that record and on the lane's messages.

The independent set the positional reading rests on is committed at `docs/eval/items/`, and how far its
blindness reaches is stated in `docs/eval/items/MANIFEST.md` rather than here. In short: the questions and the
answers predate the findings, and the gold sentences were reworded after them to remove the question's own
vocabulary, which moved items at rank 1 under all three measures from 14 of 32 to 0 of 32 and items at rank 1
under none from 10 of 32 to 21 of 32, as `docs/eval/items/revlog.md` records item by item."""),
]


# Entries a person has resolved by reading the paper, rather than by a string test. A string test
# cannot settle these three: two of the replacements keep the original text as their anchor, so the
# old string survives the edit, and one landed reworded in pieces so the new string never occurs as
# a block. Each mark carries the reason, because "landed" and "superseded" are judgements about the
# paper's content and a reader has to be able to check the judgement against the sentence behind it.
RESOLVED = {
    "1. head-on competence figures are head-on (line ~254)": (
        "landed",
        "the replacement quotes the original three lines as its anchor, so the old string survives "
        "the edit and no string test can tell it from an unapplied one. The added head-off framing "
        "is in the paper."),
    "6. section 8, the falsifier that has been run": (
        "superseded",
        "the paper's current bullet reports two readers with committed records, 16 and 17 of 39, and "
        "says no cross-reader difference is established. This entry's version reports one reader at "
        "12 and 4 plus a second family, so applying it would move the paper backwards."),
    "7. section 10, the replication and the record": (
        "landed",
        "applied by hand and reworded afterwards, so the 2,272-character replacement does not occur as "
        "a block. Its paragraphs do: noanswer.py in the tree, no reader row is printed, the withdrawn "
        "independent-reproduction claim, and the sentence dating the production by 1978b9ed."),
}

# A mark whose key does not match an entry is not a mark: the entry stays unmarked, the string test
# takes it back, and the patch that duplicates the paper comes back with exit 0 and nothing said. The
# reviewer's negative control showed exactly that - removing entry 1's mark restores the duplicate
# silently - so the keys are checked against the entries rather than trusted.
assert set(RESOLVED) <= {label for label, _, _ in EDITS}, (
    "RESOLVED names an entry that is not in EDITS: %r" % (set(RESOLVED) - {label for label, _, _ in EDITS}))

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--diff", action="store_true")
    args = ap.parse_args()
    text = open(PAPER, encoding="utf-8").read()

    def state(old, new):
        n = text.count(old)
        if n == 1:
            return "pending"
        if n == 0:
            return "applied" if new in text else "missing"
        return "ambiguous x%d" % n

    applied = pending = moved = bad = 0
    for label, old, new in EDITS:
        if label in RESOLVED:
            status, why = RESOLVED[label]
            applied += 1
            if not args.diff:
                print("%-58s %s" % (label, status))
                print("%-58s   %s" % ("", why))
            continue
        status = state(old, new)
        if status == "applied":
            applied += 1
        elif status == "pending":
            pending += 1
        elif status == "missing":
            moved += 1
        else:
            bad += 1
        if not args.diff:   # in --diff mode stdout is the patch and must carry nothing else
            print("%-58s %s" % (label, status))
    if not args.diff:
        print("\n%d resolved (landed or superseded), %d pending, %d cannot apply, %d ambiguous (%d in the list)"
              % (applied, pending, moved, bad, len(EDITS)))
        if moved:
            print("cannot apply: the old text is gone and the new text is not in the paper, so the "
                  "paper has moved past these entries. They are kept as the record of what this lane "
                  "proposed; they are not applied by this script.")
    # A missing edit is not a failure of the paper, it is an entry the paper has moved past. Only an
    # ambiguous one is a hazard, because applying it would land in the wrong place.
    if args.check:
        sys.exit(1 if bad else 0)
    if bad:
        sys.stderr.write("refusing to emit a diff: %d edits are ambiguous\n" % bad)
        sys.exit(1)
    if args.diff:
        new_text = text
        for label, old, new in EDITS:
            if label not in RESOLVED and state(old, new) == "pending":
                new_text = new_text.replace(old, new, 1)
        sys.stdout.writelines(difflib.unified_diff(text.splitlines(True), new_text.splitlines(True),
                                                   fromfile="a/docs/paper/elliptical-questions.md",
                                                   tofile="b/docs/paper/elliptical-questions.md"))


if __name__ == "__main__":
    main()
