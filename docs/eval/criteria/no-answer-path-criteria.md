# Falsification criteria for the no-answer-removed run, written before any number exists

Adversary lane. 2026-12-23. Supersedes the explicit-question criteria in
`elliptical-control-criteria.md`, which are dead with that experiment. No run was made for this
document. Everything below comes from `docs/paper/elliptical-questions.md` sections 6 and 8, from
`docs/eval/oracle.py` (the exact reader, decision rule and scorer), and from a desk computation over
`docs/eval/paraphrase.json` and `docs/eval/pages/`.

## 0. What the paper already promises, and the two facts the code fixes

Section 8: *"a reader with the no-answer path removed, scored on the same forty oracle paragraphs. If it
returned the answering sentence on most of them, the failure is the no-answer head rather than
extraction."* So the bar for a positive verdict is the paper's own word, **most**, which is 21 of 40 and
not 20. Section 6 adds that the span head was barely exercised because the no-answer score wins first.

Two facts from `oracle.py` constrain the run before it starts.

**The null is a comparison, not a separate output.** `best` is the argmax span; `null = st[0][0] +
en[0][0]`; the reader returns the span only if `best > null`, else it abstains. Removing the path is
deleting one comparison, which is a clean single change, and that is good news for the design.

**The span search is not restricted to the context.** `enc = tok(q, chunk, ...)` puts the question first,
and the loop runs `for i in range(n)` over the whole encoding, so a predicted span can sit inside the
question, on a `[SEP]`, or on a trailing token. Standard SQuAD 2 code masks non-context positions to
-1e9; this does not. With the head on, the null hides it. With the head off, it is exposed, and it biases
the run toward the wrong verdict.

## 1. The criteria

### 1.1 What is being measured

- **Condition:** the forty oracle paragraphs, the passage containing the gold phrase, byte-identical to
  the head-on run and verified by hash. Retrieval is out of the picture in both conditions.
- **The change:** exactly one. The null comparison is removed and the argmax span is always returned.
  Nothing else changes: same model file (hash it), same tokenizer, same question string, same
  `max_length`, same 30-token span window, same decode, same process, both conditions computed per item
  in one invocation.
- **Primary metric: span level.** The predicted span's text, normalised, against the gold phrase:
  exact match, span contains the phrase, phrase contains the span, all three reported separately.
  Sentence level, the paper's own scorer, is reported alongside but does not decide anything, for the
  reason in section 3.
- **Answered rate is not evidence.** With the head off, every item returns a span, so 100% answering is
  guaranteed by the change. Only correctness discriminates.
- **Baseline:** head-on, the same reader on the same paragraphs returns the answering sentence 2 of 40
  for arm c (5.0%, 95% interval 1.4% to 16.5%) and 0 of 40 for arm b. That is the number the head-off
  run is compared against.
- **Anchor:** the reader's own conditional accuracy on well-formed questions with the same chunk is
  16 of 23 (69.6%, interval 49% to 84%) for c and 15 of 23 (65.2%) for b. That is the level at which
  this reader extracts when it is not refusing.

### 1.2 The bands

**Band 1, the answerability head was the cause.** Span-level extraction on **21 or more of 40 (52.5%)**,
interval lower bound **at or above 35%**, and the paired change from 2 of 40 significant at p < 0.001.
Reasoning: 21 of 40 is the paper's own "most", and it is the floor of the reader's ordinary band, whose
interval bottom is 49% for conditional accuracy and 33% to 36% for end-to-end. 21 of 40 has an interval
of 37.5% to 67.1%, which overlaps that band. If a reader that cannot refuse extracts the answering span
at the rate it normally extracts, the refusal decision was the only thing in the way.

**Band 2, extraction is the cause.** Span-level extraction on **8 or fewer of 40 (20%)**, interval upper
bound **below 35%**. Reasoning: 8 of 40 has an interval of 10.5% to 34.8%, which sits entirely below the
ordinary band's floor. A reader forced to answer that produces the answering span at a fifth of items or
less, when the same reader produces it at two thirds on ordinary questions, is not extracting.

**Band 3, uninformative at forty items.** **9 to 20 of 40 (22.5% to 50%)**, or any artefact stop in
section 2. The interval on 14 of 40 is 22% to 42%, which straddles both verdicts. Inside that band,
**14 to 20 of 40 (35% to 50%)** should be reported as *partial*: extraction works, but at half to
three-quarters of ordinary rates, and the finding is "both components contribute", not either verdict.
At n=40 the undecidable zone is twelve items wide; at n=120 the same interval logic puts the edges at
31 of 120 (25.8%) and 53 of 120 (44.2%). If the result lands in Band 3, expand before any product
decision rather than publishing a verdict from forty items.

**If the experimenter scores only the sentence-level metric the paper promises, Band 2 moves to 12 or
fewer of 40 (30%).** That metric has a chance floor of about 13% (section 3), so 13 of 40 and 8 of 40
are not distinguishable by it. The span-level numbers above are the ones that decide.

## 2. What would make the result an artefact, and the cheapest check for each

| artefact | how it produces a false verdict | cheapest check | cost |
| --- | --- | --- | --- |
| a span from the wrong place scored correct by containment | the scorer asks whether the returned sentence contains the gold phrase; the gold sentence is a median 22 tokens inside a median 153-token paragraph, so a span dropped anywhere in it scores right | score the span, not the sentence; classify every span by location (section 3) | free |
| the span search reaches outside the context | with the head off, a span inside the question or on a `[SEP]` decodes to garbage or to a restatement of the question, and counts as a failure | mask non-context positions to -1e9 in both conditions, and log the span's token offsets and the context start; if any span starts before the context, the run is void | two lines |
| the answerability signal is baked into the span head | SQuAD 2 trains the null as a span at position 0, so removing the comparison leaves a span head that has learned to be unconfident on unanswerable input. A forced guess then looks like an extraction failure | for each item compare the head-off span score against the null score the same model gave in the head-on run. If span < null on most failures, the model still prefers "no answer" and the head is not separable from extraction with this instrument | free, both numbers already exist |
| degenerate spans | a model that "knows" there is no answer emits 1-token spans, punctuation, or an empty string | report the span-length distribution and the rate of spans of length 2 or less and of empty spans; above 10% the run measures degenerate behaviour | free |
| format drift between the two runs | any change other than the null comparison, including a re-export or a different max_length, moves the span head | reproduce the published head-on numbers in the same process first: c 5 answered and 2 right, b 5 answered and 0 right, a 12 answered and 3 right. If they do not reproduce, stop | one run |
| the paragraphs were never solvable by this reader | a low head-off rate on elliptical items means nothing if the reader cannot extract from a 700-character paragraph at all | run the 30 well-formed items head-off on their gold paragraphs. This number has never been produced: the published 50% to 53% is on BM25-top paragraphs, not gold ones. If it comes back below 30%, stop and report "the instrument cannot extract from this paragraph unit", not "extraction is the cause" | 30 forward passes |
| the broken gold | item 1's gold is the ownership definition where the page answers with the garbage-collection sentence, so a correct answer scores wrong | exclude item 1 from the primary count before the run and report it separately | free |
| cross-set comparison is not matched | the well-formed anchor is a different item set on the same three pages, so the anchor is not a control | report the anchor per document (rust, vault, work), since both classes draw on the same three pages | free |

The span-versus-null check is the one to insist on. It costs nothing, both numbers are computed anyway,
and it is the difference between "the head refused and extraction was there" and "the span head also
believes there is no answer, so the two components are not separable with this model". Only the first of
those supports a product decision.

## 3. "It extracts the right span" against "it emits a plausible span somewhere"

An overlap or containment score cannot settle this, and the current scorer makes it worse: arm c returns
the whole sentence that contains its span, so any span inside the gold sentence scores as a correct
answer. Measured on this paragraph unit, a span placed at random inside the paragraph lands inside the
gold sentence **11% to 14% of the time** (median 13%, computed per item from token geometry,
`(S - L + 1) / P`, with gold sentences a median 22 tokens inside paragraphs a median 153 tokens). So a
sentence-level rate of 13 of 40 is chance, not extraction.

The check that separates them, in this order:

1. **Span-level scoring.** Exact match of the normalised span text to the gold phrase; then "span
   contains the phrase" and "phrase contains the span" as separate categories. A reader that emits a
   plausible chunk will produce long spans that swallow the phrase, which is why the containment
   categories cannot be folded into the exact one.
2. **Location classification of every span.** Inside the gold sentence and overlapping the gold phrase
   (right). Inside the gold sentence but not overlapping the phrase (right place, wrong content). Inside
   a different sentence of the same paragraph (wrong place). Report all three rates. The middle category
   is the tell: a model emitting a plausible span somewhere will show a large middle category, and a
   model extracting will not.
3. **The chance floor per item**, as above, reported next to the observed rate. For the exact-match
   metric the chance floor is effectively zero, since reproducing a nine-content-word phrase by
   placement does not happen. That asymmetry is the reason exact match decides and containment does not.
4. **A blind judge on 20 items per condition**, asked two separate questions: does this span answer the
   question, and is this span a fragment of the question restated. Report agreement with the automatic
   scorer. A reader forced to answer often echoes the question, and only this check catches it.
5. **The well-formed head-off run** as the competence anchor. If the reader cannot produce correct spans
   for ordinary questions on these paragraphs, its elliptical spans carry no information about
   extraction.

**The decision rule that follows.** A positive verdict needs all three: span-exact extraction at 21 or
more of 40, a "right place, wrong content" rate not exceeding the "right span" rate, and the observed
rate clearing the chance floor by more than the interval's width. Anything less, and the honest product
line stays where the paper already put it: the reader emits spans, the spans are not the answer, so the
app shows passages and does not claim to have answered.

## 4. Gates to pass before the head-off number is read

1. Non-context positions masked in the span search, in both conditions.
2. The published head-on numbers reproduced in the same process. If not, stop.
3. Model file, tokenizer and paragraph bytes hashed and identical across conditions.
4. The well-formed head-off ceiling on gold paragraphs run. If below 30%, stop.
5. Item 1 excluded from the primary count.
6. Per-item log committed: question, paragraph hash, context start offset, span text, span token
   offsets, span length, best span score, null score, returned sentence, decision, both metrics.

If gate 1 or 2 fails, the head-off number is not a result and no band applies. If the span-versus-null
check in section 2 comes back with span below null on most failures, the verdict is "not separable with
this instrument", which is a legitimate outcome and a better one than a false attribution in either
direction.
