# The phone-sized rerankers do not separate his prose questions from irrelevant passages

Measured 2026-12-21, on the app's own extractor and chunking, against the three real pages committed
as test fixtures (`app/src/test/resources/clips/`): 157 passages at 700 characters (39 rust book,
15 Obsidian page, 103 Paul Graham essay), 8 questions with a known gold document and 3 questions
nothing in the corpus answers.

| model | top-1 document | min gold score | max irrelevant score | gap |
| --- | --- | --- | --- | --- |
| ms-marco-MiniLM-L-6-v2 int8 | 3/8 | -6.28 | -2.98 | **-3.29** |
| bge-reranker-base int8 | 2/8 | -5.66 | -1.66 | -4.00 |
| ms-marco-MiniLM-L-6-v2 fp32 (control) | 3/8 | -6.69 | -2.89 | -3.79 |

A negative gap means the highest-scoring irrelevant passage outscores the best passage from the
document that actually answers the question. The fp32 control rules out quantisation as the cause:
the int8 and fp32 arms agree within noise. The result also holds with the Python reference extractor
and with the app's own `Html.readableText` plus `Retrieval.passages`, so it is not a text pipeline
artefact.

## The cause is the question class

Factual and code questions ("how does rust avoid garbage collection") separate cleanly. First-person
paraphrase questions about prose he saved ("what does he say about curiosity", "how does he keep his
notes in a folder") do not: the reranker scores a Rust code-block passage above the essay passage
that answers them. This is a property of the questions his vault produces, not of the models.

## What the reranker costs

Cross-encoder, this machine's CPU, onnxruntime, warmed:

| heads | ms/pair | top-10 | top-30 |
| --- | --- | --- | --- |
| 96 | 10.1 | 101 ms | 146 ms |
| 128 | 13.2 | 132 ms | 200 ms |
| 300 | 17.5 | 175 ms | 263 ms |

Ten pairs at 96 heads already spends a 100 ms budget on a desktop, before a phone. The cost is pairs
times tokens, not corpus size, so it does not shrink with a smaller library.

## What we do instead

The fast path is the retrieval order, rendered as a code-assembled cited extract in `AskEngine.preview`
with no model and no reranker. Reranked order does not beat fused order on these fixtures either:
BM25 alone and BM25+bge-small RRF both put the gold document first on 8/8, and adding the reranker
over the fused top 10 at 96 heads made it 7/8. The cross-encoder stays an Explain-time component and
an offline labeller. The dense leg is parked behind the interface and gets measured again when there
are a few hundred real clips with real questions.

The world cup question ("who won the 1998 world cup") stays as a permanent fixture: it is the
false-positive case every retrieval change must keep refusing.

