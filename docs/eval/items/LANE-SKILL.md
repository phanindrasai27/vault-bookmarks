# Lane skill: blind item authoring for the elliptical-questions lane

Kept current by the lane that writes the item sets. Last updated 23 December 2026.

This is the honest list: what this lane can do, how each claim is proved, what it is still bad at, and the ceilings it has stopped assuming. It is not a plan and not a README.

## The job

Write question sets for the study blind: the author has not read the study, its results, or its coverage analysis. Nothing enforced that separation: the instruction meant to enforce it named a repository that does not exist, so the independence rests on this record and on a separate workspace, not on a barrier. The deliverable is one markdown file per request, with the items, the recorded sentence positions, per-item uncertainty notes, and a method statement that makes the work auditable without the author in the room.

## What I can do, and the proof for each

| capability | proof | where the proof is |
| --- | --- | --- |
| Produce a scoring-ready set of a requested size in one pass | 56 items delivered 23 Dec (Set A 32 ordinary comprehension, Set B 24 unanswerable). Every recorded answering or reach sentence verified verbatim inside its paragraph, each located uniquely; no duplicate sentences or questions across the file | `build.py` check, run clean: 0 problems |
| Record where the answering sentence sits without counting by hand | Positions are computed by locating the stored sentence in its paragraph, never typed. 56 of 56 located uniquely. The table in the deliverable is generated from that measurement | `build.py`, `items.json` |
| Say why a question is unanswerable, not just that it is | 24 Set B items labelled across 13 failure types, with a type-count table in the deliverable and a named trap sentence per item | deliverable, Set B failure types table |
| Measure whether my own items are retrievable by surface overlap alone | Stdlib tf-idf over each paragraph's sentences, question as query. As first delivered: Set A gold at rank 1 in 22 of 32, top 3 in 29 of 32; Set B reach sentence at rank 1 in 17 of 24, top 3 in 23 of 24. After the revision described below: Set A rank 1 in 10 of 32 | `baseline.py`, `baseline.json`, 1.4 s to run |
| Rewrite for low lexical overlap without changing the question, the answer or the sentence's place, and attribute the effect | 14 Set A answering sentences reworded, one change per item, question and answer untouched, no sentence moved. Gold at rank 1 fell from 22 of 32 to 10 of 32, items easy under all three measures fell from 14 of 32 to 0 of 32, items no measure retrieves rose from 10 of 32 to 21 of 32. The position histogram is byte-identical before and after, so the change is attributable to wording | `paraphrase.py`, `revlog.md`, `build.py` assertions that old wording matched exactly and appeared once |
| Rewrite a trap item in the direction its design needs, and say which direction that is | Set B's bait sentences rewritten to carry their question's vocabulary, which is the opposite of Set A's fix. Win-of-eleven rose from 20 of 24 to 24 of 24, median margin 1.102 to 1.260, and the three items at or below zero (B04, B14, B18) went above it | `brewrite.py`, `brevlog.md`, `bdiag.py` |
| Separate position from wording when testing either | Position-only test: the A06 answering sentence moved verbatim from position 1 to position 6 left all three ranks at 1. Rewording the same sentence in place moved A03 from 2/4/2 to 1/1/1. Position alone changes nothing measurable; wording alone changes a lot | `cleanpos.py`, `compare.py` |
| Test whether position explains retrievability | Measured, not argued: mean lexical rank of the gold sentence is 1.57 when it sits at position 1 to 3 and 1.56 when it sits at 4 or later. No effect in this set | `baseline.json` plus position join |
| Check whether "easy" is one thing or several | Three surface measures (tf-idf, bigram overlap, longest common subsequence) scored over the same items: the methods put the gold at rank 1 in 22, 14 and 18 of 32 Set A items respectively, and disagree on the gold's rank in 16 of 32. 14 of 32 are easy under all three; 10 of 32 are not rank-1 under any of them | `agreement.py`, `agreement.json`, under a minute to run |
| Say whether the hard subset is hard for the right reason | Read what a surface reader would actually answer on the 10 Set A items no measure retrieves: in 9 of 10 the top-ranked sentence is a plausible wrong answer, a restatement of the question or the setup rather than the outcome (A01, A03, A04, A05, A11, A23, A26, A28, A29). A02 is the exception, where the top sentence gives the cause rather than the change | `probe10.py` output, ten minutes, no new method |
| Report the set's own weaknesses inside the deliverable | Position histogram, failure-type table, and per-item uncertainty notes are in the file itself, including the two items where reason and outcome fall in adjacent sentences (A13, A17) | deliverable |

## What I am still bad at

- **Position spread.** 16 of 32 Set A answering sentences sit at position 4. That is what natural prose order produced, and it was left visible rather than fixed. I have not tested whether rewriting a paragraph outcome-first keeps it coherent, so I cannot yet claim the spread can be fixed cheaply.
- **Failure-type balance in Set B.** 9 of 24 are missing quantities. I converted six items away from that type while writing, and it is still the largest block, because a missing figure is the easiest adjacent question to invent.
- **No reader.** I have never seen anything attempt these items. Surface measures show what a word-matching reader would do and nothing about a reader that reads for meaning. As delivered, Set A split roughly a third word-matchable, a third where the word-matching pick is a plausible wrong answer, and the rest in between; after the revision none of the 32 is easy under all three measures. Whether a careful reader still finds them easy is untested, and if it does, the set measures vocabulary rather than reading.
- **One annotator.** Every gold sentence is my judgement. There is no second pass and no inter-annotator check, so I cannot report agreement. A13 and A17 are exactly where a second reader would disagree.
- **Topic skew, unchecked.** Topics were picked from what came to mind: civic infrastructure, small trades, clubs, archives. Nothing tested that distribution against anything.
- **Single pass.** Nothing was revised after seeing the position histogram or the baseline. The set as delivered is the first draft of the set, with its shape measured afterwards.
- **The rows do not show you the sentence.** Every defect that mattered tonight was invisible in the statistics and obvious in the reading: A16 lost the surveyor its question presupposed, B04 said "the work was done" twice in adjacent sentences, B18 named the fee in two consecutive sentences. All three passed every count. No instrument in this lane substitutes for reading the items as prose, and the reading has to happen after the rewrite, not before it.
- **A saturated statistic.** Set B now reads 24 of 24 on win-of-eleven, which means that number can no longer distinguish a good item from a weak one. I have no measurement above it, and the next rung is a reader rather than a better count.
- **The subset finding is untested against a reader.** Three surface measures agreeing that 10 of 32 Set A items are hard to retrieve, and the top-ranked sentence on 9 of those being a plausible wrong answer, is the best evidence I have that anything in the set discriminates. It is still not evidence that a reader fails them. A reader could fail a different 10, and a reader that reads for meaning rather than for words may find all 32 easy.

## The four questions, run over every number before it is reported

A number can be honest and still lie, if its label claims what matters and its instrument measures what is easy. The rule: for every number, state what would have made it different. A number with a stated sensitivity is a measurement; a number without one is a claim about the author.

1. **If the claim were false, would the number change?** Ask it first because it costs nothing. My scorer is blind to reader behaviour: if every reader answered every item perfectly, my numbers would not move by one.
2. **Name the numerator and the denominator in one sentence.** If either cannot be named, the number is decoration.
3. **Find the class the instrument silently drops and check whether it is printed or folded in.** Mine dropped the 11 items at rank 1 under some measures but not all, and reported "0 of 32 easy" as if the set were uniformly hard.
4. **Narrow the label rather than widening the instrument.** Almost every fix is one word: retrievability becomes shared-vocabulary rank; easy becomes retrieved at rank 1 by three of three tokenisations.

### The audit of my last report, which is why the rule is now in this file

| number as reported | what the instrument actually measured | narrowed label | what would have made it different |
| --- | --- | --- | --- |
| gold at rank 1 under tf-idf, 22 of 32 to 10 of 32 | items whose gold shares at least one distinctive content word with its question, under my stoplist and tokenisation | items sharing a distinctive content word with the question | a different stoplist, plural handling or sentence split. A reader's behaviour would not move it |
| easy under all three measures, 14 of 32 to 0 of 32 | a conjunction over three tokenisations, which silently dropped 11 items that rank 1 under some but not all | retrieved at rank 1 by three of three tokenisations, with 11 further items retrieved by at least one | the same; and it fell to 0 largely because I removed the shared words myself |
| retrieved by no measure, 10 of 32 to 21 of 32 | not rank-1 under any of three. Calibration shows rank 2 of 5 is what zero overlap looks like | not retrieved at rank 1 by any of three tokenisations | as above. It never meant "no signal" |
| A03 moved from ranks 2/4/2 to 1/1/1 | the scorer cannot distinguish 2 from 4, so only the move to rank 1 is real | A03 moved from not-rank-1 to rank-1 under all three | ranks 3 to 6 are noise and should not be printed as an ordering |
| all three ranks stayed 1/1/1 in the position test | one item, n=1 | in the single item tested | a second item could have behaved differently |
| roughly a third word-matchable, a third punishing, the rest between | boundaries chosen after the numbers were in | counts: 14 all-three, 10 none, 8 some as delivered; 0, 21, 11 after revision | recomputing with any other boundary |

### The sentence this lane should be judged by

I was about to improve items against a binary counter, and the only reason I did not is that I tested the instrument against a state where its claim was false. The rewrite would have looked like progress and would have measured nothing. Any instrument that is never tested against a false state is a counter with a label on it.

### The replacement statistic, which has a null

The rank-within-paragraph number had no baseline, so I built one that does: for each item, does its own question match its gold sentence better than ten other items' questions do? Numerator: items where the own question scores highest of eleven. Denominator: items tested. Null: chance, one in eleven per item.

- Set A: 20 of 32 items, against roughly 3 expected by chance. Median margin over the mean other-question score 0.674; 9 items have a margin at or below zero, meaning their gold is matched as well by other items' questions.
- Set B: 20 of 24 items, against roughly 2 expected by chance. Median margin 1.102; 3 items at or below zero.

This says the questions are item-specific rather than interchangeable, which is a weaker and more defensible claim than "the items are hard", and it names the items where the link is absent rather than ranking them 2, 3, 4, 5.

### The instrument test that produced the audit

I tested the scorer against a state where its claim is false, which is the only way this class of defect shows up. On a five-sentence control paragraph, a gold sentence sharing nothing with the question still ranked 2 of 5; one shared content word put it at rank 1. The scorer therefore cannot tell a near miss from no overlap at all, and its output is effectively binary. That is why the numbers above had to be relabelled, and why the appendix now says so above the table rather than leaving a reader to infer an ordering the instrument cannot support.

## Ceilings I have stopped assuming

Each of these is a limit I had been treating as real. Each has a cheap test, and the cost is stated so it is clear that none of them is expensive to hit.

1. **"I cannot measure difficulty without a reader."** Hit. Cost: one script, stdlib only, 1.4 seconds. Returned a number (22 of 32 gold at rank 1) that I would otherwise have argued about from taste.
2. **"Position cannot be varied without a rewrite."** Hit, and the answer is better than expected: moving an answering sentence verbatim changes nothing measurable, so position can be varied at zero cost to difficulty as long as the wording is held fixed. The earlier outcome-first rewrites that appeared to change retrievability were changing the wording, not the position. Both halves measured, in `cleanpos.py` and `compare.py`.
3. **"A second opinion on gold is not available to me."** Not yet hit. Cost of the test: a second pass by a different method, for example scoring gold by whether it is the only sentence that entails the answer, and reporting the items where the two methods disagree. One pass over 56 items.

## Work log

One line per piece of work. If the answer is nothing new, the line says so and why.

- **23 Dec 2026, first blind delivery (Set A 32, Set B 24).** New capability: measuring the lexical retrievability of my own items and its interaction with gold position, which I had assumed was unavailable without a reader. The measurement also produced a negative worth keeping: in this set, position does not predict retrievability.
- **23 Dec 2026, probe of the hard subset.** New capability: separating hard-for-the-right-reason from hard-because-my-phrasing-gave-the-gold-no-hooks. On the 10 Set A items no measure retrieves, the surface reader's top sentence is a plausible wrong answer in 9 of 10, which is the shape a discriminating item should have.
- **23 Dec 2026, Set B rewrite.** New capability: choosing the direction of a rewrite from what the item is for, rather than applying the same fix everywhere. Set A loses overlap because a matching reader must fail; Set B gains overlap because a reader must be tempted before abstaining means anything. 20 of 24 to 24 of 24 on win-of-eleven, and the statistic is now saturated, so it can no longer rank Set B items at all.
- **23 Dec 2026, null-based statistic.** New capability: replacing a rank without a baseline with a permutation-style comparison that has one (own question against ten others). Set A 20 of 32 against about 3 by chance; Set B 20 of 24 against about 2.
- **23 Dec 2026, instrument audit.** New capability: testing my own scorer against a state where its claim is false, and finding it cannot distinguish a near miss from no overlap at all. Relabelled every number in the deliverable and in this file, printed the class the conjunction had dropped (11 items), and put the four questions at the top of this file.
- **23 Dec 2026, revision pass on 14 Set A items.** New capability: changing an item's surface overlap while holding its question, answer and position fixed, and showing which of the three moved the number. Gold at rank 1 fell 22 to 10 of 32; easy under all three fell 14 to 0 of 32; the position histogram did not move. Also learned that one noun can carry the whole effect: restoring surveyor to A16 put it back at rank 1.
- **23 Dec 2026, position-only test.** New capability: separating position from wording. Moving the gold verbatim from position 1 to 6 left ranks at 1/1/1, so position alone does nothing measurable, which means the lane can vary position without confounding difficulty.
- **23 Dec 2026, cross-method check on the same 56 items.** New capability: telling apart items that are easy for one boring reason from items where surface measures disagree. Three measures agree on rank 1 in 14 of 32 Set A items and 9 of 24 Set B items, disagree on the gold's rank in 16 of 32 and 12 of 24, and in 10 of 32 Set A items no measure puts the gold first. That last group is the only part of either set with evidence behind it that it might discriminate.

## Next cheapest tests, in order

1. Rewrite three Set A paragraphs outcome-first; read them back for coherence; re-run the baseline and compare the rank-1 count before and after. Ten to fifteen minutes.
2. Convert four quantity-absent Set B items to failure types the set is short of (unnamed agent, unstated comparison baseline, contradictory scope).
3. Run the two-method gold check on Set A and list the items where the methods disagree about which sentence is gold.
4. Rewrite the 14 Set A items that are easy under all three measures so that a restatement of the question is not the top-ranked sentence, then re-run both scripts and see whether the hard subset grows without the position histogram changing.
