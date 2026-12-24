# Pre-registration freeze record

Frozen at 2026-12-23T22:58:50+05:30, before any head-off number exists.

| file | sha256 |
| --- | --- |
| `no-answer-path-criteria.md` | `c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65` |

## What the freeze means

The criteria document is the instrument. From this moment it does not change. The experimenter should
paste that hash into its run log and into any file it commits beside the results, so that the version of
the criteria the numbers are read against is identifiable by content and not by filename.

## What is frozen, exactly

1. The three bands and their counts: head-was-the-cause at 21 or more of 40 with interval lower bound at
   or above 35%; extraction-is-the-cause at 8 or fewer of 40 with interval upper bound below 35%;
   uninformative at 9 to 20 of 40, with 14 to 20 reported as partial.
2. The sentence-level adjustment: 12 or fewer of 40 if the paper's own sentence-level scorer is used
   alone.
3. The primary metric: span-exact against the gold phrase, with the containment categories reported
   separately.
4. The artefact stops: span search reaching outside the context, failure to reproduce the published
   head-on numbers, a well-formed head-off ceiling below 30%, degenerate spans above 10%, and the
   span-versus-null check coming back with span below null on most failures.
5. The chance floor for the sentence-level metric, about 13% on this paragraph unit, and the rule that
   the observed rate must clear it by more than the interval's width.

## Deviation log

Any departure is recorded here, with the number that forced it, and the deviation is reported in the
write-up. A deviation is not a failure. A silent deviation is.

| date | criterion changed | why | number that forced it | who decided |
| --- | --- | --- | --- | --- |
| | | | | |

## What would legitimately reopen the criteria

- Gate 2 fails, the published head-on numbers do not reproduce in the same process. Then there is no
  comparable baseline and the bands do not apply to whatever run produced the discrepancy.
- Gate 4 fails, the well-formed head-off ceiling on gold paragraphs comes back below 30%. Then the
  instrument cannot extract from this paragraph unit and the whole comparison is void, not
  re-thresholded.
- The span-versus-null check shows the answerability signal is inside the span head. Then the verdict is
  "not separable with this instrument", which is a result, not a reason to move a bar.

In each of those cases the outcome is "no verdict", and the honest report says so. None of them is a
reason to lower 21 of 40, because 21 of 40 is the paper's own published promise of "most".
