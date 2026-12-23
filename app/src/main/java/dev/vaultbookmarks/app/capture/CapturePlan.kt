package dev.vaultbookmarks.app.capture

import dev.vaultbookmarks.app.data.Attachment
import dev.vaultbookmarks.app.data.Bookmark

/**
 * A share, as a bookmark. Pure: no Context, no clock, no store, so the rules that decide what a capture
 * looks like can be tested without a device.
 *
 * The one rule that matters here is that nothing is required of him. A link is saved with the link and
 * nothing else, words are saved as words, and a file is saved with the file. Tags are guessed on the
 * phone from what arrived, and guessed again later once there is text to read.
 */
object CapturePlan {

    fun bookmark(
        shared: SharePayload.Shared,
        attachments: List<Attachment> = emptyList(),
        id: String,
        capturedAt: String,
    ): Bookmark? {
        val url = shared.url
        val body = shared.body
        if (url == null && body.isBlank() && attachments.isEmpty()) return null

        val draft = Bookmark(
            id = id,
            url = url.orEmpty(),
            title = title(shared, url, attachments, body),
            // Never typed. A capture is what the sharing app sent, and nothing more.
            line = "",
            highlight = if (url != null) Links.highlight(body).orEmpty() else "",
            kind = when {
                url != null -> Links.kind(url)
                attachments.isNotEmpty() -> Bookmark.KIND_FILE
                else -> Bookmark.KIND_NOTE
            },
            platform = url?.let { Links.platform(it) },
            // A link's text is fetched later. Words that arrived as words are the content itself.
            text = if (url == null) body.ifBlank { null } else null,
            attachments = attachments,
            capturedAt = capturedAt,
            // There is no page to fetch for a share that carried no link, and the enricher would
            // otherwise try to read an empty URL on every sync. Marking it read is what stops that.
            enriched = url == null,
        )
        val topics = Tagger.suggest(draft)
        return if (topics.isEmpty()) draft else draft.copy(topics = topics)
    }

    private fun title(
        shared: SharePayload.Shared,
        url: String?,
        attachments: List<Attachment>,
        body: String,
    ): String {
        shared.subject?.trim()?.takeIf { it.isNotEmpty() }?.let { return it.take(MAX_TITLE) }
        if (url != null) return Links.provisionalTitle(url)
        attachments.firstOrNull()?.name?.trim()?.takeIf { it.isNotEmpty() }?.let { return it.take(MAX_TITLE) }
        return firstLine(body).ifBlank { "Shared" }
    }

    /** The first line of what he shared, cut at a word: that is the note's name until he renames it. */
    fun firstLine(text: String): String {
        val line = text.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }.orEmpty()
        if (line.length <= MAX_TITLE) return line
        val cut = line.substring(0, MAX_TITLE)
        return cut.substringBeforeLast(' ', cut).trim()
    }

    private const val MAX_TITLE = 70
}
