# The ceiling arm: what was run, and why it is not a result yet

2026-12-22. `ceiling.py`, `openai/gpt-oss-120b` on the free tier available to this project, temperature 0,
one call per item, the passage that contains the gold phrase, the answer scored the paper's way (does it
contain the gold phrase) and recorded verbatim.

## What came back

Two runs, both cut short:

| run | items attempted | answered | refused | answer contained the gold |
| --- | --- | --- | --- | --- |
| 1 | 40 | 10 | 0 | 3/10 |
| 2 (`--limit 10`) | 10 | 4 | 0 | 1/4 |

Everything after item 10 in run 1 and item 4 in run 2 came back `429` from the provider's rate limiter.
Of the answers that did arrive, several were empty or a single word: one item returned `Some`, another
returned an empty string. That is the model's reasoning tokens eating a 120-token cap, not a refusal.

## Why it is not a result

Three reasons, and the first is enough.

1. Ten of forty items is not a ceiling over the class, and the four-to-ten that answered are the first
   items in the file, which are the Rust and vault pages, so the sample is not spread over the corpus.
2. A generative model paraphrases. Gold-phrase containment is the right metric for an extractive arm that
   is asked to return a sentence, and the wrong metric for a model that is asked a question: a correct
   paraphrase scores as a miss. The ten answers need a human score before either number means anything.
3. Empty and truncated completions are indistinguishable from wrong answers in the tally above.

## What would finish it

A larger token cap, paced requests (the free tier allows a handful per minute), and a human or
independent score of the answers rather than a string match. Until then the report says the ceiling is
not established, and nothing here is published. This file stays unpublished: the citable artifact is the
report in `docs/paper/elliptical-questions.md`, and this is the working record of the runs behind it.

## The class-balanced draw, 2026-12-22

The draw `ceiling_balanced.py` builds was meant for `openai/gpt-oss-120b`, the model the rest of the
ceiling used. It could not run there: that model is out of requests per day, and the API says so with
`x-ratelimit-limit-requests 100`, `x-ratelimit-remaining-requests 0`, `x-ratelimit-reset-requests 24h0m0s`
and a message naming the daily limit, 100 used of 100. One earlier attempt at the same draw got three
answers and then `429` on the rest, which is what the two error rows in `ceiling_balanced.json` are; those
rows are dropped on the next run rather than kept, because a rate-limited call recorded as a row would make
`--resume` skip the question forever.

The draw ran on `openai/gpt-oss-20b` instead, into `ceiling_balanced_20b.json`, so nothing mixes with the
120b rows. Fifteen items, five per class: five elliptical handed the passage that contains the answer, five
out-of-corpus and five near-miss handed the passage BM25 ranks first. Result: ten of ten unanswerable items
refused, five of five elliptical items answered.

The fifteen items went to a blind score against the passages only, without the class labels and in shuffled
order: five supported, zero partial, zero unsupported, ten correct refusals. Each of the five answers is the
passage's own sentence, lifted whole or with a word dropped.

What this does not establish on its own: fifteen items from one draw is not a general refusal rate, and the
20b result could not be attributed to the model while the item set had also changed from the 120b attempt.
That was settled later, when the 120b draw completed on the same fifteen items: both models refused ten of ten
and answered five of five, and the blind comparison found the answers word for word identical. The report makes
that comparison narrowly, with both counts and both intervals, and stops at the absence of an observed
difference.

Both draws ran against Groq, at the same endpoint and with the same key: the 120b limited by its daily request
budget and the 20b not, so the two runs share a provider and differ in model and in how their requests were
paced.

