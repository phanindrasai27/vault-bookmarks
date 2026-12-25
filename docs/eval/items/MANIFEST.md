# Manifest: what this lane produced, where it is, and what it is not

Written 24 December 2026, before the lane expired, so that the files can be found and the method audited without the agent.

## What exists

`items.md` is the deliverable: two question sets written blind, 32 items in Set A and 24 in Set B, each with its paragraph, question, answer or non-answer note, the recorded sentence verbatim, and its position. It also carries the method statement, the position tables, the failure-type table, two revision logs recording every post-delivery edit with before and after, a 56-row retrievability appendix, and an instrument calibration.

`LANE-SKILL.md` is the lane's own record: what it can do, how each claim is proved, what it is still bad at, the four questions it runs over its own numbers, and the work log.

Every other file here is the generator or a measurement script. `items.md` is regenerated from them, so the set is reproducible rather than hand-typed.

## What does not exist, and why

The set the lane was first asked for, 20 to 30 elliptical-question items each with a note on why a reader that ignores the ellipsis fails, was never written. Before any item was drafted the hub corrected the brief and replaced that construction with the two sets above, on the ground that describing the construction to the author makes the set a reproduction of the construction rather than an independent test of it. So there is no elliptical-item set from this lane, and the two sets here are a different artefact: Set A is ordinary comprehension, Set B is questions the paragraph does not answer. Set B's "why the paragraph does not answer it" notes are the nearest thing to the originally requested failure note, and they are not the same construct.

## Blindness, stated plainly

The lane never opened the study, its results, its coverage analysis, or any of its files, and never searched the web for it. Nothing enforced that separation: the instruction meant to enforce it named a repository that does not exist, so the independence rests on this record and on a separate workspace, not on a barrier.

One qualification, because it matters for how these files can be used: study findings arrived in the hub's messages, after both sets had been written and delivered. Those messages described results, counts and a replication. The questions and the answers predate them and were not changed by them: what was revised afterwards was the wording of fourteen Set A answering sentences, to remove the question's own vocabulary, and `revlog.md` records what that did to retrievability - items at rank 1 under all three measures fell from 14 of 32 to 0 of 32, and items at rank 1 under none rose from 10 of 32 to 21 of 32. That is a real movement in the instrument's central measurement, not a surface change, and it happened after the findings arrived. The lane was no longer blind from that point onward, and anything written after it should be read with that in mind.

**A correction, 25 December 2026.** The sentence above, and the method statement in `items.md`,
named the study's repository as `phanindrasai27/truffle`. No repository of that name exists, public
or private, and GitHub redirects nothing from it, so it was never a renamed repository either. The
study is in `phanindrasai27/vault-bookmarks`, and the files the sentence refers to are `docs/eval/`
in that repository. The name came from the brief this lane was given and was copied into its method
statement, and it was wrong in both places. The five files that carried the name no longer restate a prohibition that bound nothing; each
now says what the record supports, in the same words, and this manifest carries the correction in
full. Nothing else about the claim has changed.

What the error does cost is the guard rather than the claim. A prohibition that names a repository
which does not exist does not prohibit the repository that holds the study, so the lane's
independence rests on its own account and on its having worked in a separate workspace, not on a
barrier that would have stopped it.

What the independence does rest on, since a guard that does not exist is not the whole account: the
lane worked in its own workspace, with its own files, and produced the two sets there before any
finding reached it; its record states that it never opened the study, and that record was written
before it knew what the study had found; and the one change made to the sets afterwards, the
rewording of fourteen Set A answering sentences to strip the question's own vocabulary, is recorded
item by item in `revlog.md` with what it did to retrievability, rather than being discovered by a
reader. The sets are weaker evidence than an enforced barrier would have made them and they are
stronger than an unqualified claim would have been, and anyone reading them cold should weigh both
halves.

## Where it is

- Durable copy: `/workspace/elliptical/` in the workspace filesystem, which survives environment rebuilds. `items.md` and `LANE-SKILL.md` are the two files worth keeping.
- Copies were also delivered as attachments to the hub on 23 and 24 December; the last attachments are byte-identical to the files here.
- `/downloads/` holds copies for attachment and is temporary. Do not treat it as the archive.

## Regenerating the deliverable

Run from this directory, standard library only, no network:

```
python3 build.py      # applies the appendices, the 14 Set A rewrites and the 4 Set B rewrites, verifies every recorded sentence appears verbatim
python3 render.py     # writes items.md from items.json plus revlog.md, brevlog.md, appendix.md, calib.md
```

`build.py` asserts that each rewrite's original wording matched exactly and appeared once, so it fails loudly rather than silently producing a different set.

## Checksums at expiry

```
d4701c89ad23a22d954f4f2303c423cc17a9e70205f22912e6fb24ae59f5768a  items.md
a1c65f2aa619be04e37541a26369987f273490a9716230f476e8011d90242f64  LANE-SKILL.md
```

## Audit trail for anyone reading the sets cold

1. `items.md`, Method, says how the items were generated.
2. `items.md`, Revision log (Set A) and Revision log (Set B), record every edit made after the first delivery, with the before and after measurement for each.
3. `items.md`, Instrument calibration, states what the surface measures can and cannot say, including that a rank above 1 is not an ordering.
4. `LANE-SKILL.md`, The four questions, is the audit of the numbers this lane reported, including the three conclusions it withdrew.
