package dev.vaultbookmarks.app.data

import kotlinx.serialization.Serializable

/**
 * One saved link, as the phone holds it. The note in the vault is built from this at push time,
 * so a capture that lands offline keeps everything it needs and syncs later.
 */
@Serializable
data class Bookmark(
    val id: String,
    val url: String,
    val title: String = "",
    /** His own line, verbatim. Empty when he saved without one. */
    val line: String = "",
    /**
     * The text he had selected on the page when he shared it, verbatim. Empty when the share carried
     * no selection. It is kept out of `text` on purpose: the passage is the page's, the highlight is his.
     */
    val highlight: String = "",
    /** True once the note in the vault carries that highlight, so a sync never writes it twice. */
    val highlightSynced: Boolean = false,
    val topics: List<String> = emptyList(),
    /** True when he chose the tags himself; false means the tagger may guess again once the page is read. */
    val topicsManual: Boolean = false,
    /** article, video or post: the vault's `kind` on a `source` note. */
    val kind: String = KIND_ARTICLE,
    /** x, instagram, youtube, or null for a plain page. */
    val platform: String? = null,
    val author: String? = null,
    /** Extracted text. Null when nothing could be extracted, which the note says plainly. */
    val text: String? = null,
    /**
     * The files the share carried, already copied into the app so they outlive the share. Empty for a
     * plain link. A capture that arrived with a photo and no words is still a capture.
     */
    val attachments: List<Attachment> = emptyList(),
    /** Local capture time, ISO-8601 without a zone: 2026-12-21T14:50:03. */
    val capturedAt: String,
    val fileName: String? = null,
    val state: String = STATE_PENDING,
    val error: String? = null,
    val fetchError: String? = null,
    val commitSha: String? = null,
    val enriched: Boolean = false,
) {
    companion object {
        const val KIND_ARTICLE = "article"
        const val KIND_VIDEO = "video"
        const val KIND_POST = "post"
        /** A capture that carries words and no link: a selection, a message, something he shared. */
        const val KIND_NOTE = "note"
        /** A capture that carries a file and no link: a photo, a PDF, a voice note. */
        const val KIND_FILE = "file"

        const val STATE_PENDING = "pending"
        const val STATE_PUSHED = "pushed"
        const val STATE_FAILED = "failed"
    }
}
