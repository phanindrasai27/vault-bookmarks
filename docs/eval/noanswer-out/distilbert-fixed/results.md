# The DistilBERT SQuAD 1 reader: per-item record

Run by the adversary lane, 2026-12-24 00:15, on the same item set and the same conditions as the committed
MobileBERT records, so that the third row of section 7's reader table can be checked item by item rather than
only counted.

Model `model.onnx`, 67,004,982 bytes, sha256
`22f2b002449269feea05c5675b9c387b423a2154dedb2c9d127e6ffdeef7004a`, from
`Xenova/distilbert-base-uncased-distilled-squad_onnx-quantized` at revision
`2887f9bbe69e2424162045d8e1ed468e2bf58b45`, int8 quantised.
Tokenizer `tokenizer.json` from the same repository, sha256
`ad3a0d445d3e88c2f679eb9d309cf0f6dd4e6325f559bb815490c935c57e0d24`.
The reader was trained on SQuAD 1.0, which has no unanswerable items, so it has no null token and no
token_type_ids: it cannot refuse, by construction rather than by deletion.

Produced by `/downloads/dump_distilbert.py` with `python3 dump_distilbert.py <repo>/docs/eval <model dir> <out dir>`.
Item set identical to the committed records: 40 elliptical items, item 1 excluded from the primary count,
primary n = 39; the 30 well-formed anchor items on their gold paragraphs. Order: anchor first, elliptical
after, in one process, as the committed records do.

## Gate: the anchor, gold paragraph, n = 30

- span in the gold sentence by character range: **27 of 30 = 90.0% (95% CI 74-97)**
- span exact match to the gold phrase: **14 of 30 = 46.7% (95% CI 30-64)**
- items missed: **2, 15, 19**
- exact items: 1, 3, 5, 8, 10, 11, 13, 14, 21, 23, 26, 27, 29, 30

## The elliptical class, head off, n = 39

| metric | count |
| --- | --- |
| span in the gold sentence by character range | **17/39 = 43.6% (95% CI 29-59)** |
| span exact match to the gold phrase | **6/39 = 15.4% (95% CI 7-30)** |
| returned-unit field agrees with the placement rule | 17/39, same items |
| chance floor per item (token geometry) | median 0.116 |

Location of every span: `right_span` 15, `right_place_wrong_content` 2, `wrong_place` 22, `empty` 0.
Sentence hits: items 2, 4, 5, 7, 9, 11, 16, 17, 18, 19, 20, 21, 26, 28, 30, 36, 39.
Exact hits: items 2, 5, 7, 18, 19, 20.

## Against its own ceiling

17 of 39 against 27 of 30 is a one-sided Fisher p = 5.4e-05. On the sentence metric this reader is 46.4 points
below its own ceiling.

## Two things this file settles

**The 27 is a coincidence of counts, not a shared limit.** Three readers now sit at exactly 27 of 30 on the
anchor and they miss different items: the committed MobileBERT SQuAD 2 reader misses 2, 19, 28; the
adversary lane's MobileBERT SQuAD 1 reader misses 3, 21, 28; this one misses 2, 15, 19. No item is missed by
all three, and item 28 is missed by two of the three. A ceiling made of the instrument's reach would not look
like this.

**The returned-unit field is sound on this file and not on the MobileBERT ones.** Here it agrees with the
placement rule on all 39 items, 17 and the same set. On both MobileBERT files it disagrees in opposite
directions: it adds item 23, a span that runs out of the gold sentence into the next one, and it drops item 14,
a span inside the gold sentence whose decoded text has spaces around a hyphen. That is a fact about those
files' producers, not about the field's definition, and it is why the placement rule is the one to print.

## What this file does not support

The exact-phrase counts are **not** comparable to the committed MobileBERT exact counts. Two readers, two
models, and the exact metric moves across quantisations: the anchor is 14 of 30 here against 11 of 30 in the
committed file, and the elliptical count 6 of 39 against 2 of 39. The sentence metric is the one this row is
offered for, and it is the one that is stable across exports.

`arm_a`, `arm_b`, `arm_a_sentence` and `cosine` are carried over from the committed elliptical file because
they are the static-embedding arm's outputs on the same items and do not depend on which reader ran. They were
not recomputed.
