# The MobileBERT SQuAD 1 reader: per-item record

Run by the adversary lane, 2026-12-24 03:14, on the same item set and conditions as the committed MobileBERT
and DistilBERT records, so that the third row of section 7's reader table can be printed and checked item by
item instead of being left out for want of a log.

Model `model_int8.onnx`, 26,533,878 bytes, sha256
`d6e5e68e3a42e8d43d93319a7de4f2c729dbb0e94b4dd0b5e710f87ec91311b3`.
Exported by this lane from `csarron/mobilebert-uncased-squad-v1` at revision
`a55778db96b874cd5b2629199000cc8c52b5738a`: `torch.onnx.export` of the question-answering model with dynamic
axes at opset 14, then `onnxruntime.quantization.quantize_dynamic` to int8. The export script is
`export_mobilebert_squad1.py` beside this file; re-running it reproduces the reader, and the sha above is of
the file these numbers came from.
Tokenizer from the same source, saved with the export.

The reader was trained on SQuAD 1.0, which has no unanswerable items, so it has no null token: it cannot
refuse, by construction rather than by deletion. This is the reader that makes the head-off condition testable
without editing a model, which is what section 7 says the row is for.

Produced by `dump_reader_per_item.py` beside this file, which is generic for BERT-family readers, with
`python3 dump_reader_per_item.py <repo>/docs/eval <model dir> <out dir>`. Item set identical to the committed
records: 40 elliptical items, item 1 excluded, primary n = 39; the 30 anchor items on their gold paragraphs;
anchor first, elliptical after, one process.

## Gate: the anchor, gold paragraph, n = 30

- span in the gold sentence by character range: **27 of 30 = 90.0% (95% CI 74-97)**
- span exact match to the gold phrase: **11 of 30 = 36.7% (95% CI 22-54)**
- items missed: **3, 21, 28**
- exact items: 1, 8, 10, 13, 14, 19, 23, 26, 27, 29, 30

## The elliptical class, head off, n = 39

| metric | count |
| --- | --- |
| span in the gold sentence by character range | **22/39 = 56.4% (95% CI 41-71)** |
| span exact match to the gold phrase | **8/39 = 20.5% (95% CI 11-36)** |
| returned-unit field agrees with the placement rule | 22/39, same items |
| chance floor per item | median 0.116 |

Location of every span: `right_span` 20, `right_place_wrong_content` 2, `wrong_place` 17, `empty` 0.
Sentence hits: items 2, 6, 7, 8, 9, 17, 18, 19, 21, 22, 23, 25, 26, 27, 28, 30, 32, 33, 34, 35, 37, 38.
Exact hits: items 2, 8, 19, 22, 30, 34, 37, 38.

## Against its own ceiling

22 of 39 against 27 of 30 is a one-sided Fisher p = 2.0e-03. This reader sits 33.6 points below its own
ceiling on the sentence metric.

## What the three records now show together

| reader | elliptical sentence | anchor | p against its own ceiling |
| --- | --- | --- | --- |
| MobileBERT SQuAD 1, no refusal path | 22 of 39, 56.4% | 27 of 30 | 2.0e-03 |
| DistilBERT SQuAD 1, no refusal path | 17 of 39, 43.6% | 27 of 30 | 5.4e-05 |
| MobileBERT SQuAD 2.0, comparison deleted | 16 of 39, 41.0% | 27 of 30 | < 0.0001 |

All three sit far below a ceiling of the same count. None is distinguishable from another at thirty-nine
items: 22 against 17 is p = 0.183, 22 against 16 is p = 0.129, and 17 against 16 is p = 0.50, one-sided. The
cross-reader claim is therefore a null, and it is a null with three committed records behind it rather than
two.

**The three 27s are not the same three items.** The committed SQuAD 2.0 file misses 2, 19 and 28; DistilBERT
misses 2, 15 and 19; this reader misses 3, 21 and 28. No item is missed by all three, and items 2, 19 and 28
are each missed by two. The count coincides and the items do not.

**The returned-unit field agrees with the placement rule here**, on all 39 items and the same set, as it does
on the DistilBERT file. It is the two MobileBERT records' producers that disagree, not the field's definition.

## One schema difference from the other four records, and why

This reader has no null token, so there is no head-on condition to record: the elliptical file's `unmasked`
field is `null` for every item rather than a second decode. An earlier revision of this file carried a copy of
the `masked` block under that key, which any tool written against the other four records would have read as a
head-on run, and it would have been false. The anchor file is flat with `location` at the top level, which is
the same shape as the other four anchor records.

## What this record does not support

The exact counts, 8 of 39 and 11 of 30, are not comparable to the other readers' exact counts: three readers,
three models, and the exact metric moves across quantisations and families. This row is offered for the
sentence metric.

`arm_a`, `arm_b`, `arm_a_sentence` and `cosine` are carried over from the committed elliptical file, being the
static-embedding arm's outputs on the same items. They were not recomputed.
