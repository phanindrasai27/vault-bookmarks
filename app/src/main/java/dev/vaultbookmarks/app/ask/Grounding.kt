package dev.vaultbookmarks.app.ask

import dev.vaultbookmarks.app.search.Tokenize

/**
 * The check that makes the answer worth trusting: every sentence must name a note, and the words of
 * the sentence must actually be in the passage it names. Anything that cannot be checked is dropped,
 * and an answer with nothing left is not an answer.
 */
object Grounding {

    data class Outcome(val answer: String?, val citations: List<Int>, val dropped: Int, val reason: String?)

    fun verify(raw: String, passages: List<String>): Outcome {
        val sentences = sentences(raw)
        if (sentences.isEmpty()) return Outcome(null, emptyList(), 0, "The answer was empty.")

        val kept = ArrayList<String>()
        val cited = LinkedHashSet<Int>()
        var dropped = 0
        for (sentence in sentences) {
            val numbers = Regex("\\[(\\d{1,2})]").findAll(sentence)
                .mapNotNull { it.groupValues[1].toIntOrNull() }
                .filter { it in 1..passages.size }
                .toList()
            if (numbers.isEmpty()) {
                dropped += 1
                continue
            }
            val source = numbers.joinToString(" ") { passages[it - 1] }
            if (!supported(sentence, source)) {
                dropped += 1
                continue
            }
            kept.add(sentence.trim())
            cited.addAll(numbers)
        }

        if (kept.isEmpty()) {
            return Outcome(null, emptyList(), dropped, "Nothing in the answer could be checked against your clips.")
        }
        return Outcome(kept.joinToString(" "), cited.sorted(), dropped, null)
    }

    /** A sentence is supported when most of its meaning words are in the passage and every number in it is too. */
    fun supported(sentence: String, passage: String): Boolean {
        // The citation marker is not part of the claim: neither its digits nor its brackets count.
        val claimOnly = sentence.replace(Regex("\\[\\d{1,2}]"), " ")
        val claim = Tokenize.terms(claimOnly)
        if (claim.isEmpty()) return false
        val source = Tokenize.terms(passage).toSet()
        val covered = claim.count { it in source }.toDouble() / claim.size
        if (covered < MIN_COVERAGE) return false
        val numbers = Regex("\\d+(?:\\.\\d+)?").findAll(claimOnly).map { it.value }.toList()
        val sourceText = passage.replace(",", "")
        return numbers.all { sourceText.contains(it) }
    }

    fun sentences(text: String): List<String> {
        val cleaned = text.replace(Regex("\\s+"), " ").trim()
        if (cleaned.isEmpty()) return emptyList()
        return Regex("(?<=[.!?])\\s+").split(cleaned)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    /** How much of a sentence's meaning is in the passage: for the tests, and for the log. */
    fun coverage(sentence: String, passage: String): Double {
        val claim = Tokenize.terms(sentence.replace(Regex("\\[\\d{1,2}]"), " "))
        if (claim.isEmpty()) return 0.0
        val source = Tokenize.terms(passage).toSet()
        return claim.count { it in source }.toDouble() / claim.size
    }

    private const val MIN_COVERAGE = 0.5
}
