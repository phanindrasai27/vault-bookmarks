# Round 2, the full class: scored

Packet: `blind-judge-full-packet.md`, 39 live items, three questions. Answers:
`blind-judge-answers-d497f3b1.md`. Key: `blind-judge-full-key.json`.

## Agreement on question 1

27 of 39, 69.2%. Cross-tab against the automatic scorer's three-way verdict:

| | judge yes | judge partly | judge no |
| auto yes (right place, overlapping the phrase) | 11 | 2 | 0 |
| auto partly (right place, wrong content) | 0 | 1 | 1 |
| auto no (wrong place) | 4 | 4 | 15 |

The disagreements run one way, as they did in round 1: where the scorer says the span is in the wrong place
the judge sometimes reads it as answering anyway (8 items), and where the scorer says right place the judge
never calls it wrong.

## Question 2 did not measure what it was meant to measure, and that is my error

The question was "does another sentence in this paragraph answer the question better than this span". It
returned 21 yes. **Twenty of the twenty-one quote the gold sentence itself.** Item 1 quotes *Each value in
Rust has an owner*; item 12 quotes *Anything with a rating uses an integer from 1 to 7*; item 22 quotes
*There can only be one owner at a time*; and so on for seventeen more.

That is not gold ambiguity. It is the reader answering a different question correctly: asked which sentence
answers better than this span, it names the sentence the item was built around, which is exactly what a
reader should say when the span missed. So question 2 measured "the span missed", not "the gold is
ambiguous", and 19 of 39 was never a defect rate.

The question should have been "is there a second sentence that answers the question at least as well as the
one I quote", or the ambiguity question should have been asked without a span in view at all. Two rounds,
two mis-worded questions: the first could not be answered any way but no, the second could be answered yes
by naming the gold.

## What the reader did establish, item by item

One item is a clean new defect. Item 37, "how do I keep my spirits from sagging", gold *Husband your
morale*: the reader says another sentence answers better and quotes *You have to nurture and protect it like
a living organism*. It is right, and the gold is an instruction with no content behind it.

Three items from round 1 are confirmed by this reader's own reasoning rather than by its q2 flag:
- Item 27 (round 1's item 4), "why doesn't he sort things into containers": judge q1 **yes**, auto wrong
  place. The span gives a second reason the paragraph states and the gold names the other one.
- Item 13 (round 1's item 15), "how do I keep myself honest": judge q1 **yes**, auto wrong place. Same shape.
- Item 3 (round 1's item 7), the sequence question: judge q1 **yes** and q2 **no** with the reason that the
  gold sentence "says the same thing in plainer words, so neither is fuller". That is a statement that the
  two sentences are equivalent, which is the ambiguity, arrived at without the flag.

Three items are unresolved rather than accepted or rejected, because the two independent readers disagree
about them and I will not break the tie with my own reading of golds I chose:
- Item 29 (capacity, no figure), item 38 (taste, "how" answered by a "what"), item 9 (the pointer's size
  explaining the slowness). Round 1's reader called all three defective. This one calls 29 and 38 yes and 9
  no. The disagreement is about whether a definition answers a how-much question, and that is a judgement
  about the item's intent, not about the passage.

Rejected, with reasons, so the rate is not inflated by accepting every disagreement: the other twenty
q2-yes items are the gold being named (not defects); items 5, 21, 39 where the judge said partly and the
scorer said otherwise are disagreements about generosity, not about the gold, and in each the span is on
topic but incomplete, which is what the class is supposed to be; item 1's vagueness is the reader's own
flagged guess about "holds" and the gold is defensible.

## The rate

**4 of 39 confirmed, 10.3% (95% interval 4.1 to 23.6), with 3 more unresolved.** The twenty-item sample's
30% does not replicate, and the reason is not sampling: the round-1 rate was computed from a scorer's-eye
reading of six disagreements, and the round-2 instrument shows that four of those six were the reader
pointing at the gold.

So the honest sentence for section 6.2 is that the battery contains items whose gold is not unique or not
answerable, at a rate of about one in ten measured on the full class by an independent reader, with three
items still disputed between two independent readers. At four affected items, 3 of 39 remains a defensible
measurement of extraction with a stated caveat; at twelve it would not have been. The earlier figure is
withdrawn, not amended.

## Two notes on the reader's own report

Its summary tally was wrong and it found that itself: it reported 14 yes, 7 partly, 18 no on question 1,
where its own 39 sections give 16, 7, 16. My scoring reads the sections rather than the summary, so nothing
here changes, and the corrected summary matches what I parsed. It is worth one line in the record because it
is an instrument reporting about itself and being caught by the four questions it had just been given.

Its questions 2 and 3 coincide in 37 of the 39 items, differing only at items 5 and 21. That means it treated
"does another sentence answer better" and "is the span an answer to a different question" as near-synonyms
more often than a careful reader should, and it said so itself. It does not affect the defect rate, because
the four confirmed defects rest on question 1 verdicts and on the quoted sentences, not on question 3.
