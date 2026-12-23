# The reader battery, and what it measured

> **Superseded.** This file records the first run and keeps its numbers as they came out. Two claims in
> it were later withdrawn: the comparison against the published 41.4% (it is not like-for-like, see
> `matched-comparison.md`), and the DOI, which was wrong here and is `10.5281/zenodo.24328894`. Read
> `docs/paper/` for what is claimed now.

Frozen 2026-12-21, before any of the numbers below were produced. `battery.json` is the frozen file;
`battery_build.py` regenerates it and refuses a gold phrase that is not verbatim in its page.

## What it is

Built the way the Ushno pre-registered study built its 50, so the comparison is fair rather than
flattering (Right Document, Wrong Sentence, Zenodo DOI 10.5281/zenodo.24328894):

- **30 in-corpus** questions over the three real pages committed as app fixtures (the Rust book's
  ownership chapter, Steph Ango's vault page, Paul Graham's *How to Do Great Work*). Every question
  names a gold phrase that is verified verbatim in the page before the run.
- **20 out-of-corpus** questions about things the library does not contain.
- **10 near-miss** questions where the topic is in the library and the fact is not, which is the class
  the study does not have and the one SQuAD 2.0 trained models are documented to fail
  (Sulem, Hay and Roth, Findings of EMNLP 2021, https://aclanthology.org/2021.findings-emnlp.385/).

One near-miss item was replaced after the first run: "how long does it take to learn rust ownership"
is answered by the page ("it does take some time to get used to"), so it measured nothing. It is now
"how many chapters are in the rust book". The frozen file holds the replacement, and the run reported
below is the one over the frozen file; the earlier run is not reported anywhere and its numbers are
not used.

## How it is scored

The study's metric, not ours: **did the returned sentence contain the gold phrase**, reported over
answered questions. Refusal is reported separately, over out-of-corpus and over near-miss.

Pipeline under test: BM25 over 700-character paragraphs (the app's own tokenizer and constants) takes
the top paragraph; MobileBERT SQuAD 2.0 int8 reads question and paragraph and returns a span or the
no-answer score; the returned sentence is the sentence the span sits in.

## Results, MobileBERT SQuAD2 int8, 384 tokens

| measure | this system | Ushno baseline |
| --- | --- | --- |
| in-corpus answered | 23/30 | 29/30 |
| returned sentence contains the gold phrase, over answered | **17/23 = 73.9%** | 12/29 = 41.4% |
| the same, over all 30 in-corpus | 17/30 = 56.7% | - |
| the top paragraph contained the gold phrase | 23/30 = 76.7% (the ceiling) | - |
| out-of-corpus refused | 19/20 | 18/20 |
| near-miss refused | 9/10 | not measured |

The two refusals that failed:

- "what is compound interest" was answered with "If you do work that compounds, you'll get
  exponential growth." A lexical collision, and the kind a bag-of-words first stage will always allow.
- "how many chapters are in the rust book" was answered with a sentence that states no count.

Sentence unit instead of paragraph (top three paragraphs, every sentence read at 160 tokens):
answered 16/30, **12/16 = 75.0%** contained the gold phrase, refusals unchanged at 19/20 and 9/10.
Precision per answer is the same; it answers fewer questions and needs 675 reader passes instead of
54, so it is not cheaper without an embedding prefilter over sentences.

## What this does and does not establish

It establishes what this pipeline does on three pages, with the denominators above. It does **not**
establish that it beats the published 41.4%: that figure came from a different chunk, a different
corpus and a different question set, and on matched chunks the two methods are indistinguishable
(`matched-comparison.md`). Nor does it establish phone latency, which was not measured on a phone.

## Speed, measured on this machine

One vCPU (Xeon Platinum 8375C, AVX-512 VNNI). int8 dynamic 161 ms per 384-token passage, static-shape
384 int8 172 ms, fp32 232 ms. Threads 1 and default are identical because there is one core, so
threading could not be tested here. XNNPACK is not registered in this Python onnxruntime build (only
Azure and CPU execution providers), so the one optimisation the brief asked for could not be tried on
this box; it exists on Android and that is where it belongs.

By layer arithmetic MobileBERT is about 3.6 GFLOP at 384 tokens (24 layers, hidden 128, bottleneck
512), which puts this machine at roughly 20 GFLOP/s effective on one core. The 1.26 GFLOP figure in
the brief would put it at 7.8, which is too low for this core, so the FLOP estimate is the likelier
error rather than the harness.

