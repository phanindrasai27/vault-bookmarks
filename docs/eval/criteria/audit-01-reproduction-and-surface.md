# Reproduction audit of the paper's arithmetic, and the attack surface that is left

Adversary lane. 2026-12-23. This is the first slice of the standing audit. It answers one question:
how much of the paper's attack surface is arithmetic, and how much is design. Answer: the arithmetic is
clean, so the surface is design, and design is where the live experiment sits.

## 1. What I re-ran, and what it reproduced

`docs/eval/coverage_sweep.py` runs on stdlib alone. I ran it against the committed inputs and compared
every number it prints against the prose and tables in sections 2, 3 and 4.

**It reproduces exactly.** The per-class minima, medians and maxima in the section 3 table; the sorted
distributions in the prose; the full threshold table; the balanced accuracies (0.87 at 0.83, 0.76 at
0.70, 0.54 at 0.67); the fact-alone mean of 0.64 against the rewrites' 0.86; the single-document
provenance counts (in-corpus 23 of 30, elliptical 15 of 40); the counts refused before coverage
(elliptical 2 of 40, out-of-corpus 6 of 20); and the section 4 claim that the gate at 0.30 passes 37 of
38 elliptical and 5 of 5 natural. No disagreement between table and prose in this tree, which is the
defect the paper says this table has produced before.

**Every interval quoted in the paper is Wilson and every one reproduces.** 17 of 23 gives 54% to 87%,
15 of 23 gives 45% to 81%, 16 of 23 gives 49% to 84%, 0 of 40 gives an upper bound of 8.8%, 10 of 28
gives 21% to 54%, 10 of 30 gives 19% to 51%, 17 of 30 gives 39% to 73%, 16 of 30 gives 36% to 70%. The
criteria I froze use the same convention, so the bands are in the paper's own units.

**The gold verification holds for the oracle paragraphs.** For all 40 elliptical items I located the
gold sentence verbatim inside the paragraph the oracle script would hand the reader, with no exceptions.
That is the premise of the class and it survives an independent check.

## 2. Two things I found that the paper does not say

### 2.1 The reader is better than chance when it answers, which argues for running the experiment

The sentence-level scorer is generous: arm c returns the whole sentence containing its span, so a span
anywhere inside the gold sentence scores right. I computed the chance floor per item from token geometry,
`(S - L + 1) / P`, with gold sentences a median 22 tokens inside paragraphs a median 153 tokens. A span
placed at random inside the paragraph lands inside the gold sentence **11% to 14% of the time**, median
13%.

Against that floor, the head-on result reads differently from how the paper states it. The reader
answered 5 of 40 and hit the gold sentence on 2 of them, so **conditional on answering it lands in the
gold sentence 2 of 5, which is about three times chance** (interval 12% to 77%, n is 5, so this is a
direction and not an estimate). The paper reports the 2 of 40 as a floor. The conditional reading is
that extraction, when the head lets it fire, is not placing spans at random. That is the strongest
argument for the head-off run, and it comes from the paper's own numbers. It should be in the write-up,
with the n=5 caveat attached.

### 2.2 Where the answer sits inside the paragraph varies from the first character to the ninetieth
percent

For the 40 oracle paragraphs, the gold sentence's offset within the paragraph runs from 0% to 90% of the
paragraph, median 27%, and seven items have it at offset 0, the opening sentence. That matters for a
SQuAD 2 model over a 153-token context: position is a plausible item-level cause of both extraction and
confidence, and it is free to report. If the head-off successes cluster at low offsets, the effect is
positional, not comprehension. Report the offset per item and check the correlation before reading the
band as being about question form at all.

## 3. The attack surface that remains, ranked

| rank | what could sink the finding | why the arithmetic does not cover it | cheapest check | state |
| --- | --- | --- | --- | --- |
| 1 | the reader is a SQuAD 2 model being asked to extract from a 700-character, 153-token context, and it never extracted from that unit at all | a low head-off rate means nothing if the instrument is out of its depth | the 30 well-formed items head-off on their gold paragraphs, which has never been run | written into the criteria as gate 4, with a 30% floor |
| 2 | the answerability signal is inside the span head, so "head" and "extraction" are not separable with this model | SQuAD 2 trains the null as a span at position 0, so removing the comparison leaves a span head shaped by answerability training | compare the head-off span score against the head-on null score per item; both exist in one pass | written in as a stop condition |
| 3 | the span search runs over the question tokens, the `[SEP]` and the tail, so a forced span can decode the question back | `oracle.py` loops over the whole encoding with no context mask; the null hides it and the head-off run exposes it | mask non-context positions in both conditions and log the span's token offsets | written in as gate 1 |
| 4 | the sentence-level metric scores placement, not extraction, and its chance floor is 13% | the scorer is containment in the returned sentence, which is a whole-sentence window | span-exact scoring plus the three-way location classification plus the per-item chance floor | written in as the primary metric |
| 5 | the item set is 40 items from one corpus, written by the system's author after he had seen ten results | no amount of arithmetic fixes selection | an independent fresh set, and the n>=120 expansion if the result lands in the middle band | partly in the criteria, the fresh set is not yet anyone's job |
| 6 | the finding's scope creeps from "this reader on this class" to "extractive readers" | the paper's own section 7 disclaims it, but a headline can undo a disclaimer | the scope sentence written into the claim before the run, not after | open |
| 7 | one gold is a grading artifact, item 1 | it marks a correct answer wrong, so it biases every rate down by at most 2.5 points | exclude it before the run and report it separately | written in |

Items 1 to 4 and 7 are closed by the frozen criteria. Items 5 and 6 are not closed by anything yet, and
they are the two that decide whether a positive result is publishable rather than merely true on forty
items.

## 4. What I am not claiming

I did not run the reader, did not fetch the models, and did not look at any head-off result. Nothing here
predicts the outcome. The arithmetic audit says the paper's numbers are what they say they are, which
means the finding will stand or fall on design, and design is checkable before the numbers exist.
