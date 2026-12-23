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

**The ceiling: what a large model does with the same passages.** A refusal only means something if the
question is answerable from the passage, so the same questions over the same passages went to a large hosted
model, `openai/gpt-oss-120b` at temperature 0, paced, one call per item, and the answers were scored blind by
a second party against the corpus pages only, without knowing which arm produced which.

On 24 of the 40 elliptical items, each handed the passage that contains its answer: **19 correct, 2 partial,
3 refusals, 0 wrong** (correct 79% of 24, Wilson 60-91; correct plus partial 88%, 69-96). The three refusals
are 12.5% of 24 (4-31), and every one of them is on a question the page answers, so they are the model's own
misses rather than correct abstentions. The two partials are worth naming: one gives the rating range and
withholds the count the question asks for, and one restates a design choice where the question asks for the
reason. Both are true sentences from the page and neither answers what was asked, which is the shape this
whole report is about, and a human scoring them disagrees with a string match on 2 of 24.

Three numbers belong together here, and leaving the third out is what would make this section dishonest.

| what | number | n | 95% |
| --- | --- | --- | --- |
| the model refuses a passage that answers the question, on the elliptical class alone | 12.5% | 24 | 4-31 |
| the gate passes an elliptical question at the shipped 0.71 | 31.6% | 38 | 19-47 |
| the gate refuses a page-aware rewritten question at 0.71 | 17.2% | 29 | 8-35 |

The first is a property of the model. The second and third are the gate's own error, and they are what the
rest of this report measures. Both rates describe refusal behaviour, not the gate's accuracy, and a ceiling
that reported the model's rate alone would read as evidence that the gate is calibrated when it is evidence
about the model.

The two sides are different tasks, and the difference is stated rather than averaged: the answerable side is
handed a passage that contains the answer, and the unanswerable side is handed the top-ranked passage that
does not. Every ceiling batch before this one drew every third elliptical item, so every refusal scored was a
refusal on an answerable question, and the unanswerable side had no measurement at all.

**The unanswerable side, on two models.** That draw could not run on `openai/gpt-oss-120b` in one sitting:
the model is out of requests per day, and the API answers with `x-ratelimit-remaining-requests 0` and
`x-ratelimit-reset-requests 24h0m0s` while naming the daily limit, 100 used of 100. The budget refills one
request every 864 seconds and banks nothing, so those fifteen items went out one at a time over four hours.
The same draw had already run in a single batch on `openai/gpt-oss-20b`, a different and much smaller model in
the same family. Both runs used temperature 0, the same prompts, the same passage rule, and the same fifteen
items, five from each class: five elliptical questions handed the passage that contains the answer, and five
out-of-corpus and five near-miss questions handed the passage BM25 ranks first.

On the ten unanswerable items `openai/gpt-oss-120b` refused 10 of 10 (Wilson 72-100) and `openai/gpt-oss-20b`
refused 10 of 10 (72-100). On the five elliptical items each answered 5 of 5 (57-100), and the blind score
found all five of each supported by the passage, each one the passage's own sentence lifted whole or with a
word dropped, with no case of answering past the passage, and the ten refusals of each all on passages that
plainly lack the fact. A second and smaller model also finds the answering sentence in these elliptical
questions once the passage is in front of it, which is evidence that the questions are sound and the retrieval
is the problem rather than the other way round.

On these fifteen items the two models produced the same answers, word for word: the same ten refusals and the
same five sentences copied from the passage. They are separate requests rather than one cached answer:
one run was a batch of fifteen requests in a minute, the other fifteen single requests spread over four hours,
each run named its own model in every request, and the provider refused the 120b requests for budget in the
same minutes it was serving the 20b ones. A stored copy cannot return a rate-limit error, and a per-model
budget cannot be accounted for a request that was never made, so the requests were separate and the provider
told the two models apart. It says nothing about why the outputs were identical. What identical
output means here is narrow. Ten of the items are passages that plainly lack the fact, where refusing is the
easy call, and five ask for a sentence that sits in the passage, where copying it is the easy call, so the
draw sits at both ends with almost no middle where a difference could show. Fifteen identical answers at
temperature 0 on a copy-one-sentence task is the absence of an observed difference on a small draw, not a
demonstration that model size does not matter. What it does establish is narrower and worth having: the
smaller model's result on the unanswerable side was not an artefact of its size.

Ten of ten is fifteen items, five per class, one draw, and the table above is a different item set: its first
row is 12.5% of 24 from the earlier batch, so the block's counts are not comparable to that row. The draw says
the unanswerable side was refused on these fifteen items by both models; it does not say that a model refuses
what it cannot answer as a general property, and the interval, 72-100, is wide enough that saying so in the
same breath would be wrong. A refusal rate is a property of a model either way, and a named second model is a
measurement where the alternative is a promise.

A refusal rate that comes in high does not mean the gate works. It means the model is doing the refusal, and
the gate's own error is unchanged by it.

Two things follow from the answerable side. The elliptical class is not a battery of broken golds: a large
model answers 19 of 24 from the passage that contains the answer, so the small reader's abstention on 35 of
40 is a floor in the reader, not a defect in the questions.

The second is a correction to an earlier draft of this report. That draft said gold containment was the
wrong ceiling metric because almost none of the answers contained its gold phrase. That was wrong: eleven of
the fourteen answers in the first batch do contain their gold phrase, eleven of thirteen excluding the
refusal, and containment agreed with the blind score on twelve of the fourteen. It disagreed on items 1 and
25, where a different sentence still answers. So containment understated the blind score by two items, not by
most of it, and the "3 of 10" containment figure quoted in an earlier draft came from a rate-limited run
whose completions were empty or truncated, not from the metric.

The shape of the ceiling matters as much as its count. It is not that the large model answers everything: it
answers most, and its refusals are its own misses on questions its corpus answers. Every refusal scored so
far is a refusal on a question the page answers, which is why a refusal counts as not correct here: the section prints 79% of 24 rather
than 79% of 21. A small reader's abstention is therefore not obviously the right behaviour even on questions
a large model gets wrong.

The sample is systematic rather than random: every third item, which covers all three pages, and the prompt
asked for one short sentence copied from the passage, so verbatim answers are what the instruction produces
and are not evidence about anything else. Twenty-four of forty are scored; the rest are rate-limited and are
not scored here.

## 6. What the reader result means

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
- The abstentions are the mechanism rather than a failure to find the span: 28 of 40 passages were
  refused for arm a on its own cosine threshold, and 35 of 40 for b and c on the no-answer score, before
  any span was read. The span head was barely exercised, and this report does not separate the two.
- The questions are not the problem. A large hosted model over the same passages answered 19 of 24
  correctly with 0 wrong, so the answering sentence is there to be found.

What that implies for an extractive answer path of this size is narrow, and worth stating plainly. On
this class of question it refuses, and its refusals are not evidence that the corpus lacks the answer:
the answer was in the passage 3 times in 40 and the reader said no. A product that ships one and reads
its refusals as "not in your notes" tells the user something false about their own library. That is why
the app shows the passages and does not claim to have answered.

It does not show that no extractive reader can do this. One class of extractor was tested, on one corpus,
with forty questions, and the no-answer path was never removed and re-run, which is the experiment that
would say whether the head or the span is the binding constraint.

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
tested, and the span head was barely exercised.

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
- **A class the ceiling cannot answer.** The elliptical class is sound because a large model answers it
  from the passage, 19 of 24 with 0 wrong. If a fresh draw came back with the model failing on those
  passages the way the reader does, the class would be broken golds rather than a hard case, and the
  measurement would say nothing about gates.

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
`app/src/test/resources/clips/`. `coverage_sweep.py` produces every number in sections 3 and
4; `arms.py` and `oracle.py` produce section 5; `matched.py` produces section 9; `ceiling.py` produces the
ceiling, `ceiling_balanced.py` produces the class-balanced draw in one batch and `draw_one.py` draws it one
item per invocation when the model's daily budget allows only that, and `ceiling-run.md` records what
happened when they were run. The oracle control and the ceiling
arm were written after a review pointed out that an earlier draft cited numbers no script produced.

## 11. What we would try next

Rewriting the question into the corpus's vocabulary before retrieval, which is a cheap model call and was
out of scope for a keyless application. And a fine tune on the lines the owner highlighted when saving
pages, which is the only labelled data this kind of tool ever accumulates.

Until one of them is measured, the honest product behaviour is the one the app ships: show the passages,
say what they are, and do not claim to have answered.

## References

Ushno, J. A. (2026). *Right Document, Wrong Sentence: A Pre-registered Abstention Study of a Local
Multi-Document Research Assistant, in Which a Frozen Threshold Refused 90 Percent of Unanswerable
Questions and the Extracted Sentence Held the Answer Only 41 Percent of the Time.* Zenodo preprint,
18 November 2026. https://doi.org/10.5281/zenodo.24328894
