# The finding, one paragraph, for the paper

Adversary lane, 2026-12-23. Written after auditing the committed run and recomputing every rate from the
per-item files. Every number here is computed, not quoted.

## The paragraph

> Removing the reader's no-answer path does not turn it into a reader. Handed the paragraph that contains
> the answer, with the refusal comparison deleted so that a span is always returned, the 26.6 MB reader
> returns the answering phrase 2 times in 39 and lands inside the sentence that carries it 16 times in 39.
> Against the same reader's own performance on ordinary questions in the same condition, where it reaches
> the phrase 11 times in 30 and the sentence 25 times in 30, that closes 14% of the gap on the phrase and
> 46% of it on the sentence. So the published floor of 5.1% was a property of the refusal decision rather
> than of the reader's reach, and what remains is narrower and more specific than the report's "cannot
> decide": the reader finds the right sentence about two times in five and then fails to lift the answer
> out of it. Section 8's falsifier, run as designed, does not separate the two components, because the
> answerability belief is in the span scores: on 32 of the 37 items it got wrong, the forced span scored
> below the null score the same model gave with the head on, against 5 of 19 on ordinary questions
> (Fisher one-sided p = 1.3e-05). A falsifier that fails informatively is worth more than a number that
> agrees with the paper, and this one tells us where to look next: the span boundary, not the refusal.

## The one-line version, if only one sentence survives

> With the refusal removed the reader finds the answering sentence two times in five and the answering
> phrase one time in twenty, so the failure is inside the sentence rather than in reaching it.

## Numbers behind the paragraph

| quantity | sentence metric | exact-phrase |
| --- | --- | --- |
| elliptical, head on, n=39 | 2 (5.1%) | 0 (0%) |
| elliptical, head off, n=39 | 16 (41.0%) | 2 (5.1%) |
| well-formed, head off, gold paragraph, n=30 | 25 (83.3%) | 11 (36.7%) |
| gap closed by removing the head | 45.9% | 14.0% |

Supporting: spans landing inside the gold sentence 16 of 39 (13 overlapping the phrase, 3 inside the
sentence but elsewhere); forced span below the head-on null on 32 of 37 failures against 5 of 19
well-formed failures; every span in the masked run inside the context, 0 of 39 outside; degenerate spans 2
of 39; chance floor for the sentence metric a median 11.6% per item.

## What the paragraph deliberately does not say

- It does not say the reader "cannot locate the sentence". It can, twice in five. The parent's phrasing was
  that the span head cannot locate the sentence, and the numbers do not support it: the failure is one step
  later.
- It does not say the components are separable. They are not, and the last sentence says so with the check
  that shows it.
- It does not say this is new. The phenomenon is Sugawara 2018 and NoLiMa; what is new here is the
  component decomposition on one small instrument, which is a replication with a measurement attached.
- It does not claim the finding generalises past this reader, this battery, and this paragraph unit.
