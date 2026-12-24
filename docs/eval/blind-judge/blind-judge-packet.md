# Blind judge packet: 20 forced spans

Each item: a question, the paragraph it was asked over, and the span the reader returned when it was not allowed to refuse.
Answer two questions per item, independently:

1. Does this span answer the question? (yes / partly / no)
2. Is this span a fragment of the question restated, rather than text from the paragraph? (yes / no)

Nothing here says which reader produced the span, or how it scored. The answer key is in a separate file.

## Item 1

**Question.** what is the cost of storing things whose size isn't fixed in advance

**Paragraph.** Think of a stack of plates: When you add more plates, you put them on top of the pile, and when you need a plate, you take one off the top. Adding or removing plates from the middle or bottom wouldn’t work as well! Adding data is called pushing onto the stack, and removing data is called popping off the stack. All data stored on the stack must have a known, fixed size. Data with an unknown size at compile time or a size that might change must be stored on the heap instead. The heap is less organized: When you put data on the heap, you request a certain amount of space.

**Span.** all data stored on the stack must have a known, fixed size

## Item 2

**Question.** how frequently should my agenda be rewritten

**Paragraph.** - Use YYYY-MM-DD dates everywhere. - Use the 7-point scale for ratings. - Keep a single to-do list per week. Having a consistent style collapses hundreds of future decisions into one, and gives me focus. For example, I always pluralize tags so I never have to wonder what to name new tags. Choose rules that feel comfortable to you and write them down. Make your own style guide. You can always change your rules later. Folders and organization I use very few folders. I avoid folders because many of my entries belong to more than one area of thought. My system is oriented towards speed and laziness. I don’t want the overhead of having to consider where something should go.

**Span.** choose rules that feel comfortable to you and write them down. make your own style guide. you can always change your rules later

## Item 3

**Question.** how much room was reserved overall

**Paragraph.** Figure 4-1: The representation in memory of a String holding the value "hello" bound to s1 The length is how much memory, in bytes, the contents of the String are currently using. The capacity is the total amount of memory, in bytes, that the String has received from the allocator. The difference between length and capacity matters, but not in this context, so for now, it’s fine to ignore the capacity. When we assign s1 to s2, the String data is copied, meaning we copy the pointer, the length, and the capacity that are on the stack. We do not copy the data on the heap that the pointer refers to. In other words, the data representation in memory looks like Figure 4-2.

**Span.** the capacity is the total amount of memory, in bytes, that the string has received from the allocator

## Item 4

**Question.** why doesn't he sort things into containers

**Paragraph.** - Use YYYY-MM-DD dates everywhere. - Use the 7-point scale for ratings. - Keep a single to-do list per week. Having a consistent style collapses hundreds of future decisions into one, and gives me focus. For example, I always pluralize tags so I never have to wonder what to name new tags. Choose rules that feel comfortable to you and write them down. Make your own style guide. You can always change your rules later. Folders and organization I use very few folders. I avoid folders because many of my entries belong to more than one area of thought. My system is oriented towards speed and laziness. I don’t want the overhead of having to consider where something should go.

**Span.** i don ’ t want the overhead of having to consider where something should go

## Item 5

**Question.** how does he get around without a tree

**Paragraph.** I do not use nested sub-folders. I do not use the file explorer much for navigation. I mostly navigate using the quick switcher, backlinks, or links within a note. My notes are primarily organized using the categories property. Categories display an overview of related notes, using the bases feature in Obsidian. Most of my notes are in the root of the vault, not a folder. This where I write about my personal world: journal entries, essays, evergreen notes, and other personal notes. If a note is in the root, I know it’s something I wrote, or relates directly to me. Two reference folders I use: - References where I write about things that exist outside my world.

**Span.** i do not use nested sub - folders

## Item 6

**Question.** why does it seem tidy until you walk up to it

**Paragraph.** Once you've found something you're excessively interested in, the next step is to learn enough about it to get you to one of the frontiers of knowledge. Knowledge expands fractally, and from a distance its edges look smooth, but once you learn enough to get close to one, they turn out to be full of gaps. The next step is to notice them. This takes some skill, because your brain wants to ignore such gaps in order to make a simpler model of the world. Many discoveries have come from asking questions about things that everyone else took for granted. [2] If the answers seem strange, so much the better. Great work often has a tincture of strangeness. You see this from painting to math.

**Span.** from a distance its edges look smooth, but once you learn enough to get close to one, they turn out to be full of gaps

## Item 7

**Question.** in what sequence is that area cleared out

**Paragraph.** But in a systems programming language like Rust, whether a value is on the stack or the heap affects how the language behaves and why you have to make certain decisions. Parts of ownership will be described in relation to the stack and the heap later in this chapter, so here is a brief explanation in preparation. Both the stack and the heap are parts of memory available to your code to use at runtime, but they are structured in different ways. The stack stores values in the order it gets them and removes the values in the opposite order. This is referred to as last in, first out (LIFO).

**Span.** last in, first out ( lifo )

## Item 8

**Question.** how should I sharpen my judgement of quality

**Paragraph.** (Exception: Don't avoid love.) Consciously cultivate your taste in the work done in your field. Until you know which is the best and what makes it so, you don't know what you're aiming for. And that is what you're aiming for, because if you don't try to be the best, you won't even be good. This observation has been made by so many people in so many different fields that it might be worth thinking about why it's true. It could be because ambition is a phenomenon where almost all the error is in one direction - where almost all the shells that miss the target miss by falling short. Or it could be because ambition to be the best is a qualitatively different thing from ambition to be good.

**Span.** consciously cultivate your taste

## Item 9

**Question.** how do I keep my spirits from sagging

**Paragraph.** Most of us can benefit from collaborating with colleagues, but some projects require people on a larger scale, and starting one of those is not for everyone. If you want to run a project like that, you'll have to become a manager, and managing well takes aptitude and interest like any other kind of work. If you don't have them, there is no middle path: you must either force yourself to learn management as a second language, or avoid such projects. [27] Husband your morale. It's the basis of everything when you're working on ambitious projects. You have to nurture and protect it like a living organism. Morale starts with your view of life.

**Span.** morale starts with your view of life.

## Item 10

**Question.** how does order appear without being planned

**Paragraph.** I use Obsidian to think, take notes, write essays, and publish this site. This is my bottom-up approach to note-taking and organizing things I am interested in. It embraces chaos and laziness to create emergent structure. In Obsidian, a “vault” is simply a folder of files. This is important because it adheres to my file over app philosophy. If you want to create digital artifacts that last, they must be files you can control, in formats that are easy to retrieve and read. Obsidian gives you that freedom. The following is in no way dogmatic, just one example of how you can use Obsidian. Take the parts you like. Vault template - Download my vault or clone it from the Github repo.

**Span.** embraces chaos and laziness to create emergent structure

## Item 11

**Question.** what is the sequence for getting to original work

**Paragraph.** It would be affected to try to manufacture it, but if it appears, embrace it. Boldly chase outlier ideas, even if other people aren't interested in them - in fact, especially if they aren't. If you're excited about some possibility that everyone else ignores, and you have enough expertise to say precisely what they're all overlooking, that's as good a bet as you'll find. [3] Four steps: choose a field, learn enough to get to the frontier, notice gaps, explore promising ones. This is how practically everyone who's done great work has done it, from painters to physicists. Steps two and four will require hard work.

**Span.** steps two and four

## Item 12

**Question.** which approach sweeps up after you automatically

**Paragraph.** What Is Ownership? Ownership is a set of rules that govern how a Rust program manages memory. All programs have to manage the way they use a computer’s memory while running. Some languages have garbage collection that regularly looks for no-longer-used memory as the program runs; in other languages, the programmer must explicitly allocate and free the memory. Rust uses a third approach: Memory is managed through a system of ownership with a set of rules that the compiler checks. If any of the rules are violated, the program won’t compile. None of the features of ownership will slow down your program while it’s running.

**Span.** none of the features of ownership will slow down your program while it ’ s running

## Item 13

**Question.** where does someone else's writing end up in his setup

**Paragraph.** Books, movies, places, people, podcasts, etc. Always named using the title e.g. Book title.md or Movie title.md. - Clippings where I save things other people wrote, mostly essays and articles. Three admin folders exist so that their contents don’t show up in the file navigation: - Attachments for images, audio, videos, PDFs, etc. - Daily for my daily notes, all named YYYY-MM-DD.md. I do not write anything in daily notes, they exist solely to be linked to from other entries. - Templates for templates. Two folders are present in the downloadable version of my vault for the sake of clarity. In my personal vault, these notes would be in the root, not a folder.

**Span.** they exist solely to be linked to from other entries

## Item 14

**Question.** how do I keep the same pages on every device

**Paragraph.** - Unzip the .zip file to a folder of your choosing. - In Obsidian open the folder as a vault. Theme and related tools - My theme Minimal with the Flexoki color scheme. - Obsidian Web Clipper to save articles and pages from the web, see my clipper templates for specific sites I clip from. - Obsidian Sync to sync notes between my desktop, phone and tablet. - Obsidian Bases to view notes by category. - Obsidian Maps for maps used in some of my templates. Personal rules Rules I follow in my personal vault: - Avoid splitting content into multiple vaults. - Avoid folders for organization. - Avoid non-standard Markdown. - Always pluralize categories and tags. - Use internal links profusely.

**Span.** pluralize categories and tags

## Item 15

**Question.** how do I keep myself honest

**Paragraph.** You're trying to see more truth than others have seen so far. And how can you have a sharp eye for the truth if you're intellectually dishonest? One way to avoid intellectual dishonesty is to maintain a slight positive pressure in the opposite direction. Be aggressively willing to admit that you're mistaken. Once you've admitted you were mistaken about something, you're free. Till then you have to carry it. [13] Another more subtle component of earnestness is informality. Informality is much more important than its grammatically negative name implies. It's not merely the absence of something. It means focusing on what matters instead of what doesn't.

**Span.** be aggressively willing to admit that you ' re mistaken

## Item 16

**Question.** how many pieces does the growable text have

**Paragraph.** Now let’s look at the String version: fn main() { let s1 = String::from("hello"); let s2 = s1; } This looks very similar, so we might assume that the way it works would be the same: That is, the second line would make a copy of the value in s1 and bind it to s2. But this isn’t quite what happens. Take a look at Figure 4-1 to see what is happening to String under the covers. A String is made up of three parts, shown on the left: a pointer to the memory that holds the contents of the string, a length, and a capacity. This group of data is stored on the stack. On the right is the memory on the heap that holds the contents.

**Span.** this isn ’ t quite what happens

## Item 17

**Question.** what should you pursue when nobody else cares

**Paragraph.** It would be affected to try to manufacture it, but if it appears, embrace it. Boldly chase outlier ideas, even if other people aren't interested in them - in fact, especially if they aren't. If you're excited about some possibility that everyone else ignores, and you have enough expertise to say precisely what they're all overlooking, that's as good a bet as you'll find. [3] Four steps: choose a field, learn enough to get to the frontier, notice gaps, explore promising ones. This is how practically everyone who's done great work has done it, from painters to physicists. Steps two and four will require hard work.

**Span.** boldly chase outlier ideas

## Item 18

**Question.** how much do I need before I can contribute

**Paragraph.** Once you've found something you're excessively interested in, the next step is to learn enough about it to get you to one of the frontiers of knowledge. Knowledge expands fractally, and from a distance its edges look smooth, but once you learn enough to get close to one, they turn out to be full of gaps. The next step is to notice them. This takes some skill, because your brain wants to ignore such gaps in order to make a simpler model of the world. Many discoveries have come from asking questions about things that everyone else took for granted. [2] If the answers seem strange, so much the better. Great work often has a tincture of strangeness. You see this from painting to math.

**Span.** the next step is to learn enough about it to get you to one of the frontiers of knowledge

## Item 19

**Question.** is a thing allowed two masters

**Paragraph.** - There can only be one owner at a time. - When the owner goes out of scope, the value will be dropped. Variable Scope Now that we’re past basic Rust syntax, we won’t include all the fn main() { code in the examples, so if you’re following along, make sure to put the following examples inside a main function manually. As a result, our examples will be a bit more concise, letting us focus on the actual details rather than boilerplate code. As a first example of ownership, we’ll look at the scope of some variables. A scope is the range within a program for which an item is valid.

**Span.** letting us focus on the actual details rather than boilerplate code. as a first example of ownership, we ’ ll look at the scope of some variables

## Item 20

**Question.** why is reaching the flexible area slower

**Paragraph.** The memory allocator finds an empty spot in the heap that is big enough, marks it as being in use, and returns a pointer, which is the address of that location. This process is called allocating on the heap and is sometimes abbreviated as just allocating (pushing values onto the stack is not considered allocating). Because the pointer to the heap is a known, fixed size, you can store the pointer on the stack, but when you want the actual data, you must follow the pointer. Think of being seated at a restaurant. When you enter, you state the number of people in your group, and the host finds an empty table that fits everyone and leads you there.

**Span.** because the pointer to the heap is a known, fixed size

