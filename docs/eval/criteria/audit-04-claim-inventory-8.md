# Claim inventory, section 8, and one falsifier that can fire the wrong way

Adversary lane, audit lane, 2026-12-23. Section 8 is now the section that carries the paper's claim to
something new, so it gets checked against the literature walk and against its own measurability.

## 1. Falsifier 1 is satisfiable by accident, on five items

As written: *"If someone else, given the three pages and told nothing about coverage, writes a new
elliptical class, and some single threshold refuses most of it while passing most of the typed natural
class, then the gate is doing its job and this report is wrong. The bar to beat is the measured one: at
0.71 the gate passes 12 of 38 elliptical questions and refuses 5 of 29 page-aware rewrites (17.2%,
8-35)."*

The numbers reproduce: 5 of 29 is 17.2%, and the Wilson interval is 7.6% to 34.5%, which is the printed
8 to 35.

The problem is the comparator. "Most of the typed natural class" is 3 of 5, and 3 of 5 has a Wilson
interval of 23% to 88%. A threshold tuned to sit above five questions will pass three of them almost
always, so the falsifier can be satisfied by a comparison the paper itself calls a pilot number. That is a
falsifier that can fire in the wrong direction: a reviewer picks a threshold on five items, shows it
refuses a new elliptical set, and the paper is "wrong" on evidence the paper already disclaims.

**Fix.** Make the comparator the fact-alone class, n=30, or a fresh well-formed set of at least 29 items
written by the same independent writer as the new elliptical set. Then "passes most of the comparator"
means 16 or more of 30, which is a bar a threshold cannot stumble over.

**Second problem, operational.** The falsifier only works if the new writer is not told the class
definition. The battery's elliptical class is defined as sharing no content word with its answer sentence.
If the independent item-set lane is briefed with that rule, it reproduces the construction and the fresh
set cannot falsify anything. The brief has to say: write questions in the asker's voice that refer back to
something established, and say nothing about lexical overlap. Section 8's wording already says "told
nothing about coverage"; the item-set brief has to match it, and that is worth confirming with the lane
that owns it.

## 2. Falsifier 2 has no threshold

*"If a corpus of other people's notes put elliptical questions in the out-of-corpus band while the typed
questions stayed where they are, coverage would be separating the two."* The current numbers reproduce:
elliptical median 0.67, out-of-corpus 0.50, in-corpus 1.00.

But "the out-of-corpus band" is not a number, and there is no n. A second corpus landing at 0.60 would
leave the reader to decide whether that is the band. **Fix:** state it as "median elliptical coverage at
or below the out-of-corpus median on the same corpus, over at least 30 items, with the typed class
unchanged within its interval".

## 3. Falsifier 3 is the one a reviewer will use, and the paper hands them the tool

*"A lexical gate that is not plain coverage and works."* The paper's own pipeline already contains a
lexical gate that does more work than coverage: the 1.2 BM25 score floor refuses 2 of 40 elliptical and 6
of 20 out-of-corpus, while the coverage floor at 0.30 is, in the paper's own word, nearly inert. A
reviewer will read section 4 and say the paper has already exhibited a keyless lexical gate that refuses
out-of-corpus questions, and the report's title overreaches.

The answer is good and the paper should make it before a reviewer does: the BM25 floor is a "nothing
matched" detector, not an answerability gate, and it fails the one thing a gate has to do, which is not
refuse answerable questions. It refuses 5% of a class that is answerable from its page. That is why the
shipped gate sits at 0.30 and the caveat is unconditional. One sentence in section 4, and falsifier 3
stops being a trap.

## 4. Falsifier 4 is live, and it needs a restatement rule

*"An independent answerability pass over the forty... that found items the page does not answer would take
those items out of the count."* That lane now exists. Two things to fix in the paper before it reports:

1. **State the restatement rule.** If k items fall, every rate in sections 5 and 6 is restated over 40-k
   and the old number is kept beside it. Otherwise a reviewer cannot tell whether a changed number is a
   correction or a fit.
2. **The pass must be blind to coverage.** If the reviewer scoring answerability can see the coverage
   numbers, the pass is not independent of the thing it corrects.

## 5. One consistency fix

Section 8's reader paragraph and the frozen criteria now agree on the word "most", which is 21 of 40. The
criteria use 39, because item 1 is excluded before the run. Section 8 should say 39 as well, or say 40
and note the exclusion, so the two documents cannot be read as disagreeing.

## 6. What section 8 does well

All four falsifiers are cheap, and three of the four name their own bar. The section states the measured
bar rather than a hoped-for one, which is more than most papers at this stage do. The only structural
weakness is that three of the four falsifiers test the gate and none tests the reader claim in numbers;
the reader's falsifier is a paragraph pointing at section 6. With the head-off run frozen, that gap is
now covered by another document, and section 8 should point at it rather than describe it.
