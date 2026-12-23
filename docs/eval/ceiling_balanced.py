"""A class-balanced ceiling draw: the same large model over the classes the gate has to refuse.

The first three batches drew every third elliptical item, so every refusal scored was a refusal on a
question the page answers. That measures the gate's cost and not its benefit: the benefit is refusing what
the corpus cannot support, and no unanswerable question had been put to the ceiling at all.

This draws from three classes on purpose, and says so rather than calling it random:

  * elliptical items not yet answered, the passage that contains the answer;
  * out-of-corpus questions, the passage BM25 ranks first (there is no answer to hand over);
  * near-miss questions, the passage BM25 ranks first, where the topic is in the corpus and the fact is not.

For the last two a refusal is the right behaviour, so the number that matters is how often the large model
declines, which is the number to compare against the small reader's refusals on the same classes.

    GROQ_API_KEY=... python3 <repo>/docs/eval/ceiling_balanced.py --per-class 5
"""
import argparse
import json
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import coverage_sweep as cs  # noqa: E402
from ceiling import ask, DEFAULT_MODEL  # noqa: E402


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--model", default=DEFAULT_MODEL)
    ap.add_argument("--per-class", type=int, default=5)
    ap.add_argument("--sleep", type=float, default=2.0)
    ap.add_argument("--out", default="ceiling_balanced.json")
    args = ap.parse_args()

    key = os.environ.get("GROQ_API_KEY", "").strip()
    if not key:
        sys.exit("GROQ_API_KEY is not set")

    clips, battery, para, traps = cs.load()
    index = cs.Index(cs.fragment(clips))
    done_path = os.path.join(os.environ.get("EVAL_WORKDIR", os.getcwd()), "ceiling_answers.json")
    if os.path.exists(done_path):
        answered = {r["question"] for r in json.load(open(done_path, encoding="utf-8"))}

    rows = []
    if os.path.exists(args.out):
        rows = json.load(open(args.out, encoding="utf-8"))
    # A rate-limited call is not an answer: keeping it in the file would make --resume skip the question
    # forever. Error rows are dropped and retried.
    rows = [r for r in rows if not r["answer"].startswith("ERROR")]
    seen = {r["question"] for r in rows}

    # Elliptical: the passage that contains the answer.
    # cs.DOCS is a list of (clip id, file, title, line, topics); the elliptical items name their page by
    # the same short key battery_build.py used, so map that key to the file here.
    key_to_file = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
    texts = {k: cs.readable(open(os.path.join(cs.CLIPS, f), encoding="utf-8", errors="replace").read())
             for k, f in key_to_file.items()}
    paras = {k: cs.passages(texts[k]) for k in texts}
    todo = []
    for it in para:
        if it["question"] in answered or it["question"] in seen:
            continue
        chunk = next((p for p in paras[it["doc"]] if it["gold_phrase"].lower() in p.lower()), None)
        if chunk:
            todo.append(("elliptical", it["question"], chunk))
    todo = todo[: args.per_class]

    for cls, items in (("out-of-corpus", battery["out_of_corpus"]), ("near-miss", battery["near_miss"])):
        n = 0
        for it in items:
            if n >= args.per_class:
                break
            if it["question"] in seen:
                continue
            _, _, shown = index.coverage(it["question"], with_passage=True)
            if not shown:
                continue
            todo.append((cls, it["question"], shown[0]))
            n += 1

    print("%d to draw: %s" % (len(todo), ", ".join(c for c, _, _ in todo)))
    for cls, question, chunk in todo:
        answer = ask(key, args.model, chunk, question)
        time.sleep(args.sleep)
        rows.append({"class": cls, "question": question, "answer": answer})
        json.dump(rows, open(args.out, "w"), indent=1, ensure_ascii=False)
        verdict = "refused" if "NOT ANSWERABLE" in answer.upper() else answer[:70]
        print("%-14s %-58s %s" % (cls, question[:58], verdict))

    refused = sum(1 for r in rows if "NOT ANSWERABLE" in r["answer"].upper())
    print("\n%d rows, %d refused" % (len(rows), refused))


if __name__ == "__main__":
    main()

