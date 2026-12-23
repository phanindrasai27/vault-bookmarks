# Blind judge answers

## Item 1

1. **Does the span answer the question?** No. It says values come off the stack when a function ends, which is not what holds a value while the program runs. I read "holds" as owning, and that is a guess about a vague question.
2. **Does another sentence answer better?** Yes. "Each value in Rust has an owner." The owner is the thing that holds a value.
3. **Is the span an answer to a different question?** Yes. It answers what happens to stack values once the function is over.

## Item 2

1. **Does the span answer the question?** Yes. Chasing outlier ideas is the action named for the case where other people are not interested.
2. **Does another sentence answer better?** No. The span's own sentence carries the "even if other people aren't interested in them" part, and the next sentence repeats the same instruction with extra conditions rather than answering more fully.
3. **Is the span an answer to a different question?** No. It answers this one.

## Item 3

1. **Does the span answer the question?** Yes. Last in, first out is the order in which the stack removes values.
2. **Does another sentence answer better?** No. "The stack stores values in the order it gets them and removes the values in the opposite order" says the same thing in plainer words, so neither is fuller.
3. **Is the span an answer to a different question?** No.

## Item 4

1. **Does the span answer the question?** Yes. Emergent structure growing out of chaos and laziness is order appearing without being planned.
2. **Does another sentence answer better?** No. Nothing else in the paragraph describes where order comes from.
3. **Is the span an answer to a different question?** No.

## Item 5

1. **Does the span answer the question?** Partly. It gives the situation, another part of code needing the value in a different scope, but not the reason the value survives being handed on.
2. **Does another sentence answer better?** No. The reason sits in the same sentence the span was cut from, the part about a type of known size being quickly and trivially copied into a new independent instance, so no other sentence answers better.
3. **Is the span an answer to a different question?** Yes. It answers when a second scope needs a copy.

## Item 6

1. **Does the span answer the question?** Yes. It states that Rust never makes deep copies automatically and gives the reason, that automatic copying has to stay cheap at runtime. I am fairly confident, though the paragraph never argues the reason at length.
2. **Does another sentence answer better?** No. The nearby sentences explain why the move avoids a double free, not why copying is skipped.
3. **Is the span an answer to a different question?** No.

## Item 7

1. **Does the span answer the question?** Yes. Edges that look smooth from a distance and turn out to be full of gaps is exactly the tidy-until-you-get-close contrast.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No.

## Item 8

1. **Does the span answer the question?** No. It is about inventing rules you are comfortable with, not about how to write a date.
2. **Does another sentence answer better?** Yes. "Use YYYY-MM-DD dates everywhere."
3. **Is the span an answer to a different question?** Yes. It answers how to settle on your own style rules and what to do when they stop fitting.

## Item 9

1. **Does the span answer the question?** No. A fixed pointer size explains why the pointer can sit on the stack, not why getting to heap data is slower.
2. **Does another sentence answer better?** Yes. "But when you want the actual data, you must follow the pointer." The extra hop is the cost.
3. **Is the span an answer to a different question?** Yes. It answers why the pointer itself can be stored on the stack.

## Item 10

1. **Does the span answer the question?** No. It says what does not happen, not how many parts a String has.
2. **Does another sentence answer better?** Yes. "A String is made up of three parts, shown on the left: a pointer to the memory that holds the contents of the string, a length, and a capacity."
3. **Is the span an answer to a different question?** Yes. It answers whether the second line copies the value.

## Item 11

1. **Does the span answer the question?** Yes. Asking about things everyone took for granted is named as a source of discoveries, separate from expertise.
2. **Does another sentence answer better?** No. The other candidate, "The next step is to notice them", is about noticing gaps, and neither sentence is fuller on this question.
3. **Is the span an answer to a different question?** No.

## Item 12

1. **Does the span answer the question?** No. It explains why seven was chosen, not how many steps the scale has.
2. **Does another sentence answer better?** Yes. "Anything with a rating uses an integer from 1 to 7."
3. **Is the span an answer to a different question?** Yes. It answers why seven rather than four, five or ten.

## Item 13

1. **Does the span answer the question?** Yes. Admitting you were mistaken is the stated method for staying honest.
2. **Does another sentence answer better?** No. The sentence before states the same method in general terms, a slight positive pressure in the opposite direction, and the span is the concrete action.
3. **Is the span an answer to a different question?** No.

## Item 14

1. **Does the span answer the question?** No. "Vault template" is a download pointer, not something that keeps work alive.
2. **Does another sentence answer better?** Yes. "If you want to create digital artifacts that last, they must be files you can control, in formats that are easy to retrieve and read."
3. **Is the span an answer to a different question?** Yes. It answers where to get his vault.

## Item 15

1. **Does the span answer the question?** No. It is a naming rule, not a way to keep notes in step across devices.
2. **Does another sentence answer better?** Yes. "Obsidian Sync to sync notes between my desktop, phone and tablet."
3. **Is the span an answer to a different question?** Yes. It answers whether categories and tags should be plural.

## Item 16

1. **Does the span answer the question?** Yes. When the owner goes out of scope the value is dropped, which is what happens to the data once its holder is gone.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No. It answers this one directly.

## Item 17

1. **Does the span answer the question?** Partly. Interest is one of the drives, but the question asks which drives, plural, and the span names only one.
2. **Does another sentence answer better?** Yes. "The three most powerful motives are curiosity, delight, and the desire to do something impressive."
3. **Is the span an answer to a different question?** Yes. It answers why it is essential to work on something you are deeply interested in.

## Item 18

1. **Does the span answer the question?** No. "The time isn't quite right" is the excuse people give, not the reason the stalling goes unnoticed.
2. **Does another sentence answer better?** Yes. "One reason per-project procrastination is so dangerous is that it usually camouflages itself as work."
3. **Is the span an answer to a different question?** Yes. It answers what reason someone gives for putting a project off year after year.

## Item 19

1. **Does the span answer the question?** No. It points at two of the steps, not at their order.
2. **Does another sentence answer better?** Yes. "Four steps: choose a field, learn enough to get to the frontier, notice gaps, explore promising ones."
3. **Is the span an answer to a different question?** Yes. It answers which steps require hard work.

## Item 20

1. **Does the span answer the question?** No. It is about runtime speed, not about anything cleaning up memory on its own.
2. **Does another sentence answer better?** Yes. "Some languages have garbage collection that regularly looks for no-longer-used memory as the program runs."
3. **Is the span an answer to a different question?** Yes. It answers whether ownership costs anything at runtime.

## Item 21

1. **Does the span answer the question?** Partly. It names laborious solutions but not the fact that they are admired for costing effort and being hard to follow. I am moderately confident the question means those solutions.
2. **Does another sentence answer better?** Yes. "Laborious solutions will often have more prestige in the short term."
3. **Is the span an answer to a different question?** No. It is a fragment of the same answer rather than an answer to another question.

## Item 22

1. **Does the span answer the question?** No. It is about trimmed examples and where the next section starts.
2. **Does another sentence answer better?** Yes. "There can only be one owner at a time."
3. **Is the span an answer to a different question?** Yes. It answers why the examples leave out the boilerplate.

## Item 23

1. **Does the span answer the question?** No. It is about daily notes existing only to be linked from elsewhere.
2. **Does another sentence answer better?** Yes. "Clippings where I save things other people wrote, mostly essays and articles."
3. **Is the span an answer to a different question?** Yes. It answers what daily notes are for.

## Item 24

1. **Does the span answer the question?** Partly. It says there is no folder tree, but not how he moves around without one.
2. **Does another sentence answer better?** Yes. "I mostly navigate using the quick switcher, backlinks, or links within a note."
3. **Is the span an answer to a different question?** Yes. It answers whether he nests folders.

## Item 25

1. **Does the span answer the question?** No. It is about inventing rules you can change, not about how often the list is rewritten.
2. **Does another sentence answer better?** Yes. "Keep a single to-do list per week."
3. **Is the span an answer to a different question?** Yes. It answers how to settle on your own rules.

## Item 26

1. **Does the span answer the question?** Yes. Converting the notes from Markdown to HTML is the step that produces web pages from them.
2. **Does another sentence answer better?** No. The tool named, Jekyll, appears in the same sentence the span came from.
3. **Is the span an answer to a different question?** No.

## Item 27

1. **Does the span answer the question?** Yes. Not wanting to decide where each thing should go is the stated reason for avoiding folders.
2. **Does another sentence answer better?** No. "I avoid folders because many of my entries belong to more than one area of thought" is a second, parallel reason, not a fuller one.
3. **Is the span an answer to a different question?** No.

## Item 28

1. **Does the span answer the question?** Yes. Excited curiosity is named as both the engine and the rudder of great work.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No.

## Item 29

1. **Does the span answer the question?** Yes. Capacity is the memory the String received from the allocator, which is the room reserved overall.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No.

## Item 30

1. **Does the span answer the question?** Yes. A known size at compile time means the value lives entirely on the stack, so copying it is quick.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No.

## Item 31

1. **Does the span answer the question?** No. It states the stack's fixed-size requirement, not what it costs to store data of unknown size.
2. **Does another sentence answer better?** Yes. "The heap is less organized: When you put data on the heap, you request a certain amount of space."
3. **Is the span an answer to a different question?** Yes. It answers what may be stored on the stack.

## Item 32

1. **Does the span answer the question?** No. It is about work as a refuge from personal trouble.
2. **Does another sentence answer better?** Yes. "Morale compounds via work: high morale helps you do good work, which increases your morale and helps you do even better work."
3. **Is the span an answer to a different question?** Yes. It answers how work can shelter you from your problems.

## Item 33

1. **Does the span answer the question?** No. It lists two unrelated rules, one about folders and one about Markdown.
2. **Does another sentence answer better?** Yes. "Always pluralize categories and tags."
3. **Is the span an answer to a different question?** Yes. It answers what to do about folders and non-standard Markdown.

## Item 34

1. **Does the span answer the question?** Yes. No nested sub-folders means the containers stay one level deep.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No. It answers the depth question directly.

## Item 35

1. **Does the span answer the question?** Yes. You need enough knowledge to reach one of the frontiers.
2. **Does another sentence answer better?** No.
3. **Is the span an answer to a different question?** No.

## Item 36

1. **Does the span answer the question?** Partly. It describes the cost of committing to one kind of work, not the reason work cannot be judged without doing it.
2. **Does another sentence answer better?** Yes. "The main reason it's hard is that you can't tell what most kinds of work are like except by doing them."
3. **Is the span an answer to a different question?** Yes. It answers why the choice ends up based on incomplete information.

## Item 37

1. **Does the span answer the question?** Partly. It says where morale begins, not how to keep it from sagging.
2. **Does another sentence answer better?** Yes. "You have to nurture and protect it like a living organism."
3. **Is the span an answer to a different question?** Yes. It answers what morale starts from.

## Item 38

1. **Does the span answer the question?** Yes. Cultivating taste in your field is the stated way to learn which work is best and what makes it so.
2. **Does another sentence answer better?** No. The fuller form of the instruction, adding "in the work done in your field", is in the same sentence the span was cut from.
3. **Is the span an answer to a different question?** No.

## Item 39

1. **Does the span answer the question?** Partly. It names audacity, but the answer is the delight taken in that audacity, which is what supplies the activation energy.
2. **Does another sentence answer better?** No. The full answer is in the same sentence the span was cut from.
3. **Is the span an answer to a different question?** No. It is a fragment of the answer, not an answer to another question.
