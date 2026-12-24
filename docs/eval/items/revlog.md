## Revision log: the 14 reworded answering sentences

Added after the first delivery, at the request of the lane, and the only change made to Set A since it was sent. For each item the answering sentence was reworded so that it stops echoing the question's own words. The question is unchanged, the answer is unchanged, the sentence keeps its place in the paragraph, and nothing else in the paragraph was edited, so the movement below is attributable to this change alone. Ranks are tf-idf / bigram / longest-common-subsequence, before and after.

| item | ranks before | ranks after | position |
| --- | --- | --- | --- |
| A06 | 1/1/1 | 2/1/1 | 1 of 6 |
| A08 | 1/1/1 | 4/4/4 | 4 of 7 |
| A09 | 1/1/1 | 3/3/2 | 5 of 6 |
| A12 | 1/1/1 | 2/6/2 | 6 of 7 |
| A15 | 1/1/1 | 4/4/4 | 4 of 7 |
| A16 | 1/1/1 | 1/5/1 | 5 of 6 |
| A18 | 1/1/1 | 5/5/5 | 3 of 7 |
| A19 | 1/1/1 | 1/5/1 | 5 of 7 |
| A20 | 1/1/1 | 6/5/6 | 3 of 7 |
| A21 | 1/1/1 | 5/4/5 | 4 of 6 |
| A24 | 1/1/1 | 5/5/5 | 5 of 7 |
| A25 | 1/1/1 | 2/6/4 | 6 of 7 |
| A27 | 1/1/1 | 5/4/5 | 4 of 7 |
| A31 | 1/1/1 | 4/4/4 | 4 of 7 |

Across Set A as a whole: the number of items whose gold shares at least one distinctive content word with its question, at rank 1 under tf-idf, fell from 22 of 32 to 10 of 32. Items at rank 1 under all three measures fell from 14 of 32 to 0 of 32, and items at rank 1 under none of the three rose from 10 of 32 to 21 of 32; 11 items now sit at rank 1 under some measures but not all, which the earlier summary left out. The position histogram is identical before and after, because no sentence moved.

A16 is worth reading closely. Restoring the word surveyor to the rewritten sentence, because the question presupposes a surveyor, put that item back at rank 1 under tf-idf. One noun was the whole difference between retrievable and not, which is the smallest unit this measurement can see.
