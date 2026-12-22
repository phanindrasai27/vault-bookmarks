package dev.vaultbookmarks.app.llm

import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark

/**
 * Topic assignment by something that reads the item, from a controlled list: the topic words his vault
 * already uses, plus the ones his links plainly need. The rule table stays as the offline fallback,
 * so a phone with no key and no signal still tags what it captures.
 */
object Topics {

    val VOCABULARY: List<String> = listOf(
        // his vault's own topic words
        "note-taking", "obsidian", "evergreen", "reflection", "values", "stoicism", "ethics",
        "empiricism", "philosophy", "software", "money", "decisions",
        // the rest of what his links are about
        "ai", "android", "art", "books", "career", "cooking", "data", "databases", "design",
        "economics", "film", "health", "history", "investing", "javascript", "kotlin", "language",
        "law", "learning", "linux", "management", "math", "music", "physics", "poetry", "politics",
        "privacy", "product", "productivity", "psychology", "python", "reading", "research", "rust",
        "science", "security", "sleep", "startups", "travel", "writing",
    )

    fun prompt(bookmark: Bookmark): String {
        val builder = StringBuilder()
        builder.append("You are labelling a saved bookmark with topics.\n\n")
        builder.append("Choose at most three topics from the list that the bookmark is actually about. ")
        builder.append("Use the exact words from the list. If none of them fit, reply with the single word: none.\n\n")
        builder.append("List: ").append(VOCABULARY.joinToString(", ")).append("\n\n")
        builder.append("Title: ").append(bookmark.title.ifBlank { "(none)" }).append('\n')
        builder.append("Link: ").append(bookmark.url).append('\n')
        if (bookmark.line.isNotBlank()) builder.append("His note: ").append(bookmark.line).append('\n')
        val text = bookmark.text.orEmpty().take(1200)
        if (text.isNotBlank()) builder.append("Text: ").append(text).append('\n')
        builder.append("\nReply with the topic words only, comma separated.\n")
        return builder.toString()
    }

    fun parse(reply: String): List<String> {
        val cleaned = reply.lowercase()
            .replace(Regex("[^a-z0-9\\s,-]"), " ")
            .split(',', '\n')
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.isNotEmpty() }
        val picked = ArrayList<String>()
        for (candidate in cleaned) {
            val match = VOCABULARY.firstOrNull { it == candidate }
                ?: VOCABULARY.firstOrNull { candidate.split(' ').contains(it) }
                ?: continue
            if (!picked.contains(match)) picked.add(match)
            if (picked.size == 3) break
        }
        return picked
    }
}

/** Reads the clip, then picks topics. Falls back to the rule table when there is no model or no reply. */
class TopicAssigner(private val llm: Llm?) {

    suspend fun assign(bookmark: Bookmark): List<String> {
        val model = llm ?: return Tagger.suggest(bookmark)
        val reply = try {
            model.complete(Topics.prompt(bookmark), maxTokens = 40)
        } catch (e: Exception) {
            return Tagger.suggest(bookmark)
        }
        val picked = Topics.parse(reply)
        return if (picked.isEmpty()) Tagger.suggest(bookmark) else picked
    }
}
