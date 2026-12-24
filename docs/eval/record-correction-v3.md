# Record correction against criteria v3, with the scorer fixed

Criteria: `no-answer-path-criteria-v3`, sha256
`1476cde3bec11dc706558bbf8cca7f23ec9fb84752c0a421dd38d2b609413452`.
Superseded on the record: v1 `c0746ff3...`, v2 `ace3f56e...`.

Two things changed since the run: the scorer, and the criteria. The run itself is unchanged, and the
frozen record under the paper scorer is kept beside the corrected one so the difference is attributable.

## 1. The scorer defect and what it moves

The decoder renders a hyphen as a spaced hyphen: one item's span reads `nested sub - folders` where the
gold phrase is `nested sub-folders`. The committed `flat()` lowercased and collapsed whitespace but left
that spacing, so containment failed on the item where the span is literally the answer. The same
normalisation was missing from exact match.

`rescore.py` holds both rules. `noanswer.py --scorer fixed` is the corrected instrument; `--scorer paper`
reproduces the frozen record. Nothing else differs between the two runs.

| reader | scorer | exact | sentence, head-off | sentence, head-on |
| --- | --- | --- | --- | --- |
| MobileBERT | paper (frozen) | 2/39 = 5.1% | 16/39 = 41.0% | 2/39 = 5.1% |
| MobileBERT | fixed | 3/39 = 7.7% | 17/39 = 43.6% | 2/39 = 5.1% |
| bert-base-cased-squad2 | paper | 3/39 = 7.7% | 22/39 = 56.4% | 5/39 = 12.8% |
| bert-base-cased-squad2 | fixed | 4/39 = 10.3% | 23/39 = 59.0% | 5/39 = 12.8% |

One item moves per reader, the hyphen item, and it moves on both metrics. The correction is small and
it is a bug fix rather than an analysis choice, which is why it is reported this way rather than folded
silently into the numbers.

Correction to the earlier record, and it was an error of mine rather than of the scorer: the row titled
"sentence-level (the paper's scorer)" reported the head-on number. The head-off sentence rate is the
sentence containing the forced span, which is 16 of 39 under the paper scorer and 17 of 39 under the
fixed one. Both rows are now printed separately in every run record.

## 2. The v3 metric, applied

Gap closure is `(head-off − head-on) / (ceiling − head-on)`, with the ceiling measured in the same
condition. The anchor is the ceiling: 11 of 30 exact and 25 of 30 sentence-level for MobileBERT (26 of 30
for bert), both head-off.

| reader | scorer | exact gap | sentence gap |
| --- | --- | --- | --- |
| MobileBERT | fixed | 11.1% | 75.0% |
| bert-base-cased-squad2 | fixed | 12.5% | 105.9% |
| MobileBERT | paper | 0.0% | 70.0% |
| bert-base-cased-squad2 | paper | 0.0% | 100.0% |

The two metrics disagree under every reading, and the disagreement is the finding: on the paper's own
scorer, removing the refusal recovers about three quarters of the gap the head accounts for, while at
the span it recovers an eighth. Under v3's bands the exact metric says the head was the cause's opposite,
extraction, and the sentence metric says the head, on the same items and the same reader.

**The ceiling is settled.** It is the anchor's forced rate on the same class, in the same condition as
the number it bounds, under the same scorer: 11 of 30 exact and 25 of 30 sentence-level for MobileBERT,
26 of 30 for bert. Any other ceiling answers a different question. The figures circulated earlier as 14%
and 46% are retired as unreproducible from these inputs; they appear in no table here.

**One exception, reported as counts rather than a rate.** bert's forced sentence-level rate on the class
is 23 of 39 and its anchor's forced sentence-level rate is 26 of 30, so the anchor does not bound the
class on that metric for that reader. The ratio is 105.9% of the gap and it is not clamped and not quoted
as a percentage, because the thing it means matters more than the number: for this reader the anchor is
not a ceiling on the sentence metric. The bounded-nought-to-a-hundred property therefore holds
conditionally, for exact on both readers and for sentence on MobileBERT, and the exception is named here
rather than smoothed. The exact metric is bounded for both readers: 11.1% and 12.5%.

## 3. The anchor's per-document rows, corrected

The earlier record printed 9, 9, 9 for the per-document sentence rows, which sums to 27 and contradicted
its own all-line of 22. The per-document figures are 9, 6, 7, which is 22. The exact rows were right:
4, 2, 5, which is 11. Both are now printed from the same field the all-line uses.

## 4. Span against null, and why the firing is substantive

On the class, 32 of 37 exact failures have a forced span score below the null the same model gave with
the head on. On the anchor, 5 of 19 exact failures do, which is 26% against 86%, Fisher exact p = 1.3e-5.
So the pattern is specific to this class rather than what being wrong looks like anywhere. The
attribution stays "not separable with this instrument", the freeze's own term.

## 5. Two disclosures v3 requires

**The head-on baseline is five items in a row.** Items 36 to 40, all from one document and all at the end
of the file, carry every head-on answer; their null scores sit far below every other item's. The
published 2 of 40 is those five, and any reading of the head-on column has to know that before it reads it.

**The positional criterion cannot be calibrated.** Set A, the only independent set available, has 16 of
its 32 answering sentences at position four, so it cannot separate position from difficulty. On the class
the counts are: opening-sentence stratum 0 of 7, later 2 of 32 for MobileBERT; 1 of 7 and 2 of 32 for
bert. The positional reading cannot be excluded and cannot be confirmed, and the paper should say both.

## 6. The independent sets

Both sets come from a writer who had not seen the study, its results or anything under `docs/eval`.

**Set A, 32 ordinary comprehension items, as calibration.** Forced to answer, MobileBERT puts its span
inside the answering sentence 29 of 32 times (90.6%, interval 76-97) and bert 27 of 32 (84.4%, 68-93);
with the head on, 24 of 32 and 20 of 32. The class sits at 17 of 39 and 23 of 39. Scope, which must print
with the number: this calibrates ordinary question form at matched length and paragraph size on a corpus
that is not the study's three pages, and it says nothing wider.

**Set B, 24 items, as an unanswerability probe.** With the head on the reader refuses 17 of 24
(MobileBERT) and 22 of 24 (bert). Forced, the span lands inside the sentence a reader would reach for 14
of 24 and 16 of 24, which is what answering a neighbouring fact looks like. Failure types are kept apart
in `independent_sets.py`; the set is dominated by absent quantities, 9 of 24, and three items sit close to
answerable. Scope: questions a reader would ask that this paragraph does not answer, and nothing wider.
It is not the elliptical comparator and is not pooled with the class.

## 7. Ordering and freeze, disclosed rather than implied

Neither per-item JSON carries a timestamp and neither records a run order, so the anchor having run
first rests on this record rather than on an artifact. The same holds for the claim that the criteria
preceded the run: no commit in this tree can prove it, because the criteria files first enter the repository
after the run. The production is dated by `1978b9ed` (22:50:31 on a branch, reaching main at `11f17f6`,
23:18:02), and the freeze record's own timestamps are file content rather than commits. Both facts should
appear once in the paper so they never have to again.

## 8. What is still open

- The blind judge, 20 items per condition, is unrun; no hosted model was available.
- The v3 ceiling definition needs settling before a band is quoted (section 2).
- The paper's own edits, including the head-on ceiling that section 6 quotes as near 70 percent when the
  same reader head-off extracts 11 of 30 on well-formed questions.

## 9. The embedder on ordinary questions, so its win is not overclaimed

The embedder's advantage on the elliptical class could be read as "the cheap arm is the better extractor".
On the ordinary set it is competent but not better: forced to answer, the static-embedding pass picks the
answering sentence exactly 20 times in 32 (62.5%), where the reader's span lands inside the answering
sentence 29 times in 32 (90.6%). The two measures are not the same granularity, one is a sentence choice and
the other a span location, so they cannot be subtracted; what they say together is that the embedder does not
win because it is generally stronger, it wins on the elliptical class because the reader's span head
collapses there while the embedder degrades more gracefully. That is the narrower claim the paper should make.
