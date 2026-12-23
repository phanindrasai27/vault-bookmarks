"""The elliptical class: the ten-item pilot, and the verification of the frozen forty.

The committed class in `paraphrase.json` has forty items. Ten of them were written by this script on
2026-12-21; the other thirty were written by hand on 2026-12-22 and no script produces them, so this file
cannot rebuild the class. What it can do:

    python3 paraphrase_build.py            rebuild the ten-item pilot in memory and print it
    python3 paraphrase_build.py --verify   check every committed item against its page

`--verify` is the check the report leans on: for each of the forty, the gold phrase appears verbatim in
its page, the gold sentence appears verbatim in its page, the sentence contains the phrase, and the
question shares no content word with the sentence.

It writes nothing. `paraphrase.json` is a frozen input, and a builder that wrote ten items over it would
delete the thirty it cannot produce.
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORKDIR = os.environ.get('EVAL_WORKDIR', HERE)
os.chdir(WORKDIR)
sys.path.insert(0, HERE)
from appextract import readable  # noqa: E402

base = os.environ.get('EVAL_CLIPS', os.path.join(HERE, 'pages')) + os.sep
DOCS = {'rust': 'rust-ownership.html', 'vault': 'stephango-vault.html', 'work': 'paulgraham-greatwork.html'}
text = {k: re.sub(r'\s+', ' ', readable(open(base + f, encoding='utf-8', errors='replace').read()))
        for k, f in DOCS.items()}


def normalise(s):
    s = s.replace('\u2019', "'").replace('\u2018', "'").replace('\u201c', '"').replace('\u201d', '"')
    s = s.replace('\u2014', '-').replace('\u2013', '-').replace('\u00a0', ' ')
    return re.sub(r'\s+', ' ', s).strip().lower()


PAGES = {k: normalise(v) for k, v in text.items()}

# In his voice, answerable from the page, and built so that no distinctive content word of the
# question appears in the sentence that answers it. The pilot, frozen before any arm was run.
ITEMS = [
    ("rust", "who decides when my data is freed without me asking", "how a Rust program manages memory"),
    ("rust", "what happens to my stuff once the thing holding it disappears", "the value will be dropped"),
    ("rust", "which approach sweeps up after you automatically", "garbage collection"),
    ("vault", "where does someone else's writing end up in his setup", "things other people wrote"),
    ("vault", "why doesn't he sort things into containers",
     "many of my entries belong to more than one area of thought"),
    ("vault", "how does he get around without a tree", "quick switcher"),
    ("work", "what steers and drives the best thing you'll ever make", "excited curiosity"),
    ("work", "why does it seem tidy until you walk up to it", "they turn out to be full of gaps"),
    ("work", "what should you pursue when nobody else cares", "outlier ideas"),
    ("vault", "what keeps my work alive after the app that made it dies", "files you can control"),
]
STOP = set("a an the and or of to in on for with is are was were be been it its this that these those as at "
           "by from into than then so not no do does did can could should would will what when where which "
           "who how why i you he she we they my your his her our their me him us them there here about".split())


def words(s):
    return [w for w in re.findall(r"[a-z']+", s.lower()) if w not in STOP and len(w) > 2]


def build():
    out, bad = [], []
    for doc, q, gold in ITEMS:
        if normalise(gold) not in PAGES[doc]:
            bad.append((doc, gold))
            continue
        sents = [s.strip() for s in re.split(r'(?<=[.!?])\s+', text[doc])
                 if normalise(gold) in normalise(s)]
        sent = sents[0] if sents else ""
        overlap = sorted(set(words(q)) & set(words(sent)))
        out.append({"doc": doc, "question": q, "gold_phrase": gold, "gold_sentence": sent,
                    "content_word_overlap": overlap})
    return out, bad


def verify():
    path = os.path.join(HERE, 'paraphrase.json')
    items = json.load(open(path, encoding='utf-8'))['items']
    bad = []
    for i, it in enumerate(items, 1):
        page = PAGES[it['doc']]
        if normalise(it['gold_phrase']) not in page:
            bad.append((i, 'gold phrase not verbatim in its page'))
        if normalise(it['gold_sentence']) not in page:
            bad.append((i, 'gold sentence not verbatim in its page'))
        if normalise(it['gold_phrase']) not in normalise(it['gold_sentence']):
            bad.append((i, 'gold phrase not in its sentence'))
        overlap = sorted(set(words(it['question'])) & set(words(it['gold_sentence'])))
        if overlap:
            bad.append((i, 'question shares content words with its sentence: %s' % overlap))
    print('verified %d committed items against %s: %d failures' % (len(items), path, len(bad)))
    for row in bad:
        print('  FAIL', row)
    return 1 if bad else 0


if __name__ == '__main__':
    if '--verify' in sys.argv[1:]:
        sys.exit(verify())
    out, bad = build()
    print('pilot rebuilt: %d of %d items, gold not found: %s' % (len(out), len(ITEMS), bad))
    for it in out:
        print('overlap %-28s | %s' % (it['content_word_overlap'], it['question']))
    print('wrote nothing: the committed class is a frozen input')
