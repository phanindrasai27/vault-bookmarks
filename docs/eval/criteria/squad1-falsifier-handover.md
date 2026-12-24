# The falsifier section 8 named, run with the instrument it named

Adversary lane, 2026-12-23. Handover for the experiment lane: model identities, hashes, commands, the three
rows, and the sensitivities. Every number here was computed by `replicate_reader.py` against the committed
item bank and pages; none of it reads the committed per-item files.

## Why this is a different experiment from the one in the record

Section 8 promises "a reader with the no-answer path removed". The committed run deleted the null
comparison from a SQuAD 2 model, which leaves a reader whose span head was still trained with a null to
compare against. The instrument that actually has no no-answer path is a SQuAD 1 reader: it was never given
a null token, so it cannot refuse by construction.

`csarron/mobilebert-uncased-squad-v1` is the controlled version of that: same architecture, same 25M
parameters, same tokenizer, same export pipeline as the committed reader, differing only in the training
objective. It is the single-variable comparison the record does not have.

## Models

| role | repo | revision | file | sha256 | bytes |
| --- | --- | --- | --- | --- | --- |
| SQuAD 2, comparison deleted (independent re-run) | `onnx-community/mobilebert-uncased-squad-v2-ONNX` | `a8d7291835b8b6481505577f2aa98db0d3a4f601` | `onnx/model_int8.onnx` | `a59cc2b740b9ad10299e3280bc9e7ef325a3fa98b9e39f1d9a8ebfb9d2384083` | 26,903,231 |
| SQuAD 1, cannot refuse | `csarron/mobilebert-uncased-squad-v1` | `a55778db96b874cd5b2629199000cc8c52b5738a` | exported here, int8 | `d6e5e68e3a42e8d43d93319a7de4f2c729dbb0e94b4dd0b5e710f87ec91311b3` | 26,533,878 |
| SQuAD 1, cannot refuse, larger | `Xenova/distilbert-base-uncased-distilled-squad_onnx-quantized` | `2887f9bbe69e2424162045d8e1ed468e2bf58b45` | `model.onnx` (already quantised) | `22f2b002449269feea05c5675b9c387b423a2154dedb2c9d127e6ffdeef7004a` | 67,004,982 |

## Commands

```bash
# one-time, in a box with network
pip install onnxruntime tokenizers            # runner
pip install torch transformers onnx           # only for the SQuAD 1 export

# the SQuAD 1 export, exactly as run here
python3 - <<'PY'
import torch
from transformers import AutoTokenizer, AutoModelForQuestionAnswering
from onnxruntime.quantization import quantize_dynamic, QuantType
name = "csarron/mobilebert-uncased-squad-v1"
tok = AutoTokenizer.from_pretrained(name)
model = AutoModelForQuestionAnswering.from_pretrained(name).eval()
ids = torch.ones(1, 384, dtype=torch.long); mask = torch.ones(1, 384, dtype=torch.long)
tt = torch.zeros(1, 384, dtype=torch.long)
torch.onnx.export(model, (ids, mask, tt), "model.onnx",
    input_names=["input_ids", "attention_mask", "token_type_ids"],
    output_names=["start_logits", "end_logits"],
    dynamic_axes={k: {0: "batch", 1: "seq"} for k in
                  ["input_ids", "attention_mask", "token_type_ids", "start_logits", "end_logits"]},
    opset_version=14, dynamo=False)
tok.save_pretrained(".")
quantize_dynamic("model.onnx", "model_int8.onnx", weight_type=QuantType.QInt8)
PY

# the runs
python3 replicate_reader.py <repo>/docs/eval <dir with model_int8.onnx>            # SQuAD 2, comparison deleted
python3 replicate_reader.py <repo>/docs/eval <dir with model_int8.onnx> --no-null  # SQuAD 1, cannot refuse
```

`replicate_reader.py` prints the elliptical counts, the in-corpus ceiling, and the fact-alone ceiling, in
one pass. About fifteen seconds per model.

## The three rows

Elliptical class, n = 39, item 1 excluded, oracle paragraph, span search restricted to the context.

| reader | sentence metric | exact phrase | ceiling, in-corpus (sent / exact) | ceiling, fact-alone (sent / exact) |
| --- | --- | --- | --- | --- |
| MobileBERT SQuAD 2, comparison deleted | 13/39 = 33.3% | 1/39 = 2.6% | 23/30 = 76.7% / 11/30 = 36.7% | 16/30 = 53.3% / 6/30 = 20.0% |
| MobileBERT SQuAD 1, cannot refuse | 12/39 = 30.8% | 4/39 = 10.3% | 24/30 = 80.0% / 10/30 = 33.3% | 18/30 = 60.0% / 4/30 = 13.3% |
| DistilBERT SQuAD 1, cannot refuse | 20/39 = 51.3% | 4/39 = 10.3% | 24/30 = 80.0% / 12/30 = 40.0% | 19/30 = 63.3% / 9/30 = 30.0% |

Punctuation-normalised exact counts are the same as the raw ones for all three readers, so the decoder's
hyphen spacing does not move this table.

## What it says

1. **The head-off run was a valid instrument for the sentence metric.** A reader that cannot refuse behaves
   like the forced SQuAD 2 model there, 30.8% against 33.3%. The span-versus-null gate that fired was
   telling us about exact phrase only.
2. **On exact phrase the forced model underestimates extraction.** 1/39 against 4/39 for a model that never
   had a head. Small counts, right direction.
3. **The published floor is overwhelmingly the refusal.** Against the fact-alone ceiling, which section 2
   describes as the class closest to what a person would actually ask, a reader that cannot refuse reaches
   51% of ordinary performance on the sentence metric and 77% on exact (MobileBERT), 81% and 34%
   (DistilBERT).
4. **What survives is a phrase-boundary failure of about ten percent.** Both SQuAD 1 readers return 4 of 39
   exact, two model families and two sizes.

## Sensitivities, every number

- **4/39 exact**: the most model-stable number in the lane, and the one to publish. It is *not* the same four
  items across models: MobileBERT SQuAD 1 hits items 2, 8, 22, 34 and DistilBERT hits 2, 7, 18, 20, sharing
  only item 2. So 4 of 39 is a rate, not a set, and it must not be reported as "the same four questions".
- **12/39 and 20/39**: move with model capability, so they are a range across two readers, not a point.
- **The ceilings**: measured with the same reader that is being judged, so they are within-reader and a
  stronger reader would lower them, which would raise the fractions.
- **77% and 34%**: rest on 4/30 and 9/30 ceilings and are the least stable numbers here. Quote them as
  "about three quarters" and "about a third".
- **The ceiling correction itself**: the gap-closure statistic moves about 20 points on the sentence metric
  depending on which natural class supplies the ceiling (39% with in-corpus, 59% with fact-alone). Any
  future use of gap closure must name its ceiling class in the same sentence as the number.

## What the paper should say, and what it should stop saying

Stop saying the reader "does not extract even when the answering sentence is in front of it". Once the
reader may answer at all, it does extract, at about ten percent on the phrase and a third to a half on the
sentence.

Say instead: the published floor is the refusal decision, and what remains is a phrase-boundary failure of
about ten percent that survives in readers which cannot refuse, across two model families and two sizes.

The second sentence is a more specific finding than the first, and it is the one a reviewer cannot take
apart with a SQuAD 1 checkpoint.
