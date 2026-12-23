# A lexical coverage gate cannot tell a paraphrased question from an ordinary one well enough to gate on

Phanindra Sai Bollarapu

*A measurement, and an engineering report. The question battery is a pilot.*

*Archived at https://doi.org/10.5281/zenodo.25517989. That DOI names the snapshot this text was archived as,
and the repository has moved on since it was cut.*

## The claim

A tool that answers from your own documents has to decide, cheaply and offline, whether a question is
one its corpus can support. The cheap gate is lexical: refuse when the question shares too little of its
vocabulary with the passages it retrieved. This report measures that gate on the metric a shipped version
of it uses, over 174 questions in eight classes.

Two halves of the operating point behave differently, and only one of them is stable.

**The stable half is the elliptical side, and it does not depend on who wrote the natural class at all.**
At a threshold of 0.71 the gate passes 12 of 38 elliptical questions; at 0.67, 20 of 38; at 0.80, 10 of 38.
Any threshold low enough to let answerable questions through passes between a quarter and a half of the
class this pipeline has to refuse, and the only thresholds that refuse the elliptical class also refuse the
answerable ones. That is the sentence a builder should read.

**The unstable half is the cost on answerable questions, and it is what the three natural classes measure.**
On the most representative of them, thirty questions written by a model from the fact alone and never shown
the passage, the gate at 0.71 refuses 18 of 30: three in five. On the five questions typed from memory it
refuses 4 of 5. Only on the twenty-nine written with the page in front of the writer does it refuse 5 of 29, and
that group is the confound made visible rather than the headline, because a question rewritten from an
in-corpus question inherits the words that question took from the page.

So the number is not a property of the gate. Measured as balanced accuracy against the elliptical class it is
0.76 for the page-aware rewrites and 0.54 for the five typed questions, and mean coverage on the fact-alone
group is 0.64 against 0.86 on the rewrites. The movement between designs is larger than any effect they
claim, which is why this report carries three natural groups instead of one number, and why the finding is
the dependence rather than the estimate. The rest of the report is the
evidence for that, the pilot battery that produced it, and one methodological correction to a published
number, Ushno's 41.4%.

The metric cannot see the thing the class was built to test. Coverage is computed over the passages
a card shows; the class is defined by zero content-word overlap with a single answering sentence,
and a passage can carry the question's words without containing that sentence. So the elliptical
class scores a median 0.67, the same as questions written from the fact alone, and twenty of thirty-
eight items sit at or above the in-corpus minimum. A gate on passage coverage is not measuring the
property that makes these questions hard. That no single sufficiency signal suffices is itself now a
general finding: Chen et al. (2026) report the same collapse across six datasets and combine three
signals, which makes what follows a calibration point for one fixed threshold rather than a verdict
on coverage as such.

## 1. Why the cheap gate is worth measuring

A local assistant over a folder of documents fails in two ways: it answers what the documents cannot
support, and it cites the right document while returning the wrong sentence. The first failure is a
gate, and the gate has to run on a phone with no network. Lexical coverage is the obvious candidate:
it is a set intersection, it costs microseconds, and it needs no model.

The intuition behind it is that a question phrased in the corpus's own words is answerable from the
corpus, and a question phrased in the asker's own words is the hard case. The measurement below is
whether that intuition survives contact with a threshold.

## 2. What was measured, and on which metric

**The metric is the shipped one.** The app indexes passages of 700 characters with BM25 (K1 1.2, B 0.75,
a header bonus of 1.5, a highlight bonus of 0.75), keeps the best passage per clip, takes five hits,
shows three, and computes coverage as the share of the question's terms that the three shown passages
carry. Terms are lowercased, stop-worded and lightly stemmed by the app's own tokenizer. A question whose
top score is under the app's 1.2 floor is refused before coverage is consulted at all, and is reported as
refused rather than scored as zero.

**The corpus is three pages**: the ownership chapter of the Rust book, Steph Ango's page on how he uses
Obsidian, and Paul Graham's *How to Do Great Work*, 157 passages in all.

**Two corpus shapes, and the second is the product's.** The app keeps the best passage per clip, so the
number of clips decides what the three shown passages are. With three clips they are one per document and
coverage becomes almost a corpus-level question; with one clip per passage they are a slice of 157, which
is what a vault looks like. Both are reported below, and the claim is about the second. Nothing but the
clip set changes between the two runs: same tokenizer, stop list, stemmer, passage length, BM25 constants,
bonuses, score floor, and the same best-passage-per-clip, five hits, three shown.

That the fragmentation is real is checked by provenance rather than by the coverage numbers: with one clip
per passage, every passage a question shows comes from a single document for 23 of the 30 in-corpus
questions and 15 of the 40 elliptical ones, which cannot happen when the three clips are three documents.
One of those 23 returns only two hits, so "all three" is true of 22; the count is of questions whose shown
passages are all from one document. One consequence
is worth naming: each fragment carries its page's title, line and topics, so all 103 passages of the Graham
essay get the same 1.5 header bonus. That is faithful to the product, where a note's passages share the
note's header, and it is doing real work in these numbers.

**The classes**, 174 questions in all:

| class | n | what it is |
| --- | --- | --- |
| in-corpus | 30 | answerable, and written around a gold phrase from its page |
| natural-rewritten | 29 | answerable, each in-corpus question rewritten the way a person would type it |
| natural-typed | 5 | answerable, typed from memory without the corpus's phrasing in front of the writer |
| natural-fact-alone | 30 | the same thirty facts rewritten by a model given only the fact and the original question, never the passage |
| elliptical | 40 | answerable from its page, but not findable by the pipeline's own retrieval: in the asker's voice, sharing no content word with the answering sentence; this is the class the title calls paraphrased |
| out-of-corpus | 20 | the corpus cannot answer it |
| near-miss | 10 | the topic is in the corpus and the fact is not |
| vocabulary traps | 10 | shares words with the corpus while asking about something else |

The distinction between in-corpus and the two natural classes is the whole point of the sweep, and it is a
defect in the battery that it took a review to notice: every in-corpus item was written around a phrase
from its page, so that class is phrased in the corpus's own words.

Two corrections were tried and only one of them worked. The first was thirty questions rewritten from the
in-corpus ones, in a person's voice, keeping the same fact as the answer; twenty-nine survive an independent
answerability pass. They are natural in word order
and in-corpus in vocabulary, because a question rewritten from an in-corpus question inherits the words
that question took from the page, and since the metric is a vocabulary test the confound came back one
level down. The second is five questions typed from memory without the corpus's phrasing in front of the
writer, and they are the only class in this battery that measures what a person would actually ask. Both
are reported separately throughout. All of them are hand-written by the author, which is the limit that
matters: a second party writing the questions is what this needs, not more questions from the first.

## 3. The result

Coverage on the shipped metric, per class, one clip per passage (the product's shape):

| class | n scored | min | median | max |
| --- | --- | --- | --- | --- |
| in-corpus | 30 | 0.67 | 1.00 | 1.00 |
| natural-rewritten | 29 | 0.50 | 1.00 | 1.00 |
| natural-typed | 5 | 0.33 | 0.67 | 0.71 |
| natural-fact-alone | 30 | 0.25 | 0.67 | 1.00 |
| elliptical | 38 | 0.25 | 0.67 | 1.00 |
| out-of-corpus | 14 | 0.33 | 0.50 | 1.00 |
| near-miss | 10 | 0.50 | 0.75 | 1.00 |
| vocabulary traps | 10 | 0.25 | 0.50 | 0.67 |

Two classes have more items than the table scores: the elliptical class has forty and the out-of-corpus
class has twenty. The missing items are refused by the 1.2 BM25 score floor before coverage is computed
at all, so they are reported as refused rather than scored as zero, and every elliptical figure in this
report is over the thirty-eight that reach the metric. `coverage_sweep.py` prints the count per class:
elliptical 2 of 40, out-of-corpus 6 of 20.

The two natural groups, item by item. Typed from memory: 0.33, 0.40, 0.67, 0.67, 0.71. Rewritten from the
corpus's questions, sorted: 0.50 0.50 0.57 0.57 0.60 0.71 0.75 0.75 0.75 0.80 0.80 0.80 0.80 and sixteen at
1.00. The elliptical class sorted: 0.25
0.33 0.33 0.33 0.33 0.40 0.50 0.50 0.50 0.50 0.50 0.50 0.50 0.50 0.60 0.60 0.60 0.60 0.67 0.67 0.67 0.67
0.67 0.67 0.67 0.67 0.75 0.75 0.80 0.80 0.80 0.83 1.00 1.00 1.00 1.00 1.00 1.00. The in-corpus class:
0.67 0.75 0.83 and then twenty-seven at 1.00. Twenty of the thirty-eight elliptical questions score at or
above the in-corpus minimum.

The in-corpus median stays at 1.00 at passage level, and that is worth naming rather than smoothing: the
class was written around a gold phrase from its page, so the three passages a question retrieves are the
ones that share its words by construction, and fragmentation cannot move it. The class that can move is
the natural one, and it did: 0.33 0.33 0.80 0.86 1.00 with three document-clips against 0.33 0.40 0.67
0.67 0.71 with one clip per passage.

What each threshold lets through, by class:

| threshold | in-corpus | nat-rewritten | nat-typed | nat-fact-alone | elliptical | out-of-corpus | near-miss | traps |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 0.30 | 30/30 | 29/29 | 5/5 | 28/30 | 37/38 | 14/14 | 10/10 | 9/10 |
| 0.50 | 30/30 | 29/29 | 3/5 | 26/30 | 32/38 | 10/14 | 10/10 | 6/10 |
| 0.60 | 30/30 | 25/29 | 3/5 | 19/30 | 24/38 | 5/14 | 8/10 | 3/10 |
| 0.67 | 30/30 | 24/29 | 3/5 | 17/30 | 20/38 | 5/14 | 8/10 | 3/10 |
| 0.71 | 29/30 | 24/29 | 1/5 | 12/30 | 12/38 | 4/14 | 7/10 | 0/10 |
| 0.75 | 29/30 | 23/29 | 0/5 | 10/30 | 12/38 | 4/14 | 6/10 | 0/10 |
| 0.90 | 27/30 | 16/29 | 0/5 | 2/30 | 6/38 | 2/14 | 2/10 | 0/10 |

Coverage is compared at two decimal places, which is the precision the table prints: a coverage of 4/6
prints as 0.67, and a comparison against the float 0.67 would drop it, which is how an earlier version of
this table understated every class in the 0.67 row. Both rows the prose quotes, 0.67 and 0.71, are asserted against literals in
`coverage_sweep.py`, per corpus shape, because a table that disagrees with the sentence beside it is the one
defect this table has already produced.

Balanced accuracy, for the two decisions that matter. Every one of these reads "refused" as the right answer
for an elliptical question, and that is true of this pipeline rather than of the question: the class is
answerable from its page, and BM25 puts the gold passage on top for 1 of 40, so a pipeline built on lexical
retrieval cannot reach it. A reader who takes "refuse" as the right answer for these questions in general
will get the bullets backwards.

- **Rewritten questions pass, elliptical refused.** 0.76 at 0.70: 24 of 29 rewrites let through and 26 of
  38 elliptical refused.
- **Typed questions pass, elliptical refused.** 0.54 at 0.67: 3 of 5 let through and 18 of 38 refused.
- **In-corpus passes, elliptical refused.** 0.87 at 0.83, which lets 0 of 5 typed questions through. It
  separates two classes constructed to sit at opposite ends of the metric, and it is useless for the gate.

Before the expansion, the five typed questions measured a balanced accuracy of 0.68 at a threshold of 0.78 on
the three-clip shape; `coverage_sweep.py` prints that line as "best threshold 0.78 -> balanced accuracy 0.68".
It is not comparable to the rows above, because both the class and the corpus shape were different, and it is
not the other 0.68 in that output, which is the share of elliptical questions refused at a threshold of 0.70
on the product's shape. It is named here because an earlier draft of the claim quoted it in a series with
balanced accuracies and a mean coverage, which was wrong.

An independent answerability pass over the thirty rewrites failed one, and it is worth recording why:
"does any of this cost speed when the program runs" drops the thing it is asking about, so it is vagueness
rather than ellipsis. It was removed rather than reworded, because rewording a question after seeing its
coverage number is how a measurement becomes a fit. Four passes were arguable and are named here so a reader
can judge them: one paraphrases "unknown at compile time" as "until it runs", one uses a ten-year horizon the
page does not, two resolve their referring words against the page, and one's "he" resolves to the author at
the top of the page.

The third group settles what the first two left open. Thirty facts were rewritten by a model given only the
fact and the original question, never the passage, and told nothing about coverage or thresholds. They score
mean 0.64, median 0.67, and 12 of 30 pass 0.71: half of the page-aware rewrites' 24 of 29, and close to the
five typed questions' 1 of 5. So the writer having seen the page is a large part of what made the natural
class look easy, which is the mechanism demonstrated rather than inferred, and the finding stands on the
fact-alone group as well as the typed one. Nothing was adjusted after any of these runs.

The two hand-written natural groups differ because of vocabulary, not word order. A question rewritten from an in-corpus
question inherits that question's words, and those words were chosen from the page in the first place; the
rewrites reuse 11% of their gold phrase's words on average, slightly less than the in-corpus originals at
18%, so it is passage vocabulary rather than copying. The five typed questions had no such inheritance and
score 0.56 on average against the rewrites' 0.86. Pooling them gives a weighted average of two different
difficulties, which is what an earlier version of this section did.

So the gate's failure is not a badly chosen constant. It is that the quantity it computes separates the
cases it has to separate only weakly, and the earlier attempt to fix it by raising the threshold to 0.75
did exactly what this table says it would: it refused 6 of 29 rewrites, 5 of 5 typed questions and 26 of 38
elliptical ones.

## 4. What the product does instead

Two changes, and neither is "the gate is gone".

Coverage is now computed over the three passages the card actually shows, rather than over the whole note
including its title, topics and filename. Before, the gate measured a strictly weaker quantity than the
number its threshold had been derived from, and a note whose filename shared the question's words scored
high while the passage cited said nothing.

The card's caveat is now unconditional. It used to be keyed to a coverage score, which meant it
disappeared on exactly the questions it exists for: twelve of the thirty-eight scored elliptical
questions cleared the 0.75 bar and the card presented them as though it had answered. The other two of
the forty were refused by the 1.2 BM25 score floor before coverage was computed at all, so they count as
refused, not as cleared. A caveat conditional on the signal being measured is not a caveat, and the
conditional branch is gone from the code rather than left dormant.

The gate itself is still there, at a coverage floor of 0.30, and the honest description is that it is
nearly inert: at 0.30 it passes 37 of 38 elliptical questions and 5 of 5 natural ones, and what refuses
anything at all is the 1.2 BM25 score floor in front of it. That matters the day someone raises the
constant, so it is written down rather than removed.

## 5. The pilot battery, and what the arms did

The battery exists to measure the rest of the pipeline, and it is a pilot: three documents, one corpus
owner, questions written by the person who built the system, no second party scoring them. Two things
about it are worth naming before any number:

- **It was expanded after the first run.** Ten items were frozen on 2026-12-21 and run. The class was
  expanded to forty on 2026-12-22 and frozen before any arm was run on the new thirty, but the author had
  seen the first ten results. The expansion is not independent of what it measures.
- **One gold is a grading artifact.** Item 1 asks who decides when memory is freed, and its gold is the
  ownership definition; the page's answer is the garbage-collection sentence. Scoring is gold-phrase
  containment, so a correct answer to item 1 would be marked wrong. The other thirty-nine were each
  checked against their question and against the whole page.

**The arms.** All three were given the same chunk for every question: the paragraph a BM25 retriever
ranks first. Thresholds were fixed before the run.

- **a, the published method.** The design of Ushno (2026), the study this report corrects in section 9:
  120-word chunks, `minishlab/potion-base-8M` static embeddings through model2vec, L2-normalised cosine,
  the most similar sentence in the chunk, and refusal below its published threshold T = 0.40.
- **b, split.** The embedder picks the sentence; a MobileBERT SQuAD 2.0 reader returns only its no-answer
  score, which decides refusal.
- **c, full pipeline.** The reader returns the span, the sentence around it is returned, and its
  no-answer score decides refusal.

The reader is `csarron/mobilebert-uncased-squad-v2`, exported to ONNX and dynamically quantised to int8
at 26.6 MB.

**Well formed questions, n = 30, same chunk:** a 23/30 answered, 17/23 = 73.9% (54-87); b 23/30, 15/23 =
65.2% (45-81); c 23/30, 16/23 = 69.6% (49-84). Refusals over out-of-corpus, near-miss and traps: a
20/20, 5/10, 8/10; b and c 19/20, 9/10, 9/10.

**The elliptical class, n = 40, each arm's own retrieval:** a answers 12 and is right 0; b answers 6 and
is right 0; c answers 6 and is right 0. Zero of forty, every arm. The Wilson upper bound at zero of forty
is 9%.

**The oracle-paragraph control, n = 40**, the passage containing the gold handed to each arm directly:

| arm | answered | right | wrong sentence | abstained |
| --- | --- | --- | --- | --- |
| a, published method | 12/40 | 3/40 | 9/40 | 28/40 |
| b, split | 5/40 | 0/40 | 5/40 | 35/40 |
| c, full pipeline | 5/40 | 2/40 | 3/40 | 35/40 |

This is the floor the report claims, and it is weaker than the first ten-item run suggested, where every
arm was right zero times. Handed the paragraph that contains the answer, a 26.6 MB int8 reader returns
the answering sentence twice in forty and abstains thirty-five times. The component that fails is the
no-answer head, which decides whether a passage answers the question; the span head is barely exercised,
because the no-answer score wins first. This report does not separate the two: that needs a reader with
the no-answer path removed, which was not run.

BM25 put the gold passage on top for 1 of 40 items, which is the premise of the class rather than a
finding: a ranker that matches words cannot find a sentence that shares none of them.

No model ceiling is claimed here. What makes the class answerable is checked in the tree rather than
asserted: `paraphrase_build.py --verify` confirms, for all forty items, that the gold phrase appears
verbatim in its page, that the gold sentence appears verbatim in its page, and that the sentence contains
the phrase. The run that put a large hosted model on the same paragraphs was scored blind but its record
was never committed, so no number from it appears in this report. What the reader fails to do is return
the answering sentence, not find that the page says it.

## 6. What the reader result means

Two things in this section are a replication rather than a result. That a reader collapses when the
question shares no words with the answering sentence, with the paragraph in hand, has been measured
at scale and more than once. Sugawara et al. (2018) split twelve reading-comprehension sets on
whether the gold answer sits in the sentence most lexically similar to the question; on SQuAD the
questions where it does not score 66.4 F1 against 80.6 for the rest, and their combined hard subset
scores 45.2. Gan and Ng (2019) show that paraphrasing the question, with the context unchanged and
the meaning preserved, costs a SQuAD-trained BERT 3.2 F1. Dasigi et al. (2019) report 70.5 F1
against an estimated human 93.4 on questions that require coreference, with the gold paragraph
given. Asai and Choi (2021) locate the cost in the answerability decision rather than in the span:
given a gold paragraph and told whether to abstain, their models beat a single annotator, and
predicting answerability itself remains the headroom. What this section adds to that literature is
an operating point, not a mechanism. The instrument is a 26.6 MB int8 reader; the class was built to
share no content word with its gold sentence, which is a stronger manipulation than the hard splits
above; and the paragraph was handed over rather than retrieved. Under those conditions the reader
returns the answering sentence twice in forty and abstains thirty-five times. The direction is what
the work above predicts. Whether the abstention is the no-answer head or the span head has since
been settled by removing the comparison and re-running the same paragraphs (6.1): the forced span is
right twice in thirty-nine, and on thirty-two of the thirty-seven misses it scores below the null
the same model gave with the head on. At this size the refusal and the missing span are one failure
rather than one binding the other, which is a weaker result than the falsifier was designed to find
and a more useful one. What remains unmeasured is not that small readers abstain when the context is
sufficient, which Joren et al. (2024) report for lower-performing models, but that they abstain on a
class defined by zero content-word overlap with the gold sentence.

The arms are the phone-sized alternative: a 26.6 MB int8 MobileBERT SQuAD 2.0 reader, and a static
embedding pass that costs 1.3 ms a query. Both were measured on one desktop core. Nothing in this report
is a phone measurement, and the app that ships does not run either of them on the answer path: it sends
the passages and the question to a hosted model and streams the answer back. The extractive reader was
built and measured as the offline option, and this section is what its numbers say about that option.

Read from the extractor's side, the result is one sentence: an extractive reader of this size, asked a
question in the asker's own words, does not extract even when the answering sentence is in front of it.

- With its own retrieval, no arm answered any of the forty elliptical questions correctly: 0 of 40 for
  a, b and c.
- Handed the paragraph that contains the answer, the same arms returned the answering sentence 3 times
  in 40 (a), 0 times (b) and 2 times (c). That is the floor, and it is weaker than the first ten-item
  run suggested, where all three were right zero times.
- The abstentions and the failure to extract are the same failure, and that is now measured rather than
  inferred. Removing the no-answer comparison and re-running the same forty paragraphs with nothing else
  changed (6.1) returns the answering phrase as a span 2 times in 39, and on 32 of the 37 misses the
  forced span scores below the null the same model gave with the head on. The span head, exercised, does
  not find the answer either: it is unconfident in the same places the null is. The refusal and the
  extraction failure are one failure at this size, and this report cannot attribute the failure to one
  component rather than the other.
- The questions are answerable by construction rather than by assumption: every gold phrase and every gold
  sentence is verified verbatim in its page, so the sentence the reader should have returned is in the
  corpus for all forty items.

One correction, because the first version of this section described the span head from the answers it gave
rather than from the search that produced them. The span search in `oracle.py` was not restricted to the
context. The encoding puts the question first and the argmax ran over the whole sequence, so on the
published path 70 of 80 reader calls had their best span inside the question (the counter line in
`docs/eval/runs/oracle-unmasked.txt`; 80 is 40 items times two arms, one call each, and the masked run,
`docs/eval/runs/oracle-masked.txt`, reads 0 of 80). With the no-answer comparison
on, the null hid the consequence, and masking changes no number this section reports: the answered set is 5
of 40 for both arm b and arm c, and the right set is 2 of 40 for c, item for item, with and without the
mask. What masking changes is where the model was looking. "The span head was barely exercised" was true of
the answers and false of the search, and the sentences that said it have been rewritten accordingly.
`oracle.py` now masks non-context positions and asserts that no span starts before the context.

What that implies for an extractive answer path of this size is narrow, and worth stating plainly. On
this class of question it refuses, and its refusals are not evidence that the corpus lacks the answer:
the answer was in the passage 3 times in 40 and the reader said no. A product that ships one and reads
its refusals as "not in your notes" tells the user something false about their own library. That is why
the app shows the passages and does not claim to have answered.

It does not show that no extractive reader can do this. One class of extractor was tested, on one corpus,
with forty questions. The no-answer path has since been removed and re-run (6.1), and that experiment finds
the refusal and the missing span to be one failure rather than one binding the other.

## 6.1 The falsifier, run

Section 8 named one experiment that would decide whether the abstentions in section 6 are a decision or a
failure: a reader with the no-answer path removed, on the same forty oracle paragraphs. It has now been run,
and it does not come out the way section 6 first implied.

**The change is one comparison.** SQuAD 2.0 readers decide between a span and the null by comparing the best
span score against the score of the first token. Removing the path deletes that comparison and always returns
the argmax span. Nothing else differs: same forty items, same passage for each item (the 700-character
paragraph containing the gold phrase, byte-identical and hashed), same model file, same tokenizer, same
question string, same 384-token window, same 30-token span limit, same decode, and both conditions computed
per item in one process. The decode is a greedy argmax over a single forward pass, so there is no run-to-run
spread to report: one run is the whole distribution. The search is masked to context positions in both
conditions.

**Before anything is read, the published numbers are reproduced.** Arm a answers 12 of 40 and is right 3,
arm b answers 5 and is right 0, arm c answers 5 and is right 2. Item 1, whose gold is the known grading
artifact, is excluded from the primary count, leaving 39. These are the gate-2 rows of
`docs/eval/runs/falsifier-no-answer-removed.md`, beside the published numbers they reproduce.

**The result.** Scored at the span, which is the only metric that can decide this, arm c returns the gold
phrase exactly 2 times in 39 (5.1%, 95% interval 1 to 17). Every count in this paragraph is a row in
`docs/eval/runs/falsifier-elliptical-per-item.json` and is totalled in
`docs/eval/runs/falsifier-no-answer-removed.md`. It returns a span containing the phrase 8 times, a
span contained by the phrase 6 times, and at the sentence level the paper's own scorer gives the same 2 of 39.
A span placed at random inside these paragraphs lands inside the gold sentence 11.6% of the time, so the
sentence-level rate is below chance. Of the 39 forced spans, 13 sit in the right place and overlap the phrase,
3 sit in the right place with the wrong content, and 23 sit in the wrong place. Two are degenerate, at two
tokens or fewer.

**The two components are not separable with this instrument.** Of the 37 misses, 32 have a forced span score
below the null score the same model gave with the head on, and of the 13 spans that sat in the right place
only 2 beat their null. The span head did not hold a confident answer that the no-answer head suppressed. It
is as unsure as the null is, which is what a model trained with the null as a span at position 0 would be
expected to look like.

So the falsifier does not fire in the direction section 8 proposed. Removing the no-answer path does not
restore extraction, and the attribution it was built to settle, "the head refused but the extraction was
there", is not supported. What the run supports is narrower and still useful: at this size, for this class of
question, the reader has no confident span at all, so its refusals are honest about its own capacity and say
nothing about whether the library holds the answer.

**Two numbers in this run are new.** The first is a comparison the report did not have: the same reader, the
same 700-character paragraph unit, the same scoring, on two question forms. On the thirty well-formed
questions, each handed the paragraph containing its gold phrase with the no-answer path removed, the reader
returns the gold phrase exactly 11 times in 30 (36.7%, 95% interval 22 to 54), the gate-4 rows of
`docs/eval/runs/falsifier-no-answer-removed.md` with the per-item rows in
`docs/eval/runs/falsifier-anchor-per-item.json`. On the forty elliptical
questions under the identical treatment it returns it 2 times in 39 (5.1%). The paragraph unit is therefore
not the binding constraint on this reader; the question form is. That is the strongest single result in the
run, and it is a fact about the class rather than about the model's size.

The second is that the cheap arm beats the reader once neither may refuse. Arm a, the static-embedding method
with its cosine threshold removed so that it always returns its most similar sentence, returns the gold
sentence 13 times in 39 (33.3%) on the elliptical items, against 11.6% chance, while the reader forced to
answer returns the gold phrase 2 times in 39 (5.1%) and at sentence level the same 2 of 39. A 1.3 ms
embedding pass is the better extractor on this class when the question of sufficiency is taken away from
both. Section 9's claim that the 26 MB reader earns its place as a sufficiency judge therefore survives only
as a claim about refusal. On extraction it does not hold, and a product that wants the sentence rather than
the decision should prefer the cheaper arm.

**How this compares to the published work.** Asai and Choi's oracle protocol hands a reader the gold
paragraph, and then the gold paragraph with the answer type named, as a way of separating what the
reader cannot find from what it will not commit to; Sugawara's split uses two heuristics, one that
truncates the question to its first few tokens and one that asks whether the gold answer appears in
the context sentence most lexically similar to the question, and the hard subset is the conjunction
of the two; the second is the one that bears on this class, because it is the split on whether the
answering sentence shares the question's words. This run is the smallest-scale version of both
probes: one reader of 26.6 MB, forty questions, three pages, one corpus owner. It is a calibration
point at that scale and nothing more. The published figures from both papers come from different
corpora, different readers and orders of magnitude more items, and nothing here should be read as
confirming or disputing them.

**What is not run.** The blind judge, twenty items per condition, asked whether the span answers the question
and whether it restates the question, needs a hosted model call and was not run; it is named here rather than
guessed at. One reader, one corpus, thirty-nine items. The competence anchor clears its gate at 36.7% but with
an interval whose floor is 22%, so the anchor is the weakest link in the chain and a second reader would be
the next thing to add.

**What is committed, and what it takes to check it.** The reader is `mobilebert-qa-int8.onnx`, 30,511,266
bytes, sha256 `86bbda1ada9f0f1cb78348ad65aeaf988436de19239f4b99bd90b258913f49ba`. It was rebuilt rather than
restored, by the export recipe in `docs/eval/README.md`, from `csarron/mobilebert-uncased-squad-v2` at revision
`6d49c30d06c6042041039f6fe076b011f0c2053c`, `torch.onnx` at opset 14 and then onnxruntime dynamic
quantisation to QInt8, with the tokenizer from the same revision. The export is 30.5 MB where the published
runs used 26.6 MB, and the gate-2 reproduction is the evidence that it behaves the same: arms a, b and c
reproduce item for item. The model is not in the repository because of its size, so the per-item logs carry
the paragraph hash, the context start, the span offsets, the span text, the span score, the null score and
both metrics, which is what lets someone check every rate in
`docs/eval/runs/falsifier-no-answer-removed.md` by counting fields rather than re-running.

## Related work

Five literatures touch this report, and it belongs to none of them cleanly.

**Question form and lexical overlap.** Sugawara et al. (2018) established that one of the most
predictive properties of a reading-comprehension question is whether its answer sits in the sentence
most lexically similar to it: on SQuAD, questions where it does not score 66.4 F1 against 80.6 for
the rest, and their combined hard subset, 15.7% of the set, scores 45.2 across twelve datasets.
Shinoda et al. (2021) make the same quantity continuous as question-context lexical overlap and show
that BERT's exact match falls as overlap drops, with overlap at or below 0.3 as the hard bin; they
also show that question-generation augmentation improves the easy bin and degrades the hard one,
because the generators are themselves biased toward copying context words. NoLiMa (Modarressi et
al., 2025) turns the property into a benchmark: needle and question share almost no vocabulary, and
eleven of thirteen long-context models fall below half their short-context baseline at 32K tokens.
This report differs in object rather than in phenomenon. Those works measure how accuracy varies
with overlap across a dataset. The class here is constructed to share no content word with its
answering sentence, and it is used to test a refusal rule rather than a reader.

**Paraphrase and adversarial question writing.** Gan and Ng (2019) paraphrase SQuAD questions and
show that a model above human performance loses 3.2 F1 on 1,062 semantically equivalent paraphrases
with the context unchanged, and considerably more on 56 adversarial ones. Bartolo et al. (2020)
collect 36,000 questions adversarially against models in the loop; a RoBERTa trained on them still
reaches only 39.9 F1 on questions it cannot answer when trained on SQuAD. Both establish that a
reader's success depends on the question's wording. That dependence is the premise this report
measures a gate against, rather than a reader.

**Coreference, ellipsis and underspecification.** Quoref (Dasigi et al., 2019) is the cleanest
demonstration that the failure survives a correct passage: 24,000 coreference questions with surface
cues suppressed by a model-in-the-loop adversary, the gold paragraph given, and a best model score
of 70.5 F1 against an estimated human 93.4. Wu et al. (2021) then show that success on Quoref does
not reflect coreference ability at all, and that a set built to reflect the natural distribution
remains hard. Abg-CoQA (Guo et al., 2021) does the same for conversation, with 994 ambiguous turns
among 8,615, of which 49% are coreference; the best system detects ambiguity at 23.6 F1 and answers
after clarification at 40.1 against a human 75.2. CREAD (Tseng et al., 2021) treats coreference and
query rewriting jointly, and Hardt (2023) builds matched ellipsis and non-ellipsis pairs and finds
models fail on all but the simplest structures. The counterweight is Aralikatte et al. (2019):
reframed as extractive QA, ellipsis resolution improves from 70.00 to 86.01 F1 on sluice ellipsis
and from 72.89 to 78.66 on verb phrase ellipsis. A reader trained for the form does well, which
locates the failure in the training distribution rather than in the architecture. AmbigQA (Min et
al., 2020) and SituatedQA (Zhang and Choi, 2021) cover the adjacent case, where the question is
underspecified rather than elliptical.

**Answerability and abstention.** Asai and Choi (2021) is the closest antecedent to section 6: with
a gold paragraph and the answer type supplied, their models beat a single annotator, so the
remaining cost is the decision whether to answer at all. Sulem et al. (2021) show a SQuAD 2.0 model
failing out of domain even on unanswerable questions with no same-type entity present. Joren et al.
(2024) give the small-model result directly: lower-performing models "hallucinate or abstain often,
even with sufficient context". Sinha and McDonald (2026) separate the answering decision from
extraction quality and show the two move independently. Reyes-Montesinos et al. (2025) show that the
ability to decide answerability always costs answer-finding, which is the trade-off a gate is trying
to buy. The contrast with section 6.1 is worth naming: for large models Sinha and McDonald find the
answering decision and extraction quality moving independently, while at 26.6 MB they collapse into
one failure, which is a fact about size rather than about the task.

**Sufficiency signals and the coverage gate.** Chen et al. (2026) name the construction defect this
report worries about: removing evidence, or pairing evidence with an unrelated question, can reveal
the label through lexical overlap or evidence position, and they control it with paired
substitution, deletion and question-swap edits. They conclude that no single signal suffices and
combine three, one of which is whether every part of the question is covered. Abdumalikov et al.
(2024) show answerability detectors collapsing from 98% to 1% on irrelevant excerpts with high
semantic overlap. Zhong et al. (2025) reach a similar conclusion to this report's headline on the
full SQuAD 2.0 validation set, with a learned calibration rather than a fixed threshold. The object
here is narrower than any of them: a fixed lexical coverage threshold, computed over the passages a
tool actually shows, on a small local corpus.

**Retrieval succeeding while answering fails.** The gap is named in the multi-hop literature. Mo et
al. (2026) find that 27.3% of reasoning hops on MuSiQue retrieve the gold passage but fail to
extract the fact the step needs, and that retrieval interventions move retrieval failures by 8.6% to
25.3% while moving extraction failures by -0.5%. Their cause is a gap in the corpus rather than a
failure of the reader, which is why it does not subsume this report, but it establishes the
vocabulary for measuring the two separately.

---

## 7. What this does not support

It is one corpus: three documents, one owner, 157 passages. The instrument is the passage-level one,
which is the shape the product runs, but it is only as good as the fragmentation being faithful to a real
vault, and the provenance check argues for that rather than proving it. A vault of thousands of notes has
notes that repeat each other, notes that are three lines long, and notes whose titles are their content; this
one has three pages by three writers.

It does not say that lexical coverage carries no signal in general. It says that on this instrument the
signal is too weak to gate on, and that the number moves more with how the question class was built than
with the gate.

It does not show that the reader beats the embedding method at sentence selection. On matched inputs it
does not.

It does not show that a larger reader would fail on elliptical questions. One class of extractor was
tested, and the span head, exercised, does not find the answer either (6.1).

It does not support any claim about scale or about a class of question: three documents, one corpus
owner, questions and golds written by the person who built the system, one of forty golds known to be
broken.

It says nothing about latency on a phone: the reader was measured on one desktop core, and what is
phone-sized is the model, not the hardware it ran on (section 6).

It does not dispute Ushno's own numbers on Ushno's own corpus, and it does not compare against them: see
section 9 for why.

## 8. What would falsify this

The claim is not that coverage carries no signal. It is that on this metric the signal is too weak to
gate on: any threshold low enough to pass the answerable classes passes between a quarter and a half of
the elliptical class. Four observations would overturn that, and each of them is cheap to run.

- **A fresh elliptical set that a single threshold separates.** This class was written by the person who
  built the system, after he had seen the first ten results. If someone else, given the three pages and
  told nothing about coverage, writes a new elliptical class, and some single threshold refuses most of
  it while passing most of the typed natural class, then the gate is doing its job and this report is
  wrong. The bar to beat is the measured one: at 0.71 the gate passes 12 of 38 elliptical questions and
  refuses 5 of 29 page-aware rewrites (17.2%, 8-35).
- **A second corpus where the class scores like out-of-corpus.** Here elliptical coverage has median
  0.67, against 0.50 for out-of-corpus questions and 1.00 for in-corpus ones. If a corpus of other
  people's notes put elliptical questions in the out-of-corpus band while the typed questions stayed
  where they are, coverage would be separating the two, and the failure would be this corpus rather than
  the metric.
- **A lexical gate that is not plain coverage and works.** This report measures one definition, the
  share of the question's terms that the three shown passages carry. A set intersection with different
  weighting, still keyless and still microseconds, that separated the classes at the operating point
  would falsify the general reading of the title, though not the measurement.
- **An item the page does not answer.** Every gold is verified verbatim in its page and contains its
  phrase, but a gold can still be the wrong sentence for its question. An independent answerability pass
  over the forty, by someone other than the author, that found items the page does not answer would take
  those items out of the count, and if it found many the class would be broken golds rather than a hard
  case.

For the reader floor the falsifying experiment is the one named in section 6: a reader with the
no-answer path removed, scored on the same forty oracle paragraphs. If it returned the answering
sentence on most of them, the failure is the no-answer head rather than extraction, and the product
reading changes from "this cannot extract" to "this cannot decide".

## 9. The matched-input correction

Our first comparison was ours at 73.9% against a published 41.4%, and it was wrong: their figure came
from 29 answered questions on a different corpus with different questions. The 41.4% is Ushno (2026): 12
of the 29 questions that study answered returned the sentence containing the gold phrase, under the same
frozen threshold of T = 0.40 this report uses for its arm a, on 120-word chunks and the same embedding
model.

Ushno describes that 0.414 as a lower-bound proxy for sentence quality, since a gold phrase with
surface variants counts as a miss, and this report adopts his reading: the gap between the two
methods is smaller than the raw comparison implies, which is a further reason the comparison had to
be made on matched chunks.

The obvious correction, that 41.4% is a property of their corpus, is also wrong. With their own retrieval
on our corpus their method reaches 35.7% conditional and 33.3% end-to-end, and 41.4% sits inside that
interval, so the method transfers. What changed the number was the chunk: their 120-word window against
our 700-character BM25 paragraph. On identical chunks the two methods are indistinguishable, 17/23
against 16/23, disagreeing on 9 of 30 and splitting 5 to 4 in their favour.

| arm | coverage | conditional accuracy | end-to-end | refused: out / near / traps |
| --- | --- | --- | --- | --- |
| theirs, own retrieval | 28/30 = 93.3% | 10/28 = 35.7% (21-54) | 10/30 = 33.3% (19-51) | 90% / 50% / 70% |
| ours, own retrieval | 23/30 = 76.7% | 16/23 = 69.6% (49-84) | 16/30 = 53.3% (36-70) | 95% / 90% / 90% |
| theirs, same chunk | 23/30 = 76.7% | 17/23 = 73.9% (54-87) | 17/30 = 56.7% (39-73) | 100% / 50% / 80% |
| ours, same chunk | 23/30 = 76.7% | 16/23 = 69.6% (49-84) | 16/30 = 53.3% (36-70) | 95% / 90% / 90% |

So sentence-selection accuracy is a property of the unit the sentence is chosen from, and a published
number quoted without its unit does not transfer. The only place our pipeline is ahead of their method on
its own retrieval is refusal, which is a different component from sentence selection.

Arms b and c refuse identically because both gate on the same no-answer score over the same chunk; that
identity is a property of the design and is not evidence. What is evidence is accuracy: 15/23 against
16/23, well inside the interval. So the 26.6 MB reader earns its place, if at all, as a sufficiency
judge, and the sentence can come from a 1.3 ms static-embedding pass.

## 10. Reproduction

Everything runs on CPU with Python 3.10, `onnxruntime`, `transformers` and `model2vec`. `docs/eval/README.md`
says what each script does and what it needs; both are in the repository at
https://github.com/phanindrasai27/vault-bookmarks, beside the three pages the scripts read from
`docs/eval/pages/`. `coverage_sweep.py` produces every number in sections 3 and
4; `arms.py` and `oracle.py` produce section 5; `matched.py` produces section 9; `ceiling.py`, `ceiling_balanced.py` and `draw_one.py` are the
ceiling arm, which asks a large hosted model the same questions and needs a key and a network call; no run
of theirs is committed, so this report claims no ceiling, and `ceiling-run.md` records why the one run it
does record is not a result. The oracle control was written after a review pointed out that an earlier
draft cited numbers no script produced.

## 11. What we would try next

Rewriting the question into the corpus's vocabulary before retrieval, which is a cheap model call and was
out of scope for a keyless application. And a fine tune on the lines the owner highlighted when saving
pages, which is the only labelled data this kind of tool ever accumulates.

Until one of them is measured, the honest product behaviour is the one the app ships: show the passages,
say what they are, and do not claim to have answered.

## References

Abdumalikov, R., Minervini, P., Kementchedjhieva, Y. (2024). *Answerability in Retrieval-Augmented
Open-Domain Question Answering.* arXiv:2403.01461. https://arxiv.org/abs/2403.01461

Aralikatte, R., Lamm, M., Hardt, D., Sogaard, A. (2019). *Ellipsis Resolution as Question Answering:
An Evaluation.* arXiv:1908.11141. https://arxiv.org/abs/1908.11141

Asai, Choi. "Challenges in Information-Seeking QA: Unanswerable Questions and Paragraph Retrieval."
ACL 2021. https://aclanthology.org/2021.acl-long.118/

Bartolo, M., Roberts, A., Welbl, J., Riedel, S., Stenetorp, P. (2020). *Beat the AI: Investigating
Adversarial Human Annotation for Reading Comprehension.* Transactions of the ACL, 8, 662-678.
https://arxiv.org/abs/2002.00293

Chen, S., Hua, P., Xiao, Y. (2026). *Relevance Is Not Sufficient Evidence: Detecting Evidence Gaps
Before Generation in RAG.* arXiv:2609.37469. https://arxiv.org/abs/2609.37469

Dasigi, P., Liu, N. F., Marasovic, A., Smith, N. A., Gardner, M. (2019). *Quoref: A Reading
Comprehension Dataset with Questions Requiring Coreferential Reasoning.* ACL 2019.
https://aclanthology.org/D19-1606/

Gan, W. C., Ng, H. T. (2019). *Improving the Robustness of Question Answering Systems to Question
Paraphrasing.* ACL 2019. https://aclanthology.org/P19-1610/

Guo, M., Zhang, M., Reddy, S., Alikhani, M. (2021). *Abg-CoQA: Clarifying Ambiguity in
Conversational Question Answering.* AKBC 2021. https://www.akbc.ws/2021/assets/pdfs/SlDZ1o8FsJU.pdf

Hardt, D. (2023). *Ellipsis-Dependent Reasoning: a New Challenge for Large Language Models.* ACL
2023 (short papers). https://aclanthology.org/2023.acl-short.4/

Joren, H., et al. (2024). *Sufficient Context: A New Lens on Retrieval Augmented Generation
Systems.* arXiv:2411.06037. https://arxiv.org/abs/2411.06037

Min, S., Michael, J., Hajishirzi, H., Zettlemoyer, L. (2020). *AmbigQA: Answering Ambiguous Open-
domain Questions.* EMNLP 2020. https://arxiv.org/abs/2004.10645

Mo, K., Mo, N., Zhu, R. (2026). *Diagnosing the Fact-Grounding Gap in Multi-Hop Question Answering.*
EMNLP 2026. https://aclanthology.org/2026.emnlp-main.834/

Modarressi, A., Deilamsalehy, H., Dernoncourt, F., Bui, T., Rossi, R. A., Yoon, S., Schutze, H.
(2025). *NoLiMa: Long-Context Evaluation Beyond Literal Matching.* arXiv:2502.05167.
https://arxiv.org/abs/2502.05167

Reyes-Montesinos, J., Rodrigo, A., Penas, A. (2025). *None of the above: comparing scenarios for
answerability detection in question answering systems.* Applied Intelligence.
https://doi.org/10.1007/s10489-025-06765-y

Shinoda, K., Sugawara, S., Aizawa, A. (2021). *Can Question Generation Debias Question Answering
Models? A Case Study on Question-Context Lexical Overlap.* Proceedings of the 3rd Workshop on
Machine Reading for Question Answering (MRQA). https://aclanthology.org/2021.mrqa-1.6/

Sinha, P., McDonald, K. (2026). *Dissociating Answerability from Extraction in LLM Question
Answering over Radiology Reports.* arXiv:2610.17576. https://arxiv.org/abs/2610.17576

Sugawara, Inui, Sekine, Aizawa. "What Makes Reading Comprehension Questions Easier?" EMNLP 2018.
https://aclanthology.org/D18-1453/

Sulem, E., Hay, J., Roth, D. (2021). *Do We Know What We Don't Know? Studying Unanswerable Questions
beyond SQuAD 2.0.* Findings of EMNLP 2021. https://aclanthology.org/2021.findings-emnlp.385/

Tseng, B.-H., Bhargava, S., Lu, J., Moniz, J. R. A., Piraviperumal, D., Li, L., Yu, H. (2021).
*CREAD: Combined Resolution of Ellipses and Anaphora in Dialogues.* NAACL 2021.
https://aclanthology.org/2021.naacl-main.265/

Ushno, J. A. (2026). *Right Document, Wrong Sentence: A Pre-registered Abstention Study of a Local
Multi-Document Research Assistant, in Which a Frozen Threshold Refused 90 Percent of Unanswerable
Questions and the Extracted Sentence Held the Answer Only 41 Percent of the Time.* Zenodo preprint,
18 November 2026. https://doi.org/10.5281/zenodo.24328894

Wu, M., Moosavi, N. S., Roth, D., Gurevych, I. (2021). *Coreference Reasoning in Machine Reading
Comprehension.* arXiv:2012.15573. https://arxiv.org/abs/2012.15573

Zhang, M. J. Q., Choi, E. (2021). *SituatedQA: Incorporating Extra-Linguistic Contexts into QA.*
EMNLP 2021. https://aclanthology.org/2021.emnlp-main.586/

Zhong, Z. S., Chen, J., Zhong, E., Sun, X. (2025). *Evidence-Calibrated RAG for Unanswerable
Question Answering: Retrieval Coverage, Abstention Calibration, and Hallucination-Proxy Analysis on
SQuAD 2.0.* Journal of Technology Informatics and Engineering, 4(2).
https://doi.org/10.51903/jtie.v4i2.536
