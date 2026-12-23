# The eval scripts

Everything in `docs/paper/` is regenerated from these files. They are the record, not a demo: a number
that cannot be produced by one of them is not claimed anywhere.

The latest version of the archived report and this code is at https://doi.org/10.5281/zenodo.25517988, the
concept DOI, which resolves to the newest version rather than to a frozen one. Re-running the measurements
should start there.

## What is here

| file | what it does |
| --- | --- |
| `battery.json` | the frozen 60-question battery: 30 in-corpus, 20 out-of-corpus, 10 near-miss |
| `battery_build.py` | regenerates it and refuses a gold phrase that is not verbatim in its page |
| `battery_run.py` | the reader over the battery: coverage, conditional accuracy, refusals, ms per pass |
| `paraphrase.json` | the frozen elliptical class, with its gold phrase, gold sentence and measured overlap |
| `paraphrase_build.py` | regenerates it, verifies every gold verbatim and every question's zero overlap |
| `arms.py` | the three arms (published method, split, full pipeline) on both classes |
| `matched.py` | their method and ours on identical chunks, and each with its own retrieval |
| `oracle.py` | the oracle-paragraph control: the paragraph containing the gold, handed to each arm |
| `ceiling.py` | the ceiling arm: a large hosted model on the same oracle paragraphs |
| `coverage_sweep.py` | coverage on the shipped metric for all 115 questions in six classes, with the threshold table |
| `traps.json` | the ten vocabulary traps, moved out of `matched.py` so every runner reads the same ten |
| `appextract.py` | the app's HTML-to-text reduction, in Python, so the pages become the same passages |

## What they need

Python 3.10 with `onnxruntime`, `transformers` and `model2vec`, and two model exports in the working
directory:

- `mobilebert-qa-int8.onnx` and `mb-tok/`, from `csarron/mobilebert-uncased-squad-v2`, exported and
  dynamically quantised to int8 (26.6 MB);
- `minishlab/potion-base-8M`, which `model2vec` fetches by name.

## Rebuilding the reader model

Neither `mobilebert-qa-int8.onnx` nor `mb-tok/` is in this repository. Both are built from
`csarron/mobilebert-uncased-squad-v2` at revision `6d49c30d06c6042041039f6fe076b011f0c2053c`, exported to
ONNX and quantised to int8 with onnxruntime:

    python3 - <<'PY'
    import torch
    from transformers import AutoModelForQuestionAnswering, AutoTokenizer
    from onnxruntime.quantization import quantize_dynamic, QuantType

    REV = "6d49c30d06c6042041039f6fe076b011f0c2053c"
    name = "csarron/mobilebert-uncased-squad-v2"
    tok = AutoTokenizer.from_pretrained(name, revision=REV)
    model = AutoModelForQuestionAnswering.from_pretrained(name, revision=REV).eval()
    shape = (1, 384)
    ids = torch.ones(shape, dtype=torch.long)
    mask = torch.ones(shape, dtype=torch.long)
    types = torch.zeros(shape, dtype=torch.long)
    torch.onnx.export(model, (ids, mask, types), "mobilebert-qa.onnx",
                      input_names=["input_ids", "attention_mask", "token_type_ids"],
                      output_names=["start_logits", "end_logits"],
                      dynamic_axes={"input_ids": {0: "b", 1: "n"}, "attention_mask": {0: "b", 1: "n"},
                                    "token_type_ids": {0: "b", 1: "n"}, "start_logits": {0: "b", 1: "n"},
                                    "end_logits": {0: "b", 1: "n"}}, opset_version=14)
    quantize_dynamic("mobilebert-qa.onnx", "mobilebert-qa-int8.onnx", weight_type=QuantType.QInt8)
    tok.save_pretrained("mb-tok")
    PY

That writes the fp32 export, the int8 file the arms load, and the tokenizer directory. The sizes depend on
the exporter: with torch 2.14 and onnxruntime 1.23 this gives a 30.5 MB int8 file where the runs used a
26.6 MB one, so the recipe reproduces the model's behaviour rather than its bytes. It was checked by running
both files over the first ten in-corpus items, and the predicted spans are identical on ten of ten.

So the sweep and the battery builders run from a checkout with no model files at all, and the arms need this
export step before they will start.

The scripts read the pages from `app/src/test/resources/clips/` and the batteries from this directory,
so they run from anywhere; only the model files are looked up relative to the working directory. Both can be
overridden: `EVAL_WORKDIR` sets the working directory the scripts change into, and `EVAL_CLIPS` sets the
directory the three pages are read from. Without them the working directory is the script's own directory and
the clips come from the repository. Run them from the directory holding the models:

    cd <models>
    python3 <repo>/docs/eval/oracle.py
    python3 <repo>/docs/eval/ceiling.py --models .

`ceiling.py` is the only one that needs a network call and a key: it asks a large hosted model the same
questions over the same paragraphs, which is the only way to tell a hard question from a broken gold.

## What was wrong here before

Two things, both caught in review. `battery_run.py` reported the retrieval hit only for the in-corpus
class, so the elliptical class's retrieval row had no committed producer; `oracle.py` computes it. And
`appextract.py` was never committed, so no runner could be run from this directory at all.

