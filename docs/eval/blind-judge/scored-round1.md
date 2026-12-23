# The blind judge, scored

Packet: `lane/blind-judge-packet.md`, 20 forced spans from the fixed-scorer MobileBERT run, no condition
labels. Answers: `blind-judge-answers-5d81f33e.md`. Key: `lane/blind-judge-key.json`.

## Agreement

Question 1, does the span answer the question: exact agreement with the automatic scorer on **13 of 20**
(65%). Seven items disagree, and they split into two clean kinds rather than noise.

Question 2, is the span a fragment of the question restated: **20 of 20 no**. That is not agreement. It is
what the packet made inevitable, and it is a defect in the packet (section 3).

## 1. Where the judge says yes and the automatic scorer says no (items 4, 7, 15)

In all three the span sits outside the gold sentence and a careful reader still reads it as answering the
question, and in all three the reader is right about the passage and the gold is what is wrong.

- Item 4, "why doesn't he sort things into containers". Gold: *many of my entries belong to more than one
  area of thought*. Span: *i don't want the overhead of having to consider where something should go.* Both
  are reasons the passage gives. The item picked one and the reader found the other.
- Item 7, "in what sequence is that area cleared out". Gold: *stores values in the order it gets them*.
  Span: *last in, first out (lifo)*. Those are the same fact in two sentences, and the passage states both.
- Item 15, "how do I keep myself honest". Gold: *maintain a slight positive pressure in the opposite
  direction*. Span: *be aggressively willing to admit that you're mistaken.* Again two instructions, one
  item, one gold.

So the class has a defect the verbatim check cannot catch: **verbatim does not mean unique**. The paper
verifies that each gold phrase appears in its page and contains its gold sentence. It does not verify that
no other sentence answers the question, and on three of twenty sampled items another one does.

## 2. Where the automatic scorer says yes and the judge says no or partly (items 3, 8, 20)

Here the scorer is generous and the judge is careful, and the judge is right.

- Item 3, "how much room was reserved overall". The span is the gold sentence in full: *the capacity is the
  total amount of memory, in bytes, that the string has received from the allocator*. It contains the gold
  phrase exactly. It also never gives a figure, and the question asks how much. A right-place span that does
  not answer the question as asked.
- Item 8, "how should I sharpen my judgement of quality". Span: *consciously cultivate your taste*. The gold
  sentence truncated. The question asks how; the sentence says what to do in the abstract.
- Item 20, "why is reaching the flexible area slower". Span: *because the pointer to the heap is a known,
  fixed size*. Right place, wrong content, and the judge is right that it explains the pointer's size rather
  than the slowness.

That is the same finding from the other side: three more items where the gold sentence does not answer the
question its own item asks.

## 3. Question 2 was uninformative before it was asked

Every span in the packet is text from the context, because the search is masked. A masked span cannot be a
fragment of the question, so "no" was the only answer available and the question could not discriminate. It
would discriminate on the published, unmasked path, where 70 of 80 best spans landed inside the question and
decoded to question fragments. So the second question should either have been asked over unmasked spans, or
replaced with one that can be wrong, such as "is this span the answer to a different question about the same
paragraph".

A question that cannot discriminate is the same failure as an item that cannot. Both were in this packet.

## 4. What the twenty items say about the class

Six of twenty sampled items are defective on the judge's reading, 30%: three where a second sentence answers
the question and the gold picked the other, three where the gold sentence does not answer the question as
asked. Both are consistent with what the class is: questions written against a gold phrase chosen from the
page, then checked for verbatim presence and not for uniqueness or for answering the question.

The direction of the error matters for the paper. All six defects make the class look harder than it is, or
the reader better than it is, in opposite ways: the three ambiguous golds mean a correct extraction can be
scored wrong, and the three question-form defects mean the gold sentence cannot be the answer whatever the
reader returns. Neither supports the claim in section 8 that an independent answerability pass would find
only a few broken items.

## 5. What this does to the numbers

Nothing in the run record changes: the judge was scoring spans against golds, not re-running the reader. But
a 30% defect rate in a sample of twenty sets an upper bound on how much weight the class's exact rate can
carry, and it belongs beside the sentence that says every gold is verified verbatim. The right repair is the
one the paper already names, an independent answerability pass over all forty, and this packet is a first
installment of it rather than a substitute.
