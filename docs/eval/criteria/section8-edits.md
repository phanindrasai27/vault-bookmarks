# Section 8 edits, with exact replacement text

Adversary lane, 2026-12-23. Written to be pasted. Each block quotes the current sentence, then the
replacement. The one edit outside section 8 is the section 4 sentence that pre-empts the BM25 floor, which
falsifier 3 depends on.

---

## 1. Falsifier 1, the comparator and the construction

**Current:**

> - **A fresh elliptical set that a single threshold separates.** This class was written by the person who
> built the system, after he had seen the first ten results. If someone else, given the three pages and
> told nothing about coverage, writes a new elliptical class, and some single threshold refuses most of it
> while passing most of the typed natural class, then the gate is doing its job and this report is wrong.
> The bar to beat is the measured one: at 0.71 the gate passes 12 of 38 elliptical questions and refuses 5
> of 29 page-aware rewrites (17.2%, 8-35).

**Replacement:**

> - **A fresh elliptical set that a single threshold separates.** This class was written by the person who
> built the system, after he had seen the first ten results. If someone else, given the three pages and
> told nothing about coverage and nothing about lexical overlap, writes a new elliptical class, and some
> single threshold refuses most of it while passing most of a well-formed class of at least thirty items,
> then the gate is doing its job and this report is wrong. The comparator is the fact-alone class, n = 30,
> or a fresh well-formed set of at least 29 items from the same writer, so "most" means 16 or more of 30.
> The five typed questions are not a comparator: 3 of 5 has an interval of 23% to 88%, and a threshold
> tuned to sit above five questions will pass three of them by accident. The bar to beat is the measured
> one: at 0.71 the gate passes 12 of 38 elliptical questions and refuses 5 of 29 page-aware rewrites
> (17.2%, 8-35).

Two things this carries beyond the wording. The instruction "nothing about lexical overlap" is load
bearing: the class is defined as sharing no content word with its answer sentence, so a writer briefed
with that rule reproduces the construction and the fresh set cannot falsify anything. And the comparator
change is what stops a threshold being tuned on five items and called a falsification.

---

## 2. Falsifier 2, the missing threshold

**Current:**

> - **A second corpus where the class scores like out-of-corpus.** Here elliptical coverage has median
> 0.67, against 0.50 for out-of-corpus questions and 1.00 for in-corpus ones. If a corpus of other
> people's notes put elliptical questions in the out-of-corpus band while the typed questions stayed
> where they are, coverage would be separating the two, and the failure would be this corpus rather than
> the metric.

**Replacement:**

> - **A second corpus where the class scores like out-of-corpus.** Here elliptical coverage has median
> 0.67, against 0.50 for out-of-corpus questions and 1.00 for in-corpus ones. The bar is stated rather
> than described: on a corpus of other people's notes, at least thirty elliptical items, median
> elliptical coverage at or below the out-of-corpus median on that same corpus, with the typed class
> unchanged within its own interval. If that holds, coverage is separating the two and the failure is
> this corpus rather than the metric.

---

## 3. Falsifier 3, and the sentence in section 4 it depends on

Falsifier 3 stays as written. What it needs is the answer to the objection it invites, which belongs in
section 4 where the floor is described.

**Current, section 4:**

> The gate itself is still there, at a coverage floor of 0.30, and the honest description is that it is
> nearly inert: at 0.30 it passes 37 of 38 elliptical questions and 5 of 5 natural ones, and what refuses
> anything at all is the 1.2 BM25 score floor in front of it. That matters the day someone raises the
> constant, so it is written down rather than removed.

**Replacement:**

> The gate itself is still there, at a coverage floor of 0.30, and the honest description is that it is
> nearly inert: at 0.30 it passes 37 of 38 elliptical questions and 5 of 5 natural ones, and what refuses
> anything at all is the 1.2 BM25 score floor in front of it. That matters the day someone raises the
> constant, so it is written down rather than removed. It is worth saying what the 1.2 floor is not: it is
> a nothing-matched detector, not an answerability gate. It refuses 2 of the 40 elliptical questions,
> which is 5% of a class that is answerable from its page, and a gate that refuses answerable questions
> has failed the thing a gate has to do. So it is not the "lexical gate that is not plain coverage" of
> section 8, and a reader who reaches for it there should read this paragraph first.

---

## 4. Falsifier 4, the restatement rule

**Current:**

> - **An item the page does not answer.** Every gold is verified verbatim in its page and contains its
> phrase, but a gold can still be the wrong sentence for its question. An independent answerability pass
> over the forty, by someone other than the author, that found items the page does not answer would take
> those items out of the count, and if it found many the class would be broken golds rather than a hard
> case.

**Replacement:**

> - **An item the page does not answer.** Every gold is verified verbatim in its page and contains its
> phrase, but a gold can still be the wrong sentence for its question. An independent answerability pass
> over the forty, by someone other than the author and blind to every coverage number in this report,
> that found items the page does not answer would take those items out of the count, and if it found many
> the class would be broken golds rather than a hard case. The restatement rule is fixed here so it
> cannot be chosen after the fact: if k items are removed, every rate in sections 5 and 6 is restated
> over 40 minus k, with the original number printed beside it, and the list of removed items published
> with the reason for each.

---

## 5. The reader paragraph, denominator and the pointer

**Current:**

> For the reader floor the falsifying experiment is the one named in section 6: a reader with the
> no-answer path removed, scored on the same forty oracle paragraphs. If it returned the answering
> sentence on most of them, the failure is the no-answer head rather than extraction, and the product
> reading changes from "this cannot extract" to "this cannot decide".

**Replacement:**

> For the reader floor the falsifying experiment is the one named in section 6: a reader with the
> no-answer path removed, scored on the same oracle paragraphs, over the 39 items that remain once item
> 1's broken gold is excluded. The bar is the word this paragraph already uses, most: 21 of 39. If it
> returned the answering sentence on most of them, the failure is the no-answer head rather than
> extraction, and the product reading changes from "this cannot extract" to "this cannot decide". The
> condition is pre-registered, with its gates, its artefact stops and its positional analysis fixed
> before the run, so the reading of the result is not chosen after it exists.

---

## 6. Approved earlier, included so one patch carries it

**Current, the claim paragraph:**

> Any threshold low enough to let answerable questions through passes between a quarter and a half of the
> class this pipeline has to refuse, and the only thresholds that refuse the elliptical class also refuse
> the answerable ones. That is the sentence a builder should read.

**Replacement:**

> At 0.71 the gate passes 12 of 38 elliptical questions and 24 of 29 page-aware rewrites. At 0.60, which
> passes 25 of 29 rewrites, it passes 24 of 38. At 0.50, which passes every rewrite, it passes 32 of 38.
> Every threshold that passes the answerable classes passes at least a third of the class this pipeline
> has to refuse, and the ones that pass all of them pass more than four fifths. That is the sentence a
> builder should read.

---

## 7. Two numbers that appear twice and must move together

Section 8's "bar to beat" quotes 12 of 38 and 5 of 29. The claim paragraph quotes the same two. If the
claim paragraph's replacement is applied, keep both, and check that no other sentence still says "a
quarter to a half". A grep for "quarter" in the paper should return nothing when this is done.
