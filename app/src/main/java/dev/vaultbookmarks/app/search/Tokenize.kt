package dev.vaultbookmarks.app.search

/**
 * The words that carry meaning, for matching a question against a clip. Lower case, no punctuation,
 * no stop words, light suffix stripping so "owning" and "ownership" meet at "own".
 */
object Tokenize {

    private val STOP = setOf(
        "a", "an", "the", "and", "or", "but", "if", "of", "to", "in", "on", "for", "with", "without",
        "is", "are", "was", "were", "be", "been", "being", "it", "its", "this", "that", "these", "those",
        "as", "at", "by", "from", "into", "than", "then", "so", "such", "not", "no", "do", "does", "did",
        "can", "could", "should", "would", "will", "shall", "may", "might", "must", "about", "what",
        "when", "where", "which", "who", "whom", "whose", "how", "why", "i", "you", "he", "she", "we",
        "they", "my", "your", "his", "her", "our", "their", "me", "him", "us", "them", "there", "here",
        "just", "also", "more", "most", "some", "any", "all", "one", "two", "get", "got", "make", "made",
        "use", "used", "using", "like", "really", "very", "much", "many", "s", "t", "say", "says", "said",
        "according", "note", "notes", "clip", "clips", "thing", "things", "stuff",
    )

    fun terms(text: String): List<String> {
        val out = ArrayList<String>()
        val word = StringBuilder()
        for (char in text) {
            if (char.isLetterOrDigit()) {
                word.append(char.lowercaseChar())
            } else if (word.isNotEmpty()) {
                emit(word.toString(), out)
                word.setLength(0)
            }
        }
        if (word.isNotEmpty()) emit(word.toString(), out)
        return out
    }

    fun termSet(text: String): Set<String> = terms(text).toSet()

    private fun emit(raw: String, out: MutableList<String>) {
        if (raw.length < 2) return
        if (raw in STOP) return
        out.add(stem(raw))
    }

    fun stem(word: String): String {
        if (word.length <= 4) return word
        return when {
            word.endsWith("ies") && word.length > 5 -> word.dropLast(3) + "y"
            word.endsWith("ing") && word.length > 5 -> word.dropLast(3)
            word.endsWith("ed") && word.length > 5 -> word.dropLast(2)
            word.endsWith("es") && word.length > 5 -> word.dropLast(2)
            word.endsWith("s") && !word.endsWith("ss") && word.length > 4 -> word.dropLast(1)
            else -> word
        }
    }
}
