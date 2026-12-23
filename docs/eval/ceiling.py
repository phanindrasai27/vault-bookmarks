"""The ceiling arm: the same questions over the same paragraphs, answered by a large hosted model.

The oracle control shows the 26.6 MB reader refuses most of the elliptical class even when handed the
passage that contains the answer. That result is only interesting if the questions are answerable from
that passage at all: if a large model cannot answer them either, the class is measuring broken golds
rather than a small model's floor. This is the arm that tells the two apart.

It is the ceiling, not a competitor: a hosted model of this size cannot run on a phone, and nothing here
suggests it should. The prompt is the passage and the question, and the model is asked to answer in one
sentence from the passage or to say NOT ANSWERABLE. Scoring is the paper's own metric: does the answer
contain the gold phrase.

    GROQ_API_KEY=... python3 <repo>/docs/eval/ceiling.py [--model ...] [--limit N]
"""
import argparse
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CLIPS = os.path.join(ROOT, "app", "src", "test", "resources", "clips")
sys.path.insert(0, HERE)
from appextract import passages, readable  # noqa: E402

DOCS = {"rust": "rust-ownership.html", "vault": "stephango-vault.html", "work": "paulgraham-greatwork.html"}
PARAGRAPH = 700
ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
DEFAULT_MODEL = "openai/gpt-oss-120b"

PROMPT = """Answer the question using only the passage below, in one short sentence copied from the passage.
If the passage does not answer the question, reply with exactly: NOT ANSWERABLE

Passage:
%s

Question: %s
Answer:"""


def flat(s):
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = re.sub(r"\s+", " ", s).lower()
    return re.sub(r"\s+([,.!?;:])", r"\1", s)


def contains(hay, needle):
    return flat(needle) in flat(hay)


def ask(key, model, passage, question, max_tokens=800, attempts=2):
    # Two attempts and a short wait: a hard rate limit is not worth sitting through, because a run that
    # spends its whole window waiting for one item has told you nothing. The next batch resumes where this
    # one stopped, which is why the answers are written after every item.
    for attempt in range(attempts):
        text = ask_once(key, model, passage, question, max_tokens)
        if not text.startswith("ERROR 429"):
            return text
        time.sleep(8 * (attempt + 1))
    return text


def ask_once(key, model, passage, question, max_tokens):
    body = json.dumps({
        "model": model,
        "messages": [{"role": "user", "content": PROMPT % (passage, question)}],
        "temperature": 0,
        "max_tokens": max_tokens,
    }).encode()
    request = urllib.request.Request(
        ENDPOINT,
        data=body,
        headers={
            "Authorization": "Bearer " + key,
            "Content-Type": "application/json",
            # Cloudflare in front of the API answers 403 / 1010 to urllib's default agent.
            "User-Agent": "vault-bookmarks-eval/1.0",
        },
    )
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            payload = json.loads(response.read().decode())
    except urllib.error.HTTPError as e:
        return "ERROR %s: %s" % (e.code, e.read().decode()[:200])
    except Exception as e:  # noqa: BLE001 - the point is to record it, not to crash a 40 item run
        return "ERROR %s" % e
    return payload["choices"][0]["message"]["content"].strip()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--model", default=DEFAULT_MODEL)
    ap.add_argument("--limit", type=int, default=0)
    # Reasoning models spend tokens before they answer, so a small cap truncates the answer or leaves it
    # empty. The cap is generous and the requests are paced: the free tier rate-limits a burst, and a
    # ceiling measured on fifteen paced items with an interval is a ceiling, while a burst of empties is
    # not a measurement at all.
    ap.add_argument("--max-tokens", type=int, default=800)
    ap.add_argument("--sleep", type=float, default=6.0)
    ap.add_argument("--out", default="")
    # Every Nth item, so a rate-limited run still covers all three pages instead of the first page only.
    ap.add_argument("--stride", type=int, default=1)
    # Skip items already answered in --out, so a rate-limited ceiling is finished in batches instead of
    # being restarted, and so no answer is scored twice.
    ap.add_argument("--resume", action="store_true")
    ap.add_argument("--offset", type=int, default=0, help="with --stride, which item to start from")
    args = ap.parse_args()

    key = os.environ.get("GROQ_API_KEY", "").strip()
    if not key:
        sys.exit("GROQ_API_KEY is not set: the ceiling arm needs a model that is not on this machine")

    text = {k: readable(open(os.path.join(CLIPS, f), encoding="utf-8", errors="replace").read()) for k, f in DOCS.items()}
    paras = {k: passages(text[k], PARAGRAPH) for k in DOCS}
    items = json.load(open(os.path.join(HERE, "paraphrase.json"), encoding="utf-8"))["items"]
    if args.stride > 1:
        items = items[args.offset :: args.stride]
    done = {}
    if args.resume and args.out and os.path.exists(args.out):
        for row in json.load(open(args.out, encoding="utf-8")):
            if row.get("answer"):
                done[row["question"]] = row["answer"]
        items = [i for i in items if i["question"] not in done]
        print("%d items already answered, %d to go" % (len(done), len(items)))
    if args.limit:
        items = items[: args.limit]

    answered = refused = right = 0
    rows = []
    existing = json.load(open(args.out, encoding="utf-8")) if (args.resume and args.out and os.path.exists(args.out)) else []

    def save():
        # Written after every item: a long paced run gets cut off, and a batch that is lost because the
        # process died before the end is a batch that has to be paid for again.
        if not args.out:
            return
        have = {r["question"] for r in rows}
        json.dump([r for r in existing if r["question"] not in have] + rows,
                  open(args.out, "w"), indent=1, ensure_ascii=False)
    print("Ceiling arm: %s, one call per item, temperature 0, the passage that contains the gold.\n" % args.model)
    for n, item in enumerate(items, 1):
        chunk = next((p for p in paras[item["doc"]] if contains(p, item["gold_phrase"])), None)
        if chunk is None:
            print("%2d. NO PASSAGE CONTAINS THE GOLD: %s" % (n, item["question"]))
            continue
        answer = ask(key, args.model, chunk, item["question"], args.max_tokens)
        time.sleep(args.sleep)
        if answer.startswith("ERROR"):
            print("%2d. %s\n    %s" % (n, item["question"], answer[:160]))
            continue
        rows.append({"question": item["question"], "gold_phrase": item["gold_phrase"], "answer": answer})
        save()
        if "NOT ANSWERABLE" in answer.upper():
            refused += 1
            verdict = "refused"
        else:
            answered += 1
            if contains(answer, item["gold_phrase"]):
                right += 1
                verdict = "RIGHT"
            else:
                verdict = "wrong"
        print("%2d. %s\n    gold: %s\n    %s: %s" % (n, item["question"], item["gold_phrase"], verdict, answer[:160]))

    total = len(items)
    lo, hi = wilson(right, answered)
    print("\nCeiling: n=%d attempted, answered %d, refused %d, answer contained the gold %d = %.0f%% of answered (95%% CI %.0f-%.0f)" % (
        total, answered, refused, right, 100.0 * right / max(answered, 1), 100 * lo, 100 * hi))
    print("Gold containment is the wrong score for a model that paraphrases; these answers go to a blind")
    print("second party for correct / wrong / refuses, which is the number that means anything here.")
    save()
    if args.out:
        print("answers written to", args.out)


def wilson(k, n, z=1.96):
    if n == 0:
        return (0.0, 0.0)
    p = k / n
    d = 1 + z * z / n
    c = p + z * z / (2 * n)
    m = z * (p * (1 - p) / n + z * z / (4 * n * n)) ** 0.5
    return ((c - m) / d, (c + m) / d)


if __name__ == "__main__":
    main()

