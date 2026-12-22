package dev.vaultbookmarks.app.search

import kotlin.math.ln

/** One saved clip, as retrieval sees it. */
data class Clip(
    val id: String,
    val noteName: String,
    val title: String,
    val line: String,
    val topics: List<String>,
    val text: String,
    /** The lines he selected on the page when he shared it. Empty when the share carried no selection. */
    val highlight: String = "",
)

/**
 * BM25 over passages, on the phone. A few hundred clips index in milliseconds and answer a question
 * in single-digit milliseconds, which is why the wait is the model and not this.
 * `RetrievalBenchmarkTest` prints the numbers.
 */
class Retrieval(val clips: List<Clip>) {

    data class Hit(val clip: Clip, val passage: String, val score: Double)

    data class Result(val hits: List<Hit>, val coverage: Double)

    private class Doc(val clip: Clip, val text: String, val tf: Map<String, Int>, val length: Int)

    private val docs: List<Doc>
    private val df: Map<String, Int>
    private val averageLength: Double
    private val clipHighlights: Map<String, Set<String>>

    init {
        val built = ArrayList<Doc>()
        for (clip in clips) {
            for (passage in passages(clip.text)) {
                val terms = Tokenize.terms(passage)
                if (terms.isEmpty()) continue
                built.add(Doc(clip, passage, terms.groupingBy { it }.eachCount(), terms.size))
            }
        }
        docs = built
        val frequencies = HashMap<String, Int>()
        for (doc in docs) for (term in doc.tf.keys) frequencies[term] = (frequencies[term] ?: 0) + 1
        df = frequencies
        averageLength = if (docs.isEmpty()) 1.0 else docs.sumOf { it.length }.toDouble() / docs.size
        clipHighlights = clips.associate { clip -> clip.id to Tokenize.termSet(clip.highlight) }
    }

    /**
     * `coverageHits` is how many of the returned passages the coverage is computed over: the app passes
     * the number it actually shows him, so the number the gate uses is the number he can check.
     */
    fun search(query: String, limit: Int = 6, coverageHits: Int = limit): Result {
        val queryTerms = Tokenize.terms(query).distinct()
        if (queryTerms.isEmpty() || docs.isEmpty()) return Result(emptyList(), 0.0)

        val best = LinkedHashMap<String, Pair<Doc, Double>>()
        for (doc in docs) {
            var score = 0.0
            for (term in queryTerms) {
                val frequency = doc.tf[term] ?: continue
                val documents = df[term] ?: 0
                val idf = ln(1.0 + (docs.size - documents + 0.5) / (documents + 0.5))
                val denominator = frequency + K1 * (1 - B + B * doc.length / averageLength)
                score += idf * (frequency * (K1 + 1)) / denominator
            }
            val headerTerms = Tokenize.termSet(header(doc.clip))
            score += queryTerms.count { it in headerTerms } * HEADER_BONUS
            // What he marked on the page is the cheapest relevance signal there is: no model, no fetch.
            // It is added before the zero check, because a highlight can be the only thing that matches.
            val highlighted = clipHighlights[doc.clip.id].orEmpty()
            score += queryTerms.count { it in highlighted } * HIGHLIGHT_BONUS
            if (score <= 0.0) continue
            val existing = best[doc.clip.id]
            if (existing == null || existing.second < score) best[doc.clip.id] = doc to score
        }

        val hits = best.values
            .sortedByDescending { it.second }
            .take(limit)
            .map { Hit(it.first.clip, it.first.text, it.second) }

        // Coverage is over the passages being handed back, not over the whole note. It used to count the
        // note's header, title, topics and full text, which is a strictly weaker quantity: a note whose
        // filename happens to share the question's words scored high while the passage cited said
        // nothing, and the threshold had been derived from passage coverage. Same question, same
        // passages as the citation, so the number the gate uses is the number a reader can check.
        val shown = hits.take(coverageHits).map { Tokenize.termSet(it.passage) }
        val covered = queryTerms.count { term -> shown.any { term in it } }
        return Result(hits, if (queryTerms.isEmpty()) 0.0 else covered.toDouble() / queryTerms.size)
    }

    private fun header(clip: Clip): String =
        clip.title + " " + clip.line + " " + clip.topics.joinToString(" ") + " " + clip.noteName

    companion object {
        private const val K1 = 1.2
        private const val B = 0.75
        private const val HEADER_BONUS = 1.5
        /**
         * A tiebreaker, not a match. At 3.0 one highlighted word cleared the 1.2 score gate on its own
         * and outranked a real match, which is the opposite of what a bonus should do.
         */
        private const val HIGHLIGHT_BONUS = 0.75
        private const val PASSAGE = 700

        /** Passages are what gets cited, so they break on sentences, not on bytes. */
        fun passages(text: String): List<String> {
            val clean = text.replace(Regex("\\s+"), " ").trim()
            if (clean.isEmpty()) return emptyList()
            if (clean.length <= PASSAGE) return listOf(clean)
            val sentences = Regex("(?<=[.!?])\\s+").split(clean)
                .flatMap { sentence -> if (sentence.length <= PASSAGE) listOf(sentence) else sentence.chunked(PASSAGE) }
            val out = ArrayList<String>()
            val current = StringBuilder()
            for (sentence in sentences) {
                if (current.length + sentence.length > PASSAGE && current.isNotEmpty()) {
                    out.add(current.toString().trim())
                    current.setLength(0)
                }
                current.append(sentence).append(' ')
            }
            if (current.isNotBlank()) out.add(current.toString().trim())
            return out
        }
    }
}
