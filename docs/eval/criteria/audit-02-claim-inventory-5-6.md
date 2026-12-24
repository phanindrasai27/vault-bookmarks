# Claim inventory, sections 5 and 6

Adversary lane, audit lane, 2026-12-23. Every quantitative or causal claim in the two sections where the
live experiment lands, marked by what it rests on and what would close it. The rule I am applying: a
number is not evidence of a capability nobody had, and this audit does not sign a novelty claim.

Status vocabulary:

- **reproduced**: I recomputed it from committed inputs.
- **model-dependent**: produced by a model run I cannot repeat here; rests on the committed script plus
  the published output, with no per-item log in the tree.
- **self-reported**: an ordering or intent claim with no artifact behind it.
- **definitional**: true by construction of the battery.
- **novelty-risk**: true as measured, but the phenomenon is already in the literature and the sentence
  reads as if it were new.

## 1. Inventory

| # | claim | status | basis, or what would close it |
| --- | --- | --- | --- |
| 5.1 | ten items frozen 2026-12-21 and run | reproduced | `paraphrase.json` `frozen_at`, and the ten-item tables in `paraphrase-and-arms.md` |
| 5.2 | the three examples quoted from the ten-item run are still in the file at positions 1 to 10 | reproduced | items 1, 6 and 7 of the current file are those three questions, so the expansion is append-only and the ten-item record is consistent with the forty-item file |
| 5.3 | expanded to forty on 2026-12-22, frozen before any arm was run on the new thirty | self-reported for the ordering, reproduced for the dates | `expanded_at` gives the date. Nothing in the tree records when the arms were run, so the ordering rests on the author's word. A run log with timestamps would close it. The paper already discloses the part that matters, that he had seen the first ten results. |
| 5.4 | item 1's gold is a grading artifact | reproduced | read the item: the gold phrase is the ownership definition, the page answers with the garbage-collection sentence |
| 5.5 | all three arms got the same chunk, the paragraph BM25 ranks first | reproduced | `arms.py` `chunk_for()` calls `bm25(q, 1)`; `battery_run.py` and `oracle.py` share the same titles and constants |
| 5.6 | arm a is Ushno's design at T = 0.40, 120-word chunks, potion-base-8M, cosine | reproduced in code | `arms.py`, `oracle.py` `THRESHOLD = 0.40` |
| 5.7 | the reader is MobileBERT SQuAD 2, ONNX, int8, 26.6 MB | model-dependent | the model name is in code; the size and the quantisation are not checkable without the export, which is not in the tree |
| 5.8 | well-formed, same chunk: 23 of 30 answered; 17 of 23, 15 of 23, 16 of 23 correct | model-dependent | intervals recomputed and correct; the counts rest on the published output with no per-item log |
| 5.9 | refusals on out-of-corpus, near-miss, traps: a 20/20, 5/10, 8/10; b and c 19/20, 9/10, 9/10 | model-dependent | as above |
| 5.10 | elliptical, own retrieval: a 12 answered and 0 right, b 6 and 0, c 6 and 0 | model-dependent | as above, and see the coincidence in section 2 |
| 5.11 | the Wilson upper bound at zero of forty is 9% | reproduced | 8.8% |
| 5.12 | oracle paragraph: a 12 answered, 3 right, 9 wrong, 28 abstained; b 5, 0, 5, 35; c 5, 2, 3, 35 | model-dependent, arithmetic reproduced | rows sum to 40 and right plus wrong equals answered in every row |
| 5.13 | BM25 put the gold passage on top for 1 of 40 | reproduced independently | I rebuilt the BM25 from `oracle.py` and got 1 of 40. It is also robust: using the coverage sweep's title strings instead of the oracle's still gives 1 of 40 |
| 5.14 | `paraphrase_build.py --verify` confirms the gold phrase is verbatim in the page, the gold sentence is verbatim in the page, and the sentence contains the phrase, for all 40 | reproduced | I checked all three independently: all 40 gold sentences locate verbatim inside their oracle paragraph, and the gold phrase is inside the gold sentence in 40 of 40 |
| 5.15 | the large hosted model run was scored blind and never committed | self-reported, and correctly not used | no number from it appears in the paper, which is the right handling |
| 6.1 | 0 of 40 for a, b and c with their own retrieval | model-dependent | consistent with 5.10 |
| 6.2 | 3, 0 and 2 right of 40 on the oracle paragraph | model-dependent | consistent with 5.12 |
| 6.3 | 28 of 40 refused for arm a on its cosine threshold, 35 of 40 for b and c | reproduced from 5.12 | 40 minus 12, 40 minus 5 |
| 6.4 | the span head is barely exercised because the no-answer score wins first | reproduced in code | the reader returns `None` before the span is used, so no span reaches the output for b or c |
| 6.5 | 1.3 ms a query for the static embedding pass | model-dependent | no timing artifact in the tree |
| 6.6 | the app sends passages to a hosted model rather than running the reader | not checkable here | product claim, outside this tree |
| 6.7 | every gold phrase and gold sentence is verbatim in its page | reproduced | see 5.14 |
| 6.8 | "an extractive reader of this size, asked a question in the asker's own words, does not extract even when the answering sentence is in front of it" | novelty-risk | true as measured, but the low-overlap failure is established: Sugawara et al. 2018 already filtered questions that lexical matching solves and measured how many answers sit in the most similar sentence, and NoLiMa (arXiv 2502.05167) builds minimal lexical overlap into a benchmark on purpose |
| 6.9 | the report's own framing that this is a measurement of a gate rather than a discovery about readers | consistent | section 7 disclaims exactly this, so the body is careful and the risk is in the title and the one-sentence summary in section 6 |

## 2. Three things a reviewer will ask for, and one coincidence worth a log

**A per-item log for every model-dependent row.** Sections 5 and 6 carry eleven rows that rest on a run
nobody can recompute from the tree. `oracle.py` has an `--out` flag that writes every arm's answer per
item. The paper says the oracle control was written after a review found an earlier draft citing numbers
no script produced. The next step in that same direction is committing one `--out` file for the arms and
one for the oracle run, so the eleven rows become reproducible instead of model-dependent.

**A coincidence that the log would settle.** Arm a answers 12 of 40 with its own retrieval and 12 of 40
on the oracle paragraph. For arm a the refusal decision is the cosine of the question against the chunk,
so it depends on the chunk, and the two conditions use different chunks. Two different chunk sets
producing the same answered count is possible, but it is exactly the shape of a transcription error, and
this paper has already had one number survive into a draft that no script produced. Gate 2 of the frozen
criteria makes the experimenter reproduce the head-on row in the same process, which settles it. Until
then it is a flag, not a defect.

**The one literature citation to handle carefully.** Zhong et al. 2025, "Evidence-Calibrated RAG for
Unanswerable Question Answering", reports on the SQuAD 2.0 validation set that BM25 puts the gold
paragraph top-1 for 77.76% and top-5 for 92.00%, and concludes that retrieval coverage alone is
insufficient. That is the right citation for the gate half. It is a small journal, so it should carry the
claim as a supporting measurement, not as authority. Sugawara et al. 2018 (EMNLP, acl 18-1453) and
NoLiMa are the load-bearing two, because they establish the phenomenon itself.

## 3. What I would change in the wording, and what I would refuse to sign

Three edits, all in the direction of "measured here" rather than "found":

1. Section 6's one-sentence summary should carry the literature in the same breath. "An extractive reader
   of this size does not extract on this class" is defensible. "Does not extract even when the answering
   sentence is in front of it", with no citation, reads as a discovery about readers, and the low-overlap
   result is nine years old.
2. The title's claim is instrument-specific and can stay, but section 1 should say in one sentence that
   coverage-based abstention on SQuAD 2.0 has been measured before and this report measures one shipped
   metric on one small battery. That is the same move the paper already makes in section 9 for Ushno, and
   it costs one sentence.
3. Every "zero of forty" should be followed by what the zero is: with its own retrieval the class is
   constructed so retrieval cannot reach it, and the informative number is the oracle row. The paper says
   this in section 3 and then lets the zero stand alone in section 6.

What I would refuse to sign: any sentence that presents the reader floor or the gate failure as a new
phenomenon, and any sentence that presents a demo on one customer's process as evidence of a capability
nobody had. On this evidence the finding is a careful replication at a small instrument, plus a
pre-registered falsifier that can still produce something new. That is a good paper. It is not a
discovery, and the difference is one sentence in four places.
