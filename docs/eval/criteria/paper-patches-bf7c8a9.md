# Paper patches from the bf7c8a9 audit

Adversary lane, 2026-12-23. Written to be pasted. Each block quotes the current sentence from
`docs/paper/elliptical-questions.md` at bf7c8a9, then the replacement.

**Two numbers in here move when the fixed-scorer run lands**: 16 becomes 17 and 2 becomes 3. Freeze them
against the re-run before applying, so the paper carries one set.

---

## 1. Section 6's summary, which contradicts the paper's own 6.1

**Current:**

> Handed the paragraph that contains the answer, a 26.6 MB int8 reader returns the answering sentence twice
> in forty and abstains thirty-five times. The component that fails is the no-answer head, which decides
> whether a passage answers the question; the span head is barely exercised, because the no-answer score
> wins first. This report does not separate the two: that needs a reader with the no-answer path removed,
> which was not run.

**Replacement:**

> Handed the paragraph that contains the answer, a 26.6 MB int8 reader returns the answering sentence twice
> in forty and abstains thirty-five times. The experiment that would separate the refusal from the missing
> span, the same paragraphs with the no-answer path removed, has since been run (6.1). It does not separate
> them. What it does show is narrower than either component: the forced span lands inside the answering
> sentence sixteen times in thirty-nine and returns the answering phrase twice, so the reader reaches the
> sentence about two times in five and then fails to lift the answer out of it.

Why not a smaller edit: three claims in the current text are false, and the paper contradicts all three
itself in 6.1. "Which was not run" is false. "The span head is barely exercised" is the exact sentence
6.1's correction paragraph says was rewritten. And "the component that fails is the no-answer head" is
overturned by the run, which puts exact-phrase extraction in the extraction band and finds the two
components not separable. The summary is the wrong side; 6.1 is the right side.

---

## 2. "Settled", which the next sentence contradicts

**Current:**

> Whether the abstention is the no-answer head or the span head has since been settled by removing the
> comparison and re-running the same paragraphs (6.1): the forced span is right twice in thirty-nine, and
> on thirty-two of the thirty-seven misses it scores below the null the same model gave with the head on.

**Replacement:**

> Whether the abstention is the no-answer head or the span head has since been probed by removing the
> comparison and re-running the same paragraphs (6.1), and the probe does not settle it: the forced span is
> right twice in thirty-nine, it lands inside the answering sentence sixteen times in thirty-nine, and on
> thirty-two of the thirty-seven misses the span scores below the null the same model gave with the head on.

---

## 3. "The same collapse", which overstates Chen

**Current:**

> That no single sufficiency signal suffices is itself now a general finding: Chen et al. (2026) report the
> same collapse across six datasets and combine three signals, which makes what follows a calibration
> point for one fixed threshold rather than a verdict on coverage as such.

**Replacement:**

> That no single sufficiency signal suffices is itself now a general finding: Chen et al. (2026) report
> that no single signal works across six datasets and combine three, one of which is whether every part of
> the question is covered. That makes what follows a calibration point for one fixed threshold rather than
> a verdict on coverage as such.

---

## 4. The Hardt sentence, which closes the design question

Add to related work, in the paraphrase and adversarial-question-writing paragraph or as its own sentence at
the end of the coreference paragraph:

> Hardt (2023) is the closest design antecedent and should be read as one: paired ellipsis and non-ellipsis
> examples with a question that requires resolution, and the finding that models manage the non-elliptical
> member and struggle with all but the simplest elliptical ones. The matched explicit-versus-elliptical
> control this report considered and did not run is that design, which is a second reason beyond the
> battery's size that it was not worth running here.

---

## 5. Chen's construction warning, applied to this battery

Add to section 2, after the class table, or to section 8 as a fifth falsifier-adjacent paragraph:

> Chen et al. (2026) name a defect this battery shares. Removing relevant evidence, or pairing evidence with
> an unrelated question, can reveal the label through lexical overlap or evidence position, and they control
> it with substitution, deletion and question-swap edits. This battery controls it by declaration instead:
> the elliptical class is defined as sharing no content word with its answering sentence, which also means
> the class cannot be made explicit without restoring the overlap it was built to remove. That is why the
> matched explicit control was designed and then dropped rather than run, and it is the one construction
> defect a reader should hold against every number in section 3.

---

## 6. What not to change

The section 9 amendment on Ushno's lower-bound reading is a claim about what Ushno wrote, and I cannot check
it from this tree; it should stay attributed to him rather than asserted in the paper's own voice, which is
how it currently reads.

The 6.1 provenance paragraph, the mask correction, and the 70-of-80 sentence all check out against the
committed files and should stay as they are.
