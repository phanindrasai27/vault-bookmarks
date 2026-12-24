"""Conformance: every table row in a run record must agree with the field it names.

The defect this exists for: a record printed the head-on sentence rate under a head-off label, and an
external audit found it before the instrument did. Parsing the record and recomputing each row from the
per-item log turns that class of error into a build failure.

Two rules the map below keeps, because getting either wrong reproduces the defect in a new place:

  * the sentence row is the paper's rule - the span's character range sits inside the gold sentence's
    character range, `location` in {right_span, right_place_wrong_content} - not the returned-sentence
    boolean. The boolean is a different metric with a different count, and a checker that accepts it under
    the containment label would bless the very substitution the paper refuses.
  * a row the record does not carry is not a failure. The frozen records print four rows and the corrected
    ones five; both are checkable, and inventing a missing row would make the checker unfixable.

Usage:
    python3 docs/eval/conformance.py --record out/results.md --items out/elliptical_per_item.json \
        --anchor out/anchor_per_item.json
Exit status 1 on any disagreement, with the row, the printed value and the recomputed value.
"""
import argparse, json, re, sys

# The paper's rule: containment by character range. Named once, used by every sentence row that claims it.
CONTAINED = ("right_span", "right_place_wrong_content")


def contained(r):
    return r["masked"]["location"] in CONTAINED


def returned_sentence_is_gold(r):
    return r["masked"]["sent_head_off_right"]


def head_on(r):
    return bool(r["masked"]["answered"] and r["masked"]["sent_right"])


# Record label -> how to recompute it from the per-item log. The label is the record's own text, so a record
# that renames a row fails as an unknown label rather than passing unchecked.
METRICS = {
    "span exact match to the gold phrase": lambda r: r["masked"]["exact"],
    "span contains the gold phrase": lambda r: r["masked"]["span_contains"],
    "gold phrase contains the span": lambda r: r["masked"]["phrase_contains"],
    # Containment, which is what the paper's sentence figures and its ceiling are counted by.
    "span in the gold sentence by character range": contained,
    "sentence-level, head-off: the sentence containing the forced span": contained,
    # The unit-level metric, which is what a returned-sentence field measures. Kept as its own label so the
    # two counts can both be printed without either standing under the other's name.
    "sentence-level, head-off: the decode returned the gold sentence": returned_sentence_is_gold,
    "returned-unit field agrees with the placement rule": returned_sentence_is_gold,
    # The published head-on scorer. The frozen records print this row under the label "paper's scorer", which
    # is what it is: the head-on count, checked against the head-on fields.
    "sentence-level, head-on: the published scorer": head_on,
    "sentence-level (paper's scorer)": head_on,
}

# Rows that make a claim about the item set rather than only its size.
SAME_ITEMS = {"returned-unit field agrees with the placement rule"}

ROW = re.compile(r"^\|\s*([^|]+?)\s*\|\s*\*{0,2}(\d+)/(\d+)\s*(?:=\s*([\d.]+)%)?([^|]*)")


def parse_record(path):
    """Every row of the form `| label | k/n = p% |`, with markdown emphasis stripped."""
    rows = {}
    for line in open(path, encoding="utf-8"):
        m = ROW.match(line.strip())
        if m:
            label = m.group(1).strip().strip("*").strip()
            pct = m.group(4)
            # A metric row prints a percentage. Tables that happen to hold k/n pairs - the gate tallies, the
            # chance-floor table - are not metric rows, and counting them as unknown labels would bury the
            # real disagreements. The one exception is the returned-unit row, which prints a count and a note.
            if pct is None and label not in SAME_ITEMS:
                continue
            rows[label] = (int(m.group(2)), int(m.group(3)), pct, (m.group(5) or "").strip())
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

    if not printed:
        print("FAIL: %s parsed to zero rows; a checker that reads nothing cannot pass" % args.record)
        sys.exit(1)

    for label, (k, n, pct, extra) in printed.items():
        if label not in METRICS:
            failures.append((label, "%d/%d" % (k, n), "no recomputation for this label; add it to METRICS"))
            continue
        checked += 1
        try:
            got = sum(1 for r in items if METRICS[label](r))
        except KeyError:
            failures.append((label, "%d/%d" % (k, n),
                             "unsupportable: the per-item log has no such field (it predates it)"))
            continue
        if (got, len(items)) != (k, n):
            failures.append((label, "%d/%d" % (k, n), "%d/%d" % (got, len(items))))
            continue
        if pct is not None and abs(round(100.0 * k / n, 1) - float(pct)) > 0.05:
            failures.append((label, "%d/%d = %s%%" % (k, n, pct), "the percentage does not match the fraction"))
        if label in SAME_ITEMS and "same items" in extra:
            mine = {r["n"] for r in items if METRICS[label](r)}
            placed = {r["n"] for r in items if contained(r)}
            if mine != placed:
                failures.append((label, "same items", "the sets differ on items %s" % sorted(mine ^ placed)))

    if args.anchor:
        anchor = json.load(open(args.anchor))
        alline = [v for k, v in printed.items() if k == "all"]
        if alline:
            k, n = alline[0][0], alline[0][1]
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
