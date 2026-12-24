# Section 6.2, paper-ready: the instrument's own defect rate

Written to be pasted, in the register the paper already uses, and placed after 6.1. Numbers from
`docs/eval/blind-judge/`. The six items are not repaired, deliberately: a repaired instrument looks cleaner
and tells you less, and the repair would destroy the only measurement of how often this happens.

---

> ## 6.2 What this battery's golds get wrong
>
> The class is checked by construction: every gold phrase appears verbatim in its page, and every gold
> sentence contains its phrase. That check cannot see two failures, and both are present in this battery.
>
> **The check.** An independent reader, given twenty of the forced spans from 6.1 with their questions and
> paragraphs and nothing else, was asked whether each span answers its question, and whether any other
> sentence in the paragraph answers it better. It had not seen the study, the results, or any file under
> `docs/eval`, and it did not know how any span had scored.
>
> **Four of the thirty-nine items are defective, 10.3% (95% interval 4.1 to 23.6), with three more
> disputed between two independent readers.** The figure carries its own sensitivity, because a rate with one
> behind it can be judged and a bare one cannot: it is 1 if only the one clean new defect is counted, 4 as
> reported, and 7 if the three disputed items are counted with it. The rate was measured twice. A first pass over twenty items
> found six, 30%, and it did not survive the second pass: of the six, four turned out to be the reader naming
> the gold sentence rather than a second valid answer, which the first pass's second question could not tell
> apart. The figure below is the second pass over the whole class.
>
> Three items contain a second valid answer that the gold does not name. Item 7 asks in what sequence the
> stack area is cleared; the gold is *stores values in the order it gets them*, and the paragraph also says
> *last in, first out (lifo)*, which the reader returned and the scorer marked wrong. Item 4 asks why the
> author does not sort things into folders; the gold is *many of my entries belong to more than one area of
> thought*, and the paragraph gives a second reason, *I don't want the overhead of having to consider where
> something should go*, which is what came back. Item 15 asks how to keep yourself honest; the gold is the
> sentence about positive pressure, and the paragraph also says *be aggressively willing to admit that you're
> mistaken*.
>
> Three more items have a gold sentence that cannot answer the question its own item asks. Item 3 asks how
> much room was reserved; the gold sentence defines capacity and gives no figure, so a reader that returns it
> exactly is scored right for an answer that does not answer. Items 8 and 20 are the same shape: a gold
> sentence that states a rule where the question asks how, and a clause that gives a reason for the wrong
> thing.
>
> **What that does to the numbers in 6.1.** Every rate in 6.1 is measured against these golds, so the
> sentence-level rate of 17 of 39 is an upper bound on the class's difficulty rather than an estimate of it:
> an item with a second valid answer scores a correct extraction wrong, and an item whose gold sentence cannot
> answer the question scores every reader wrong. At four affected items out of thirty-nine the bound is
> tight enough that the number stands as a measurement with a stated caveat; had it been twelve, it would not
> have.
>
> **The agreement rate is 27 of 39, 69%, and the disagreements are the finding.** The automatic
> scorer is generous exactly where the reader is careful, in the three right-place items above, and it is
> blind exactly where the gold is ambiguous, in the other three.
>
> **Two questions that measured one thing.** The second and third questions of this check, whether another
> sentence answers better and whether the span answers a different question, coincided in 37 of the 39 items.
> A reader answering them as near-synonyms was answering one question twice, and the count is reported as one
> question's worth of evidence rather than two.
>
> **One thing in this instrument was uninformative.** The first version of the check asked a second question,
> whether the span was a fragment of the question restated. With the span search masked, a returned span is
> always text from the paragraph, so that question had one available answer and could not discriminate. It has
> been replaced by the gold-uniqueness question above. A question that cannot discriminate is the same failure
> as an item that cannot, and this instrument had one of each before it was run.
>
> **Nothing has been repaired.** The six items stay as they are, because the rate at which a battery of this
> kind contains such items is worth more than a cleaner battery, and a repair would have to be reported
> against the same golds it changed. The all-thirty-nine pass is built and waiting; the twenty-item sample is
> what this report has.
