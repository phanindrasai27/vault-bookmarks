# Revision log for the 14 items whose answering sentence was reworded after delivery.
# "Before" is reconstructed by putting the original sentence back into the current
# paragraph, so the two rows differ only in that sentence's wording.
import json
from appendix import tfidf_rank, rank_with, bigram, lcs, sents
from paraphrase import PARAPHRASE
d = json.load(open("items.json")); cur = {x["id"]: x for x in d["A"]}
rows = []
for iid in [i for i in cur if i in PARAPHRASE]:
    it = cur[iid]; old, new = PARAPHRASE[iid]; q = it["q"]
    before_para = it["para"].replace(new, old)
    assert before_para.count(old) == 1
    gb = sents(before_para).index(old)
    ga = sents(it["para"]).index(new)
    rows.append((iid,
        f"{tfidf_rank(before_para,q,gb)}/{rank_with(bigram,before_para,q,gb)}/{rank_with(lcs,before_para,q,gb)}",
        f"{tfidf_rank(it['para'],q,ga)}/{rank_with(bigram,it['para'],q,ga)}/{rank_with(lcs,it['para'],q,ga)}",
        ga+1, it["n"]))
L = ["## Revision log: the 14 reworded answering sentences", "",
 "Added after the first delivery, at the request of the lane, and the only change made to Set A since it was sent. For each item the answering sentence was reworded so that it stops echoing the question's own words. The question is unchanged, the answer is unchanged, the sentence keeps its place in the paragraph, and nothing else in the paragraph was edited, so the movement below is attributable to this change alone. Ranks are tf-idf / bigram / longest-common-subsequence, before and after.", "",
 "| item | ranks before | ranks after | position |", "| --- | --- | --- | --- |"]
for r in rows:
    L.append(f"| {r[0]} | {r[1]} | {r[2]} | {r[3]} of {r[4]} |")
L += ["",
 "Across Set A as a whole: the number of items whose gold shares at least one distinctive content word with its question, at rank 1 under tf-idf, fell from 22 of 32 to 10 of 32. Items at rank 1 under all three measures fell from 14 of 32 to 0 of 32, and items at rank 1 under none of the three rose from 10 of 32 to 21 of 32; 11 items now sit at rank 1 under some measures but not all, which the earlier summary left out. The position histogram is identical before and after, because no sentence moved.", "",
 "A16 is worth reading closely. Restoring the word surveyor to the rewritten sentence, because the question presupposes a surveyor, put that item back at rank 1 under tf-idf. One noun was the whole difference between retrievable and not, which is the smallest unit this measurement can see.", ""]
open("revlog.md","w").write("\n".join(L))
print("\n".join(L[:8])); print("rows", len(rows))
