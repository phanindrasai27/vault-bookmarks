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

There are two ways a local assistant over a folder of documents goes wrong, and only one of them is
about search. It can retrieve the right page and still come back with a sentence from that page that
does not answer the question; that failure belongs to the reader and to the sentence it picks, and
Ushno (2026) measures it and puts it in his title. The other failure is settled before any passage is
read: whether to answer at all. This report is about the second, and about the cheapest thing that
could decide it.

Whatever decides it has to run on a phone with no network, which rules out a model call. Lexical
coverage is the obvious candidate: a set intersection, microseconds, no model.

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

- **a, the published method.** The design of Ushno (2026), the study this report corrects in section 11:
  120-word chunks, `minishlab/potion-base-8M` static embeddings through model2vec, L2-normalised cosine,
  the most similar sentence in the chunk, and refusal below its published threshold T = 0.40.
- **b, split.** The embedder picks the sentence; a MobileBERT SQuAD 2.0 reader returns only its no-answer
  score, which decides refusal.
- **c, full pipeline.** The reader returns the span, the sentence around it is returned, and its
  no-answer score decides refusal.

The reader is `csarron/mobilebert-uncased-squad-v2`, exported to ONNX and dynamically quantised to int8
at 30,511,266 bytes.

**Well formed questions, n = 30, same chunk:** a 23/30 answered, 17/23 = 73.9% (54-87); b 23/30, 15/23 =
65.2% (45-81); c 23/30, 16/23 = 69.6% (49-84). These are head-on figures. With the no-answer decision
removed and the same paragraphs handed over, arm c returns the gold phrase exactly on 11 of 30 (36.7%,
interval 22 to 54). The no-answer head is doing real work even on the easy class, and 11 of 30 is the
ceiling the elliptical class has to be measured against. Refusals over out-of-corpus, near-miss and traps: a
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
arm was right zero times. Handed the paragraph that contains the answer, a 30.5 MB int8 reader returns
the answering sentence twice in forty and abstains thirty-five times. The component that fails is the
no-answer head, which decides whether a passage answers the question. The span head was barely exercised in
the answers this section reports, and that turned out to be a statement about the decision rather than about
the search: with the no-answer path removed (section 7) the span head does not find the answer either, so the two
components are not separable with this instrument.

BM25 put the gold passage on top for 1 of 40 items, which is the premise of the class rather than a
finding: a ranker that matches words cannot find a sentence that shares none of them.

No model ceiling is claimed here. What makes the class answerable is checked in the tree rather than
asserted: `paraphrase_build.py --verify` confirms, for all forty items, that the gold phrase appears
verbatim in its page, that the gold sentence appears verbatim in its page, and that the sentence contains
the phrase. The run that put a large hosted model on the same paragraphs was scored blind but its record
was never committed, so no number from it appears in this report. What the reader fails to do is return
the answering sentence, not find that the page says it.

## 6. What the reader result means

The arms are the phone-sized alternative: a 30.5 MB int8 MobileBERT SQuAD 2.0 reader, and a static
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
- The abstentions and the failure to extract are the same failure. Removing the no-answer comparison
  (section 7) returns the answering sentence 17 times in 39 against 2 with the head on, and the gold phrase
  exactly 3 times in 39 against 2. On 32 of the 37 exact misses the forced span scores below the null the
  same model gave with the head on, and the well-formed anchor shows the same comparison at 5 of 19. The
  span head is unconfident in the same places the null is.
- The questions are answerable by construction rather than by assumption: every gold phrase and every gold
  sentence is verified verbatim in its page, so the sentence the reader should have returned is in the
  corpus for all forty items.

What that implies for an extractive answer path of this size is narrow, and worth stating plainly. On
this class of question it refuses, and its refusals are not evidence that the corpus lacks the answer:
the answer was in the passage 3 times in 40 and the reader said no. A product that ships one and reads
its refusals as "not in your notes" tells the user something false about their own library. That is why
the app shows the passages and does not claim to have answered.

It does not show that no extractive reader can do this. One class of extractor was tested, on one corpus,
with forty questions; section 7 removes the no-answer path and runs it again, and what it finds is narrower
than this section's first reading: the refusal accounts for most of the floor and not all of it.

## 7. The falsifier, run

Section 10 names one experiment that would decide whether the abstentions in section 6 are a decision or a
failure: a reader with the no-answer path removed, on the same forty oracle paragraphs. It has been run, and
it is reported here under one rule, applied to the reader and to the ceiling alike.

**Two ways to remove the refusal, and what became of the second.** The first deletes the comparison from a
SQuAD 2.0 reader, which leaves a span head that was trained with a null and therefore still carries a belief
about answerability. The second uses a SQuAD 1 reader, which never had a null and structurally cannot refuse.
The first is this report's own committed run. The second was attempted by a separate lane, and that lane's
first script fed the model all-zero segment ids, which is not a SQuAD input at all, so its first run measured
a different and worse model; every number from it is withdrawn, including its replication of this report's own
arm. Its fixed script lands on the same totals as this report's committed run, 16 of 39 on the class and 27 of 30
on the anchor, on a different item set. Its exact counts do not land on the committed ones: 3 of 39 where the
committed file gives 2, and 14 of 30 where the file gives 11. Every exact-phrase number in this report comes
from the committed file.

**The rule, and why this one.** A span lands inside the answering sentence when its character range is
contained by that sentence's character range. Containment answers the question this section asks without
ambiguity: item 23's span starts inside its answering sentence and runs past the end of it, so it did not land
inside it, whatever text it happens to carry. The same rule counts the ceiling, which is why the ceiling is 27
of 30 and not the 25 the earlier record printed: the returned-unit lookup behind that 25 misses two spans that
the character range places inside the sentence, and it finds no sentence at all for 34 of the 39 elliptical
items for the same reason. A reader and a ceiling are comparable only under one rule. The two counts of 16 in
this section are also not the same count: 16 of 39 by character range, and 16 of 39 by whether the returned
unit contains the phrase, agree in total and disagree on items 14 and 23.

| reader | elliptical, sentence | ceiling: span in the gold sentence | p against its own ceiling |
| --- | --- | --- | --- |
| MobileBERT SQuAD 2.0, comparison deleted | 16 of 39, 41.0% (27.1-56.6) | 27 of 30, 90.0% (74-97) | < 0.0001 |
| DistilBERT SQuAD 1, no refusal path | 17 of 39, 43.6% (29-59) | 27 of 30, 90.0% (74-97) | 5.4e-05 |
| MobileBERT SQuAD 1, no refusal path | 22 of 39, 56.4% (41-71) | 27 of 30, 90.0% (74-97) | 2.0e-03 |

All three rows have a committed producer and a committed anchor. Row one is this report's own run, committed
at `docs/eval/noanswer-out/mobilebert-fixed/` and recomputed from that per-item file by `docs/eval/audit_run.py`,
which needs no model; rows two and three are the second lane's runs on its own model files, committed at
`docs/eval/noanswer-out/distilbert-fixed/` and `docs/eval/noanswer-out/mobilebert-squad1-fixed/`, each
re-runnable from the model its record names with `docs/eval/dump_reader_per_item.py`, and row three's export
script committed beside it. The table is one instrument in the sense that matters: every row's record names
the script that produced it, and each row can be recomputed from that script and the committed log. It is not one instrument in the sense that a single script produced all
three, because three did, and the counts agreeing is not what makes the rows comparable - row one's two tallies
agree on 16 and differ on four items at the span boundaries. The quantisation result is stated earlier in this
section, where two exports of the same SQuAD 2.0 model land on 16 of 39 and 27 of 30 both; the six-item
difference between rows one and three is a different comparison, SQuAD 1.0 against SQuAD 2.0, and section 9
gives it as 16 against 22 at p = 0.129. Each row was run in one process, anchor first, as the committed records
were, so each of its figures can be checked item by item.

The third row is the same lane's export of MobileBERT SQuAD 1, the reader that cannot refuse because it never
had a null to compare against: `model_int8.onnx`, 26,533,878 bytes, sha256
`d6e5e68e3a42e8d43d93319a7de4f2c729dbb0e94b4dd0b5e710f87ec91311b3`, exported from
`csarron/mobilebert-uncased-squad-v1` at revision `a55778db96b874cd5b2629199000cc8c52b5738a` with
`torch.onnx.export` at opset 14 and quantised to int8, its per-item log committed at
`docs/eval/noanswer-out/mobilebert-squad1-fixed/` and the export script committed beside it. The export is not
byte-reproducible across library versions; the sha is of the file these numbers came from, which is the only
promise the record makes. Its anchor exact count is 11 of 30 and its elliptical exact count 8 of 39, and
neither is printed in the table: the exact metric moves across quantisers and one column should not hold three
instruments.

All three rows sit far below their own 27 of 30. On this metric the three readers **cannot be told apart at
this sample size** - p = 0.183 for 22 against 17, p = 0.129 for 22 against 16, and p = 0.50 for 17 against 16,
one-sided - and that is a null about the instrument rather than a result about any reader. At thirty-nine items
a spread of a few items is not measurable, so what the table establishes is that the condition left extraction
where it was, not that one reader beat another; a reader who takes any of these as the comparison that survived
has the direction of the claim backwards.

That is a weaker claim about the head-off condition than an equivalence, and a harder one to attack: it says
the condition left extraction where it was, not that the condition was validated.

**What the ceiling measures.** The 27 of 30 is the anchor's span-in-the-gold-sentence rate. It says the span
landed in the sentence that answers the question, and nothing more. The anchor's spans contain the gold phrase
19 times in 30, so the ceiling is not a claim that the reader could have answered those items correctly; it is
the rate at which the right placement was reachable. Those are two different promises and this report makes
only the first. Three fields answer three different questions and are named here so that a reader can keep them
apart: `location` is containment by character offsets **and overlap with the gold phrase**, which is stricter
than the rule this section uses - the rule is containment alone, which is `right_span` plus
`right_place_wrong_content`, and reading `location` as if it were containment alone gives 13 of the committed
MobileBERT file's 39 rather than the section's 16; `sent_head_on_right` is whether the returned sentence is the
gold sentence, the unit-level metric and the anchor's analogue of the elliptical 2 of 39; and `phrase_contains`
is whether the span's text contains the gold phrase, the text-level metric behind the 17 and the 25.

**The class the ceiling was measured on.** The anchor is the in-corpus class, which section 2 says was written
around a gold phrase from its page and is therefore the easiest of the three natural classes. Whether the
closure would be larger or smaller against the fact-alone class is unquantified here: the only fact-alone
anchor for this reader came from the second lane's withdrawn pass, so this report names the choice as a
sensitivity it cannot measure rather than printing a number it cannot reproduce.

**Stable on one metric and not the other, across two quantisations.** The committed run uses
`mobilebert-qa-int8.onnx`, and the second lane ran `onnx-community/mobilebert-uncased-squad-v2-ONNX`: two int8
exports of the same base model, quantised independently. The sentence metric is stable to that change, landing
at 16 of 39 on the class and 27 of 30 on the anchor on both. The exact metric is not: the anchor's exact count
moves 11 to 14, three net on four items changing direction, and the elliptical count moves 2 to 3. So an int8
export can be trusted for a span-in-sentence claim and not for an exact-match claim, which is a fact about the
metric rather than about the model, and it is not offered as a validation of the decode.

**The ceiling is a count, not a structural limit.** Four committed anchors stand on this rule, and three of
them land on exactly 27 of 30, which reads like a ceiling no reader can pass. It is not one. The three at 27
miss three items each and no item is missed by all three: the committed SQuAD 2.0 file misses items 2, 19 and
28, the DistilBERT export misses 2, 15 and 19, and the MobileBERT SQuAD 1 export misses 3, 21 and 28, so items
2, 19 and 28 are each missed by two of the three. The SQuAD 2.0 miss is item 28, a short span in a different
sentence from the gold one - "boldly chase outlier ideas" against "as good a bet as you" - which is a reader
that never reached the answer. The DistilBERT miss is item 15, a span that ran out of its sentence and into
the next one, "Obsidian Web Clipper ... - Obsidian" against "Obsidian Sync". The fourth anchor, bert-base,
scores 28 of 30 and misses items 1 and 12, sharing no miss with any of them. A count three readers reach while
sharing no common miss is not a property of the class.

**On the exact phrase, one reader.** The forced reader returns the gold phrase 2 times in 39 under the frozen
scorer and 3 under the corrected one, interval 1.4 to 16.9 on the frozen count, and this report makes no
cross-reader claim about it. With three or four hits in thirty-nine no such difference could be established,
and the second lane's exact counts do not reproduce the committed ones in any case. The prediction that a span
head trained with a null stays unconfident where the null would have won is therefore left as a prediction,
untested by this run.

**What the run shows, on this report's own files.** Removing the no-answer path does not turn the reader into
a reader. With the comparison deleted, the 30.5 MB reader returns the answering phrase 2 times in 39, interval
1.4 to 16.9, and lands inside the sentence that carries it 16 times in 39, interval 27.1 to 56.6, both Wilson
at 95%. Against the same reader on ordinary questions in the same condition, 11 of 30 at the phrase and 27 of
30 at the sentence, both counted by character range, it recovers 14.0% of the distance to the ceiling on the
phrase and 42.3% on the sentence, and both gaps are significant (one-sided Fisher p = 0.0011 and p = 2.3e-05).
Both figures are the same quantity, `(head-off - head-on) / (ceiling - head-on)`, and the two baselines differ
because the record measures one of them and not the other. On the sentence, head-on is 2 of 39, so
`(16/39 - 2/39) / (27/30 - 2/39) = 42.3%`. On the phrase, the head-on condition answers 5 of these 39 items
and returns the gold phrase exactly on none of them, so its exact rate is a measured 0 of 39 and the baseline is
that zero: `(2/39 - 0) / (11/30 - 0) = 14.0%`. That figure is a fraction of the headroom recovered rather than a
reduction in an error rate, and it is a measured baseline rather than an assumed one. The two are not parallel quantities
and are printed as two formulas rather than as one sentence with two percentages in it. The sentence rate
the section leads with carries a twenty-nine point interval, which is the honest width of a thirty-nine item
battery and not a point estimate. So the published floor of 5.1% was a property of the refusal decision rather
than of the reader's reach, and what remains is narrower than "cannot decide": the reader finds the right
sentence somewhere between a quarter and a half of the time and then fails to lift the answer out of it.

**The returned-unit field is not used anywhere in this report, because its implementations disagree.** The
count is the boolean `masked.sent_head_off_right` in the per-item logs, which says the sentence the head-off
decode returned is the gold sentence; the text field beside it is not what is counted, and the boolean is only
recorded in the corrected files, which is why the figures below are read from those. In the DistilBERT record it
agrees with the placement rule on all 39 items, the same 17 and the same set, so the field is not wrong in
itself; the two MobileBERT producers compute it differently. Where it disagrees it adds and never drops: in the
corrected MobileBERT file it counts 17 where `location` counts 16, the extra being item 23, whose span runs out
of the gold sentence into the next one and merely carries the gold phrase's text, and nothing is contained that
the field misses; in the corrected bert file it counts 23 where `location` counts 21, adding items 15 and 33 and
dropping nothing. One drop did once occur, item 14, whose span is the gold sentence with a hyphen the
decoder spaced - and that was the frozen scorer's defect rather than the field's, recorded in section 7.1 and
fixed, which is why the corrected MobileBERT file shows item 14 in both sets. A field that adds on two
independently produced files and agrees exactly on a third is a convenience rather than a measurement, and it is
why every sentence figure in this section is counted by character range, the rule section 7.1's strata of 13, 3
and 23 also use.

**The cheap arm, at the same metric.** An earlier draft of this section compared the static-embedding arm's
sentence rate, 13 of 39, against the forced reader's phrase rate, 2 of 39, and concluded that the cheap arm was
the better extractor and that a product wanting the sentence should prefer it. That compared two different
metrics and restated the phrase number as though it were the sentence number, so the sign of the conclusion
came from the mismatch rather than from the data. Scored the same way, at the sentence, the forced reader is 16
of 39 and the arm is 13 of 39, Fisher exact p = 0.64: three items apart on thirty-nine, which is a tie. The
defensible statement is that the two are not distinguishable on this class and that the arm costs 1.3 ms a
query, which is a reason to keep it in the product and not a reason to claim it extracts better.

**Why the four defective items stay in the denominator.** Section 8 measures four of thirty-nine items as
defective, and a defective item can only ever score as a miss, so every rate here is a floor. Worst case, with
all four counted as failures, the counts become 16 of 35 at the sentence and 2 of 35 at the phrase, and the
recovery moves from 42.3% to 47.5% at the sentence, `(16/35 - 2/35) / (27/30 - 2/35)`, and from 14.0% to 15.6%
at the phrase, `(2/35 - 0) / (11/30 - 0)`. Leaving them unrepaired therefore costs the finding at most 5.2
points of recovery and changes no direction, which is the
argument for leaving them in rather than an aesthetic preference for an unrepaired battery.

**What this report can and cannot say.** It can say that removing the refusal decision leaves extraction at
two-fifths to three-fifths of what the same readers do on the same questions, at the sentence, in the three
readers whose records are committed, two of which have no refusal path to remove at all. It cannot say that
any cross-reader difference is real: at thirty-nine items nothing under about eight points is distinguishable,
and the spread across the three is six items. It cannot say that the head-off condition is a validated
simulation of a reader that simply never refuses, because nothing in this run tests that; section 9 says what
that leaves unproven.

**7.1 The deletion run, in detail.** The span search was masked to context positions in both conditions,
because the committed `oracle.py` searched the whole encoding and its argmax could land inside the question:
on the published path 70 of 80 reader calls did, and the null hid it. Masking changes no published decision
(a 12 answered and 3 right, b 5 and 0, c 5 and 2, item for item), so no number is retracted, but "the span
head was barely exercised" was true of the answers and false of the search. The scorer also treated a hyphen
the decoder renders with spaces as a mismatch, so one item failed containment where its span was literally
the answer; that is fixed and has a regression test. The forced spans land in the right place and overlap the
gold phrase 13 times in 39, sit in the right place with the wrong content 3 times, and in the wrong place 23
times. A span placed at random lands inside the gold sentence 12.6% of the time on average - the mean of the
per-item chance floors, which sum to 4.90 expected hits over the 39 - and under the deleted comparison the
exact rate sits at or below the chance floor: 3 observed against 4.90 expected, p = 0.90 by the exact
Poisson-binomial tail over the per-item floors.

**7.2 What is not run.** The blind judge has been run on the deletion arm's spans and on neither of the two
SQuAD 1 readers', whose spans come from the second lane's run; its first round is described in section 8.
The positional reading cannot be settled from this run, because the only independent set available has 16 of
its 32 answering sentences at position four.

## 8. What this battery's golds get wrong

The class is checked by construction: every gold phrase appears verbatim in its page, and every gold
sentence contains its phrase. That check cannot see two failures, and both are present in this battery.

One mechanism runs under both. The sentence-level field that the earlier record used to decide where a span
landed finds no sentence at all for 34 of the 39 elliptical items, because the returned-unit lookup returns
the first sentence containing the span's text and misses short and repeated spans. That is why the record
reported a sentence rate of 2 of 39 where the spans were in fact inside the answering sentence 16 times: the
field was not firing, and a rate computed from a field that cannot fire is a rate of the field rather than of
the reader. Every sentence figure in section 7 is counted by character offset against the answering sentence
for this reason, and the anchor ceiling it is compared against is counted the same way, 27 of 30 rather than
the 25 a returned-unit count gave.

**The check.** An independent reader, given twenty of the forced spans from section 7 with their questions and
paragraphs and nothing else, was asked whether each span answers its question, and whether any other
sentence in the paragraph answers it better. It had not seen the study, the results, or any file under
`docs/eval`, and it did not know how any span had scored.

**Four of the thirty-nine items are defective, 10.3% (95% interval 4.1 to 23.6), with three more
disputed between two independent readers.** The figure carries its own sensitivity, because a rate with one
behind it can be judged and a bare one cannot: it is 1 if only the one clean new defect is counted, 4 as
reported, and 7 if the three disputed items are counted with it. The rate was measured twice. A first pass over
twenty items found six, 30%, and it did not survive the second pass: of the six, four turned out to be the reader naming
the gold sentence rather than a second valid answer, which the first pass's second question could not tell
apart. The figure below is the second pass over the whole class.

Three items contain a second valid answer that the gold does not name. Item 7 asks in what sequence the
stack area is cleared; the gold is *stores values in the order it gets them*, and the paragraph also says
*last in, first out (lifo)*, which the reader returned and the scorer marked wrong. Item 4 asks why the
author does not sort things into folders; the gold is *many of my entries belong to more than one area of
thought*, and the paragraph gives a second reason, *I don't want the overhead of having to consider where
something should go*, which is what came back. Item 15 asks how to keep yourself honest; the gold is the
sentence about positive pressure, and the paragraph also says *be aggressively willing to admit that you're
mistaken*.

Three more items have a gold sentence that cannot answer the question its own item asks. Item 3 asks how
much room was reserved; the gold sentence defines capacity and gives no figure, so a reader that returns it
exactly is scored right for an answer that does not answer. Items 8 and 20 are the same shape: a gold
sentence that states a rule where the question asks how, and a clause that gives a reason for the wrong
thing.

**What that does to the numbers in 7.** Every rate in 7 is measured against these golds: an item with a second
valid answer scores a correct extraction wrong, and an item whose gold sentence cannot answer the question
scores every reader wrong. At four affected items out of thirty-nine the number stands as a measurement with a
stated caveat; had it been twelve, it would not have.

**The agreement rate is 27 of 39, 69%, and the disagreements are the finding.** The automatic
scorer is generous exactly where the reader is careful, in the three right-place items above, and it is
blind exactly where the gold is ambiguous, in the other three.

**Two questions that measured one thing.** The second and third questions of this check, whether another
sentence answers better and whether the span answers a different question, coincided in 37 of the 39 items.
A reader answering them as near-synonyms was answering one question twice, and the count is reported as one
question's worth of evidence rather than two.

**One thing in this instrument was uninformative.** The first version of the check asked a second question,
whether the span was a fragment of the question restated. With the span search masked, a returned span is
always text from the paragraph, so that question had one available answer and could not discriminate. It has
been replaced by the gold-uniqueness question above. A question that cannot discriminate is the same failure
as an item that cannot, and this instrument had one of each before it was run.

**Nothing has been repaired.** The six items stay as they are, because the rate at which a battery of this
kind contains such items is worth more than a cleaner battery, and a repair would have to be reported
against the same golds it changed. The all-thirty-nine pass is built and waiting; the twenty-item sample is
what this report has.

## 9. What this does not support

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

It does not show that a larger reader would fail on elliptical questions, though a second one does. A
109 MB int8 reader, bert-base-cased-squad2, fails the same way on the same items: 3 of 39 exact and 21 of 39
at the sentence by the rule used in section 7, against its own anchor of 28 of 30 by that rule. Both figures
come from that reader's committed per-item file. The 4 and the 23 an earlier draft printed are that file's own
fields, `masked.exact` and `masked.sent_head_off_right`: 3 is its exact count under the frozen scorer and 4
under the corrected one, while 23 is the returned-unit field, which is not the metric this report uses. On the
corrected MobileBERT file that field adds item 23 and drops nothing, netting one over `location`'s 16; on this
one it adds items 15 and 33 and drops nothing, netting two over 21; and on the DistilBERT file it agrees exactly.
The single item it has ever dropped is 14, under the frozen scorer, whose hyphen defect section 7.1 records and
which the corrected scorer fixes. That is why `location` is the metric and the returned-unit field is a
convenience nobody should print.

**What the head-off condition leaves unproven.** The comparison that would settle whether deleting the null
simulates a reader that never had one is now available, because a reader that never had one exists and its
per-item log is committed: MobileBERT SQuAD 1, 22 of 39 at the sentence against the same 27 of 30 anchor,
section 7's third row. Set against this report's own deletion run on the same 39 items, that is 22 against 16,
one-sided Fisher p = 0.129. Both readers have the same ceiling, 27 of 30, so the six items are not a
competence difference on ordinary questions, and the direction, if there is one, is that the reader which
never had a null did slightly better.

That is a null, and it is the strongest form of the simulation claim this run can carry: the edit lands within
noise of the condition it is meant to stand in for. It is not equivalence. Six items on thirty-nine, with the
deletion run's interval running from 27 to 57 per cent, is an instrument that cannot measure a difference of
that size rather than a demonstration that none exists. Nor are the two readers otherwise identical: one was
trained with unanswerable items and had the comparison deleted, the other was never trained with one, so the
training data differ as well as the null, and even a measured difference would not have been attributable to
the null alone. What the three committed records do show is three readers 33.6, 46.4 and 49.0 points below a
ceiling of the same count (22, 17 and 16 of 39 against 90.0%), none of them distinguishable from another.

What remains unproven is the part section 7.1's null-score check speaks to and cannot settle: whether deleting
the comparison leaves a residual belief about answerability inside the span scores of a model trained with
one. On this model the forced spans score below the null the same weights gave on 32 of 37 misses, so the
deletion does not reveal a confident answer that the null had been suppressing. Whether such a residual would
be absent in a reader that never had a null cannot be tested, because there is no null score to compare
against.

It does not support any claim about scale or about a class of question: three documents, one corpus
owner, questions and golds written by the person who built the system, one of forty golds known to be
broken.

It says nothing about latency on a phone: the reader was measured on one desktop core, and what is
phone-sized is the model, not the hardware it ran on (section 6).

It does not dispute Ushno's own numbers on Ushno's own corpus, and it does not compare against them: see
section 11 for why.

## 10. What would falsify this

The claim is not that coverage carries no signal. It is that on this metric the signal is too weak to
gate on: at any threshold that lets the answerable classes through, the gate passes between
five-sixths and nearly all of the class it has to refuse, 32 of 38 and 37 of 38. The only thresholds that
refuse most of the elliptical class refuse most of the typed class with it: at 0.71 the gate passes 12 of
38 elliptical and 1 of 5 typed. Four observations would overturn that, and each of them is cheap to run.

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
- **The reader floor in section 6, which has now been run and gives a narrower answer than it was built to
  give.** Two readers with a committed record, one with the refusal path removed and one that never had it,
  return the answering sentence 16 and 17 times in 39, and the exact phrase 2 and 6 times in 39. No
  cross-reader difference is established, and each sits far below its own anchor of 27 of 30, by 49.0 and 46.4
  points. What the refusal decision accounts for is most of the sentence floor and not all of it, and the
  exact-phrase rate under forced extraction is about a tenth. The condition itself is unproven as a simulation
  of a reader that never refuses, and section 9 says so.

For the reader floor the falsifying experiment was the one named in section 6, and it was run: a reader with
the no-answer path removed, scored on the same forty oracle paragraphs. It returned the answering sentence on
16 of 39, which is not most of them, so the floor was not only the no-answer head; and it returned the exact
phrase on 2 of 39, so it was not extraction either. The product reading narrows from "this cannot extract" to
"this cannot decide, and when it does decide it does not finish the extraction", which is a smaller claim than
the one this section was written to test and the one the run supports.

## 11. The matched-input correction

Our first comparison was ours at 73.9% against a published 41.4%, and it was wrong: their figure came
from 29 answered questions on a different corpus with different questions. The 41.4% is Ushno (2026): 12
of the 29 questions that study answered met his secondary measure, which his paper states as questions
that "returned the sentence containing the gold phrase", under the same frozen threshold of T = 0.40
this report uses for its arm a, on 120-word chunks and the same embedding model.

The obvious correction, that 41.4% is a property of their corpus, is also wrong. With their own
retrieval on our corpus their method reaches 35.7% conditional and 33.3% end-to-end, and 41.4%
sits inside that interval, so the method transfers. That conclusion rests on a reimplementation
and not on their code: Ushno released the paper and nothing else, so his corpus, battery and
pre-registration commit are not available to run against, and the arm's faithfulness is argued
from how it behaves on this report's battery rather than checked against his setup. What changed
the number was the chunk: their 120-word window against our 700-character BM25 paragraph. On
identical chunks the two methods are indistinguishable, 17/23 against 16/23, disagreeing on 9 of
30 and splitting 5 to 4 in their favour.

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
16/23, well inside the interval. So the 30.5 MB reader earns its place, if at all, as a sufficiency
judge, and the sentence can come from a 1.3 ms static-embedding pass.

## 12. Reproduction

Everything runs on CPU with Python 3.10, `onnxruntime`, `transformers` and `model2vec`. `docs/eval/README.md`
says what each script does and what it needs; both are in the repository at
https://github.com/phanindrasai27/vault-bookmarks, beside the three pages the scripts read from
`docs/eval/pages/`. `coverage_sweep.py` produces every number in sections 3 and
4; `arms.py` and `oracle.py` produce section 5; `matched.py` produces section 11; `ceiling.py`, `ceiling_balanced.py` and `draw_one.py` are the
ceiling arm, which asks a large hosted model the same questions and needs a key and a network call; no run
of theirs is committed, so this report claims no ceiling, and `ceiling-run.md` records why the one run it
does record is not a result. The oracle control was written after a review pointed out that an earlier
draft cited numbers no script produced.

**The reader, and what it took to check it.** The reader these runs used is `mobilebert-qa-int8.onnx`,
**30,511,266 bytes**, sha256 `86bbda1ada9f0f1cb78348ad65aeaf988436de19239f4b99bd90b258913f49ba`. It is not in
this repository because of its size, and it was **rebuilt rather than restored**: the export recipe in
`docs/eval/README.md` builds it from `csarron/mobilebert-uncased-squad-v2` at revision
`6d49c30d06c6042041039f6fe076b011f0c2053c`, `torch.onnx` at opset 14 and then onnxruntime dynamic quantisation to
QInt8, with the tokenizer from the same revision. The published export this report compares against is a
different and smaller file, **26.6 MB**, and it is not in this repository either; rebuilding from the recipe
reproduces the model's behaviour rather than its bytes, and gate 2 in
`docs/eval/runs/falsifier-no-answer-removed.md` is the check on that, because the published counts for arms a, b
and c come back as 12/40 and 3/40, 5/40 and 0/40, 5/40 and 2/40. The item set is untouched by any of this in
either direction: the forty elliptical questions are `paraphrase.json` and the battery is `battery.json`, both
committed and read by the scripts rather than produced by the export.

**The hash is attested, not verifiable here.** None of that can be checked against the weights, because the
weights are not in this repository: nobody can recompute the sha256 from the tree. The digest and the byte count
are attested by six committed run records that agree with each other -
`docs/eval/noanswer-out/mobilebert/results.md`, `docs/eval/noanswer-out/mobilebert-fixed/results.md`,
`docs/eval/runs/falsifier-no-answer-removed.md`, `docs/eval/runs/open-defect-cross-model-rows.md`,
`docs/eval/answers/arms-answers.json` and `docs/eval/answers/oracle-answers.json` - each written by a run that
loaded the file. That is evidence about the records rather than about the file, and this report should not be
read as more. A reader who wants the file itself rebuilds it from the recipe and compares behaviour, which is
what gate 2 does; a reader who wants the numbers checks the per-item logs, which are committed.

The no-answer-removed run is in the tree as `noanswer.py`, with its run records and per-item logs under
`docs/eval/noanswer-out/`, and the per-item answers for the arms and oracle runs under `docs/eval/answers/`,
so every rate in sections 5, 6 and 7 can be recomputed rather than trusted. The rule this report now applies
to its own numbers is the one that would have caught the worst defect of the night: **no reader row is printed
that does not come from a committed per-item file, or from a script that has been validated against one.** An
earlier draft of this section claimed the run had been reproduced independently, from the weights, by a second
party on a different int8 export. That claim is withdrawn in both its numbers. The second party's script was
feeding the model all-zero segment ids, so it was running a different and worse model, and the agreement it
reported was between a correct run and a broken one. What survives of it is narrower and is stated in section
7: on the two exports, once the script was fixed, the sentence metric lands at the same place, 16 of 39 and 27
of 30 on both, while the anchor's exact count differs by four items between them.

No commit in this repository can prove that the criteria for that run preceded it: the criteria files first
enter it in the commit that adds them, after the run, so there is no earlier commit of theirs to compare
against. What dates the production is 1978b9ed, 22:50:31 on a branch, reaching main at 11f17f6, 23:18:02;
the freeze record's own timestamps, 22:58:50 for version 1 and 23:01:56 for version 2, are file content
rather than commits, and the ordering they describe rests on that record and on the lane's messages.

The independent set the positional reading rests on is committed at `docs/eval/items/`, with its manifest and
revision log beside it. How far its blindness reaches, stated here and not only in the manifest: the lane
that wrote it worked in a separate workspace and its own record says it never opened the study, but the
instruction it was given named a repository that does not exist, so nothing enforced that separation and
it rests on the lane's account rather than on a barrier. What that account carries: the questions and the
answers predate the findings, and the gold sentences were reworded after them to remove the question's own
vocabulary, which moved items at rank 1 under all three measures from 14 of 32 to 0 of 32 and items at rank 1
under none from 10 of 32 to 21 of 32, as `docs/eval/items/revlog.md` records item by item. The rewording is
also the point at which the lane stopped being blind: it came after the findings reached it, and anything
written afterwards should be read with that in mind.

The criteria were re-frozen at 23:01:56 on 23 December, after a run record carrying these numbers had been
committed at 22:50:31 on a branch (1978b9ed) and before any head-off number was read against them. That record
reached main at 11f17f6, 23:18:02, so main's history alone shows every record commit after the freeze;
1978b9ed is the commit that dates the production. The second half of the order - that no number had been read
at 23:01:56 - rests on the adversary lane's own record and the timing of its messages rather than on a commit.

## 13. What we would try next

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
