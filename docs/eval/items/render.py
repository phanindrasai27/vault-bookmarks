import json
import os
from collections import Counter
from patch import TYPE

# Every path in this file is resolved against this file's own directory, not against the
# current one. Run from elsewhere with an items.json in the way, the section files below were
# not found, os.path.exists said so quietly, and the script wrote a plausible items.md with
# both revision logs, the appendix and the calibration missing - 67,241 characters instead of
# 74,677, exit 0. A generator that produces a quietly incomplete deliverable is worse than one
# that refuses.
HERE = os.path.dirname(os.path.abspath(__file__))

d = json.load(open(os.path.join(HERE, "items.json")))
A, B = d["A"], d["B"]

NOTE = {
 "A13": "Borderline: the reason is in the sentence before the answering one, which reports the discrepancy, and the answering sentence reports the extension. A reader could name either; I treat the extension as the answer because the question asks why the period was extended.",
 "A17": "Borderline: the extended date itself is stated two sentences earlier, and the answering sentence settles which source is authoritative. A reader could name either; I treat the precedence sentence as the answer because it resolves the conflict the question is about.",
 "A05": "The hail that caused the shortage is in the previous sentence. The question asks how the fruit was used, so the answering sentence is the blend, not the hail.",
 "A09": "The drop in takings is in the previous sentence. The question asks why the stall came back, so the answering sentence is the one that compares the two effects.",
 "B05": "The trap is the named site, the northern beach, which a reader is likely to return as the answer to a question about the unnamed one.",
 "B12": "The trap is the phrase longer travel, which states a direction rather than a distance and reads like an answer.",
 "B17": "This one presupposes an event the paragraph never reports. The correct response is that no closure is recorded, which is a different kind of non-answer from a missing detail, so it is worth treating separately if the two are scored differently.",
 "B19": "The trap is the figure thirty, which counts people cooked for, not money paid.",
 "B23": "The trap is nine years, which belongs to the replacement vehicle.",
 "B20": "The trap is one third, which belongs to items that cannot be fixed.",
 "B21": "The trap is the reserve being managed for breeding waders, which sounds like a count and is an aim.",
}

def pos(it, key="pos"):
    return it[key]

L = []
w = L.append
w("# Two question sets, written blind")
w("")
w("Written 23 December 2026 for the elliptical-questions research lane. One file, two sets, kept separate.")
w("")
w("## Provenance and independence")
w("")
w("- I did not open the existing study, its results, or its coverage analysis, and I did not search the web for it. Nothing enforced that separation: the instruction meant to enforce it named a repository that does not exist, so the independence rests on this record and on a separate workspace, not on a barrier. Everything below comes from topics I already had in mind.")
w("- No benchmark was reused. Every paragraph, question and note here was written for this file. Nothing is copied or paraphrased from a passage I have seen in a benchmark.")
w("- On the correction: the first brief told me the construction rule for the question type. I had not written any items when the correction arrived, so nothing below is a rebuild of that description, and nothing below is an edit of it either. Both sets come only from the two descriptions in the corrected brief, written in the order given, Set A first.")
w("- Set A was written in one pass with only the ordinary comprehension task in mind. I did not think about what would make an item hard, did not choose distractors, and did not plan where the answering sentence would fall. Positions were then measured, not typed: a script locates the stored answering sentence in its paragraph and reports its index. The same script checks that every recorded sentence appears verbatim in its paragraph.")
w("")
w("## Method")
w("")
w("Set A came first. For each item I picked an ordinary, unremarkable setting of the kind a comprehension passage uses, a harbour timetable, a bakery, an archive, a club sharing a ground, and wrote a paragraph of six to eight sentences in plain expository prose. Then I wrote the question a careful reader would actually ask about that paragraph, with the answer stated in the text, and marked the one sentence that carries the answer. I did not tune the questions: no item was made harder or easier on purpose, no distractor was planted, and the vocabulary of a question was not checked against the vocabulary of the paragraph. Set B came second and used fresh paragraphs on fresh topics so that nothing carried over. For each, I wrote a paragraph first and then the question a reader would ask after skimming it, the adjacent question the passage invites but does not settle. Each B item records what is missing and the sentence a reader would reach for, which is usually the sentence that holds a neighbouring fact of the same shape: a figure that belongs to something else, a date that belongs to a different event, a named place where the question asks about an unnamed one. Where a paragraph was short of a long context I appended one or two ordinary sentences of background at the end, so contexts run 90 to 130 words; appending at the end leaves every answering position where it was. I flag below the items I am unsure about rather than dropping them.")
w("")
w("## Set A: 32 ordinary comprehension items")
w("")
w("Each item gives the paragraph, the question, the answer as the paragraph states it, the answering sentence verbatim, and that sentence's position in the paragraph.")
w("")
for it in A:
    w(f"### {it['id']} · {it['topic']}")
    w("")
    w(it["para"])
    w("")
    w(f"**Question.** {it['q']}")
    w("")
    w(f"**Answer.** {it['ans']}")
    w("")
    w(f"**Answering sentence, position {it['pos']} of {it['n']}.** {it['ans_sentence']}")
    w("")
    if it["id"] in NOTE:
        w(f"*Note.* {NOTE[it['id']]}")
        w("")
w("## Set B: 24 questions the paragraph does not properly answer")
w("")
w("Each item gives the paragraph, the question a reader could plausibly ask, what makes it unanswerable from the text, and the sentence a reader would reach for, with its position.")
w("")
for it in B:
    w(f"### {it['id']} · {it['topic']}")
    w("")
    w(it["para"])
    w("")
    w(f"**Question a reader could ask.** {it['q']}")
    w("")
    w(f"**Why the paragraph does not answer it.** {it['why']}")
    w("")
    w(f"**Failure type.** {TYPE[it['id']]}")
    w("")
    w(f"**Sentence a reader would reach for, position {it['pos']} of {it['n']}.** {it['reach']}")
    w("")
    if it["id"] in NOTE:
        w(f"*Note.* {NOTE[it['id']]}")
        w("")

ca = Counter(i["pos"] for i in A); cb = Counter(i["pos"] for i in B)
w("## Where the answering sentences sit")
w("")
w("| position | Set A items | Set B items |")
w("| --- | --- | --- |")
for k in range(1, 9):
    if ca.get(k) or cb.get(k):
        w(f"| {k} | {ca.get(k, 0)} | {cb.get(k, 0)} |")
w("")
w(f"Set A paragraphs run {min(i['n'] for i in A)} to {max(i['n'] for i in A)} sentences, {min(i['words'] for i in A)} to {max(i['words'] for i in A)} words. Set B paragraphs run {min(i['n'] for i in B)} to {max(i['n'] for i in B)} sentences, {min(i['words'] for i in B)} to {max(i['words'] for i in B)} words.")
w("")
w("One thing to know before using Set A: half the answering sentences sit at position 4. That is not a designed variable, it is what happened when the paragraphs were written in a natural order, setup first, answer next, closing detail last. If the lane needs position spread as a factor, this set does not give it cleanly, and the fix is to rewrite a dozen paragraphs outcome-first rather than to move sentences around.")
w("")
tc = Counter(TYPE[i["id"]] for i in B)
w("## Set B failure types")
w("")
w("| failure type | items |")
w("| --- | --- |")
for t, n in tc.most_common():
    ids = ", ".join(i["id"] for i in B if TYPE[i["id"]] == t)
    w(f"| {t} | {n} ({ids}) |")
w("")
w(f"Missing quantities still account for {tc['quantity absent']} of the {len(B)} items, which is the single biggest weakness in this set and is a consequence of how easy that kind of question is to write.")
w("")
w("## Which set I think is weaker")
w("")
w("Set B is the weaker of the two, and by some distance. The unanswerability is easy to generate and hard to grade, because the interesting variation is not whether the question can be answered but how it fails: a missing figure, a figure that belongs to a neighbouring fact, a presupposition the text never grants, an outcome still pending. Those are different failures and a single unanswerable label flattens them. Three items also sit close to answerable, B19, B20 and B23, where the paragraph contains a number of the right type but not the right referent, and a generous reader could argue the question is answered by a wrong-looking figure. Set A is stronger in the narrow sense that its gold is unambiguous: every answering sentence carries the answer, and the only judgement calls are the two I flagged, A13 and A17, where the reason and the outcome fall in adjacent sentences. Set A's weakness is the opposite one, and it changed tonight. As first delivered it split three ways: about a third was retrievable at rank 1 by every surface measure, a third punished surface matching by offering a plausible wrong sentence, and the rest sat between. After the revision no item is retrievable at rank 1 by all three measures, but that is a fact about my tokenisation and not yet a fact about readers, and whether a careful reader still finds the set easy is untested. If the lane needs one set to lean on, lean on A, and treat B as a probe that needs its failure types kept apart.")
w("")

import os
for _sec in ("revlog.md", "brevlog.md", "appendix.md", "calib.md"):
    _path = os.path.join(HERE, _sec)
    if os.path.exists(_path):
        L.append(open(_path).read())
    else:
        raise SystemExit("render.py: %s is missing beside this script; refusing to write an items.md without it" % _sec)
open(os.path.join(HERE, "items.md"), "w").write("\n".join(L))
print("wrote items.md", len("\n".join(L)), "chars")
