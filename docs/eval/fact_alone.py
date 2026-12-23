"""The fact-alone rewrites: the discriminating test for the natural class.

The thirty rewrites in `natural.json` were written by someone who had read the page, and they inherit the
page's vocabulary through the in-corpus question they were rewritten from. That is the confound that made
the natural class look easy. This script rewrites the same thirty facts with the writer given only the fact
and the question it came from, never the passage, and told nothing about coverage, thresholds or what the
questions are for.

Two outcomes, and neither can only come out one way:

  * if the fact-alone rewrites still pass the gate about as often, then the writer having seen the page is
    not what produced the difference, and the finding is about the class definition rather than the author;
  * if they pass at the rate the typed questions do, then seeing the page is what flattered the number, and
    the mechanism is demonstrated rather than inferred.

    GROQ_API_KEY=... python3 <repo>/docs/eval/fact_alone.py [--model ...] [--limit N] [--out FILE]

Each rewrite is then checked for answerability: the gold phrase must still be found in the passages the
question retrieves. Nothing is adjusted after the fact.
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
DEFAULT_MODEL = "openai/gpt-oss-120b"

PROMPT = """Rewrite the question below the way a person would type it into a chat assistant: a full question
in their own words, not a list of keywords.

Keep it asking for the same fact. Do not use the wording of the original question. Do not add context or
explain. Reply with the rewritten question and nothing else.

The fact the question is about: %s
The question as originally written: %s
"""


def ask(key, model, fact, question, max_tokens=200, attempts=2):
    body = json.dumps({
        "model": model,
        "messages": [{"role": "user", "content": PROMPT % (fact, question)}],
        "temperature": 0.4,
        "max_tokens": max_tokens,
    }).encode()
    request = urllib.request.Request(ENDPOINT, data=body, headers={
        "Authorization": "Bearer " + key,
        "Content-Type": "application/json",
        "User-Agent": "vault-bookmarks-eval/1.0",
    })
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                payload = json.loads(response.read().decode())
            return payload["choices"][0]["message"]["content"].strip()
        except urllib.error.HTTPError as e:
            if e.code == 429:
                time.sleep(8 * (attempt + 1))
                continue
            return "ERROR %s: %s" % (e.code, e.read().decode()[:160])
        except Exception as e:  # noqa: BLE001 - recorded, not raised, so a run is not lost
            return "ERROR %s" % e
    return "ERROR 429"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--model", default=DEFAULT_MODEL)
    ap.add_argument("--limit", type=int, default=0)
    ap.add_argument("--sleep", type=float, default=2.0)
    ap.add_argument("--out", default="fact-alone.json")
    ap.add_argument("--resume", action="store_true")
    args = ap.parse_args()

    key = os.environ.get("GROQ_API_KEY", "").strip()
    if not key:
        sys.exit("GROQ_API_KEY is not set")

    battery = json.load(open(os.path.join(HERE, "battery.json"), encoding="utf-8"))["in_corpus"]
    items = json.load(open(os.path.join(HERE, "natural.json"), encoding="utf-8"))["items"]

    rows = []
    if args.resume and os.path.exists(args.out):
        rows = json.load(open(args.out, encoding="utf-8"))
    done = {r["rewrite_of"] for r in rows if r.get("rewrite") and not r["rewrite"].startswith("ERROR")}

    todo = [it for it in items if it["rewrite_of"] not in done]
    if args.limit:
        todo = todo[: args.limit]
    print("%d already done, %d to go" % (len(done), len(todo)))

    for it in todo:
        src = battery[it["rewrite_of"] - 1]
        rewrite = ask(key, args.model, it["gold_phrase"], src["question"])
        time.sleep(args.sleep)
        rows.append({"rewrite_of": it["rewrite_of"], "fact": it["gold_phrase"],
                     "source_question": src["question"], "rewrite": rewrite})
        json.dump(rows, open(args.out, "w"), indent=1, ensure_ascii=False)
        print("%2d. %s -> %s" % (it["rewrite_of"], src["question"][:60], rewrite[:90]))


if __name__ == "__main__":
    main()

