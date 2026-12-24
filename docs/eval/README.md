# The eval scripts

Every number in `docs/paper/` is produced by a script in this directory. The question files here are
frozen inputs, not generated output; the pages the scripts read are in `pages/`.

## The archive, and which text is current

The report is archived at https://doi.org/10.5281/zenodo.25517989, and the concept DOI
https://doi.org/10.5281/zenodo.25517988 resolves to the newest version. The archive is a snapshot: the one
there predates the corrections in this tree, and its paper says fourteen of forty where this tree says
twelve of thirty-eight. Where the two disagree, this repository is the current text. Re-running the
measurements starts here, not there.

## What is here

| file | what it does |
| --- | --- |
| `pages/` | the three pages the measurements read, with their sources and licences in `pages/LICENSES.md` |
| `battery.json` | the frozen 60-question battery: 30 in-corpus, 20 out-of-corpus, 10 near-miss |
| `battery_build.py` | rebuilds it, and refuses to write if a gold phrase is not verbatim in its page |
| `battery_run.py` | the reader over the battery: coverage, conditional accuracy, refusals, ms per pass |
| `paraphrase.json` | the frozen elliptical class, forty items, with gold phrase, gold sentence and measured overlap |
| `paraphrase_build.py` | rebuilds the ten-item pilot and prints it; `--verify` checks all forty committed items against their pages; it writes nothing |
| `arms.py` | the three arms (published method, split, full pipeline) on both classes |
| `matched.py` | their method and ours on identical chunks, and each with its own retrieval |
| `oracle.py` | the oracle-paragraph control: the paragraph containing the gold, handed to each arm |
| `noanswer.py` | the falsifier: the same reader on the same oracle paragraphs with the no-answer path removed and the span search masked, both conditions in one process; `python3 docs/eval/noanswer.py --models <dir with mobilebert-qa-int8.onnx and mb-tok/> --scorer fixed --out noanswer-out` writes `results.md` and the per-item logs, and `--scorer paper` reproduces the frozen record |
| `ceiling.py` | the ceiling arm: a large hosted model on the same oracle paragraphs. Needs a key and a network call; no run of it is committed, so the report claims no ceiling |
| `ceiling_balanced.py`, `draw_one.py` | the class-balanced draw for that arm, in one batch and one item per invocation |
| `coverage_sweep.py` | coverage on the shipped metric for all 174 questions in eight classes, with the threshold table |
| `traps.json` | the ten vocabulary traps, moved out of `matched.py` so every runner reads the same ten |
| `appextract.py` | the app's HTML-to-text reduction, in Python, so the pages become the same passages |
| `ceiling-run.md`, `matched-comparison.md`, `paraphrase-and-arms.md`, `reader-battery.md` | the run records, including the ones a later run superseded and the corrections that superseded them |
| `runs/falsifier-no-answer-removed.md`, `runs/falsifier-elliptical-per-item.json`, `runs/falsifier-anchor-per-item.json` | the falsifier's record: the run summary with its gate tables, and the two per-item logs that hold the row behind every rate, with the paragraph hash, context start, span offsets, span score and null score |
| `runs/oracle-masked.txt`, `runs/oracle-unmasked.txt` | the two oracle runs' full output, whose counter lines carry the span-position figure: 70 of 80 reader calls outside the context unmasked, 0 of 80 masked, with identical decision counts |
| `noanswer-out/distilbert-fixed/` | the third reader's anchor and elliptical runs in one process: `dump_distilbert.py` on the Xenova distilbert community export, model sha256 `22f2b002`, 67,004,982 bytes, export revision `2887f9bb`; the run summary and both per-item logs, the anchor being the ceiling that row gets in section 9 |
| `runs/open-defect-cross-model-rows.md` | the record of a disagreement between a second model export's counts and this one's, resolved as two quantisations rather than a decoder defect |

## What they need

Python 3.10 with `onnxruntime`, `transformers` and `model2vec`, and two model exports in the working
directory:

- `mobilebert-qa-int8.onnx` and `mb-tok/`, from `csarron/mobilebert-uncased-squad-v2`, exported and
  dynamically quantised to int8 (30,511,266 bytes, the file the committed run records name);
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

That writes the fp32 export, the int8 file the arms load, and the tokenizer directory. The bytes depend on
the exporter: with torch 2.14 and onnxruntime 1.23 this gives the 30,511,266-byte file the committed run
records name, so the recipe reproduces the model's behaviour and not a fixed digest. It was checked by running
the rebuilt file and the export the published runs used - a different, 26.6 MB file that is not in this
repository - over the first ten in-corpus items, and the predicted spans are identical on ten of ten.

So the sweep and the battery builders run from a checkout with no model files at all, and the arms need this
export step before they will start.

The scripts read the pages from `docs/eval/pages/` and the batteries from this directory, so they run from
anywhere; only the model files are looked up relative to the working directory. Both can be overridden:
`EVAL_WORKDIR` sets the working directory the scripts change into, and `EVAL_CLIPS` sets the directory the
three pages are read from. Without them the working directory is the script's own directory and the pages
come from `pages/`. Run them from the directory holding the models:

    cd <models>
    python3 <repo>/docs/eval/oracle.py
    python3 <repo>/docs/eval/ceiling.py --models .

`ceiling.py` is the only one that needs a network call and a key: it asks a large hosted model the same
questions over the same paragraphs, which is the only way to tell a hard question from a broken gold.

## What was wrong here before

`battery_run.py` reported the retrieval hit only for the in-corpus class, so the elliptical class's
retrieval row had no committed producer; `oracle.py` computes it. `appextract.py` was never committed, so
no runner could be run from this directory at all.

A later review caught four more, all fixed here. This file pointed a reader at the archive as the latest
version when the archive is the older text. It said `battery_build.py` refuses a gold phrase it cannot find
verbatim when the code warned and wrote anyway, and the warning was wrong: the check compared raw bytes, so
seven phrases that carry a line break or a typographic apostrophe in the page counted as missing. It said
`paraphrase_build.py` regenerates the elliptical class when it rebuilds ten items and used to write them
over the forty. And the three pages sat inside the app's test resources, which belong to the app, with no
licence note anywhere.
