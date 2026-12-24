# The no-answer-path falsifier: run record

Criteria: `no-answer-path-criteria-v2.md`, re-frozen 2026-12-23T23:01:56+05:30, sha256 `ace3f56e7da4832a3d18726b3b261ac7beff41ab5a11b2e4bb56b0f511e78a5f`. Every number below is read against that file and no other.

Superseded on the record: version 1, sha256 `c0746ff3ff28d179161bd86a330cecf9339e3137d6fbf6199da738f80fc0ef65`, withdrawn before any head-off number was read against it. The run below is the first read against v2.

Scorer: `fixed`. The frozen run used `paper`; `fixed` adds the normalisation that collapses the decoder's hyphen spacing (a span reads `nested sub - folders` where the gold is `nested sub-folders`), so the two runs differ in the scorer and in nothing else.

Order: the well-formed anchor on gold paragraphs runs first, because it sets the exact-phrase ceiling the elliptical result is judged against; the elliptical class runs after it, in the same process.

Model `bert-squad2-int8.onnx`, 109445961 bytes, sha256 `292b7e3a03155242e79bd3a970491de4a4d93351618cc2a272ee98bfe5be45d6`.
Tokenizer dir `bert-tok`, sha256 (concatenated file hashes) `f4b991adaa9d6d82216e8a9ffa299062dd7ea332c51e8fee2299358a4a6a48f8`.
Items: 40 elliptical, item 1 excluded from the primary count as the criteria require; primary n = 39.

## Gate 2: the published head-on numbers, unmasked path, same process

Not applicable to this reader: gate 2 reproduces the published MobileBERT figures, and there is no published row for `bert-squad2-int8.onnx` to reproduce. The two readers are compared condition for condition, not against each other's published numbers.

| arm | published answered | published right | reproduced answered | reproduced right |
| --- | --- | --- | --- | --- |
| a | 12/40 | 3/40 | 12/40 | 3/40 |
| b | 5/40 | 0/40 | 9/40 | 3/40 |
| c | 5/40 | 2/40 | 9/40 | 5/40 |

Spans starting before the context (unmasked path): 31 of 40. With the search masked: 0.

## Gate 4: the well-formed anchor, head-off, gold paragraph, n = 30

- rust: span exact 4/10 = 40.0% (95% CI 17-69), span contains phrase 7/10 = 70.0% (95% CI 40-89), sentence-level 9/10 = 90.0% (95% CI 60-98)
- vault: span exact 2/10 = 20.0% (95% CI 6-51), span contains phrase 5/10 = 50.0% (95% CI 24-76), sentence-level 9/10 = 90.0% (95% CI 60-98)
- work: span exact 5/10 = 50.0% (95% CI 24-76), span contains phrase 8/10 = 80.0% (95% CI 49-94), sentence-level 10/10 = 100.0% (95% CI 72-100)

- all: span exact 11/30 = 36.7% (95% CI 22-54), sentence-level head-on 22/30 = 73.3% (95% CI 56-86)

| # | doc | question | span | tok | exact | location | score | null |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | rust | what does ownership govern | None of the features of ownership will slow down your progra | 17 |  | wrong_place | -2.01 | 1.49 |
| 2 | rust | how does rust manage memory | through a system of ownership with a set of rules that the c | 14 |  | right_span | -0.11 | 3.64 |
| 3 | rust | does ownership slow the program down while it runs | None of the features of ownership will slow down your progra | 17 |  | right_span | 1.80 | -0.61 |
| 4 | rust | in which order does the stack remove values | the opposite order | 3 |  | right_span | 3.24 | 1.06 |
| 5 | rust | what is adding data to the stack called | pushing onto the stack | 4 | Y | right_span | 2.84 | 1.13 |
| 6 | rust | where must data of unknown size at compile time be stored | must be stored on the heap | 6 | Y | right_span | 3.56 | 2.51 |
| 7 | rust | what does the memory allocator return | a pointer | 3 |  | right_span | 8.52 | 1.48 |
| 8 | rust | why is pushing to the stack faster than allocating on the heap | the allocator never has to search for a place to store new d | 15 | Y | right_span | 7.96 | 0.11 |
| 9 | rust | why is accessing heap data slower than stack data | you have to follow a pointer to get there | 10 |  | right_span | 13.82 | 1.41 |
| 10 | rust | what happens to a value when its owner goes out of scope | the value will be dropped | 5 | Y | right_span | 15.10 | 6.57 |
| 11 | vault | what does he use obsidian for | to think, take notes, write essays, and publish this site | 13 |  | right_span | 8.27 | 5.69 |
| 12 | vault | which philosophy does his note-taking adhere to | Obsidian, a “ vault ” is simply a folder of files. This is i | 29 |  | wrong_place | -0.00 | 10.76 |
| 13 | vault | what must digital artifacts be if you want them to last | files you can control | 4 | Y | right_span | 9.78 | 2.84 |
| 14 | vault | which tool does he use to save articles and pages from the web | Obsidian Web Clipper | 7 | Y | right_span | 17.62 | 1.08 |
| 15 | vault | what does he use to sync notes between desktop phone and tablet | Obsidian | 3 |  | right_span | -0.94 | 3.56 |
| 16 | vault | why does he avoid folders | because many of my entries belong to more than one area of t | 13 |  | right_span | 7.89 | 7.09 |
| 17 | vault | how are his notes primarily organized | categories property | 2 |  | right_span | 0.07 | 4.36 |
| 18 | vault | what do the admin folders do | their contents don ’ t show up in the file navigation | 11 |  | right_span | 6.82 | 4.62 |
| 19 | vault | what does he write in daily notes | I do not write anything | 5 |  | right_span | 0.65 | 6.70 |
| 20 | vault | what are clippings for | mostly essays and articles | 4 |  | right_span | 3.41 | 2.63 |
| 21 | work | when was this essay written | July 2023 | 3 | Y | right_span | 0.01 | -2.43 |
| 22 | work | what three qualities does the work you choose need | it has to be something you have a natural aptitude for, that | 30 |  | right_span | 3.13 | -0.34 |
| 23 | work | what is both the engine and the rudder of great work | a kind of excited curiosity | 5 |  | right_span | 3.87 | -2.33 |
| 24 | work | how does knowledge expand | Knowledge expands fractally | 6 | Y | right_span | 4.89 | -3.69 |
| 25 | work | what do the edges of knowledge turn out to be up close | full of gaps | 3 |  | right_span | 5.49 | 4.87 |
| 26 | work | where have many discoveries come from | asking questions about things that everyone else took for gr | 11 | Y | right_span | 5.17 | -0.53 |
| 27 | work | what should you chase even if other people are not interested | outlier ideas | 3 | Y | right_span | 7.94 | 6.92 |
| 28 | work | what should you do if you are excited about something everyone ignores | that ' s as good a bet | 7 |  | right_span | 1.88 | 0.62 |
| 29 | work | where do some of the biggest discoveries come from | from noticing connections between different fields | 6 |  | right_span | 8.67 | -0.20 |
| 30 | work | what will great work probably be on | a project of your own | 5 | Y | right_span | 3.40 | -3.64 |

## The head-off result, arm c, span level, masked search, n = 39

| metric | count |
| --- | --- |
| span exact match to the gold phrase | 4/39 = 10.3% (95% CI 4-24) |
| span contains the gold phrase | 11/39 = 28.2% (95% CI 17-44) |
| gold phrase contains the span | 6/39 = 15.4% (95% CI 7-30) |
| sentence-level, head-off: the sentence containing the forced span | 21/39 = 53.8% (95% CI 39-68) |
| sentence-level, head-off: the decode returned the gold sentence | 23/39 = 59.0% (95% CI 43-73) |
| sentence-level, head-on: the published scorer | 5/39 = 12.8% (95% CI 6-27) |


### Positional strata, pre-committed

| stratum | items | exact hits | rate |
| --- | --- | --- | --- |
| gold sentence opens the paragraph | 7 | 1 | 0.143 |
| gold sentence is later | 32 | 3 | 0.094 |

The opening-sentence stratum does not carry hits at twice the rate of the rest, so the comprehension reading is not barred by the positional condition.

Items voided by a span before the context: 0 of 39 (masked search).

Location of every head-off span: right_span 14, right_place_wrong_content 7, wrong_place 18, empty 0.

Chance floor per item (token geometry, `(S-L+1)/P`): median 0.118, mean 0.124, min 0.011, max 0.608.

Degenerate spans: length <= 2 tokens 2, empty 0.

## Where the gold sentence sits in its paragraph

Offset of the gold sentence's first character as a share of paragraph length: min 0.00, median 0.27, max 0.90.
Gold sentence opens the paragraph: 7 of 39 items. Sentence index of the gold sentence: 1:7, 2:7, 3:6, 4:7, 5:5, 6:4, 7:1, 10:1, 11:1.

Head-off successes (span exact), with where their gold sentence sits: item 11, offset 0.11, sentence 3 of 12; item 15, offset 0.42, sentence 5 of 12; item 19, offset 0.00, sentence 1 of 6; item 31, offset 0.70, sentence 4 of 7.
Spans in the right place overlapping the phrase (14), offsets: 0.07, 0.13, 0.11, 0.90, 0.00, 0.23, 0.00, 0.77, 0.27, 0.27, 0.60, 0.00, 0.70, 0.66.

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
| reader, span exact | 4/39 | 4.85 | 0.747 |
| embedder, sentence | 13/39 | 4.85 | 0.000252 |

Paired, same items: both right 1, only the embedder 12, only the reader 3, McNemar exact two-sided p = 0.03516.

## Span score against the null score, head-off failures

27 of 35 failures have a head-off span score below the null score the same model gave head-on.

## Arm b and arm a, head-off

| arm | unit | right, head-on | right, head-off |
| --- | --- | --- | --- |
| b | embedder's sentence | 3/39 = 7.7% (95% CI 3-20) | 13/39 = 33.3% (95% CI 21-49) |
| a | embedder's sentence, cosine gate off | 3/39 = 7.7% (95% CI 3-20) | 13/39 = 33.3% (95% CI 21-49) |

## Per item, arm c head-off

| # | q | span | tok | exact | location | score | null | chance |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | who decides when my data is freed without me asking | programmer | 1 |  | wrong_place | 2.89 | 10.98 | 0.089 |
| 2 | what happens to my stuff once the thing holding it disappears | When the owner goes out of scope, the value will be dropped | 13 |  | right_span | 4.43 | 8.51 | 0.071 |
| 3 | which approach sweeps up after you automatically | third | 1 |  | wrong_place | 2.52 | 9.51 | 0.259 |
| 4 | where does someone else's writing end up in his setup | Clippings | 4 |  | right_place_wrong_content | -0.74 | 2.11 | 0.080 |
| 5 | why doesn't he sort things into containers | I avoid folders | 4 |  | right_place_wrong_content | 1.86 | 8.43 | 0.045 |
| 6 | how does he get around without a tree | If a note is in the root, I know it ’ s something I wrote, o | 22 |  | wrong_place | -1.92 | 2.53 | 0.112 |
| 7 | what steers and drives the best thing you'll ever make | the engine and the rudder of great work | 9 |  | right_place_wrong_content | 2.97 | 9.17 | 0.133 |
| 8 | why does it seem tidy until you walk up to it | its edges look smooth, | 5 |  | right_place_wrong_content | 2.46 | 4.98 | 0.191 |
| 9 | what should you pursue when nobody else cares | chase outlier ideas | 4 |  | right_span | 3.01 | 6.87 | 0.182 |
| 10 | what keeps my work alive after the app that made it dies | Obsidian gives you that freedom | 7 |  | wrong_place | -2.50 | 8.71 | 0.152 |
| 11 | how frequently should my agenda be rewritten | Keep a single to - do list per week | 9 | Y | right_span | 3.91 | 4.94 | 0.013 |
| 12 | how should days be written down | 7 - point scale for ratings. - Keep a single to - do list pe | 17 |  | wrong_place | -1.18 | 4.12 | 0.013 |
| 13 | should the names for groupings be one or many | pluralize categories and tags | 5 |  | right_span | -1.93 | -4.26 | 0.011 |
| 14 | how deep do the containers go | Most of my notes are in the root of the vault, not a folder | 15 |  | wrong_place | -1.13 | 3.68 | 0.013 |
| 15 | how do I keep the same pages on every device | - Obsidian Sync to sync notes between my desktop, phone and  | 17 | Y | wrong_place | -0.66 | 4.41 | 0.011 |
| 16 | what turns the drafts into web pages | notes into a website and convert them from Markdown to HTML | 14 |  | right_place_wrong_content | -4.81 | 2.71 | 0.126 |
| 17 | how many steps does the scoring have | 1 to 7 | 3 |  | right_span | 4.04 | 3.65 | 0.608 |
| 18 | how does order appear without being planned | chaos and laziness to create emergent structure | 10 |  | right_span | -1.04 | 0.94 | 0.012 |
| 19 | is a thing allowed two masters | There can only be one owner at a time | 9 | Y | right_span | 1.35 | 2.48 | 0.014 |
| 20 | what holds a thing while the program runs | those values get popped off the stack | 7 |  | wrong_place | 2.20 | 5.01 | 0.118 |
| 21 | why are some numbers cheap to duplicate | types such as integers that have a known size at compile tim | 20 |  | right_span | 1.28 | 6.39 | 0.164 |
| 22 | what is the cost of storing things whose size isn't fixed in advance | All data stored on the stack must have a known, fixed size | 13 |  | wrong_place | 1.30 | 6.00 | 0.136 |
| 23 | why won't a language silently duplicate everything for you | Rust will never automatically create “ deep ” copies of your | 14 |  | right_span | 6.13 | 9.57 | 0.179 |
| 24 | why does a number survive being handed to someone else | another part of code needs to use the same value in a differ | 14 |  | right_place_wrong_content | 7.16 | 9.95 | 0.394 |
| 25 | in what sequence is that area cleared out | last in, first out ( LIFO ) | 10 |  | wrong_place | 1.81 | 10.63 | 0.095 |
| 26 | why is reaching the flexible area slower | pushing values onto the stack is not considered allocating ) | 26 |  | wrong_place | -0.29 | 6.35 | 0.231 |
| 27 | how much room was reserved overall | total amount of memory | 4 |  | right_span | -3.71 | 9.49 | 0.119 |
| 28 | how many pieces does the growable text have | A String is made up of three parts | 8 |  | right_span | 1.01 | 6.34 | 0.186 |
| 29 | which drives push a person toward ambitious output | Interest will drive you to work harder than mere diligence e | 14 |  | wrong_place | 0.95 | -1.71 | 0.101 |
| 30 | what can give a bold undertaking the push it needs | delight at the sheer audacity of a project sometimes supplie | 15 |  | right_span | 3.96 | 4.57 | 0.121 |
| 31 | how do I keep my spirits from sagging | Husband your morale | 4 | Y | right_span | -5.01 | -8.38 | 0.034 |
| 32 | why does success feed on itself | high morale helps you do good work, which increases your mor | 20 |  | right_place_wrong_content | 0.50 | 1.59 | 0.163 |
| 33 | what gets admired even when it's clumsy | Elegance can be a long - term bet, though. Laborious solutio | 25 |  | wrong_place | -1.30 | -3.85 | 0.041 |
| 34 | how much do I need before I can contribute | math | 1 |  | wrong_place | -5.70 | -2.89 | 0.138 |
| 35 | what is the sequence for getting to original work | Boldly chase outlier ideas | 6 |  | wrong_place | 5.48 | 1.18 | 0.140 |
| 36 | what starts a discovery besides expertise | asking questions about things that everyone else took for gr | 10 |  | right_span | 4.74 | 4.35 | 0.066 |
| 37 | how should I sharpen my judgement of quality | ambition to be the best is a qualitatively different thing f | 18 |  | wrong_place | 0.45 | 1.08 | 0.079 |
| 38 | how do I keep myself honest | Once you ' ve admitted you were mistaken about something, yo | 15 |  | wrong_place | -0.55 | -0.23 | 0.083 |
| 39 | why is stalling on a single task easy to miss | You put off starting that ambitious project from year to yea | 19 |  | wrong_place | 3.31 | 2.49 | 0.138 |
| 40 | why is a profession unknowable until you do it | you may have to work at something for years before you know  | 24 |  | wrong_place | 4.80 | 0.87 | 0.072 |
