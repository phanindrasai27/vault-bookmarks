# Criteria for the explicit-question control, written before any run

Adversary lane. 2026-12-23. No experiment was run for this document and no result was looked for
beyond what is already published in `docs/paper/elliptical-questions.md` and committed in `docs/eval/`.

Read for this: `docs/paper/elliptical-questions.md`, `docs/eval/paraphrase.json` (the 40 elliptical
items), `docs/eval/oracle.py` (the exact reader, decision rule and scorer), `docs/eval/natural.json`.

Nothing below should be edited after the numbers arrive. If a number forces a change, the change is
recorded as a deviation with the number that forced it, not folded back in.

---

## 0. Three corrections to the claim as briefed, before criteria are set on it

**(a) "answers zero of forty" with its own retrieval is not a reader measurement.** All three arms
return the answering sentence 0 times in 40, but the class was built so that lexical retrieval cannot
find it: BM25 puts the gold passage on top for 1 of 40. The zero is created by the construction, not
observed from the reader. Nothing about the reader follows from it.

**(b) "still fails when handed the exact paragraph" is 2 of 40 and 0 of 40, not zero of forty.** On the
oracle paragraph the arms answer 12 (a), 5 (b) and 5 (c) of 40, are right 3, 0 and 2, and abstain 28,
35 and 35. Arm a is a static-embedding sentence picker, not a reader. The reader arms are b and c.

**(c) A null result here confirms what the paper already says.** Section 6 already names the no-answer
head as the failing component and says the report does not separate head from span; section 8 already
names the falsifying experiment. So the control has upside only in one direction: recovery would be new,
non-recovery would be a restatement. That asymmetry should be priced in before running, and a null
should not be written up as a finding.

**(d) The proposed inference rule is a false dichotomy.** "Recovers, so the question form was the cause;
does not recover, so the failure is the reader" holds in neither direction. Recovery attributes to the
form only if the explicit set does not also restore lexical overlap with the answer sentence, which on
this battery it does (section 2.1). Non-recovery does not attribute to the reader, because the reader
may be refusing on its no-answer head rather than failing to extract, and because a null at n=40 bounds
an effect size rather than establishing a cause. The criteria below are written to make each of those
two separations explicit instead of assumed.

---

## 1. Falsification criteria

### 1.1 The test

- **Unit:** the item pair. n = 40 minus the exclusions declared in 1.3. The estimand is the within-item
  effect of explicitation, not a difference between two question populations.
- **Condition:** the oracle paragraph, meaning the passage that contains the gold phrase, byte-identical
  within a pair and verified by hash. Retrieval is out of the picture for both arms of the comparison.
- **Primary metric:** the paper's own scorer. The returned sentence contains the gold phrase, flat-string
  containment. Span-exact (the predicted span equals the gold phrase) is reported as secondary.
- **Primary arm:** c. Arms b and c gate on the same no-answer score over the same chunk, which the paper
  says, so they can differ in right/wrong but never in whether they answer. They are one test, not two.
  Arm a is descriptive only and does not enter the decision.
- **Statistic:** paired exact McNemar, one-sided in the recovery direction, on end-to-end correctness.
  Wilson 95% intervals on each rate. Both conditions report answered, right, wrong and abstained, plus
  accuracy conditional on answering.
- **Frozen decision rule:** the model's own null comparison (best span score against the null score at
  position 0). No per-set threshold, no tuning, no re-run with a different rule.

### 1.2 The bands, pre-committed

Measured baselines that the bands are anchored to, from the existing paper:

| quantity | value | 95% interval |
| --- | --- | --- |
| elliptical, oracle paragraph, arm c | 2/40 = 5.0% | 1.4% to 16.5% |
| elliptical, oracle paragraph, arm b | 0/40 = 0% | 0% to 8.8% |
| this reader, well-formed questions, same chunk, arm c | 16/30 = 53.3% | 36.1% to 69.8% |
| this reader, well-formed questions, same chunk, arm b | 15/30 = 50.0% | 33.2% to 66.8% |

**Band 1, the question form was the cause.** Explicit set at **18 or more of 40 (45%)**, Wilson lower
bound **at or above 30%**, paired one-sided exact **p < 0.001**.
Reasoning: the anchor is the reader's own well-formed rate on the same chunks, 50% to 53% with an
interval floor near 33%. Recovery has to land at the bottom of that band or above, with an interval that
excludes the trivial region. A point estimate sitting on the interval floor of normal performance is not
recovery, it is the worst ordinary day.

**Band 2, partial.** **13 to 17 of 40 (32.5% to 42.5%)** with paired one-sided **p < 0.01**. This
licenses only "explicitation closes part of the gap and leaves part of it", published as a joint
finding, with the interval stated, and replicated at n >= 120 before any sentence attributes the
failure to the question form.

**Band 3, reader-bound.** **7 or fewer of 40 (17.5%)** with Wilson upper bound **below 33%**, meaning
the explicit set's interval sits entirely below the reader's own well-formed floor.
Warning that belongs in the criteria, not in the discussion: this band contains results that are
statistically significant. Five discordant pairs in the recovery direction is p = 0.03. A 5-of-40
recovery is real, detectable, and 12.5%, which is a quarter of what this reader does on ordinary
questions. Significance is necessary and never sufficient; the bands are effect sizes.

**Band 4, uninformative.** **8 to 12 of 40 (20% to 30%)**, or any hard stop in 1.3. This is the zone
where the interval at n=40 spans both "trivial" and "substantial": the 95% interval on 10/40 is 24% to
61%. The undecidable middle is 25 points wide at n=40 and 13 points wide at n=120, which is why the
pool should be built at 60 to 80 pairs before anything runs rather than after a middling number appears.

If a different bar is preferred, it must be one of these two and it must be declared before the run:
45% (Band 1 as written) or 32.5% (weakest defensible, partial attribution only). There is no third
option available later.

### 1.3 Hard stops that override the bands

Any one of these makes the run uninformative regardless of the accuracy number:

1. **Leakage.** More than 10 of 40 explicit items contain the gold phrase, or any three-word run of the
   gold sentence. The manipulation is degenerate and the comparison is a cloze test.
2. **Overlap not matched.** Median shipped-metric coverage of the explicit set at or above 0.87 (the
   elliptical median is 0.67), or BM25 top-1 retrieving the gold passage for more than 25% of explicit
   items (elliptical: 1 of 40). The sets then differ on the dimension the class was selected on.
3. **Pair validity.** More than 5 of 40 pairs ask a different fact after explicitation.
4. **Abstention.** Arm c abstains on more than 20 of 40 explicit items. The span head was not exercised
   and the result speaks only to the no-answer head.
5. **Analysis n below 24** after exclusions. At 10/24 the interval is 24% to 61%; nothing is decidable.

### 1.4 What each outcome licenses in writing

- **Band 1:** "on this battery, making the questions explicit returned the reader to its ordinary
  operating level, so the failure is a property of the question form." Scoped to this battery, this
  reader, this corpus.
- **Band 2:** "explicitation recovers part of the gap and leaves part of it." Not an attribution.
- **Band 3:** "the reader's refusal, not the question form, binds on this class." This is what section 6
  already says, so it is a confirmation. It is not a new finding and should not be headlined as one.
- **Band 4:** no claim.

### 1.5 What this design cannot decide, whatever it returns

The effect of ellipsis in general. It estimates a within-item effect on 40 items selected for zero
lexical overlap with their answer sentence, written by the system's author after he had seen ten
results. It says nothing about a larger reader, another corpus, or ellipsis in questions that were not
built this way.

---

## 2. Design flaws visible now

### 2.1 The main one: on this battery, "explicit" and "lexically overlapping" are the same manipulation

The class is defined as sharing no content word with the answering sentence. `paraphrase.json` records
`content_word_overlap: []` for all 40, and I checked it: the question and the gold sentence share 0
content words for every item, by construction.

To make such a question explicit you must name what the referring expressions point at. The things they
point at are the words the class was built to exclude. Measured on the bank: gold sentences have a median
of 9 content words, and a median of 5.5 of those (mean 6.1) sit outside the gold phrase, in the sentence
frame. That frame is exactly what an explicit version has to supply. So the manipulation moves each item
from 0 of 9 to roughly 6 of 9 content-word overlap with its answer sentence. The independent variable is
six words of the answer sentence.

What that looks like, taken from the bank:

| item | elliptical | a natural explicit rewrite | gold sentence |
| --- | --- | --- | --- |
| 19 | is a thing allowed two masters | how many owners can a value have at a time | There can only be one owner at a time. |
| 31 | how do I keep my spirits from sagging | how do you husband your morale | Husband your morale. |
| 37 | how should I sharpen my judgement of quality | how do you cultivate your taste in the work done in your field | Consciously cultivate your taste in the work done in your field. |
| 14 | how deep do the containers go | does he use nested sub-folders | I do not use nested sub-folders. |
| 40 | why is a profession unknowable until you do it | why can't you tell what most kinds of work are like | you can't tell what most kinds of work are like except by doing them. |

In each of those the explicit question is the gold sentence with one slot removed. By my reading of the
40, which is a desk check by one reader and not a measurement, roughly 28 to 30 cannot be made explicit
without reproducing at least half of the gold sentence's content words, and at least 15 would contain
the gold phrase verbatim. The experimenter should do this count formally before running, and publish it.

Consequence: recovery on such a set does not distinguish "the question form" from "lexical overlap with
the answer sentence". Lexical overlap is the whole subject of the paper's sections 3 and 9. The control
would re-measure the gate under a new name, and the finding would be wrong in a way that is hard to
retract because the number would look large and clean.

What would fix it: a third arm of **explicit but disjoint** items, explicit versions whose overlap with
the gold sentence stays at the elliptical level, built from the passage's vocabulary that is not in the
answer sentence (headings, titles, neighbouring sentences) or from words outside the passage. My reading
of the bank says only about 9 items have a frame of two content words or fewer, so at most 9 to 12 pairs
can be built this way here. That is underpowered against the bands in 1.2.

Which leads to the conclusion the experimenter should hear before starting: **this battery probably
cannot answer the question.** The question needs a fresh item set in which "elliptical" is defined by
referential dependence, a referring expression whose antecedent is in the passage, rather than by zero
lexical overlap. Then the explicit counterpart can be written without importing the answer sentence's
words, and the manipulation is form-only. The paper's section 8 already asks for a fresh independent
set for a different reason. This is a second, stronger reason.

### 2.2 Answer leakage

Explicit rewriting can put the answer in the question, as the table above shows. Rules before the run:
an automatic check for the gold phrase and for any three-word run of the gold sentence, plus one
independent rater blind to results, plus a pair-validity check that the explicit version asks the same
fact. Exclusions declared before the run, not after. Budget for them: author 60 to 80 pairs so that 40
survive.

### 2.3 Length and vocabulary

Elliptical questions are a median of 4 content words. Their gold sentences are a median of 9. A faithful
explicit version lands near 7 to 9, so the explicit set will be about twice as long on the axis the
reader is most sensitive to, and the reader is a SQuAD 2.0 model trained on short, ordinary questions.
Long and heavily restated questions are out of distribution in the opposite direction, which can cost
accuracy for reasons that have nothing to do with ellipsis. Constrain authoring: at most 1.5 times the
elliptical token count and at most 8 content words. Report the distributions. Analyse a length-matched
subset as a robustness check.

### 2.4 How the elliptical set was selected makes the comparison unfair by construction

It was written by the person who built the system, expanded from 10 to 40 after he had seen the first ten
results, and every item was required to share no content word with its answer sentence. It is the
hardest tail, chosen on a property correlated with failure. A matched set built by minimally editing
those items inherits the tail: it compares 40 items chosen to be maximally distant from their answer
sentences against their explicitation, not elliptical questions against explicit ones. Separately, the
writer of the explicit set cannot be blind, because the elliptical failures are already published in the
paper. So any result from this battery is post hoc by construction and needs a fresh independent set
before publication.

### 2.5 Sample size, and what n=40 can and cannot see

- The 95% interval on a 25% estimate at n=40 is 14% to 40%, 26 points wide.
- The smallest statistically detectable recovery against a clean baseline is 5 items, p = 0.03, which is
  12.5%. Detectable and trivial at the same time.
- To separate a 20% rate from a 40% rate needs about 120 to 150 pairs.
- If the truth were 30%, n=40 would reach Band 1 about 12% of the time. If the truth were 10%, n=40
  would reach Band 3 about 79% of the time.

So n=40 is a go/no-go instrument for a large effect and nothing else. The most likely truth sits in the
undecidable middle, which is why Band 2 exists as a separate outcome rather than being folded into
either verdict.

### 2.6 What the refusal behaviour does to a zero-of-forty number

The reader abstains unless its best span score beats the null score. On the oracle paragraphs it abstained
35 of 40 and answered 5. The answering rate is therefore the first ceiling: no recovery can appear
unless the null head changes its mind, and any rise in correctness at this baseline is mechanically a
rise in answering. Report the four counts separately and report accuracy conditional on answering, or a
change in the head will be read as a change in extraction.

Also, for a product, a wrong sentence is worse than a refusal. A run that trades 20 refusals for 20 wrong
sentences is a regression even if the accuracy number rises. Require that the increase in right answers
exceed the increase in wrong answers before any result is called recovery.

### 2.7 The metric is generous and one gold is broken

Scoring is gold-phrase containment in the returned sentence, and arm c returns the whole sentence that
contains its predicted span. A wrong span inside the right sentence scores right. Keep the metric for
comparability, log the span, and report span-exact as secondary. Item 1's gold is a known grading
artifact, the ownership definition standing in for the garbage-collection sentence, so a correct answer
is scored wrong. Exclude it now, before the run, and report it separately. Add a blind human correctness
judgment on 20 items per condition and report agreement with the automatic scorer.

### 2.8 Arms b and c are one reader, not two tests

Both refuse on the same no-answer score over the same chunk. Their answering rates will move together by
construction. Treating a b/c agreement as replication is pseudo-replication. One primary test, on c.

### 2.9 The reader is deterministic

There is no run-to-run noise to average away. Every interval here is item sampling. Do not report
repeated runs as evidence of stability.

---

## 3. Alternative explanations, and the cheapest way to exclude each

| # | explanation | how it fakes a recovery | cheapest exclusion | cost |
| --- | --- | --- | --- | --- |
| 1 | lexical overlap and retrievability restored | explicit questions carry the answer sentence's words, so the gate and the retriever cross over | compute shipped coverage and BM25 top-1 for both sets offline, before any reader run | minutes, no reader |
| 2 | answer leakage | the explicit question contains the answer or its frame | n-gram check plus one blind rater, exclusions declared pre-run | about an hour of one person |
| 3 | the reader is weak at everything, so no recovery was possible | a low ceiling looks like a reader verdict | run the 30 well-formed items on their gold paragraphs, which has never been done; the existing 50% figure is on BM25-top paragraphs | 30 forward passes |
| 4 | the null head is miscalibrated on elliptical phrasing, not unable to extract | the decision flips while the span is unchanged | log span, span score, null score and margin per item for both sets, then plot accuracy against threshold offline | zero extra runs, this is the free one |
| 5 | the binding constraint is refusal, not extraction | abstention hides the span head | force-span variant, argmax span regardless of the null, both sets | 80 forward passes |
| 6 | adversarial tail and author selection | the item set was chosen to fail | fresh elliptical set, n = 20 to 40, written by someone else, blind to coverage and results, same control | authoring time only |
| 7 | the class is vagueness rather than ellipsis | making a vague question specific fixes vagueness, not ellipsis | one rater classifies the 40 as ellipsis with a recoverable antecedent, vague, or needing outside knowledge; analyse the ellipsis-only subset | about an hour |
| 8 | gold artifacts | item 1 marks a correct answer wrong, and containment is brittle | exclude item 1 pre-run, blind sample scoring | about an hour |
| 9 | length and register out of distribution | long restated questions hurt a SQuAD-trained reader | authoring constraint plus a length-matched subset analysis | free |
| 10 | corpus specificity | three documents, one owner | not excludable cheaply; scope the claim and do not generalise | n/a |

Explanation 4 is the one to insist on. It costs nothing, both runs already compute the margin, and it is
the difference between "the question form changes what the reader understands" and "the question form
changes where the null head's operating point falls". Those are different findings and only one of them
is about comprehension.

---

## 4. The minimum viable version, in order

1. **Desk checks, before any model runs.** Leakage count, overlap and BM25 comparison of the two sets,
   pair validity, and the ellipsis-versus-vagueness classification. If leakage exceeds 10 of 40, or the
   overlap is not matched, do not run the reader. That outcome is itself the finding: on this battery the
   control cannot be built, because the ellipsis carries the answer.
2. **Establish the ceiling.** 30 well-formed items on their gold paragraphs, arm c. The anchor the whole
   claim needs and does not have. The existing 50% to 53% is on BM25-top paragraphs, not gold ones.
3. **Build the pool at 60 to 80 pairs**, second writer, length constraint, exclusions declared.
4. **Run the 2x2:** elliptical and explicit, head on and head off, oracle paragraph, arms b and c, with
   the per-item log from explanation 4.
5. **Score blind, then apply section 1 unchanged.**

If step 1 fails, the recommendation is not to run the reader at all and to rebuild the item set with
referential dependence as the definition of elliptical. That costs writing time and saves a published
number that would have to be withdrawn.

---

## 5. What would make me withdraw these criteria

- If the formal leakage check shows the explicit set can be built at matched overlap, say 30 or more of
  40 pairs at the elliptical overlap level, the circularity objection in 2.1 is answered and the bands
  stand as written.
- If the well-formed gold-paragraph ceiling comes back far below 50%, the 45% bar is wrong and must be
  re-anchored to that measurement. That re-anchoring has to happen before the explicit numbers are seen,
  or the bar is a fit.
- If an independent rater finds more than 10 of the 40 are vagueness rather than ellipsis, the class is
  not the class the claim names, and the criteria should be rebuilt on the ellipsis-only subset.
