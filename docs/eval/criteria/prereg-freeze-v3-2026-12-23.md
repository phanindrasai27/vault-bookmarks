# Pre-registration freeze record, version 3

Updated 2026-12-23T23:08 after the run, with the calibration correction and the consolidated deviation
log. Version 3 of the criteria is a post-hoc correction, not a pre-registration, and says so in its own
first line.

| version | file | sha256 | state |
| --- | --- | --- | --- |
| 1 | `no-answer-path-criteria.md` | `c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65` | superseded |
| 2 | `no-answer-path-criteria-v2.md` | `ace3f56e7da4832a3d18726b3b261ac7beff41ab5a11b2e4bb56b0f511e78a5f` | superseded |
| 3 | `no-answer-path-criteria-v3.md` | `1476cde3bec11dc706558bbf8cca7f23ec9fb84752c0a421dd38d2b609413452` | current, post-hoc |

The run was made against version 2. Version 3 does not rewrite what was pre-committed; it records that a
pre-committed bar was miscalibrated and states what the committed numbers read against the correction.

## Deviation log

| # | who | what was wrong | how it surfaced | repair |
| --- | --- | --- | --- | --- |
| 1 | reviewer | v2's top bar of 52.5% could not fire on the exact-phrase metric, because the ceiling in the measured condition is 36.7% | independent review, verified against the committed anchor | gap-closure statistic, per metric, ceiling measured in the same condition |
| 2 | reviewer | v2's bands were anchored to a head-on number (16 of 23, 69.6%) while the measurement is head-off | same | same |
| 3 | reviewer | the interval printed for 14 of 40 as 22% to 42% is 22.1% to 50.5% | same | corrected in v3 section 1 |
| 4 | reviewer | the criteria decide on span-exact while paper section 8 promises the sentence metric | same | section 8 rewritten to exact, with the 13% chance floor stated |
| 5 | me | a positional rule with a ratio and no minimum count, which fires on 4 against 9 | applied to the run | report counts, state that the positional reading cannot be excluded either way |
| 6 | me | read a location label ("right_span 13") instead of computing the paper's scorer, and reported 13 of 39 where the scorer gives 16 | recomputed item by item | every rate computed from the per-item file with the paper's scorer |
| 7 | experimenter | the run record's head-off table reported the head-on sentence number (2 of 39) in a head-off row | my audit of the committed files | record corrected; the head-off sentence rate is 16 of 39 |
| 8 | experimenter | the anchor's per-document sentence rows read 9/9/9 of 10, summing to 27/30, against its own all-line of 22/30; the per-item file gives 9, 6 and 7 | same | record corrected |
| 9 | experimenter | the criteria hash did not appear in the run record | same | record corrected |

## What did not move

The denominator, 39 with item 1 excluded before the run and nothing removed after. The gates that were
applied, including the mask (0 of 39 spans outside the context, and identical decisions masked and
unmasked, so the published numbers are unaffected by it). The anchor's competence floor of 30%, cleared at
36.7% exact. The contradiction trigger, which fires.

## The rule this log now enforces

A bar is only a bar if the number it is compared against was measured in the same condition, on the same
metric, and if the bar can fire. Three of the nine entries above are failures of that rule, and two of them
were mine.
