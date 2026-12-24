"""The second diff: the two new sections inserted as sections 7 and 8, later sections shifted by two.

Base: the paper as it stands. Result: the seven edits from paper_edits.py, then the two new sections inserted
after section 6 as sections 7 and 8, then the old 7 to 11 shifted to 9 to 13 with the three inline
cross-references that point at them moved too. Old to new: 7 to 9, 8 to 10, 9 to 11, 10 to 12, 11 to 13. The
renumbering is the visible part of this diff rather than a side effect of a rewrite.

    python3 docs/eval/paper_diff_v2.py --diff > /tmp/paper-v2.diff
    python3 docs/eval/paper_diff_v2.py --check
"""
import argparse, difflib, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
PAPER = os.path.join(os.path.dirname(HERE), "paper", "elliptical-questions.md")
DRAFTS = [os.path.join(HERE, "blind-judge", "section-6.2-draft.md")]
sys.path.insert(0, HERE)
import paper_edits as PE

# section 6.1, with cross-references already written in the renumbered scheme (the falsifier is section 9)
SECTION_61 = """## 7. The falsifier, run

Section 10 names one experiment that would decide whether the abstentions in section 6 are a decision or a
failure: a reader with the no-answer path removed, on the same forty oracle paragraphs. It has been run two
ways, and the second way is the one section 10 actually names.

**Two ways to remove the refusal.** The first deletes the comparison from a SQuAD 2.0 reader, which leaves a
span head that was trained with a null and therefore still carries a belief about answerability. The second
uses a SQuAD 1 reader, which never had a null and structurally cannot refuse. The first was run here (7.1
below); the second was run by a separate lane from the weights, in the same pipeline, same architecture,
same size, same tokenizer and same export, differing only in whether the model ever had a null to compare
against. Its commands and model hashes are recorded with this report.

All three rows below were scored by that lane's code, on the same item set, so the comparison across readers
is like for like:

| reader | elliptical, sentence | elliptical, exact | ceiling, sentence | ceiling, exact |
| --- | --- | --- | --- | --- |
| SQuAD 2.0, comparison deleted | 13 of 39, 33.3% | 1 of 39, 2.6% | 23 of 30 in-corpus, 16 of 30 fact-alone | 11 of 30, 6 of 30 |
| SQuAD 1, cannot refuse (same size) | 12 of 39, 30.8% | 4 of 39, 10.3% | 24 of 30, 18 of 30 | 10 of 30, 4 of 30 |
| DistilBERT SQuAD 1, cannot refuse | 20 of 39, 51.3% | 4 of 39, 10.3% | 24 of 30, 19 of 30 | 12 of 30, 9 of 30 |

This report's own deletion run, scored by its own code, reads 16 of 39 at the sentence under the frozen
scorer and 17 under the fixed one, with 2 and 3 of 39 exact. That is the same behaviour as the first row and
it is described here rather than tabulated, because a comparison across readers is only meaningful when one
scorer produced every number in it, and that lane's code produced all three rows above.

**What the deletion run was good for.** On the sentence metric it was a valid instrument after all: 12 of the
same 39 items from a reader that cannot refuse against 13 of 39 from one whose comparison was deleted, which
is the same behaviour. Both are the same item set scored by different code on different int8 exports, and
that is the only comparison here across two runs. The span-versus-null check in 7.1 therefore spoke about the
exact phrase, not about the whole result, and that is narrower than this report first said.

**On the exact phrase the forced model understates extraction.** One of 39 for the deleted comparison, four
of 39 for a reader that never had one. Small counts, and the direction is the one the gate predicted: a span
head trained with a null stays unconfident where the null would have won, so forcing a decision from it
returns fewer exact phrases than a reader that never had the option to abstain. The sentence to withdraw is
the one this report first wrote, that the reader "does not extract even when the answering sentence is in
front of it". It extracts at the phrase boundary about a tenth of the time, which is not a collapse.

**The ceiling was measured on the wrong class, and that is a sensitivity neither the criteria nor this report
stated.** The anchor used the in-corpus class, and section 2 says that class was written around a gold phrase
from its page, which makes it the easiest of the three natural classes. Recomputing the same ratio with the
fact-alone ceiling instead, which this report calls the closest to a question a person would actually type,
moves the sentence gap closure up by about twenty points and the exact by about six. The inputs are the three
counts already in the table above and the fact-alone anchor, 18 of 30 at the sentence and 4 of 30 exact for
the same-size SQuAD 1 reader; a reader who wants the arithmetic can redo it from those four numbers, and the
point is that a pre-registered criterion turned on a choice of class that was made without noticing.

**What survives is more specific than what it replaces.** On the exact phrase, two SQuAD 1 readers of
different families and sizes both return four of thirty-nine, and they are not the same four: the same-size
reader hits items 2, 8, 22 and 34, and DistilBERT hits 2, 7, 18 and 20, sharing only item 2. The count is
stable and the identity is not, which is the finding rather than a caveat on it: the failure sits at the
phrase boundary rather than in particular questions. Punctuation-normalised exact counts equal the raw ones
for all three readers, so the decoder artefact described in 7.1 does not touch this table.

That is the least model-sensitive quantity in this lane, and it locates the residual failure: the reader finds
the right sentence about a third of the time and returns the exact phrase about a tenth, and the second gap is
what remains when the refusal is taken out of the way. The published floor is the refusal decision, and what
remains is a phrase-boundary failure of about ten percent that survives in readers which cannot refuse,
across two model families and two sizes. That is a narrower and more defensible claim than a collapse, and it
is the claim this report now makes.

**Each number carries its sensitivity.** The sentence figures move with the reader, 12 of 39 and 20 of 39
across the two forced readers, so the sentence rate is a property of the instrument. The exact figure does
not: four of thirty-nine twice, from two families, so the exact rate is a property of the task at this scale.
The weakest numbers in the table are the ceilings of about three quarters, 18 of 30 and 19 of 30, and of
about a third, 4 of 30 and 9 of 30; they rest on thirty items each and should be read as about three quarters
and about a third rather than as rates. The four of thirty-nine is the strongest number here and it is the one
this section leads with.

**7.1 The deletion run, in detail.** The span search was masked to context positions in both conditions,
because the committed `oracle.py` searched the whole encoding and its argmax could land inside the question:
on the published path 70 of 80 reader calls did, and the null hid it. Masking changes no published decision
(a 12 answered and 3 right, b 5 and 0, c 5 and 2, item for item), so no number is retracted, but "the span
head was barely exercised" was true of the answers and false of the search. The scorer also treated a hyphen
the decoder renders with spaces as a mismatch, so one item failed containment where its span was literally
the answer; that is fixed and has a regression test. The forced spans land in the right place and overlap the
gold phrase 13 times in 39, sit in the right place with the wrong content 3 times, and in the wrong place 23
times. A span placed at random lands inside the gold sentence 11.6% of the time, and the exact rate is at or
below that floor under the deleted comparison: 3 observed against 4.90 expected, p = 0.89.

**7.2 What is not run.** The blind judge has been run on the deletion arm's spans and not on either SQuAD 1
reader's; its first round is described in section 8. The positional reading cannot be settled from this run,
because the only independent set available has 16 of its 32 answering sentences at position four.

"""


def draft_block(path):
    """The blockquoted body of a drafted section, with the quote markers stripped."""
    out = []
    for line in open(path, encoding="utf-8"):
        s = line.rstrip("\n")
        if s.startswith("> "):
            out.append(s[2:])
        elif s.strip() == ">":
            out.append("")
    while out and not out[0].strip():
        out.pop(0)
    return "\n".join(out).strip("\n") + "\n\n"


def transform(text):
    for _, old, new in PE.EDITS:
        text = text.replace(old, new, 1)
    # renumber the existing sections FIRST, highest first, so the inserted headings cannot be caught by it
    for old_n, new_n in ((11, 13), (10, 12), (9, 11), (8, 10), (7, 9)):
        text = text.replace("\n## %d. " % old_n, "\n## %d. " % new_n, 1)
    text = text.replace("the study this report corrects in section 9:", "the study this report corrects in section 11:")
    text = text.replace("see\nsection 9 for why.", "see\nsection 11 for why.")
    text = text.replace("`matched.py` produces section 9", "`matched.py` produces section 11")
    # now insert the two new sections before what is now section 9
    marker = "## 9. What this does not support"
    i = text.index(marker)
    second = draft_block(DRAFTS[0]).replace("## 6.2 What this battery's golds get wrong",
                                            "## 8. What this battery's golds get wrong")
    second = second.replace("described in 6.2", "described in 8").replace("in 6.1", "in 7").replace("(6.1)", "(7)")
    text = text[:i] + SECTION_61 + second + text[i:]
    return text


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--diff", action="store_true")
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args()
    base = open(PAPER, encoding="utf-8").read()
    new = transform(base)
    heads = re.findall(r"^## (\d+)\. ", new, re.M)
    ok = heads == [str(i) for i in range(1, 14)]
    if not args.diff:
        print("section headings after the edit: %s" % " ".join(heads))
        print("new sections present: %s | %s" % ("## 7. The falsifier" in new, "## 8. What this battery" in new))
        print("headings 1 to 13 in order: %s" % ok)
        print("stale 'section 9' references left: %d" % new.count("section 9"))
    if args.check:
        sys.exit(0 if ok else 1)
    if args.diff:
        if not ok:
            sys.stderr.write("refusing to emit: headings are %s\n" % heads)
            sys.exit(1)
        sys.stdout.writelines(difflib.unified_diff(base.splitlines(True), new.splitlines(True),
                                                   fromfile="a/docs/paper/elliptical-questions.md",
                                                   tofile="b/docs/paper/elliptical-questions.md"))


if __name__ == "__main__":
    main()
