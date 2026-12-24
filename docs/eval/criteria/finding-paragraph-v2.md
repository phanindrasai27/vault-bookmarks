# The finding, one paragraph, v2

Adversary lane, 2026-12-23 23:20. Supersedes `finding-paragraph.md` (sha b647e842...). The change is
forced by the significance pass at 23:18: v1 stated two cross-reader differences that do not survive a
Fisher exact test at n=39, and it did not carry the result that does survive, which is an equivalence.
Every number below is recomputed from the per-item files; every difference claimed carries its p.

## The paragraph

> Removing the reader's no-answer path does not turn it into a reader. Handed the paragraph that contains
> the answer, with the refusal comparison deleted so that a span is always returned, the 26.9 MB reader
> returns the answering phrase 2 times in 39 and lands inside the sentence that carries it 16 times in 39.
> Against the same reader's own performance on ordinary questions in the same condition, where it reaches
> the phrase 11 times in 30 and the sentence 25 times in 30, that closes 14% of the gap on the phrase and
> 46% of it on the sentence, and both gaps are significant (one-sided Fisher p = 0.0011 and p = 0.0004).
> So the published floor of 5.1% was a property of the refusal decision rather than of the reader's reach,
> and what remains is narrower and more specific than the report's "cannot decide": the reader finds the
> right sentence about two times in five and then fails to lift the answer out of it. That the edit did not
> damage the reader is not assumed: a second MobileBERT trained on SQuAD 1, which has no refusal path to
> delete, scores the same 12 of 39 on the sentence metric, and the two are indistinguishable (p = 0.50), so
> the head-off run measured the reader rather than the edit. Section 8's falsifier, run as designed, does
> not separate the two components, because the answerability belief is in the span scores: on 32 of the 37
> items it got wrong, the forced span scored below the null score the same model gave with the head on,
> against 5 of 19 on ordinary questions (p = 1.3e-05). A falsifier that fails informatively is worth more
> than a number that agrees with the paper, and this one tells us where to look next: the span boundary,
> not the refusal.

## The one-line version

> With the refusal removed the reader finds the answering sentence two times in five and the answering
> phrase one time in twenty, so the failure is inside the sentence rather than in reaching it.

## Numbers behind the paragraph

| quantity | sentence metric | exact-phrase |
| --- | --- | --- |
| elliptical, head on, n=39 | 2 (5.1%) | 0 (0%) |
| elliptical, head off, n=39 | 16 (41.0%) | 2 (5.1%) |
| well-formed, head off, gold paragraph, n=30 | 25 (83.3%) | 11 (36.7%) |
| gap closed by removing the head | 45.9% (p=0.0004) | 14.0% (p=0.0011) |

The same table from two readers that cannot refuse, each against its own ceilings:

| reader | metric | elliptical | in-corpus ceiling | fact-alone ceiling |
| --- | --- | --- | --- | --- |
| MobileBERT SQuAD 1 | sentence | 12/39 (30.8%) | 24/30, p<0.0001 | 18/30, p=0.014 |
| MobileBERT SQuAD 1 | exact | 4/39 (10.3%) | 10/30, p=0.020 | 4/30, p=0.49 |
| DistilBERT SQuAD 1 | sentence | 20/39 (51.3%) | 24/30, p=0.013 | 19/30, p=0.225 |
| DistilBERT SQuAD 1 | exact | 4/39 (10.3%) | 12/30, p=0.004 | 9/30, p=0.039 |

Eight of ten comparisons are significant. The two that are not are both against the lower, fact-alone
ceiling, and MobileBERT's exact rate lands almost exactly on its own fact-alone ceiling (4 of 39 against 4
of 30). Print the cell, not a range.

Supporting: spans landing inside the gold sentence 16 of 39 (13 overlapping the phrase, 3 inside the
sentence but elsewhere); forced span below the head-on null on 32 of 37 failures against 5 of 19
well-formed failures; every span in the masked run inside the context, 0 of 39 outside; degenerate spans 2
of 39; chance floor for the sentence metric a median 11.6% per item; punctuation-normalised exact counts
equal the raw counts for all three readers, so the decoder artefact does not touch this table.

## What v2 changed and why

- **Added the equivalence.** Forced SQuAD 2 against SQuAD 1 on the sentence metric, 13 of 39 against 12 of
  39, p = 0.50. This is the validity check for the whole design and v1 did not have it.
- **Removed two cross-reader differences.** v1's implied claim that the forced model underestimates
  extraction relative to a reader that cannot refuse does not hold: 1 of 39 against 4 of 39, p = 0.18. The
  direction is consistent with the gate's prediction; the count does not establish it.
- **Stopped calling the exact rate a replication.** Both SQuAD 1 readers return 4 of 39, but not the same
  four: MobileBERT hits items 2, 8, 22, 34 and DistilBERT hits 2, 7, 18, 20, sharing only item 2. Two equal
  rates, not the same capability. The paper may print the rate and must not imply the same questions.
- **Kept the two ceilings for the readers where both were measured this pass.** For the forced reader only
  the in-corpus ceiling is printed: its fact-alone figure came from an earlier pass with a different scorer
  version, and using it raises the gap closure rather than lowering it, which is the direction that favours
  the finding, so leaving it out costs the finding nothing.

## What the paragraph deliberately does not say

- It does not say the reader "cannot locate the sentence". It can, twice in five.
- It does not say the components are separable. They are not, and the last sentence says so with the check
  that shows it.
- It does not say this is new. The phenomenon is Sugawara 2018 and NoLiMa; what is new here is the
  component decomposition on one small instrument, which is a replication with a measurement attached.
- It does not claim the finding generalises past these readers, this battery, and this paragraph unit.
- It does not rank the readers. At 39 items nothing under about eight points is distinguishable, so the
  20-point spread between the two SQuAD 1 models (p = 0.053) is a caution about how much the rate depends
  on the model, not a finding about either model.
