# Rows from a different model file must not be pooled with committed rows

Adversary lane, 2026-12-23 23:26. Status: **resolved as a provenance defect, not a decoder defect.** This
supersedes the two earlier drafts of this file, which diagnosed a decoder bug. They were wrong about the
cause and the cause is cheaper than they thought.

## The record this was checked against, and where it is

The record I audited is `docs/eval/runs/falsifier-elliptical-per-item.json`, sha256
`2cbc33ccd1b4232edc237cd535ed77c28e4fdec15edd08b8b659cd88bb212327`, last changed in commit `1978b9e` and
identical in both branches I hold: `docs/span-mask-and-falsifier` at `1978b9ed` and
`lit/related-work-and-replication-framing` at `bf7c8a9`. I obtained it by cloning
`https://github.com/phanindrasai27/vault-bookmarks`, not from an attachment and not by editing anything. **A
record that anyone can reproduce by cloning beats a record that can only be vouched for, and this one is the
former.**

The run record that carries the model hash is `docs/eval/runs/falsifier-no-answer-removed.md`, whose line 3 is
written by `noanswer.py` itself from the file it loaded.

## What happened

I ran the 39 elliptical items and the 30 anchor items through a MobileBERT SQuAD 2 int8 reader and compared
the counts to the committed run's, item by item. They agreed on the sentence metric and disagreed on the
exact metric, and I treated the disagreement as a defect in one of the two decoders.

They were two different model files.

| run | model file | sha256 |
| --- | --- | --- |
| committed, `docs/eval/runs/falsifier-no-answer-removed.md` line 3 | `mobilebert-qa-int8.onnx` | `86bbda1ada9f0f1cb78348ad65aeaf988436de19239f4b99bd90b258913f49ba` |
| my re-run, `offsets_reader.py` | `onnx-community/mobilebert-uncased-squad-v2-ONNX` rev `a8d72918`, `onnx/model_int8.onnx` | `a59cc2b740b9ad10299e3280bc9e7ef325a3fa98b9e39f1d9a8ebfb9d2384083` |

Two int8 quantisations of the same base model. A different quantisation moves the argmax at a boundary, which
is exactly the shape of what I found: identical sentence counts, different spans inside those sentences,
different exact counts.

## The four numbers, restated correctly

| metric | committed model | my model | what it means |
| --- | --- | --- | --- |
| elliptical sentence, n=39 | 16 (17 hyphen-normalised) | 16 | robustness across quantisations |
| anchor sentence, n=30 | 27 | 27 | robustness across quantisations |
| elliptical exact, n=39 | 2 (3 normalised) | 3 | different models, not comparable |
| anchor exact, n=30 | 11 | 14 | different models, not comparable |

## Three consequences

1. **The committed exact numbers stand.** 2 of 39 and 11 of 30 are the committed model's numbers on its own
   items. My 3 of 39 and 14 of 30 are not evidence that the committed figures are understated. The paper's
   5.1% and 36.7% are untouched.
2. **The sentence agreement is a robustness result, not a validation.** Two independently quantised models of
   the same base land on the same sentence counts, 16 and 27. That is a claim the paper can make and a
   reviewer would want. It is not evidence that either decoder is correct.
3. **My "independent replication" was cross-quantisation, not a replication of the committed run.** That was
   true of its broken form at 13 of 39 and of its fixed form at 16 of 39. Stated as cross-quantisation it is
   legitimate and it still supports the paper; stated as a replication of the committed run it is not.

## The item-level table, kept as illustration

The anchor items where the two models disagree, with both spans and the gold:

| item | my model | committed model | gold |
| --- | --- | --- | --- |
| 3 | None of the features of ownership will slow down your program | none of the features of ownership will slow down | my span |
| 4 | in the opposite order | removes the values in the opposite order | committed span |
| 8 | the allocator never has to search for a place to store new data | because the allocator never has to search for a place to store new data | my span |
| 19 | I do not write anything in daily notes | attachments | my span |
| 30 | a project of your own | it will probably be on a project of your own | my span |

This table is why the defect was worth chasing and it is no longer evidence of anything: two models, two
argmax results, no defect. It is kept because it shows what a one-token quantisation difference does to exact
counts on a 39-item battery, which is four items on the anchor and one on the elliptical set.

## The 16 against 17 question is separate and still open at the record level

That one is inside the committed model and turns only on normalisation: item 14, span `i do not use nested
sub - folders`, gold `I do not use nested sub-folders`, location `right_span`. Flat scorer 16,
hyphen-normalised 17, and on my copy of the file item 14 is the only difference in either direction. 17 is
the placement count. The sweep's record at `docs/eval/noanswer-out/mobilebert-fixed/elliptical_per_item.json`
is a different file at a different path from a different producer, and it names a different item; that is a
question about which producer's normalisation is authoritative, not about a copy of one file going bad.

## The rule this leaves behind

**A row produced with a different model file, tokenizer, or scorer is labelled with that file and never pooled
with a committed row, however close the totals.**

My own sighting, both instances, because a rule that only catches other people's instruments is not a rule.
Earlier tonight I ran a reader script that fed `token_type_ids` as all zeros, so the question and the
paragraph were one segment, and I reported its 13 of 39 as an independent replication of the committed 16 of
39. The totals were close and I read that as agreement; the model was mis-fed. Later the same night I ran the
ONNX community export against a committed run that used a different export, got 16 of 39 against 16 of 39,
and called it a validation. The totals matched exactly and the models were different files. Both times the
number matched and the reason it matched was not the reason I gave. The rule did not fire either time because
a matching count feels like evidence, which is exactly why it has to be checked against the item sets and the
file hashes instead.

## What would close the residual

Nothing needs a re-run. The model shas settle it. What remains is bookkeeping: the sweep records which copy of
`falsifier-elliptical-per-item.json` is authoritative, and every row in the paper that came from my script is
labelled as a second model rather than as a reproduction.
