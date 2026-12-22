package dev.vaultbookmarks.app.note

import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark

/**
 * The note, in the shape his vault already reads: a `source` clipping in `Sources/clippings/`,
 * with the properties his schema allows and the three headings his Clipper template writes.
 */
object NoteBuilder {

    const val FOLDER = "Sources/clippings"

    fun note(bookmark: Bookmark, created: String): String {
        val out = StringBuilder()
        out.append("---\n")
        out.append("type: source\n")
        out.append("kind: ").append(kind(bookmark)).append('\n')

        val author = bookmark.author?.trim()?.replace("[", "")?.replace("]", "")?.replace("\"", "").orEmpty()
        if (author.isNotEmpty()) {
            out.append("author:\n")
            out.append("  - \"[[").append(author).append("]]\"\n")
        }

        out.append("url: ").append(bookmark.url).append('\n')
        out.append("created: ").append(created).append('\n')

        val topics = bookmark.topics.map { Tagger.clean(it) }.filter { it.isNotEmpty() }.distinct().take(3)
        if (topics.isNotEmpty()) {
            out.append("topics:\n")
            for (topic in topics) out.append("  - ").append(topic).append('\n')
        }

        out.append("tags:\n")
        out.append("  - written-by-vault-bookmarks\n")
        out.append("---\n")

        out.append("## What it says\n\n")
        out.append("## Why I kept it\n\n")
        out.append(bookmark.line.trim()).append("\n\n")
        out.append("## Clipped text\n\n")
        out.append(clipped(bookmark)).append('\n')
        return out.toString()
    }

    /**
     * The note as it stands, with his highlight added under `## Clipped text`. Null when the quote is
     * already in the note, so a second sync cannot write the same lines twice. Nothing else in the note
     * is touched: his headings and his words stay exactly as he left them.
     */
    fun withHighlight(note: String, quote: String): String? {
        val clean = quote.trim()
        if (clean.isEmpty()) return null
        val quoted = clean.lines().joinToString("\n") { line -> if (line.isBlank()) ">" else "> $line" }
        if (note.contains(quoted)) return null
        val marker = "## Clipped text"
        val at = note.indexOf(marker)
        if (at < 0) return note.trimEnd() + "\n\n" + marker + "\n\n" + quoted + "\n"
        val afterHeading = at + marker.length
        val blank = note.indexOf("\n\n", afterHeading)
        val insertAt = if (blank < 0) note.length else blank + 2
        return note.substring(0, insertAt) + quoted + "\n\n" + note.substring(insertAt)
    }

    fun kind(bookmark: Bookmark): String = when (bookmark.kind) {
        Bookmark.KIND_VIDEO -> Bookmark.KIND_VIDEO
        Bookmark.KIND_POST -> Bookmark.KIND_POST
        else -> Bookmark.KIND_ARTICLE
    }

    /**
     * The page's text, and above it the lines he had selected when he shared the link: a blockquote,
     * verbatim, inside the clipping. It is his mark on the page, not a quote note of his own, so it
     * stays here and `Lines worth keeping.md` is never touched.
     */
    fun clipped(bookmark: Bookmark): String {
        val text = bookmark.text?.trim()
        val body = if (!text.isNullOrEmpty()) text else noTextReason(bookmark.platform)
        val quote = bookmark.highlight.trim()
        if (quote.isEmpty()) return body
        val quoted = quote.lines().joinToString("\n") { line -> if (line.isBlank()) ">" else "> $line" }
        return quoted + "\n\n" + body
    }

    fun noTextReason(platform: String?): String = when (platform) {
        "instagram" -> "Nothing was extracted: Instagram does not serve a post's caption to a link. " +
            "The link and the line above are the record."
        "youtube" -> "No transcript was captured. The title and the channel come from YouTube's own oEmbed, " +
            "not from the video."
        "x" -> "Nothing was extracted: X's oEmbed did not return the post's text for this link."
        else -> "Nothing was extracted: the page did not give readable text."
    }

    fun displayTitle(bookmark: Bookmark): String = bookmark.title.trim().ifBlank { bookmark.url }

    /**
     * No two notes in the vault may share a filename. `taken` holds the paths already in the vault
     * and the ones this batch is about to write, both lower case.
     */
    fun fileName(bookmark: Bookmark, taken: Set<String>): String {
        var base = Slug.of(displayTitle(bookmark))
        if (base.isBlank()) base = Slug.of(bookmark.url).ifBlank { "bookmark" }
        var candidate = "$FOLDER/$base.md"
        var suffix = 2
        while (taken.contains(candidate.lowercase())) {
            candidate = "$FOLDER/$base ($suffix).md"
            suffix += 1
        }
        return candidate
    }

    fun highlightMessage(path: String): String =
        "sources: add his highlight to " + path.substringAfterLast('/').removeSuffix(".md")

    fun commitMessage(bookmarks: List<Bookmark>): String =
        if (bookmarks.size == 1) {
            "sources: add bookmark ${Slug.of(displayTitle(bookmarks.first())).ifBlank { "link" }}"
        } else {
            "sources: add ${bookmarks.size} bookmarks"
        }
}
