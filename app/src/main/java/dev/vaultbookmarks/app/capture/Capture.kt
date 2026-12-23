package dev.vaultbookmarks.app.capture

import android.content.Context
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.data.Attachment
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.sync.Sync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * The capture: what a share becomes, written down, before anything is shown or fetched.
 *
 * Everything here is local and synchronous. A capture that waits for a network call is a capture that
 * fails in a lift, on a train, in an airport, which is where most of them happen. The files come first
 * (the share's read permission is about to expire), then the row on disk, then the sync is queued for
 * whenever there is a network. Nothing in the save path can fail because the network is gone.
 */
object Capture {

    /**
     * What one save changed. `before` is the row that was there, so undoing a capture that merged into
     * an existing link puts that link back exactly as it was instead of deleting it.
     */
    data class Change(val bookmark: Bookmark, val created: Boolean, val before: Bookmark?)

    fun save(context: Context, shared: SharePayload.Shared): Change? {
        val kept = copyAttachments(context, shared)
        val draft = CapturePlan.bookmark(shared, kept, UUID.randomUUID().toString(), stamp()) ?: return null
        val change = record(Graph.store, draft) { categorize(it) }
        Sync.enqueue(context)
        return change
    }

    /**
     * The local half of a save, with the classifier handed in, so the wiring itself can be tested
     * without a device: the row is written first, then classified.
     */
    fun record(store: BookmarkStore, draft: Bookmark, categorize: (Bookmark) -> Unit): Change {
        // The same page saved twice is one row. Words and files have no key to match on, so they are
        // always their own row: two different selections are two different things he kept.
        val existing = if (draft.url.isNotBlank()) {
            store.all().firstOrNull { Links.canonicalKey(it.url) == Links.canonicalKey(draft.url) }
        } else {
            null
        }

        if (existing == null) {
            store.upsert(draft)
            categorize(draft)
            return Change(draft, created = true, before = null)
        }

        val merged = existing.copy(
            title = existing.title.ifBlank { draft.title },
            highlight = if (draft.highlight.isBlank()) existing.highlight else draft.highlight,
            highlightSynced = if (draft.highlight.isBlank()) existing.highlightSynced else false,
            attachments = (existing.attachments + draft.attachments).distinctBy { it.path },
            topics = if (existing.topics.isEmpty()) draft.topics else existing.topics,
            // A row that failed to reach the vault gets another go, since it was just saved again.
            state = if (existing.state == Bookmark.STATE_FAILED) Bookmark.STATE_PENDING else existing.state,
            error = null,
        )
        store.upsert(merged)
        categorize(merged)
        return Change(merged, created = false, before = existing)
    }

    /**
     * Categorize what was just saved, without making the capture wait for it.
     *
     * This is the call that makes "categorized without adding any context" true on a phone with no
     * GitHub repository and no key: the ladder starts with the rule table on the phone, and only the
     * second tier needs a model. It runs on a scope of its own so the receipt is shown and the activity
     * is finished while it works; the classifier's own worker picks up anything this pass could not
     * finish, so nothing depends on this coroutine surviving.
     */
    private fun categorize(bookmark: Bookmark) {
        categorizing.launch { runCatching { Graph.categorize(bookmark) } }
    }

    private val categorizing = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun undo(change: Change) {
        if (change.created) {
            Attachments.delete(change.bookmark)
            Graph.store.remove(change.bookmark.id)
        } else {
            change.before?.let { Graph.store.upsert(it) }
        }
    }

    private fun copyAttachments(context: Context, shared: SharePayload.Shared): List<Attachment> {
        if (shared.media.isEmpty()) return emptyList()
        val kept = mutableListOf<Attachment>()
        for (media in shared.media.take(Attachments.MAX_FILES)) {
            Attachments.copy(context, media)?.let { kept.add(it) }
        }
        return kept
    }

    private fun stamp(): String = LocalDateTime.now().format(FORMAT)

    private val FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
}
