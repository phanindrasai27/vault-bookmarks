## Instrument calibration: what these ranks can and cannot say

Added after the numbers above, because the numbers above were labelled more strongly than the instrument supports. The scorer ranks a paragraph's sentences by shared content words with the question. Calibrated against controls where the answer is known in advance, on a five-sentence paragraph:

| shared content words between question and gold | tf-idf rank | bigram rank | lcs rank |
| --- | --- | --- | --- |
| none | 2 | 2 | 2 |
| one | 1 | 2 | 1 |
| two | 1 | 2 | 1 |
| three or more | 1 | 1 | 1 |

Read the first row carefully. With no lexical link at all, the gold still comes second of five. The instrument has no way to push an unrelated sentence to the bottom, because its scores are dominated by sentence length and by how many question terms a sentence happens to contain. So the usable output is close to binary: rank 1 means the gold shares at least one distinctive content word with the question, and rank 2 is what no overlap looks like. Ranks 3 to 6 carry no ordering worth reading.

What follows for every rank in this document:

- Rank 1 is a statement about shared vocabulary, not about whether a reader could answer.
- Rank 2 is indistinguishable from no evidence at all. It is not a near miss.
- The appendix table above prints ranks 2, 3, 4 and 5 in separate columns. Those distinctions are noise. Only the rank-1 column means anything.
- The revision result (gold at rank 1 falling from 22 of 32 to 10 of 32) is therefore close to a restatement of the edit: the rewrites removed shared words, and the instrument counts shared words. It shows the items' surface overlap is under my control. It does not show the items became harder for a reader.
