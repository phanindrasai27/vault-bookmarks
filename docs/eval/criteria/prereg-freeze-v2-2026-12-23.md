# Pre-registration freeze record, version 2

Re-frozen 2026-12-23T23:01:56+05:30, still before any head-off number exists.

| version | file | sha256 | state |
| --- | --- | --- | --- |
| 1 | `no-answer-path-criteria.md` | `c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65` | superseded |
| 2 | `no-answer-path-criteria-v2.md` | `ace3f56e7da4832a3d18726b3b261ac7beff41ab5a11b2e4bb56b0f511e78a5f` | current |
| 1 | `prereg-freeze-2026-12-23.md` | `d035b137d8d9f245bbfc5964e39ea3b1a9f5e9ca94a0c7b6bd2d03bfaf203f35` | superseded by this file |

The experimenter pastes the version 2 hash into its run log and into any committed results file. Version
1's hash stays on the record so the version the numbers are read against is identifiable by content.

## Deviation log

The freeze was reopened once, on an independent review, after a run record had been committed on a branch at
22:50:31 and before any head-off number was read against the criteria; the record reached main at 11f17f6,
23:18:02. Five changes, each recorded with
the finding that forced it. This is the log working as designed: a deviation is fine, a silent one is not.

| # | finding | change in version 2 |
| --- | --- | --- |
| 1 | one bar cannot serve both metrics; exact-phrase is a strict subset of sentence containment, so 52.5% on the strict metric would require the hard class to match the easy class's best number | the verdict bar (52.5%, 21 of 39) now applies only to the paper's sentence metric; exact-phrase gets its own bar, relative to a well-formed anchor that must be measured first |
| 2 | a run at 12 of 40 would pass version 1 untouched, though the published rate is 5.1% | second trigger added: at or above 6 of 39 (15.4%) contradicts the published rate and is reported as a finding on its own, with the paired exact p stated (0.0625 at 6, 0.031 at 7) |
| 3 | the denominator was a hole: the bar said 40, the paper's primary count is 39, and an answerability pass could remove more after the fact | denominator frozen at 39, no post-run removals, bars stated as proportions with counts at 39, any later removal restated and logged |
| 4 | voiding the run for one span before the context was too strict | void the item and report the count; void the run only if the mask is absent or the recurrence exceeds 10% of items |
| 5 | the positional confound was caught by nothing | gold offset, offset fraction, sentence index and paragraph token count added to the per-item log, with a pre-committed stratum analysis and a stated consequence: if the opening-sentence stratum carries hits at twice the rate of the rest, the comprehension reading is not available from this run |

One sequencing change follows from finding 1 and is now part of the protocol: the well-formed head-off
anchor on gold paragraphs runs **first**, because it sets the exact-phrase ceiling that the elliptical
result is judged against. Running it afterwards would let the anchor be chosen with the elliptical number
in view.

## What would legitimately reopen the criteria again

Only a gate failure, and each produces "no verdict" rather than a moved bar:

- the published head-on numbers do not reproduce in the same process;
- the well-formed head-off anchor comes back below 30%, so the instrument cannot extract from this
  paragraph unit;
- the span-versus-null check shows the answerability signal is inside the span head.

None of those is a reason to lower 52.5%, because 52.5% is the paper's own published promise of "most".
