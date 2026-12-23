"""One item of the class-balanced draw, one request, no retries.

A model whose daily request budget refills slowly gives back one request every so often and banks nothing, so
a batch run spends its token and then sits out the window. This takes exactly one item per invocation and is
meant to be called once per token.

    python3 draw_one.py --out ceiling_balanced_120b.json          # draw the next item
    python3 draw_one.py --list                                    # print the fifteen in order, no request
"""
import argparse
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import coverage_sweep as cs  # noqa: E402
from ceiling import ask_once  # noqa: E402

MODEL = "openai/gpt-oss-120b"
KEY_TO_FILE = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}


def todo_items(answered_path):
    clips, battery, para, traps = cs.load()
    index = cs.Index(cs.fragment(clips))
    paras = {k: cs.passages(cs.readable(open(os.path.join(cs.CLIPS, f), encoding="utf-8", errors="replace").read()))
             for k, f in KEY_TO_FILE.items()}
    answered = {r["question"] for r in json.load(open(answered_path))}
    todo = []
    for it in para:
        if it["question"] in answered:
            continue
        chunk = next((p for p in paras[it["doc"]] if it["gold_phrase"].lower() in p.lower()), None)
        if chunk:
            todo.append(("elliptical", it["question"], chunk))
    todo = todo[:5]
    for cls, items in (("out-of-corpus", battery["out_of_corpus"]), ("near-miss", battery["near_miss"])):
        n = 0
        for it in items:
            if n >= 5:
                break
            _, _, shown = index.coverage(it["question"], with_passage=True)
            if not shown:
                continue
            todo.append((cls, it["question"], shown[0][1]))
            n += 1
    return todo


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--model", default=MODEL)
    ap.add_argument("--out", default="ceiling_balanced_120b.json")
    ap.add_argument("--answered", default="ceiling_answers.json")
    ap.add_argument("--max-tokens", type=int, default=800)
    ap.add_argument("--list", action="store_true")
    args = ap.parse_args()

    todo = todo_items(args.answered)
    if args.list:
        for i, (cls, q, _) in enumerate(todo, 1):
            print(i, cls, "|", q)
        return
    rows = []
    if os.path.exists(args.out):
        rows = json.load(open(args.out, encoding="utf-8"))
    rows = [r for r in rows if not r["answer"].startswith("ERROR")]
    done = {r["question"] for r in rows}
    left = [t for t in todo if t[1] not in done]
    if not left:
        json.dump(rows, open(args.out, "w"), indent=1, ensure_ascii=False)
        print("ALL DONE %d of %d" % (len(rows), len(todo)))
        return
    key = os.environ.get("GROQ_API_KEY", "").strip()
    if not key:
        sys.exit("GROQ_API_KEY is not set")
    cls, q, chunk = left[0]
    ans = ask_once(key, args.model, chunk, q, args.max_tokens)
    if ans.startswith("ERROR"):
        print("FAILED %s | %s | %s" % (cls, q[:50], ans[:90]))
        return
    rows.append({"class": cls, "question": q, "answer": ans})
    json.dump(rows, open(args.out, "w"), indent=1, ensure_ascii=False)
    verdict = "refused" if "NOT ANSWERABLE" in ans.upper() else ans[:60]
    print("OK %d of %d | %s | %s | %s" % (len(rows), len(todo), cls, q[:50], verdict))


if __name__ == "__main__":
    main()

