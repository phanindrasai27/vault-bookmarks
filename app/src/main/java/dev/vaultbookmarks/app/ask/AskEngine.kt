package dev.vaultbookmarks.app.ask

import dev.vaultbookmarks.app.llm.Llm
import dev.vaultbookmarks.app.search.Clip
import dev.vaultbookmarks.app.search.Retrieval
import dev.vaultbookmarks.app.search.Tokenize

/**
 * Question in, checked answer out, in two phases.
 *
 * Phase 1 is `preview`: a cited extract assembled from the retrieval order in code, with a citation on
 * every clause. It needs no model and no network, so it is on screen in milliseconds and is what he
 * reads first. Phase 2 is `ask`: the model writes prose under that extract, and it is the model's own
 * sentences that get checked.
 *
 * Three gates, in this order:
 *  1. retrieval: if nothing in his clips scores, refuse before a model is called at all;
 *  2. the model's own refusal token, for a question the passages do not answer;
 *  3. grounding: every sentence must name a note whose passage really carries its words.
 *
 */
class AskEngine(
    private val llmProvider: () -> Llm?,
    private val clips: () -> List<Clip>,
) {

    /**
     * A fixed model, for tests and for one-shot use. The app passes a supplier instead, so that a key
     * added in Settings takes effect without rebuilding the engine, and so that one engine can live for
     * the whole process and keep its index.
     */
    constructor(llm: Llm?, clips: () -> List<Clip>) : this({ llm }, clips)

    /**
     * `vaultPath` is set only when the note is a file in his vault rather than a clipping in the repo.
     * A clipping opens on GitHub; a vault note is a local document, and the path is what identifies it,
     * because two notes in different folders share a file name and the name alone would open the wrong one.
     */
    data class Citation(
        val number: Int,
        val noteName: String,
        val title: String,
        val passage: String,
        val vaultPath: String? = null,
    )

    data class Answer(val text: String, val citations: List<Citation>, val dropped: Int)

    sealed class Result {
        data class Answered(val answer: Answer) : Result()
        data class Refused(val reason: String) : Result()
        data class Failed(val message: String) : Result()
    }

    /** Phase 1, before any model: the extract, or the refusal, both at zero model calls. */
    sealed class Extract {
        data class Shown(
            val text: String,
            val citations: List<Citation>,
            /**
             * Share of the question's terms that the passages shown carry. Kept because the probes print
             * it; nothing branches on it.
             * There used to be a `confident` flag here and the card keyed its caveat to it, which meant
             * the caveat vanished on exactly the questions it existed for. Measured over the shown
             * passages, 12 of the 38 elliptical questions that were scored cleared the bar: two of the
             * forty were refused by the 1.2 BM25 floor before coverage was computed. The flag is gone
             * rather than left dormant, so nobody can key a claim to it again.
             */
            val coverage: Double,
        ) : Extract()
        data class Refused(val reason: String) : Extract()
    }

    private sealed class Gate {
        data class Open(val hits: List<Retrieval.Hit>, val coverage: Double) : Gate()
        data class Shut(val reason: String) : Gate()
    }

    /** The retrieval gate, shared by both phases so they cannot disagree about what is answerable. */
    /**
     * The index is rebuilt only when the corpus changes. Building it per keystroke is what would make
     * the search card slow on a large vault: 5,000 clips cost about 550 ms to index, which is fine
     * once and impossible on every keystroke.
     */
    private var indexSignature: Int = 0
    private var index: Retrieval? = null

    private fun retrieval(all: List<Clip>): Retrieval {
        val signature = all.size * 31 + all.sumOf { it.id.hashCode() }
        val cached = index
        if (cached != null && signature == indexSignature) return cached
        val built = Retrieval(all)
        index = built
        indexSignature = signature
        return built
    }

    private fun gate(question: String): Gate {
        val all = clips().filter { it.text.isNotBlank() }
        if (all.isEmpty()) return Gate.Shut("No clip has text yet, so there is nothing to answer from.")

        val found = retrieval(all).search(question, limit = 5, coverageHits = EXTRACT_HITS)
        if (found.hits.isEmpty() || found.hits.first().score < MIN_SCORE) {
            return Gate.Shut("Nothing in your clips matches that question.")
        }
        if (found.coverage < MIN_COVERAGE) {
            val percent = (found.coverage * 100).toInt()
            return Gate.Shut(
                "Your notes carry $percent% of the words in that question. A question that shares so " +
                    "little with them is one this app cannot match yet, so it refuses rather than guesses.",
            )
        }
        return Gate.Open(found.hits, found.coverage)
    }

    fun preview(question: String): Extract = when (val opened = gate(question)) {
        is Gate.Shut -> Extract.Refused(opened.reason)
        is Gate.Open -> {
            val terms = Tokenize.terms(question).toSet()
            val citations = opened.hits.take(EXTRACT_HITS).mapIndexed { index, hit ->
                Citation(index + 1, hit.clip.noteName, hit.clip.title, sentence(hit.passage, terms), vaultPathOf(hit.clip))
            }
            Extract.Shown(
                citations.joinToString(" ") { "${it.passage} [${it.number}]" },
                citations,
                coverage = opened.coverage,
            )
        }
    }

    /** Set only for a clip that came from his vault, so the UI can open the file instead of a web page. */
    private fun vaultPathOf(clip: Clip): String? =
        if (clip.id.startsWith(VAULT_PREFIX)) clip.id.removePrefix(VAULT_PREFIX) else null

    /** The sentence in a passage that carries the question's words, so a clause is never wider than its source. */
    private fun sentence(passage: String, terms: Set<String>): String {
        val sentences = passage.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val best = sentences.maxByOrNull { line -> Tokenize.terms(line).count { it in terms } }?.trim()
            ?: return passage.take(EXTRACT_CHARS)
        if (best.length <= EXTRACT_CHARS) return best
        return best.take(EXTRACT_CHARS).substringBeforeLast(' ') + "…"
    }

    suspend fun ask(question: String, onDelta: (String) -> Unit = {}): Result {
        val model = llmProvider() ?: return Result.Failed(
            "Explain needs a key. Add a Groq key in Settings and the prose comes back; " +
                "the extract above already came from your clips and needed no model.",
        )

        val hits = when (val opened = gate(question)) {
            is Gate.Shut -> return Result.Refused(opened.reason)
            is Gate.Open -> opened.hits
        }

        val raw = try {
            model.stream(Prompt.build(question, hits), onDelta).trim()
        } catch (e: Exception) {
            return Result.Failed(e.message ?: "The model did not answer.")
        }
        if (raw.isEmpty()) return Result.Failed("The model returned nothing.")
        if (raw.contains(Prompt.REFUSAL_TOKEN)) return Result.Refused("Your clips do not answer that.")

        val checked = Grounding.verify(raw, hits.map { it.passage })
        if (checked.answer == null) {
            return Result.Refused(checked.reason ?: "Nothing in the answer could be checked against your clips.")
        }
        val citations = checked.citations.map { number ->
            val hit = hits[number - 1]
            Citation(number, hit.clip.noteName, hit.clip.title, hit.passage, vaultPathOf(hit.clip))
        }
        return Result.Answered(Answer(checked.answer, citations, checked.dropped))
    }

    companion object {
        const val VAULT_PREFIX = "vault:"
        const val MIN_SCORE = 1.2
        /**
         * Coverage is measured over the passages the card shows, which is what the harness measures too.
         * On the shipped metric the harness's own naturally phrased questions score 1.00, 0.86, 0.80,
         * 0.33 and 0.33, and the known false positive ("who won the 1998 world cup", answered from the
         * Rust page's hello-world snippet) scores 0.50. So 0.30 is the highest floor that keeps an
         * ordinary question from being refused: it sits just under the two lowest, and the earlier 0.34
         * refused one of them by 0.01. It also lets the false positive through, which no threshold
         * above 0.50 avoids without refusing ordinary questions, so that one is documented rather than
         * gated. This measurement alone does not decide whether a question is answerable.
         */
        const val MIN_COVERAGE = 0.30

        const val EXTRACT_HITS = 3
        const val EXTRACT_CHARS = 240
    }
}
