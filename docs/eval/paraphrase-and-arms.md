# The paraphrase class, and the gate-only arms

> **Superseded for the elliptical class.** This file records the ten-item run of 2026-12-21. The class
> was expanded to forty items and re-run on 2026-12-22; the numbers that stand are in
> `docs/paper/elliptical-questions.md` and are produced by `arms.py` and `oracle.py` against the frozen
> forty-item file. The ten-item tables below are kept as the record of the first run, which the expansion
> was written after. Two things in them did not survive: the class is no longer 3/10 for arm a but 12/40,
> and the oracle control is no longer 0 of 10 right for every arm but 3/40, 0/40 and 2/40.

Run 2026-12-21, after the matched comparison showed the reader's value is refusal, not extraction.

## First line

**On the paraphrase class every arm collapses.** Ten questions in his voice, answerable from his
pages, sharing no distinctive content word with the sentence that answers them: the embedder arm
answers 3 of 10 and is right 0 times; the split arm answers 2 and is right 0 times; the full pipeline
answers 2 and is right 0 times. The class that the product actually lives on is unsolved by
everything in the room, including the published baseline's method.

## The paraphrase class

`paraphrase.json`, frozen before any arm was run. Ten questions, each with a gold phrase verified
verbatim in its page and a programmatic check that the question shares no content word (stop words
and words of three letters or fewer excluded) with the gold sentence. All ten have zero overlap.
The build is `paraphrase_build.py`, which prints the overlap it found for each item.

Examples: "who decides when my data is freed without me asking" against "Ownership is a set of rules
that govern how a Rust program manages memory"; "what steers and drives the best thing you'll ever
make" against "There's a kind of excited curiosity that's both the engine and the rudder of great
work"; "how does he get around without a tree" against "I mostly navigate using the quick switcher,
backlinks, or links within a note".

## The three arms

Every arm gets the same chunk: our BM25 top paragraph for the question. Thresholds fixed before the
run: arm a uses the published cosine threshold T = 0.40, arms b and c use MobileBERT's own no-answer
head. No tuning on this battery. Wilson 95% intervals on the accuracy columns.

- **a, their method end to end**: the embedder picks the sentence inside the chunk, and the cosine of
  question against chunk decides refusal.
- **b, split**: the embedder picks the sentence; MobileBERT returns only its no-answer score.
- **c, full pipeline**: MobileBERT returns the span, the sentence around it is the answer, and its
  no-answer score decides refusal.

| arm | class | coverage | conditional accuracy | end-to-end |
| --- | --- | --- | --- | --- |
| a | named (30) | 23/30 = 76.7% | 17/23 = 73.9% (54-87) | 17/30 = 56.7% (39-73) |
| a | paraphrase (10) | 3/10 = 30.0% | 0/3 = 0% (0-56) | 0/10 = 0% (0-28) |
| a | all (40) | 26/40 = 65.0% | 17/26 = 65.4% (46-81) | 17/40 = 42.5% (29-58) |
| b | named (30) | 23/30 = 76.7% | 15/23 = 65.2% (45-81) | 15/30 = 50.0% (33-67) |
| b | paraphrase (10) | 2/10 = 20.0% | 0/2 = 0% (0-66) | 0/10 = 0% (0-28) |
| b | all (40) | 25/40 = 62.5% | 15/25 = 60.0% (41-77) | 15/40 = 37.5% (24-53) |
| c | named (30) | 23/30 = 76.7% | 16/23 = 69.6% (49-84) | 16/30 = 53.3% (36-70) |
| c | paraphrase (10) | 2/10 = 20.0% | 0/2 = 0% (0-66) | 0/10 = 0% (0-28) |
| c | all (40) | 25/40 = 62.5% | 16/25 = 64.0% (45-80) | 16/40 = 40.0% (26-55) |

Refusals, over the 20 out-of-corpus, 10 near-miss and 10 vocabulary traps:

| arm | out-of-corpus | near-miss | vocabulary traps |
| --- | --- | --- | --- |
| a | 20/20 = 100% | 5/10 = 50.0% | 8/10 = 80.0% |
| b | 19/20 = 95.0% | 9/10 = 90.0% | 9/10 = 90.0% |
| c | 19/20 = 95.0% | 9/10 = 90.0% | 9/10 = 90.0% |

## What it says

- **b matches c exactly on refusal and is one hit behind on conditional accuracy (15/23 against
  16/23), which is inside the interval.** The MobileBERT span head adds nothing the embedder's
  sentence pick does not already give. If the reader ships, it ships as a sufficiency judge, not an
  extractor, and the product claim has to be worded that way.
- The embedder's own gate is better on out-of-corpus (100% against 95%) and much worse on the classes
  that matter for a library: near-miss 50% against 90%, vocabulary traps 80% against 90%. A cosine
  threshold cannot separate "the topic is here" from "the fact is here".
- On paraphrase, refusal and accuracy fail together: the arms refuse most of the class and get none
  of what they do answer. Nothing here is a sentence-selection problem; it is a matching problem.

## The control: hand every arm the paragraph that actually contains the answer

Added after the table above, because a collapse in the end-to-end run can be the retriever's fault
and that would change the conclusion. For each of the ten paraphrase items the paragraph containing
the gold phrase was found and handed directly to each arm, bypassing retrieval entirely.

| | result |
| --- | --- |
| retrieval put the gold paragraph on top | **0/10** |
| oracle paragraph, arm a (their method) | **0/10** right (3 wrong sentences, 7 abstentions) |
| oracle paragraph, arm b (split) | **0/10** right (10 abstentions) |
| oracle paragraph, arm c (full pipeline) | **0/10** right (10 abstentions) |

So the paraphrase class fails twice, independently: retrieval never surfaces the right paragraph
(0/10), and when it is handed over, no arm can pick the answering sentence out of it (0/10 each).
This is not a retrieval bug that a better ranker would fix, and not an extractor bug that a better
span model would fix. It is the matching between an elliptical question and a sentence that shares
none of its words, and every component in the stack is blind to it.

## A gate that was tried and rejected

After the arms, the obvious product fix is a lexical gate: refuse when the question shares too little
of its vocabulary with the passage being answered from. It was tried on 2026-12-21 at 0.75 coverage
over the top passage.

On the frozen battery 0.75 looks free: it refuses every elliptical question and costs no correct
answer, because the two well formed questions it drops were answered wrongly or not at all. It is not
free. Run against the harness's own naturally phrased questions, the same threshold refuses all five:

| question | coverage of the passage it retrieves |
| --- | --- |
| What does the Rust book say about ownership? | 0.67 |
| What does Steph Ango keep his notes in? | 0.33 |
| What does Paul Graham say about curiosity? | 0.33 |
| How does the Rust book describe memory management? | 0.40 |
| Do the notes mention how a vault is laid out and how a program manages memory? | 0.43 |

Lexical coverage cannot separate a paraphrased question from an ordinary one that happens to use words
the page does not. The threshold stays at 0.34, the elliptical class stays measured rather than gated,
and this table is the reason.

