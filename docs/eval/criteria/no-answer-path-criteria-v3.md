# Criteria for the no-answer-removed run, version 3

Adversary lane. Written 2026-12-23 after the run, because version 2 contained a calibration error that an
independent review caught and that I verified against the committed files. This is not a pre-registration.
It states what was wrong, what replaces it, and how the committed numbers read against the replacement.
Version 2's hash stays on the record.

**Status: open, to be frozen once the fixed-scorer re-run lands.** The experimenter is re-running both arms
against a scorer that normalises punctuation, so the counts below will move by one or two items. The
statistic, the bands and the disclosures will not move.

## The rule this document is built on

**A bar is only a bar if the number it is compared against was measured in the same condition, on the same
metric, and if the bar can fire.**

Everything below is that rule applied. Version 2 broke it three ways: the anchor was measured with the head
on while the measurement removes it, it was a sentence-metric number standing behind a bar that also had to
serve the exact-phrase metric, and the resulting bar sat above the exact-phrase ceiling and so could never
fire. Each of the three is in the deviation log with the name of whoever found it.

## 1. What was wrong in version 2

Version 2 anchored its bands to **16 of 23, 69.6%**, which is the reader's conditional accuracy on
well-formed questions **with the no-answer head on**, on BM25-top paragraphs. The run being judged removes
the head, on gold paragraphs. Two mismatches, both mine:

- **Condition.** The anchor was head-on, the measurement is head-off. The same 30 items, same paragraph,
  same reader, head off, are committed and read 11 of 30 exact and 25 of 30 sentence-level.
- **Metric.** The 69.6% is a sentence-metric number, and I used its interval floor (49%) to set a floor for
  a band that also had to serve the exact-phrase metric, whose ceiling is 36.7%. A bar of 52.5% on
  exact-phrase is above the ceiling and cannot fire, which makes it not a bar.

Also corrected here: version 2's statement that the well-formed exact-phrase rate "has never been
measured" is no longer true, and the interval I printed for 14 of 40 as 22% to 42% is 22.1% to 50.5%.

## 2. The statistic, and why it is this one

Bands on an absolute rate cannot be compared across metrics with different ceilings, and the two ceilings
here differ by a factor of two. What is comparable is **how much of the gap the head accounts for**:

    gap closed = (rate with the head off - rate with the head on) / (ceiling - rate with the head on)

where the ceiling is the same reader, same paragraph, head off, on well-formed questions. It is bounded
0 to 100% by construction, so it can always fire, and it has a plain reading: the share of the distance
between refusing and ordinary performance that removing the refusal recovers.

Measured in the condition being judged, from the committed files:

| quantity | sentence metric | exact-phrase |
| --- | --- | --- |
| ceiling, head off, well-formed, gold paragraph | 25/30 = 83.3% (66.4-92.7) | 11/30 = 36.7% (21.9-54.5) |
| baseline, head on, elliptical, n=39 | 2/39 = 5.1% (1.4-16.9) | 0/39 = 0% |
| head off, elliptical, n=39 | 16/39 = 41.0% (27.1-56.6) | 2/39 = 5.1% (1.4-16.9) |
| **gap closed** | **45.9%** | **14.0%** |

## 3. The bands

- **The answerability head was the cause: 70% or more of the gap closed.** The head then explains most of
  the distance between refusing and ordinary performance, which is what a single-factor design can
  attribute.
- **Extraction is the cause: 25% or less of the gap closed.** Removing the head leaves the class where it
  started, within a quarter of the distance.
- **Both: 25% to 70%.** Reported as partial, with the number and its interval, and not attributed.

Why not the reviewer's 12 of 40 and 7 of 40. Those numbers are right for one metric and wrong for the
other, which is the error this version exists to fix. On the exact metric, 12 of 40 is 79% of the gap
closed, a defensible head bar, and 7 of 40 is 46%, which would call extraction while the reader is at
nearly half its exact ceiling. On the sentence metric, 12 of 40 is 32% of the gap closed, which would call
the head the cause when it explains a third of the distance, and 7 of 40 is 9%, which is fine. The
reviewer's four-item middle band is also narrower than the sampling error at n=39: the interval on 5 of 39
is 6% to 28%, so a result at 11 against 12 could not be distinguished from noise.

## 4. The committed run, read against this

- **Exact-phrase: 14.0% of the gap closed. Extraction is the cause.** Removing the refusal moved the exact
  count from 0 to 2 of 39.
- **Sentence metric: 45.9% of the gap closed. Both.** Removing the refusal moved the count from 2 to 16 of
  39, which is a real change, and it is less than half the distance to ordinary performance.

**The two metrics disagree, and that disagreement is the finding.** It is not resolvable at n=39, and the
paper reports both rather than choosing. What it can say: the published 5.1% floor was a property of the
refusal decision, not of the reader's ability to locate the answering sentence, and the reader still does
not return the answering phrase.

## 5. Metric hierarchy, and the change section 8 needs

**Span-exact is primary.** Its chance floor is effectively zero: a span placed at random does not
reproduce a nine-content-word phrase. **The sentence metric is secondary**, and its chance floor on this
paragraph unit is about 13%, which is why "most of them" in section 8 is only 1.6 times chance. Section 8
promises the sentence metric, so section 8 should be rewritten to the exact metric before any number is
written up, with the chance floor stated in the same sentence.

## 6. Two disclosures the paper now owes

**The head-on baseline rests on five items in a row.** The five items the reader answers head-on are items
36 to 40, all from one document, all at the end of the file, with null scores between -1.57 and -6.34 while
every other item's null ranges higher. The published 2 of 40 is those five. Whether that is a genuine
property of those paragraphs or an artefact of item order, the paper should say where its baseline comes
from, because a reviewer who finds it will ask.

**The positional criterion does not fire, and my first reading of it was wrong.** Set A of the independent
sets clusters its answering sentences at position 4 in 16 of 32, so it cannot stand behind the stratum
analysis. The run's own strata, computed with the paper's scorer rather than from the location labels, are
**3 of 7 opening against 13 of 32 later** on the sentence metric, 42.9% against 40.6%, a ratio of 1.06, and
**0 of 7 against 2 of 32** on exact, which runs the other way. So there is no positional effect and the
comprehension reading is available. My earlier report of 4 of 7 against 9 of 32, a ratio of 2.04, came from
the location labels and not from the scorer, and it is the third instance of that same error in this lane.

## 7. Deviation log, all three of mine

| # | what I got wrong | how it surfaced | repair |
| --- | --- | --- | --- |
| 1 | a positional rule with a ratio and no minimum count | applied to the run, where I first reported it firing on 4 against 9 | computed with the paper's scorer the strata are 3 of 7 against 13 of 32, ratio 1.06, so the rule does not fire and the earlier number was label-derived. The rule stays (a ratio with no minimum count is still not a criterion) but it is moot here. |
| 2 | I read a location label ("right_span 13") instead of computing the paper's scorer, and reported 13 of 39 where the scorer gives 16 | recomputing item by item | every rate in a report is now computed from the per-item file with the paper's scorer, and `audit_run.py` does it in one command |
| 3 | anchored the bands to a head-on, conditional, sentence-metric number, and used its floor for a band that also served the exact metric | independent review, verified against the committed anchor | the gap-closure statistic in section 2, with each metric's ceiling measured in the same condition |

The rule that follows from all three: a bar is only a bar if the number it is compared against was measured
in the same condition and on the same metric, and if the bar can fire.
