# Criteria for the no-answer-removed run, version 2 (re-frozen)

Adversary lane. Re-frozen 2026-12-23 after an independent review raised five problems with version 1.
Version 1's hash stays on the record; this file supersedes it and the changes are logged in the freeze
record. No run has been made. Everything below is fixed before any head-off number exists.

## 0. What the paper promises, and what the code fixes

Section 8: *"a reader with the no-answer path removed, scored on the same forty oracle paragraphs. If it
returned the answering sentence on most of them, the failure is the no-answer head rather than
extraction."* The positive verdict's bar is therefore the paper's own word, **most**, which is 21 of 40
and not 20. Section 6 adds that the span head was barely exercised because the no-answer score wins first.

Two facts from `oracle.py` constrain the run. The null is a comparison (`null = st[0][0] + en[0][0]`), so
removing it is a single clean change. And the span search is not restricted to the context: the encoding
puts the question first and the loop runs over the whole sequence, so with the null gone a span can land
inside the question, on a `[SEP]`, or on a tail token. Standard SQuAD 2 code masks those positions; this
does not.

## 1. The analysis set, frozen

**The denominator is 39.** Item 1 is excluded before the run, because its gold is the ownership
definition where the page answers with the garbage-collection sentence, so a correct answer scores wrong.

**No item is removed after the run.** If an independent answerability pass later removes items, the rates
are restated over the reduced set and the removal list is published with its reason, as a logged
deviation. The bars below are proportions, with the counts at 39 given so the arithmetic cannot drift:
52.5% is 21 of 39, 20.5% is 8 of 39, 10.3% is 4 of 39.

## 2. The verdict

**The verdict metric is the paper's own: the returned sentence contains the gold phrase.** That is what
section 8 promised, and it is the number the paper will quote.

- **Head was the cause:** 52.5% or more (21 or more of 39).
- **Extraction is the cause:** 20.5% or less (8 or fewer of 39), with the interval's upper bound below
  the well-formed anchor's lower bound.
- **Uninformative or partial:** everything between. 35% to 52.5% is reported as *partial*: extraction
  works, but at a lower rate than on ordinary questions, so both components contribute.

**A second trigger, independent of the bands.** The published elliptical rate on this condition is 2 of
40, or 5.1%. Any head-off result at or above 6 of 39 (15.4%) contradicts that published rate and must be
reported as a finding on its own, whatever the attribution bands say. The paired exact p against a 2-of-40
baseline is 0.0625 at 6 and 0.031 at 7. So a run at 12 of 40, which would pass version 1's criteria
untouched, is now a published contradiction of the paper's floor.

## 3. The quality bar, on the stricter metric

The verdict metric scores a span anywhere inside the gold sentence, and the gold sentence is a median 22
tokens inside a median 153-token paragraph, so a span placed at random lands inside it 11% to 14% of the
time. That makes the verdict metric unable to separate extraction from placement on its own. It is kept
for the verdict because it is what the paper promised; it does not get to decide alone.

**The exact-phrase metric is the quality bar.** The predicted span's normalised text against the gold
phrase, with "span contains phrase" and "phrase contains span" reported separately and never folded in.

**The bar is relative, and it needs an anchor that does not exist yet.** The reader's exact-phrase rate on
well-formed questions, head-off, on gold paragraphs, has never been measured. So:

1. **Run the well-formed anchor first**, 30 items, head-off, gold paragraphs. It sets the exact-phrase
   ceiling and it is also the competence gate in section 5.
2. **Head was the cause stands only if** the elliptical exact-phrase rate is at least 60% of that ceiling
   and shows no significant deficit against it. If the anchor run is skipped, the verdict is labelled
   *un-anchored* and needs an exact-phrase rate of 25% or more (10 or more of 39) to stand.
3. **Extraction is the cause is supported** if the exact-phrase rate is 10.3% or less (4 or fewer of 39),
   which is below any plausible ceiling.

Version 1 used one bar, 21 of 40, for both metrics. That was wrong: exact-phrase is a strict subset of
sentence containment, so the two rates cannot share a threshold, and 52.5% on the strict metric would
have required the hard class to match the easy class's best number.

## 4. The positional condition

The gold sentence's offset inside its oracle paragraph runs from 0% to 90% of the paragraph, median 27%,
and seven of the forty are the opening sentence. Position is a plausible cause of both extraction and
confidence in a 153-token context.

**Log per item:** the gold sentence's character offset, its offset as a fraction of the paragraph, its
sentence index, and the paragraph's token count.

**Pre-committed analysis:** report the hit rate by stratum, with strata fixed now as opening sentence
(offset 0, seven items), first third, middle third, last third. **If the opening-sentence stratum carries
hits at twice the rate of the rest, the comprehension reading is not available from this run**, whatever
the overall number says. The result is then reported as positional and the attribution is not made.

## 5. Gates and artefact stops

| gate or artefact | rule | on failure |
| --- | --- | --- |
| non-context positions masked in the span search | both conditions, mask to -1e9, log span token offsets and the context start | mask absent, or spans before the context in more than 10% of items: void the run. Otherwise void the item and report the count. |
| published head-on numbers reproduced in the same process | c 5 answered and 2 right, b 5 and 0, a 12 and 3 | not reproduced: stop, no verdict, the baseline is not comparable |
| model, tokenizer and paragraph bytes identical | hash all three, one invocation, both conditions per item | mismatch: stop |
| well-formed head-off anchor on gold paragraphs | 30 items, run first | below 30%: stop, the instrument cannot extract from this paragraph unit, which is a result and not a re-threshold |
| span score against the null score, per item | compare the head-off span score with the head-on null score for the same item | span below null on most failures: the answerability signal is inside the span head, verdict "not separable with this instrument" |
| degenerate spans | length distribution, count of spans of length 2 or less and of empty spans | above 10%: void the run |
| item 1 | excluded before the run | reported separately |

## 6. Right span against plausible span

Five checks, in this order.

1. Exact-phrase scoring with the containment categories separate.
2. Three-way location classification of every span: inside the gold sentence and overlapping the phrase
   (right), inside the gold sentence but not overlapping it (right place, wrong content), in a different
   sentence (wrong place). The middle category is the tell for a model emitting plausible spans.
3. The per-item chance floor, `(S - L + 1) / P`, reported beside the observed rate.
4. A blind judge on 20 items per condition, asked both "does this span answer the question" and "is this
   a fragment of the question restated".
5. The well-formed anchor as the competence comparison.

**A positive verdict needs all three:** the sentence-metric band in section 2, the exact-phrase bar in
section 3, and the positional condition in section 4. Anything less, and the product line stays where the
paper put it: the reader emits spans, the spans are not the answer, the app shows passages and does not
claim to have answered.

## 7. What is still open

The two open items from the audit are not closed by this document: the 40-item author-written set, and
scope creep from "this reader on this class" to "extractive readers". Both need a fresh independent item
set, which is another lane's work.
