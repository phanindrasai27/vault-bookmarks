package dev.vaultbookmarks.app.classify

import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.llm.Llm
import dev.vaultbookmarks.app.llm.Topics

/** Which tier produced a category. OFFLINE never leaves the phone; MODEL sends an excerpt to a model host. */
enum class Source { OFFLINE, MODEL }

/**
 * A category and its tags, plus how sure the tier was and, in one line, why. `topics` is ordered:
 * the first word is the item's category, the rest are tags. That is the same shape the vault's
 * `topics:` property already takes, so nothing in the note format changes.
 */
data class Verdict(
    val topics: List<String>,
    val confidence: Double,
    val source: Source,
    val because: String,
)

/**
 * Tier one: the rule table in [Tagger], wrapped in a confidence. It never touches the network and
 * never needs a key, so it answers on a plane, in a tunnel, and on a phone with no account set up.
 *
 * A host match is strong enough to stand alone. A single word in the body of a page is not: that is
 * the case that gets queued for a model rather than guessed at.
 */
object Classifier {

    /** Below this, the answer is a guess worth keeping but worth asking a model about later. */
    const val CONFIDENCE_FLOOR = 0.35

    fun offline(bookmark: Bookmark): Verdict {
        val scored = Tagger.scores(bookmark)
        if (scored.isEmpty()) {
            return Verdict(emptyList(), 0.0, Source.OFFLINE, "nothing in the link, the title or the text matched")
        }
        val top = scored[0]
        val second = scored.getOrNull(1)?.second ?: 0
        // A host match alone is 6 and is trusted; a single word in a page's body is 1 and is not.
        val strength = minOf(1.0, top.second / 6.0)
        val margin = if (second <= 0) 1.0 else (top.second - second).toDouble() / top.second
        val confidence = strength * (0.6 + 0.4 * margin)
        val topics = mutableListOf(top.first)
        for ((topic, score) in scored.drop(1)) {
            if (topics.size >= 3) break
            if (score * 2 >= top.second) topics.add(topic)
        }
        return Verdict(topics, confidence, Source.OFFLINE, "${top.first} scored ${top.second}: " + topics.joinToString(", "))
    }
}

/**
 * Tier two: a free model, only when a key is saved. The host is named here and in the app's Settings
 * text, because this is the one path on which what he saved leaves the phone.
 *
 * What leaves: the title, the link, his line if he wrote one, and at most [EXCERPT_CHARS] characters of
 * the page's text. Nothing else, no account, no device identifier. What comes back: up to three words
 * from [Topics.VOCABULARY].
 */
class ModelClassifier(private val llm: Llm) {

    suspend fun classify(bookmark: Bookmark): Verdict? {
        val reply = try {
            llm.complete(prompt(bookmark), maxTokens = 40)
        } catch (e: Exception) {
            // No signal, no key, rate limit, dead server: all the same answer here, which is "ask again later".
            return null
        }
        val picked = Topics.parse(reply)
        if (picked.isEmpty()) return null
        return Verdict(picked, 0.9, Source.MODEL, "the model chose " + picked.joinToString(", "))
    }

    fun prompt(bookmark: Bookmark): String {
        val out = StringBuilder()
        out.append("You are labelling one saved link with topics from a fixed list.\n\n")
        out.append("Choose the one topic it is mostly about, then up to two more if they clearly apply. ")
        out.append("Use only words from the list, exactly as written. If nothing fits, reply: none.\n\n")
        out.append("List: ").append(Topics.VOCABULARY.joinToString(", ")).append("\n\n")
        out.append("Title: ").append(bookmark.title.ifBlank { "(none)" }).append('\n')
        out.append("Link: ").append(bookmark.url).append('\n')
        if (bookmark.line.isNotBlank()) out.append("His line: ").append(bookmark.line).append('\n')
        val text = bookmark.text.orEmpty().take(EXCERPT_CHARS)
        if (text.isNotBlank()) out.append("Text: ").append(text).append('\n')
        out.append("\nReply with the topic words only, comma separated, most important first.\n")
        return out.toString()
    }

    companion object {
        /** The only host this app sends a saved item to. Shown in Settings and in the README. */
        const val HOST = "api.groq.com"

        /** 1,200 characters is enough to tell an essay from a changelog, and it is a short excerpt. */
        const val EXCERPT_CHARS = 1200
    }
}
