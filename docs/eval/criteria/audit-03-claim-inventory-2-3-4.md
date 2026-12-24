# Claim inventory, sections 2, 3 and 4, and one defect in the headline

Adversary lane, audit lane, 2026-12-23. Same rule as the last inventory: a number is not evidence of a
capability nobody had, and this audit does not sign a novelty claim.

## 1. The headline sentence does not match the paper's own table

The paragraph a builder is told to read says:

> "Any threshold low enough to let answerable questions through passes between a quarter and a half of
> the class this pipeline has to refuse, and the only thresholds that refuse the elliptical class also
> refuse the answerable ones."

On the product shape, from `coverage_sweep.py`:

| threshold | in-corpus | page-aware rewrites | elliptical through |
| --- | --- | --- | --- |
| 0.50 | 30/30 | 29/29 (100%) | 32/38 = **84.2%** |
| 0.60 | 30/30 | 25/29 (86.2%) | 24/38 = **63.2%** |
| 0.67 | 30/30 | 24/29 (82.8%) | 20/38 = **52.6%** |
| 0.71 | 29/30 | 24/29 (82.8%) | 12/38 = **31.6%** |

Every threshold that passes at least four fifths of the page-aware rewrites passes between **32% and
84%** of the elliptical class, not between 25% and 50%. The stated range covers one row of four, and at
the two low thresholds it understates the failure by 34 and 13 points.

The paper refutes the range itself twelve pages later: section 4 says "at 0.30 it passes 37 of 38
elliptical questions", which is 97%. So the paper contains both "a quarter to a half" and "97%", and a
reviewer who reads both will ask which is the claim.

This is the same class of defect the paper says has bitten it before, table against prose, and it sits in
the single sentence it tells a builder to read. The correction makes the argument stronger, not weaker,
so it costs nothing to make:

> "At 0.71 the gate passes 12 of 38 elliptical questions and 24 of 29 page-aware rewrites. At 0.60, which
> passes 25 of 29 rewrites, it passes 24 of 38. At 0.50, which passes every rewrite, it passes 32 of 38.
> Every threshold that passes the answerable classes passes at least a third of the class this pipeline
> has to refuse, and the ones that pass all of them pass more than four fifths."

## 2. Inventory

**Reproduced from committed inputs.** The metric description (700-character passages, K1 1.2, B 0.75,
header bonus 1.5, highlight bonus 0.75, best passage per clip, five hits, three shown, the 1.2 floor);
157 passages as 39 rust plus 15 vault plus 103 work, which also confirms the claim that all 103 Graham
passages share one header bonus; the class counts summing to 174; the coverage table's minima, medians
and maxima for all eight classes; both sorted distributions in the prose; the twenty of thirty-eight at
or above the in-corpus minimum; the typed class moving from 0.33 0.33 0.80 0.86 1.00 on three clips to
0.33 0.40 0.67 0.67 0.71 at passage level; the full threshold table; the single-document provenance
counts; the balanced accuracies of 0.76, 0.54 and 0.87 with the counts behind them; the earlier 0.68 at
0.78 on the three-clip shape; the note that the other 0.68 is 26 of 38 refused at 0.70; the fact-alone
mean of 0.64 against the rewrites' 0.86; the 0.75 retune refusing 6 of 29, 5 of 5 and 26 of 38; the
twelve of thirty-eight clearing 0.75; the two of forty refused by the score floor; and the 0.30 row.

**Reproduced in code.** That the quoted rows are asserted against literals rather than eyeballed:
`coverage_sweep.py:270` does exactly that, and the comment above it says why.

**Reproduced with a rounding difference.** "The rewrites reuse 11% of their gold phrase's words on
average, slightly less than the in-corpus originals at 18%." My recomputation gives 10.2% and 17.3%. The
direction and the gap hold; both figures are about a point high, so they should print as 10% and 17% or
be given to one decimal.

**Self-reported, and correctly flagged as such by the paper.** That the twenty-nine rewrites survived an
independent answerability pass (no record of the pass in the tree, though the item it failed is genuinely
absent from `natural.json`, which is good provenance); the four arguable passes; that the in-corpus class
was written around a phrase from its page (consistent with every item carrying a `gold_phrase`, but a
construction claim).

**Not checkable by a reader from the printed output.** "One of those 23 returns only two hits, so 'all
three' is true of 22." The sweep prints the 23 but not the hit counts, so the 22 needs instrumentation to
check. Either print the hit count distribution or drop the parenthetical.

**Product claims outside this tree.** That coverage is now computed over the three shown passages rather
than the whole note, and the unconditional caveat in section 4.

## 3. Sentences that read as discovery, in these three sections

- Section 1: "The measurement below is whether that intuition survives contact with a threshold." Fine.
  It frames a measurement.
- Section 1: "The stable half is the elliptical side, and it does not depend on who wrote the natural
  class at all." Fine as stated, because it is a claim about which numbers move, not about readers.
- The opening sentence of the claim paragraph, "Two halves of the operating point behave differently, and
  only one of them is stable", is a finding-shaped sentence about this instrument. It is defensible
  because the next sentence names the instrument, but the literature sentence you approved for section 1
  should land before it, not after, so the reader knows which half of this is a replication before the
  framing arrives.
- The title stays, for the reason given in the last inventory: it is instrument-specific. Section 1 is
  where the reader has to learn that the phenomenon is not new.

## 4. What I would change

1. Replace the headline range with the four-row statement in section 1 above. This is the only
   substantive change; the rest is rounding and one parenthetical.
2. Print the hit-count distribution so the 22 of 23 is checkable, or drop it.
3. Give the reuse figures as 17% and 10%, or one decimal, so they reproduce.
4. Move the literature sentence to the top of section 1, before the framing sentence, so the paper's own
   novelty posture is set before its strongest-sounding line.

Nothing here weakens the finding. Item 1 strengthens it: the honest range is wider than the one claimed,
and a wider range makes the gate look worse, which is the direction the paper already argues.
