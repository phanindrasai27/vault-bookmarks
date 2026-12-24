
## Appendix: surface-retrievability probe, item by item

Added after the items were written and not used to select or edit any of them. Each row gives the gold sentence's position, the paragraph length, and the rank the gold got from three surface measures with the question as the query. Rank 1 means the gold shares at least one distinctive content word with the question. A rank above 1 does not mean the reader would land elsewhere: see the calibration below, where a sentence sharing nothing with the question still ranks second of five.

| item | gold position | sentences | tf-idf rank | bigram rank | lcs rank |
| --- | --- | --- | --- | --- | --- |
| A01 | 4 | 7 | 2 | 4 | 2 |
| A02 | 4 | 6 | 2 | 4 | 2 |
| A03 | 4 | 7 | 2 | 4 | 2 |
| A04 | 5 | 7 | 3 | 4 | 4 |
| A05 | 4 | 6 | 2 | 4 | 3 |
| A06 | 1 | 6 | 2 | 1 | 1 |
| A07 | 3 | 7 | 1 | 3 | 1 |
| A08 | 4 | 7 | 4 | 4 | 4 |
| A09 | 5 | 6 | 3 | 3 | 2 |
| A10 | 4 | 7 | 1 | 4 | 3 |
| A11 | 5 | 8 | 4 | 5 | 3 |
| A12 | 6 | 7 | 2 | 6 | 2 |
| A13 | 4 | 6 | 1 | 4 | 1 |
| A14 | 4 | 7 | 1 | 4 | 1 |
| A15 | 4 | 7 | 4 | 4 | 4 |
| A16 | 5 | 6 | 1 | 5 | 1 |
| A17 | 4 | 7 | 1 | 4 | 2 |
| A18 | 3 | 7 | 5 | 5 | 5 |
| A19 | 5 | 7 | 1 | 5 | 1 |
| A20 | 3 | 7 | 6 | 5 | 6 |
| A21 | 4 | 6 | 5 | 4 | 5 |
| A22 | 5 | 7 | 1 | 5 | 3 |
| A23 | 4 | 7 | 5 | 5 | 5 |
| A24 | 5 | 7 | 5 | 5 | 5 |
| A25 | 6 | 7 | 2 | 6 | 4 |
| A26 | 4 | 7 | 2 | 4 | 2 |
| A27 | 4 | 7 | 5 | 4 | 5 |
| A28 | 3 | 7 | 4 | 3 | 4 |
| A29 | 2 | 6 | 2 | 2 | 2 |
| A30 | 2 | 7 | 1 | 2 | 1 |
| A31 | 4 | 7 | 4 | 4 | 4 |
| A32 | 4 | 6 | 1 | 2 | 2 |
| B01 | 3 | 6 | 1 | 1 | 1 |
| B02 | 5 | 7 | 1 | 1 | 1 |
| B03 | 5 | 6 | 1 | 5 | 1 |
| B04 | 1 | 6 | 1 | 1 | 1 |
| B05 | 3 | 6 | 1 | 1 | 1 |
| B06 | 3 | 6 | 1 | 1 | 1 |
| B07 | 2 | 6 | 2 | 2 | 1 |
| B08 | 5 | 6 | 2 | 5 | 3 |
| B09 | 4 | 6 | 1 | 1 | 1 |
| B10 | 5 | 6 | 1 | 5 | 1 |
| B11 | 4 | 6 | 1 | 1 | 1 |
| B12 | 5 | 6 | 1 | 5 | 2 |
| B13 | 2 | 6 | 1 | 2 | 1 |
| B14 | 5 | 6 | 1 | 1 | 1 |
| B15 | 5 | 6 | 1 | 5 | 1 |
| B16 | 2 | 6 | 1 | 2 | 2 |
| B17 | 2 | 6 | 2 | 2 | 2 |
| B18 | 3 | 6 | 3 | 3 | 3 |
| B19 | 4 | 6 | 1 | 2 | 1 |
| B20 | 3 | 6 | 2 | 3 | 2 |
| B21 | 2 | 6 | 1 | 2 | 1 |
| B22 | 5 | 6 | 1 | 1 | 1 |
| B23 | 1 | 6 | 2 | 2 | 2 |
| B24 | 1 | 6 | 1 | 1 | 1 |

Read a row across, not down. The columns past rank 1 are printed for completeness and should not be read as an ordering: the calibration below shows the scorer cannot distinguish a near miss from no overlap at all.
