# What is in this directory, and the one citation that does not resolve here

The falsification criteria the results records under `docs/eval/noanswer-out/` were read against, at the
bytes they were frozen at, plus the freeze records, the deviation log, the claim audits and the patches
as sent. Every results record opens with the criteria file's name and sha256; these are those files.

**One cited hash does not resolve here.** `docs/eval/record-correction-v3.md` cites criteria v3 at
`1476cde3bec11dc7...`. That is not the `no-answer-path-criteria-v3.md` in this directory, which hashes to
`9c9dc834d80c95d3...`. They are two different documents with the same name: the one carried here is the
adversary lane's own revision, marked open and never frozen, and the one the correction record cites is
the experiment lane's. The record carrying the numbers is the one whose v3 has to resolve first, so it is
named here rather than quietly renamed or dropped.
