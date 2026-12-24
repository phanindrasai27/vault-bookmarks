# Open defect: my reader script and the committed run decode different spans

Adversary lane, 2026-12-23 23:25. Status: **open**. This file supersedes the first draft of the same name
written twenty minutes earlier, which got the diagnosis wrong.

The script is `/downloads/offsets_reader.py`. It uses correct token_type_ids, token offset mappings, and a
sentence metric computed from character ranges against the gold sentence. The model is the committed int8
export, `onnx-community/mobilebert-uncased-squad-v2-ONNX` rev `a8d72918`, `onnx/model_int8.onnx` sha
`a59cc2b7...`, 26,903,231 B, on the committed 39 elliptical items and 30 anchor items.

## The four numbers

| metric | committed scorer | my script | agree |
| --- | --- | --- | --- |
| elliptical sentence, n=39 | 16 (17 hyphen-normalised) | 16 | count yes, items no |
| anchor sentence, n=30 | 27 (offset labels), 25 (first-match text) | 27 | count yes, items untested |
| elliptical exact, n=39 | 2 (3 normalised) | 3 | no |
| anchor exact, n=30 | 11 | 14 | no |

## 16 against 17 is resolved, and it is one item

Item 14. Decoded span `i do not use nested sub - folders`, gold phrase `I do not use nested sub-folders`,
location label `right_span`. The span is in the gold sentence; spaces around the hyphen defeat the
comparison. The flat scorer gives 16 items and the hyphen-normalised scorer gives 17, and item 14 is the only
difference in either direction. **17 is the placement count; 16 is the artefact-suppressed one.** The paper
should print one of them with a label, not 16 in the headline and 17 in the body.

## 16 against 16 is not resolved, and it is four items

Same count, different items. My script counts items 11 and 25; the committed scorer counts 16 and 23; neither
counts the other's pair. So my earlier claim that the script "returns exactly the committed run's numbers"
was a count match, not an item match, and it was stated as the stronger thing. It is not a validation of the
decode, only of the aggregate.

## The exact rows: five items, and what to do about them

The anchor items where the two runs disagree, with both spans and the gold:

| item | my span | committed span | gold |
| --- | --- | --- | --- |
| 3 | None of the features of ownership will slow down your program | none of the features of ownership will slow down | same as my span |
| 4 | in the opposite order | removes the values in the opposite order | same as committed span |
| 8 | the allocator never has to search for a place to store new data | because the allocator never has to search for a place to store new data | same as my span |
| 19 | I do not write anything in daily notes | attachments | same as my span |
| 30 | a project of your own | it will probably be on a project of your own | same as my span |

Both decoders return contiguous substrings of the paragraph, so this is not a span-to-text conversion bug on
either side. It is two different argmax results on the same model and the same items, which means the inputs
or the candidate sets differ: a different truncation, a different maximum answer length, or an extra
constraint in the committed span search that I have not reproduced from `noanswer.py`.

**The likeliest cause, and the first thing to check.** The committed run tokenises with a transformers
`AutoTokenizer` loaded from `models/mb-tok`, with `truncation=True, padding="max_length", max_length=384`.
My script tokenises with `tokenizers.Tokenizer.from_file` on the ONNX repo's `tokenizer.json`. Two tokenizer
paths can produce different token sequences for the same text, especially around apostrophes and hyphens, and
a one-token difference at a boundary is exactly the shape of this disagreement. If that is the cause, the
defect closes by using the same tokenizer, not by changing the metric.

**The observation that says look, not the number to write.** On the five items where the two runs disagree,
my span equals the gold on four and the committed span on one, and the committed spans carry extra leading
words or are truncated. That is a reason to run the token-index comparison below first. It is not a reason to
print 7.7% and 46.7% in place of 5.1% and 36.7%, and it should not appear as a rate anywhere until the
comparison is done.

## The specific next action

**Compare token indices, do not re-run the model.** For anchor items 3, 4, 8, 19 and 30: tokenise the same
(question, paragraph) pair with `models/mb-tok` through `AutoTokenizer` and with the ONNX repo's
`tokenizer.json` through `tokenizers`, and diff the id sequences. If the ids differ, the tokenizer is the
cause and the fix is to use the committed tokenizer in `offsets_reader.py`. If the ids are identical and the
argmax still differs, the candidate set or the offset handling differs, and `noanswer.py`'s `spans()` is the
thing to diff against `offsets_reader.py`'s loop. Only if both are identical does the committed `exact` field
come into question. That ordering is the whole point: it rules out the cheapest cause first.

Then, and only then: read `noanswer.py`'s span selection and reproduce its constraints in `offsets_reader.py`.
If the exact counts then agree at 2/39 and 11/30, the defect closes and my exact rows become usable.

## What this does not touch, and the one figure it does

The sentence gaps against the 27-of-30 ceiling, the 32-of-37 null comparison, the positional strata and the
gate rows do not depend on which of 16 or 17 prints.

The closure figure does move, and only because its numerator moved. At 16 the sentence closure against the
27-of-30 ceiling is 42.3%. At 17 it is (43.59 - 5.13) / (90.0 - 5.13) = 45.3%. The ceiling is unchanged; the
numerator is the whole of the difference. If the paper prints 17, it prints 45.3%, and the earlier 45.9%
computed on the 25-of-30 ceiling is superseded by both changes together.
