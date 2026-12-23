# The matched comparison: their method and ours on the same inputs

Run 2026-12-21, after the pilot's 73.9% turned out not to be comparable to the published 41.4%.

## First line

**On matched inputs the published gap disappears.** Fed the same chunk, their sentence-selection
method returns the gold sentence 73.9% of the time and ours 69.6%, disagreeing on 9 of 30 questions
and splitting 5 to 4 in their favour; the intervals overlap almost completely.

The first reading of this was that the 41.4% was a property of their corpus. It is not: with their own
retrieval on this corpus, their method reaches 35.7% conditional accuracy, and 41.4% sits inside that
interval. The method transfers. What changed the number was the chunk it was fed. Their 41.4% is a
property of the 120-word window their retriever handed the sentence picker, and the same method on a
700-character BM25 paragraph scores 73.9%. That is the finding: sentence-selection accuracy is a
property of the unit the sentence is chosen from, and a published number quoted without its unit does
not transfer. Our system's real advantage over their arm, on its own retrieval, is refusal and
end-to-end accuracy, not sentence selection.

## Were their fixtures released?

No. The Zenodo record (10.5281/zenodo.24328894) carries the paper PDF and nothing else; the corpus,
the 50-question battery and the threshold lived in the authors' pre-registration commit, which the
record does not publish. So the comparison was rebuilt on our battery with their method as a second
arm, exactly as their description specifies: 120-word chunks, `minishlab/potion-base-8M` through
model2vec, L2-normalised cosine, top chunk, the sentence inside it most similar to the question, and
a frozen abstention threshold of T = 0.40.

Their arm reproduces their published behaviour on our corpus, which is the check that the
reimplementation is faithful: 28/30 answered, 18/20 out-of-corpus refused, 35.7% conditional
accuracy against their published 41.4%.

## The numbers

Battery: 30 in-corpus (gold phrase verified verbatim), 20 out-of-corpus, 10 near-miss, and 10
vocabulary traps added to match their negative class. Thresholds were fixed before the run: theirs
T = 0.40 as published, ours the model's own no-answer head, nothing tuned on this battery.
Wilson 95% intervals in brackets.

| arm | coverage | conditional accuracy | end-to-end | refused: out | refused: near-miss | refused: traps |
| --- | --- | --- | --- | --- | --- | --- |
| theirs, own retrieval | 28/30 = 93.3% | 10/28 = 35.7% (21-54) | 10/30 = 33.3% (19-51) | 18/20 = 90.0% (70-97) | 5/10 = 50.0% (24-76) | 7/10 = 70.0% (40-89) |
| ours, own retrieval | 23/30 = 76.7% | 16/23 = 69.6% (49-84) | 16/30 = 53.3% (36-70) | 19/20 = 95.0% (76-99) | 9/10 = 90.0% (60-98) | 9/10 = 90.0% (60-98) |
| theirs, same chunk | 23/30 = 76.7% | 17/23 = 73.9% (54-87) | 17/30 = 56.7% (39-73) | 20/20 = 100% | 5/10 = 50.0% | 8/10 = 80.0% |
| ours, same chunk | 23/30 = 76.7% | 16/23 = 69.6% (49-84) | 16/30 = 53.3% (36-70) | 19/20 = 95.0% | 9/10 = 90.0% | 9/10 = 90.0% |

Paired, same chunk, 30 in-corpus questions: both right 12, only theirs 5, only ours 4, neither 9.

## What it means

- Sentence selection: no difference worth claiming. Four of our misses are places where the
  no-answer head refused a chunk that did contain the sentence (desktop/phone sync, daily notes,
  edges of knowledge, the excited-curiosity bet), and four of theirs are places where a cosine
  sentence pick landed on a neighbour.
- Refusal: ours is much stronger on the classes that matter for a library. Near-miss 90% against
  50%, vocabulary traps 90% against 70%. Their design answers 93.3% of in-corpus questions but at
  35.7% precision, because a cosine threshold cannot tell "the topic is here" from "the fact is here".
- End-to-end: 53.3% against 33.3%, and that gap is entirely the refusal gate, not the reader.

## What this costs the design

The reader is not the thing that beats a 1.3 ms embedding baseline at picking the sentence. If it
earns its 26 MB it is as the sufficiency judge, and the product claim should be phrased that way
until a battery with a real paraphrase class says otherwise. The paraphrase class is still missing
from our battery, and that is the next thing to build, not the next model.

