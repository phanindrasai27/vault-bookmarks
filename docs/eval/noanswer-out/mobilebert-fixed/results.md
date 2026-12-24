# The no-answer-path falsifier: run record

Criteria: `no-answer-path-criteria-v2.md`, re-frozen 2026-12-23T23:01:56+05:30, sha256 `ace3f56e7da4832a3d18726b3b261ac7beff41ab5a11b2e4bb56b0f511e78a5f`. Every number below is read against that file and no other.

Superseded on the record: version 1, sha256 `c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65`, withdrawn before any head-off number was read against it. The run below is the first read against v2.

Scorer: `fixed`. The frozen run used `paper`; `fixed` adds the normalisation that collapses the decoder's hyphen spacing (a span reads `nested sub - folders` where the gold is `nested sub-folders`), so the two runs differ in the scorer and in nothing else.

Order: the well-formed anchor on gold paragraphs runs first, because it sets the exact-phrase ceiling the elliptical result is judged against; the elliptical class runs after it, in the same process.

Model `mobilebert-qa-int8.onnx`, 30511266 bytes, sha256 `86bbda1ada9f0f1cb78348ad65aeaf988436de19239f4b99bd90b258913f49ba`.
Tokenizer dir `mb-tok`, sha256 (concatenated file hashes) `503c2146f798e921e26c83e67101a2ce83ff350d9eabfba73cea4bc38b7932ee`.
Items: 40 elliptical, item 1 excluded from the primary count as the criteria require; primary n = 39.

## How the numbers in section 7's first row are recomputed

Two scripts, both in `docs/eval/`, and either is enough:

- `audit_run.py` recomputes every rate in this record from these per-item files and needs no model. It prints
  the sentence metric by character range, by the returned unit and by the gold-sentence-anchored variant side
  by side, the exact count under the frozen and the normalised scorer, the head-on baseline, the anchor
  ceiling, the gap closure and the positional strata. Run it as `python3 audit_run.py <repo>/docs/eval`.
- `dump_reader_per_item.py` re-runs the reader from the model and writes a per-item file in this format, so the
  record can be regenerated rather than only re-read: `python3 dump_reader_per_item.py <repo>/docs/eval
  <model dir> <out dir>`.

The 16 of 39 and 27 of 30 that section 7 prints for this row are what `audit_run.py` gives from these files
under the character-range rule. The record's own `masked.sent_head_off_right` field reads 17, and the
difference is item 23, a span that runs out of the gold sentence into the next one; that is why the paper uses
the character-range rule and not the field.

## Gate 2: the published head-on numbers, unmasked path, same process

| arm | published answered | published right | reproduced answered | reproduced right |
| --- | --- | --- | --- | --- |
| a | 12/40 | 3/40 | 12/40 | 3/40 |
| b | 5/40 | 0/40 | 5/40 | 0/40 |
| c | 5/40 | 2/40 | 5/40 | 2/40 |

Spans starting before the context (unmasked path): 35 of 40. With the search masked: 0.

## Gate 4: the well-formed anchor, head-off, gold paragraph, n = 30

- rust: span exact 4/10 = 40.0% (95% CI 17-69), span contains phrase 6/10 = 60.0% (95% CI 31-83), sentence-level 9/10 = 90.0% (95% CI 60-98)
- vault: span exact 2/10 = 20.0% (95% CI 6-51), span contains phrase 5/10 = 50.0% (95% CI 24-76), sentence-level 9/10 = 90.0% (95% CI 60-98)
- work: span exact 5/10 = 50.0% (95% CI 24-76), span contains phrase 6/10 = 60.0% (95% CI 31-83), sentence-level 9/10 = 90.0% (95% CI 60-98)

- all: span exact 11/30 = 36.7% (95% CI 22-54), sentence-level head-on 22/30 = 73.3% (95% CI 56-86)

| # | doc | question | span | tok | exact | location | score | null |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | rust | what does ownership govern | how a rust program manages memory | 6 | Y | right_span | 5.83 | -4.61 |
| 2 | rust | how does rust manage memory | ownership | 1 |  | wrong_place | -0.37 | -4.74 |
| 3 | rust | does ownership slow the program down while it runs | none of the features of ownership will slow down | 9 |  | right_span | 0.67 | -6.45 |
| 4 | rust | in which order does the stack remove values | removes the values in the opposite order | 7 | Y | right_span | -0.52 | -8.11 |
| 5 | rust | what is adding data to the stack called | pushing onto the stack | 4 | Y | right_span | 0.98 | -5.74 |
| 6 | rust | where must data of unknown size at compile time be stored | on the heap | 3 |  | right_span | 6.34 | 2.05 |
| 7 | rust | what does the memory allocator return | a pointer | 2 |  | right_span | 4.94 | -5.08 |
| 8 | rust | why is pushing to the stack faster than allocating on the heap | because the allocator never has to search for a place to sto | 16 |  | right_span | 3.34 | -4.62 |
| 9 | rust | why is accessing heap data slower than stack data | you have to follow a pointer to get there | 9 |  | right_span | 4.78 | -5.26 |
| 10 | rust | what happens to a value when its owner goes out of scope | the value will be dropped | 5 | Y | right_span | 6.25 | 2.66 |
| 11 | vault | what does he use obsidian for | think, take notes, write essays, and publish this site | 12 |  | right_span | 1.42 | -6.05 |
| 12 | vault | which philosophy does his note-taking adhere to | app philosophy | 2 |  | right_span | -6.56 | 3.11 |
| 13 | vault | what must digital artifacts be if you want them to last | files you can control | 4 | Y | right_span | 0.21 | -9.14 |
| 14 | vault | which tool does he use to save articles and pages from the web | obsidian web clipper | 4 | Y | right_span | 0.95 | -7.10 |
| 15 | vault | what does he use to sync notes between desktop phone and tablet | obsidian | 1 |  | right_span | -5.04 | -1.90 |
| 16 | vault | why does he avoid folders | because many of my entries belong to more than one area of t | 13 |  | right_span | 1.50 | -1.36 |
| 17 | vault | how are his notes primarily organized | using the categories property | 4 |  | right_span | 3.37 | -5.28 |
| 18 | vault | what do the admin folders do | so that their contents don ’ t show up in the file navigatio | 13 |  | right_span | 2.80 | -1.86 |
| 19 | vault | what does he write in daily notes | attachments | 2 |  | wrong_place | -10.93 | 2.90 |
| 20 | vault | what are clippings for | where i save things other people wrote | 7 |  | right_span | -3.48 | -6.01 |
| 21 | work | when was this essay written | july 2023 | 3 | Y | right_span | -10.69 | -9.26 |
| 22 | work | what three qualities does the work you choose need | it has to be something you have a natural aptitude for | 12 |  | right_span | 1.19 | -6.83 |
| 23 | work | what is both the engine and the rudder of great work | excited curiosity | 2 | Y | right_span | 5.51 | -4.43 |
| 24 | work | how does knowledge expand | fractally | 3 |  | right_span | 5.94 | -5.64 |
| 25 | work | what do the edges of knowledge turn out to be up close | gaps | 1 |  | right_span | 0.43 | 0.61 |
| 26 | work | where have many discoveries come from | asking questions about things that everyone else took for gr | 10 | Y | right_span | -1.89 | -11.95 |
| 27 | work | what should you chase even if other people are not interested | outlier ideas | 3 | Y | right_span | 3.70 | -2.58 |
| 28 | work | what should you do if you are excited about something everyone ignores | boldly chase outlier ideas | 6 |  | wrong_place | -4.03 | -3.83 |
| 29 | work | where do some of the biggest discoveries come from | noticing connections between different fields | 5 | Y | right_span | 4.60 | -10.10 |
| 30 | work | what will great work probably be on | it will probably be on a project of your own | 10 |  | right_span | 4.52 | -7.49 |

## The head-off result, arm c, span level, masked search, n = 39

| metric | count |
| --- | --- |
| span exact match to the gold phrase | 3/39 = 7.7% (95% CI 3-20) |
| span contains the gold phrase | 9/39 = 23.1% (95% CI 13-38) |
| gold phrase contains the span | 7/39 = 17.9% (95% CI 9-33) |
| sentence-level, head-off: the sentence containing the forced span | 16/39 = 41.0% (95% CI 27-57) |
| sentence-level, head-off: the decode returned the gold sentence | 17/39 = 43.6% (95% CI 29-59) |
| sentence-level, head-on: the published scorer | 2/39 = 5.1% (95% CI 1-17) |


### Positional strata, pre-committed

| stratum | items | exact hits | rate |
| --- | --- | --- | --- |
| gold sentence opens the paragraph | 7 | 1 | 0.143 |
| gold sentence is later | 32 | 2 | 0.062 |

The opening-sentence stratum carries hits at twice the rate of the rest, so under the frozen criteria the comprehension reading is not available from this run whatever the overall number says.

Items voided by a span before the context: 0 of 39 (masked search).

Location of every head-off span: right_span 13, right_place_wrong_content 3, wrong_place 23, empty 0.

Chance floor per item (token geometry, `(S-L+1)/P`): median 0.116, mean 0.126, min 0.013, max 0.619.

Degenerate spans: length <= 2 tokens 2, empty 0.

## Where the gold sentence sits in its paragraph

Offset of the gold sentence's first character as a share of paragraph length: min 0.00, median 0.27, max 0.90.
Gold sentence opens the paragraph: 7 of 39 items. Sentence index of the gold sentence: 1:7, 2:7, 3:6, 4:7, 5:5, 6:4, 7:1, 10:1, 11:1.

Head-off successes (span exact), with where their gold sentence sits: item 2, offset 0.07, sentence 2 of 6; item 7, offset 0.55, sentence 6 of 9; item 14, offset 0.00, sentence 1 of 9.
Spans in the right place overlapping the phrase (13), offsets: 0.07, 0.55, 0.22, 0.13, 0.00, 0.23, 0.77, 0.27, 0.00, 0.46, 0.00, 0.66, 0.00.

## Deviations from the frozen criteria

| item | status | note |
| --- | --- | --- |
| gate 1, non-context masking | met | masked in both conditions; a span outside the context is counted, not scored |
| gate 2, reproduce the published head-on numbers | met | a 12/3, b 5/0, c 5/2, item for item |
| gate 3, hashes | met | one process, one model file, one tokenizer; hashes printed above |
| gate 4, competence anchor | met, weakly | span exact 11/30, interval floor 22%, above the 30% stop |
| gate 5, item 1 excluded | met | n = 39 |
| gate 6, per-item log | met | elliptical_per_item.json and anchor_per_item.json |
| blind judge, 20 items per condition | NOT MET | no hosted model available in this environment; named as unrun in the paper rather than guessed |
| repetition where non-deterministic | not applicable | greedy argmax over one forward pass, so one run is the whole distribution |
| chance floor per item | met, extended | per-item (S-L+1)/P as specified, plus an exact Poisson-binomial tail for the observed count |
| arm a with its cosine gate removed | addition | not in the criteria; secondary, labelled as such wherever it is quoted |
| second reader | addition | not in the criteria; the anchor's interval floor is the weakest link and a second reader tests it |

## The observed rates against their own chance floors

Chance is not a single number: each item has its own floor, so the null is the sum of them.

| arm | observed | expected by chance | P(X >= observed | chance) |
| --- | --- | --- | --- |
| reader, span exact | 3/39 | 4.90 | 0.899 |
| embedder, sentence | 13/39 | 4.90 | 0.00028 |

Paired, same items: both right 2, only the embedder 11, only the reader 1, McNemar exact two-sided p = 0.006348.

## Span score against the null score, head-off failures

31 of 36 failures have a head-off span score below the null score the same model gave head-on.

## Arm b and arm a, head-off

| arm | unit | right, head-on | right, head-off |
| --- | --- | --- | --- |
| b | embedder's sentence | 0/39 = 0.0% (95% CI 0-9) | 13/39 = 33.3% (95% CI 21-49) |
| a | embedder's sentence, cosine gate off | 3/39 = 7.7% (95% CI 3-20) | 13/39 = 33.3% (95% CI 21-49) |

## Per item, arm c head-off

| # | q | span | tok | exact | location | score | null | chance |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | who decides when my data is freed without me asking | compiler | 1 |  | wrong_place | -6.78 | 3.11 | 0.078 |
| 2 | what happens to my stuff once the thing holding it disappears | the value will be dropped | 5 | Y | right_span | -5.54 | 0.61 | 0.073 |
| 3 | which approach sweeps up after you automatically | none of the features of ownership will slow down your progra | 16 |  | wrong_place | -8.78 | -0.51 | 0.271 |
| 4 | where does someone else's writing end up in his setup | they exist solely to be linked to from other entries | 10 |  | wrong_place | -2.99 | -2.55 | 0.078 |
| 5 | why doesn't he sort things into containers | i don ’ t want the overhead of having to consider where some | 15 |  | wrong_place | -13.08 | 0.31 | 0.046 |
| 6 | how does he get around without a tree | i do not use nested sub - folders | 10 |  | wrong_place | -15.30 | 0.24 | 0.116 |
| 7 | what steers and drives the best thing you'll ever make | excited curiosity | 2 | Y | right_span | -6.75 | -2.28 | 0.130 |
| 8 | why does it seem tidy until you walk up to it | from a distance its edges look smooth, but once you learn en | 27 |  | right_span | -4.54 | 3.06 | 0.187 |
| 9 | what should you pursue when nobody else cares | boldly chase outlier ideas | 6 |  | right_span | -3.66 | -1.27 | 0.183 |
| 10 | what keeps my work alive after the app that made it dies | vault template | 2 |  | wrong_place | -14.69 | -2.27 | 0.162 |
| 11 | how frequently should my agenda be rewritten | choose rules that feel comfortable to you and write them dow | 25 |  | wrong_place | -12.97 | -7.00 | 0.013 |
| 12 | how should days be written down | choose rules that feel comfortable to you | 7 |  | wrong_place | 0.90 | 3.53 | 0.013 |
| 13 | should the names for groupings be one or many | avoid folders for organization. - avoid non - standard markd | 13 |  | wrong_place | -19.93 | -10.26 | 0.013 |
| 14 | how deep do the containers go | i do not use nested sub - folders | 10 | Y | right_span | -12.02 | -2.86 | 0.014 |
| 15 | how do I keep the same pages on every device | pluralize categories and tags | 5 |  | wrong_place | -10.07 | -4.04 | 0.013 |
| 16 | what turns the drafts into web pages | convert them from markdown to html | 7 |  | right_place_wrong_content | -10.21 | -0.76 | 0.121 |
| 17 | how many steps does the scoring have | i need more granularity at the top, for the good experiences | 21 |  | wrong_place | -9.87 | -9.60 | 0.619 |
| 18 | how does order appear without being planned | embraces chaos and laziness to create emergent structure | 12 |  | right_span | -13.67 | -3.86 | 0.013 |
| 19 | is a thing allowed two masters | letting us focus on the actual details rather than boilerpla | 30 |  | wrong_place | -5.10 | -3.67 | 0.015 |
| 20 | what holds a thing while the program runs | those values get popped off the stack | 7 |  | wrong_place | -5.14 | -2.10 | 0.120 |
| 21 | why are some numbers cheap to duplicate | types such as integers that have a known size at compile tim | 30 |  | right_span | -5.78 | 0.16 | 0.168 |
| 22 | what is the cost of storing things whose size isn't fixed in advance | all data stored on the stack must have a known, fixed size | 13 |  | wrong_place | -8.04 | -3.04 | 0.138 |
| 23 | why won't a language silently duplicate everything for you | rust will never automatically create “ deep ” copies of your | 30 |  | wrong_place | -8.49 | -4.32 | 0.181 |
| 24 | why does a number survive being handed to someone else | if another part of code needs to use the same value in a dif | 15 |  | right_place_wrong_content | -3.56 | 3.40 | 0.400 |
| 25 | in what sequence is that area cleared out | last in, first out ( lifo ) | 9 |  | wrong_place | -4.51 | -2.76 | 0.097 |
| 26 | why is reaching the flexible area slower | because the pointer to the heap is a known, fixed size | 12 |  | right_place_wrong_content | -3.12 | 4.48 | 0.229 |
| 27 | how much room was reserved overall | the capacity is the total amount of memory, in bytes, that t | 22 |  | right_span | -9.54 | -2.50 | 0.116 |
| 28 | how many pieces does the growable text have | this isn ’ t quite what happens | 7 |  | wrong_place | -12.90 | -0.33 | 0.181 |
| 29 | which drives push a person toward ambitious output | interest will drive you to work harder than mere diligence e | 14 |  | wrong_place | -6.60 | -5.60 | 0.104 |
| 30 | what can give a bold undertaking the push it needs | audacity of a project | 6 |  | right_span | -5.73 | -4.07 | 0.124 |
| 31 | how do I keep my spirits from sagging | morale starts with your view of life. | 8 |  | wrong_place | -7.54 | -1.55 | 0.036 |
| 32 | why does success feed on itself | its very difficulties will serve as a refuge from the diffic | 14 |  | wrong_place | -1.10 | -0.61 | 0.165 |
| 33 | what gets admired even when it's clumsy | laborious solutions | 3 |  | right_span | -4.92 | -4.12 | 0.043 |
| 34 | how much do I need before I can contribute | the next step is to learn enough about it to get you to one  | 19 |  | right_span | -11.64 | -7.96 | 0.140 |
| 35 | what is the sequence for getting to original work | steps two and four | 4 |  | wrong_place | -3.76 | -2.10 | 0.141 |
| 36 | what starts a discovery besides expertise | asking questions about things that everyone else took for gr | 10 |  | right_span | -1.60 | -6.34 | 0.067 |
| 37 | how should I sharpen my judgement of quality | consciously cultivate your taste | 5 |  | right_span | 0.25 | -6.04 | 0.075 |
| 38 | how do I keep myself honest | be aggressively willing to admit that you ' re mistaken | 10 |  | wrong_place | -1.41 | -3.36 | 0.085 |
| 39 | why is stalling on a single task easy to miss | the time isn ' t quite right | 7 |  | wrong_place | -1.37 | -1.64 | 0.135 |
| 40 | why is a profession unknowable until you do it | you ' re not doing, and thus not learning about, most other  | 17 |  | wrong_place | -1.08 | -1.57 | 0.073 |
