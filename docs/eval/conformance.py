"""Conformance: every table row in a run record must agree with the field it names.

The defect this exists for: a record printed the head-on sentence rate under a head-off label, and an
external audit found it before the instrument did. Parsing the record and recomputing each row from the
per-item log turns that class of error into a build failure.

Usage:
    python3 docs/eval/conformance.py --record out/results.md --items out/elliptical_per_item.json \
        --anchor out/anchor_per_item.json
Exit status 1 on any disagreement, with the row, the printed value and the recomputed value.
"""
import argparse, json, re, sys

METRICS = {
    "span exact match to the gold phrase": lambda r: r["masked"]["exact"],
    "span contains the gold phrase": lambda r: r["masked"]["span_contains"],
    "gold phrase contains the span": lambda r: r["masked"]["phrase_contains"],
    "sentence-level, head-off: the sentence containing the forced span": lambda r: r["masked"]["sent_head_off_right"],
    "sentence-level, head-on: the published scorer": lambda r: bool(r["masked"]["answered"] and r["masked"]["sent_right"]),
}

# The frozen record's label for what was, in fact, the head-on number. Checked against the head-off field,
# because that is what the label claims, so the mislabelling itself is what fails.
ALIASES = {"sentence-level (paper's scorer)": "sentence-level, head-off: the sentence containing the forced span"}

ROW = re.compile(r"^\|\s*([^|]+?)\s*\|\s*(\d+)/(\d+)\s*=\s*([\d.]+)%")


def parse_record(path):
    rows = {}
    for line in open(path, encoding="utf-8"):
        m = ROW.match(line.strip())
        if m:
            rows[m.group(1).strip()] = (int(m.group(2)), int(m.group(3)))
    return rows


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--record", required=True)
    ap.add_argument("--items", required=True)
    ap.add_argument("--anchor", default="")
    args = ap.parse_args()

    items = [r for r in json.load(open(args.items)) if not r["excluded_broken_gold"]]
    printed = parse_record(args.record)
    failures = []
    checked = 0
    for label in ALIASES:
        if label in printed:
            printed[ALIASES[label]] = printed[label]
    for label, fn in METRICS.items():
        if label not in printed:
            failures.append((label, "missing from the record", "-"))
            continue
        k, n = printed[label]
        checked += 1
        try:
            got = sum(1 for r in items if fn(r))
        except KeyError:
            failures.append((label, "%d/%d" % (k, n),
                             "unsupportable: the per-item log has no such field (it predates it)"))
            continue
        if (got, len(items)) != (k, n):
            failures.append((label, "%d/%d" % (k, n), "%d/%d" % (got, len(items))))
    if args.anchor:
        anchor = json.load(open(args.anchor))
        alline = [v for k, v in printed.items() if k == "all"]
        if alline:
            k, n = alline[0]
            checked += 1
            got = sum(1 for a in anchor if a["exact"])
            if (got, len(anchor)) != (k, n):
                failures.append(("anchor all: span exact", "%d/%d" % (k, n), "%d/%d" % (got, len(anchor))))
    print("%d rows checked, %d disagree" % (checked, len(failures)))
    for label, was, now in failures:
        print("  DISAGREE  %s: record says %s, the per-item log gives %s" % (label, was, now))
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()
