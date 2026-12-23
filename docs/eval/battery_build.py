import os, json, re, sys
WORKDIR = os.environ.get('EVAL_WORKDIR', os.path.dirname(os.path.abspath(__file__)))
os.chdir(WORKDIR)
from appextract import readable
base = os.environ.get('EVAL_CLIPS', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'pages')) + os.sep
DOCS = {'rust':'rust-ownership.html', 'vault':'stephango-vault.html', 'work':'paulgraham-greatwork.html'}
text = {k: readable(open(base + f, encoding='utf-8', errors='replace').read()) for k, f in DOCS.items()}

IN = [
 ("rust", "what does ownership govern", "how a Rust program manages memory"),
 ("rust", "how does rust manage memory", "a system of ownership with a set of rules that the compiler checks"),
 ("rust", "does ownership slow the program down while it runs", "None of the features of ownership will slow down your program"),
 ("rust", "in which order does the stack remove values", "removes the values in the opposite order"),
 ("rust", "what is adding data to the stack called", "pushing onto the stack"),
 ("rust", "where must data of unknown size at compile time be stored", "must be stored on the heap"),
 ("rust", "what does the memory allocator return", "returns a pointer"),
 ("rust", "why is pushing to the stack faster than allocating on the heap", "the allocator never has to search for a place to store new data"),
 ("rust", "why is accessing heap data slower than stack data", "you have to follow a pointer"),
 ("rust", "what happens to a value when its owner goes out of scope", "the value will be dropped"),
 ("vault", "what does he use obsidian for", "think, take notes, write essays"),
 ("vault", "which philosophy does his note-taking adhere to", "file over app philosophy"),
 ("vault", "what must digital artifacts be if you want them to last", "files you can control"),
 ("vault", "which tool does he use to save articles and pages from the web", "Obsidian Web Clipper"),
 ("vault", "what does he use to sync notes between desktop phone and tablet", "Obsidian Sync"),
 ("vault", "why does he avoid folders", "many of my entries belong to more than one area of thought"),
 ("vault", "how are his notes primarily organized", "the categories property"),
 ("vault", "what do the admin folders do", "don\u2019t show up in the file navigation"),
 ("vault", "what does he write in daily notes", "I do not write anything in daily notes"),
 ("vault", "what are clippings for", "things other people wrote, mostly essays and articles"),
 ("work", "when was this essay written", "July 2023"),
 ("work", "what three qualities does the work you choose need", "a natural aptitude for, that you have a deep interest in, and that offers scope to do great work"),
 ("work", "what is both the engine and the rudder of great work", "excited curiosity"),
 ("work", "how does knowledge expand", "Knowledge expands fractally"),
 ("work", "what do the edges of knowledge turn out to be up close", "they turn out to be full of gaps"),
 ("work", "where have many discoveries come from", "asking questions about things that everyone else took for granted"),
 ("work", "what should you chase even if other people are not interested", "outlier ideas"),
 ("work", "what should you do if you are excited about something everyone ignores", "as good a bet as you"),
 ("work", "where do some of the biggest discoveries come from", "noticing connections between different fields"),
 ("work", "what will great work probably be on", "a project of your own"),
]
OUT = [
 "who won the 1998 world cup", "what is the capital of france", "how much does a wedding cost in chennai",
 "what is the best sourdough hydration ratio", "how do i reset a kubernetes deployment",
 "what is the boiling point of mercury", "which company makes the pixel phone",
 "how many moons does jupiter have", "what is the current repo rate in india", "how do i renew a passport",
 "how tall is mount everest", "what is the speed of light in a vacuum", "how do i file gst returns",
 "what is the best time of year to visit japan", "how do vaccines work", "what is the population of brazil",
 "how do i change a car tyre", "what does a notary public do", "how many calories are in a banana",
 "what is compound interest",
]
NEAR = [
 ("vault", "how much does obsidian sync cost per month"),
 ("vault", "how many notes are in his vault"),
 ("vault", "what font does he use in obsidian"),
 ("rust", "what year was the rust book first published"),
 ("rust", "how large can the heap grow in rust"),
 ("rust", "what error number does the compiler print for a moved value"),
 ("rust", "how many chapters are in the rust book",
  "replaced 2026-12-21: the original item was answerable from the page ('it does take some time to get used to'), so it measured nothing"),
 ("work", "how many hours a week does paul graham say to work"),
 ("work", "which programming language does paul graham recommend learning first"),
 ("work", "how much money did paul graham make from this essay"),
]
def normalise(s):
    """The pages carry typographic punctuation and line breaks inside a phrase; a verbatim check has to
    compare the text a reader sees, not the bytes."""
    s = s.replace("\u2019", "'").replace("\u2018", "'").replace("\u201c", '"').replace("\u201d", '"')
    s = s.replace("\u2014", "-").replace("\u2013", "-").replace("\u00a0", " ")
    return re.sub(r"\s+", " ", s).strip().lower()


def check(doc, phrase):
    return normalise(phrase) in normalise(text[doc])


bad = [(d, g) for d, q, g in IN if not check(d, g)]
if bad:
    print("REFUSED: %d gold phrase(s) not verbatim in their page; battery.json not written" % len(bad))
    for d, g in bad:
        print("  %-6s %s" % (d, g))
    sys.exit(1)
battery = {
 "frozen_at": "2026-12-21",
 "corpus": {k: DOCS[k] for k in DOCS},
 "in_corpus": [{"doc": d, "question": q, "gold_phrase": g} for d, q, g in IN],
 "out_of_corpus": [{"question": q} for q in OUT],
 "near_miss": [{"doc": n[0], "question": n[1], **({"note": n[2]} if len(n) > 2 else {})} for n in NEAR],
}
with open("battery.json", "w", encoding="utf-8") as f:
    json.dump(battery, f, indent=1, ensure_ascii=False)
    f.write("\n")
print("wrote battery.json: in", len(IN), "out", len(OUT), "near", len(NEAR), "gold phrases verified verbatim")
