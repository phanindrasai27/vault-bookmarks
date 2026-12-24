# The blind judge

An independent reader, given a packet of forced spans and nothing else, asked whether each span answers its
question. The instrument exists because the automatic scorer cannot see two defects: a span that sits in the
gold sentence without answering the question, and a paragraph that contains a second valid answer the gold
does not name.

- `blind-judge-packet.md` / `blind-judge-key.json`: round 1, 20 forced spans, two questions. Question 2 was
  uninformative by construction: every span is context text, so it could not be a question fragment.
- `answers-round1.md`: the reader's answers, returned without commentary.
- `scored-round1.md`: the scoring, 13 of 20 agreement, six defective items named, and what it does to the
  exact rate.
- `blind-judge-full-packet.md` / `blind-judge-full-key.json`: round 2, all 39 live items, question 2 replaced
  by "does another sentence in this paragraph answer the question better", which tests gold uniqueness.

Round 1's result: three items where a second sentence answers the question (4, 7, 15) and three where the
gold sentence cannot answer the question as asked (3, 8, 20). Six of twenty, and all six make the class look
harder than it is.
