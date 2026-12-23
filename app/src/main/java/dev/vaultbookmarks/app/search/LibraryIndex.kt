package dev.vaultbookmarks.app.search

import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.data.Bookmark
import java.time.LocalDate

/**
 * The library as it sits on the phone: every saved item, searchable from the second it is saved.
 *
 * `Retrieval` answers questions from passages and leaves out a clip with no text, which is right for a
 * cited answer and wrong for finding something he saved. This index is for finding the item itself:
 * the title, the link, the domain, his line, his highlight, the page's text and the topics once they
 * exist. It reads the raw record, so a save whose page never loaded, that nothing has categorized yet,
 * or that never reached the vault is still in here.
 *
 * Everything is computed once per change of the library. A search is a pass over term sets, which is
 * microseconds for a few hundred items and needs no server, no network and no model.
 */
class LibraryIndex(val items: List<Bookmark>) {

    /** One result: the item, why it scored, and the line of it worth showing under the title. */
    data class Match(
        val bookmark: Bookmark,
        val score: Double,
        val snippet: String,
        val fields: List<String>,
        /** Share of the query's words this item carries: 1.0 means every one of them. */
        val coverage: Double = 0.0,
    )

    /** How far back a date filter reaches. */
    enum class Period { ANY, TODAY, WEEK, MONTH }

    /**
     * A filter over the library. `topic` is a category once one exists, `uncategorizedOnly` is the
     * group for everything the tagger has not named yet, and `period` narrows by capture date.
     */
    data class Facet(
        val topic: String? = null,
        val uncategorizedOnly: Boolean = false,
        val period: Period = Period.ANY,
    ) {
        val active: Boolean get() = topic != null || uncategorizedOnly || period != Period.ANY
    }

    data class TopicCount(val topic: String, val count: Int)

    private class Doc(
        val bookmark: Bookmark,
        val title: Set<String>,
        val domain: Set<String>,
        val notes: Set<String>,
        val topics: Set<String>,
        val highlight: Set<String>,
        val link: Set<String>,
        val body: Set<String>,
        val haystack: String,
    )

    private val docs: List<Doc> = items.map { build(it) }

    /** Every category that exists, most used first, and how many items carry it. */
    fun topics(): List<TopicCount> = items
        .flatMap { it.topics }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { TopicCount(it.key, it.value) }

    /** Items with no topic yet. The group the library shows instead of hiding them. */
    fun uncategorized(): List<Bookmark> = items.filter { it.topics.isEmpty() }

    fun inFacet(bookmark: Bookmark, facet: Facet, today: LocalDate = LocalDate.now()): Boolean {
        if (facet.topic != null && !bookmark.topics.contains(facet.topic)) return false
        if (facet.uncategorizedOnly && bookmark.topics.isNotEmpty()) return false
        return within(bookmark, facet.period, today)
    }

    /**
     * Empty query means "show me what the facet holds", newest first, which is how browsing works
     * before anything has been typed. A query matches on whole words and on word starts, and falls
     * back to a plain substring when the words are all stop words, so a search for "the" still finds
     * the line that has it.
     */
    fun search(
        query: String = "",
        facet: Facet = Facet(),
        limit: Int = 50,
        today: LocalDate = LocalDate.now(),
    ): List<Match> {
        val scoped = docs.filter { inFacet(it.bookmark, facet, today) }
        val text = query.trim()
        if (text.isEmpty()) {
            return scoped
                .sortedWith(compareByDescending<Doc> { it.bookmark.capturedAt })
                .take(limit)
                .map { Match(it.bookmark, 0.0, preview(it.bookmark), emptyList()) }
        }

        val terms = Tokenize.terms(text).distinct()
        if (terms.isEmpty()) return substringMatches(scoped, text, limit)

        val scored = ArrayList<Match>()
        for (doc in scoped) {
            var score = 0.0
            val matched = ArrayList<String>(terms.size)
            val fields = LinkedHashSet<String>()
            for (term in terms) {
                val hit = scoreTerm(term, doc)
                if (hit == null) continue
                score += hit.first
                fields.add(hit.second)
                matched.add(term)
            }
            if (matched.isEmpty()) continue
            // A result that carries every word is what he asked for; one that carries half of them is
            // still shown below it rather than dropped, because half a match beats an empty screen.
            val coverage = matched.size.toDouble() / terms.size
            scored.add(Match(doc.bookmark, score * coverage, snippet(doc, terms), fields.toList(), coverage))
        }

        return scored
            .sortedWith(
                compareByDescending<Match> { it.coverage }
                    .thenByDescending { it.score }
                    .thenByDescending { it.bookmark.capturedAt },
            )
            .take(limit)
    }

    private fun substringMatches(docs: List<Doc>, needle: String, limit: Int): List<Match> = docs
        .filter { it.haystack.contains(needle, ignoreCase = true) }
        .sortedWith(compareByDescending<Doc> { it.bookmark.capturedAt })
        .take(limit)
        .map { Match(it.bookmark, 1.0, window(it.bookmark.text.orEmpty().ifBlank { it.bookmark.line }, needle), emptyList()) }

    /**
     * The best field a query term lands in, and its weight. A whole word beats a word start: "rust"
     * in a title is a stronger signal than "rust" opening "rustacean" in a page's body.
     */
    private fun scoreTerm(term: String, doc: Doc): Pair<Double, String>? {
        var best: Pair<Double, String>? = null
        fun consider(field: Set<String>, weight: Double, name: String) {
            val exact = field.contains(term)
            val prefix = !exact && term.length >= 3 && field.any { it.startsWith(term) }
            val value = if (exact) weight else if (prefix) weight * PREFIX else 0.0
            if (value > 0.0 && (best == null || value > best!!.first)) best = value to name
        }
        consider(doc.title, TITLE, "title")
        consider(doc.topics, TOPIC, "topics")
        consider(doc.domain, DOMAIN, "domain")
        consider(doc.notes, NOTES, "notes")
        consider(doc.highlight, HIGHLIGHT, "highlight")
        consider(doc.link, LINK, "link")
        consider(doc.body, BODY, "text")
        return best
    }

    private fun build(bookmark: Bookmark): Doc {
        val host = Links.host(bookmark.url)
        val text = bookmark.text.orEmpty()
        val notes = bookmark.line
        val highlight = bookmark.highlight
        val topics = bookmark.topics.joinToString(" ")
        return Doc(
            bookmark = bookmark,
            title = Tokenize.termSet(bookmark.title),
            domain = Tokenize.termSet(host),
            notes = Tokenize.termSet(notes),
            topics = Tokenize.termSet(topics),
            highlight = Tokenize.termSet(highlight),
            link = Tokenize.termSet(bookmark.url),
            body = Tokenize.termSet(text),
            haystack = listOf(bookmark.title, notes, highlight, bookmark.url, host, topics, text).joinToString("\n"),
        )
    }

    private fun preview(bookmark: Bookmark): String =
        bookmark.line.ifBlank { bookmark.highlight }.ifBlank { bookmark.text.orEmpty().take(160) }

    /** The line around the match, cut at word ends, so the result shows why it is a result. */
    private fun snippet(doc: Doc, terms: List<String>): String {
        val bookmark = doc.bookmark
        for (source in listOf(bookmark.text.orEmpty(), bookmark.highlight, bookmark.line)) {
            if (source.isBlank()) continue
            val at = earliest(source, terms)
            if (at >= 0) return window(source, source.substring(at).takeWhile { it.isLetterOrDigit() }.ifBlank { terms.first() })
        }
        return preview(bookmark)
    }

    private fun earliest(text: String, terms: List<String>): Int {
        var at = -1
        for (term in terms) {
            val found = text.indexOf(term, ignoreCase = true)
            if (found >= 0 && (at < 0 || found < at)) at = found
        }
        return at
    }

    private fun window(text: String, needle: String): String {
        val clean = text.replace(Regex("\\s+"), " ").trim()
        if (clean.length <= SNIPPET) return clean
        val at = clean.indexOf(needle, ignoreCase = true)
        if (at < 0) return clean.take(SNIPPET).trimEnd() + "…"
        val start = (at - SNIPPET / 3).coerceAtLeast(0)
        val end = (start + SNIPPET).coerceAtMost(clean.length)
        val cut = clean.substring(start, end).trim()
        return (if (start > 0) "…" else "") + cut + (if (end < clean.length) "…" else "")
    }

    private fun within(bookmark: Bookmark, period: Period, today: LocalDate): Boolean {
        if (period == Period.ANY) return true
        val day = runCatching { LocalDate.parse(bookmark.capturedAt.take(10)) }.getOrNull() ?: return false
        return when (period) {
            Period.ANY -> true
            Period.TODAY -> day == today
            Period.WEEK -> !day.isBefore(today.minusDays(6)) && !day.isAfter(today)
            Period.MONTH -> !day.isBefore(today.minusDays(29)) && !day.isAfter(today)
        }
    }

    private companion object {
        const val TITLE = 8.0
        const val TOPIC = 6.0
        const val DOMAIN = 6.0
        const val NOTES = 5.0
        const val HIGHLIGHT = 4.0
        const val LINK = 2.0
        const val BODY = 1.0
        const val PREFIX = 0.4
        const val SNIPPET = 160
    }
}

/**
 * How much of the library is still waiting on the classifier, as the library can see it.
 *
 * `waiting` is an item that has no topics and has not been through the pipeline yet: it will be read
 * on the next sync. `uncategorized` also counts an item that has been through and came back with no
 * topic, which is not waiting on anything and is shown as its own group instead of being re-queued
 * forever.
 */
object CategorizationQueue {

    data class Status(
        val waiting: Int,
        val uncategorized: Int,
        val categorized: Int,
        val total: Int,
        val waitingIds: List<String>,
    ) {
        val idle: Boolean get() = waiting == 0
    }

    fun status(items: List<Bookmark>): Status {
        val uncategorized = items.filter { it.topics.isEmpty() }
        val waiting = uncategorized.filter { it.state != Bookmark.STATE_PUSHED }
        return Status(
            waiting = waiting.size,
            uncategorized = uncategorized.size,
            categorized = items.size - uncategorized.size,
            total = items.size,
            waitingIds = waiting.map { it.id },
        )
    }
}
