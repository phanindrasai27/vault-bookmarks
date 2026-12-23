import os, json, re
WORKDIR = os.environ.get('EVAL_WORKDIR', os.path.dirname(os.path.abspath(__file__)))
os.chdir(WORKDIR)
from appextract import readable
base = os.environ.get('EVAL_CLIPS', os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..',
                                                     'app', 'src', 'test', 'resources', 'clips')) + os.sep
DOCS = {'rust':'rust-ownership.html', 'vault':'stephango-vault.html', 'work':'paulgraham-greatwork.html'}
text = {k: re.sub(r'\s+', ' ', readable(open(base + f, encoding='utf-8', errors='replace').read())) for k, f in DOCS.items()}

# In his voice, answerable from the page, and built so that no distinctive content word of the
# question appears in the sentence that answers it. Frozen before any arm is run.
ITEMS = [
 ("rust", "who decides when my data is freed without me asking", "how a Rust program manages memory"),
 ("rust", "what happens to my stuff once the thing holding it disappears", "the value will be dropped"),
 ("rust", "which approach sweeps up after you automatically", "garbage collection"),
 ("vault", "where does someone else's writing end up in his setup", "things other people wrote"),
 ("vault", "why doesn't he sort things into containers", "many of my entries belong to more than one area of thought"),
 ("vault", "how does he get around without a tree", "quick switcher"),
 ("work", "what steers and drives the best thing you'll ever make", "excited curiosity"),
 ("work", "why does it seem tidy until you walk up to it", "they turn out to be full of gaps"),
 ("work", "what should you pursue when nobody else cares", "outlier ideas"),
 ("vault", "what keeps my work alive after the app that made it dies", "files you can control"),
]
STOP = set("a an the and or of to in on for with is are was were be been it its this that these those as at by from into than then so not no do does did can could should would will what when where which who how why i you he she we they my your his her our their me him us them there here about".split())
def words(s): return [w for w in re.findall(r"[a-z']+", s.lower()) if w not in STOP and len(w) > 2]
out, bad = [], []
for doc, q, gold in ITEMS:
    if gold.lower() not in text[doc].lower():
        bad.append((doc, gold)); continue
    sents = [s.strip() for s in re.split(r'(?<=[.!?])\s+', text[doc]) if gold.lower() in s.lower()]
    sent = sents[0] if sents else ""
    overlap = sorted(set(words(q)) & set(words(sent)))
    out.append({"doc": doc, "question": q, "gold_phrase": gold, "gold_sentence": sent, "content_word_overlap": overlap})
print("missing gold:", bad)
for it in out:
    print("overlap %-28s | %s" % (it["content_word_overlap"], it["question"]))
json.dump({"frozen_at": "2026-12-21", "items": out}, open("paraphrase.json", "w"), indent=1, ensure_ascii=False)

