package dev.vaultbookmarks.app.sync

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.note.NoteBuilder

/**
 * What the highlight writer needs from the vault: read one note, replace one note. Narrow on purpose,
 * so the write-back can be tested on the JVM without a repository, a token or Android.
 */
interface NoteFiles {

    data class Note(val sha: String, val text: String)

    fun read(path: String): Note?

    fun write(path: String, text: String, message: String, sha: String)
}

/** The real one: the two GitHub contents calls. */
class GitHubNoteFiles(private val api: GitHubApi) : NoteFiles {
    override fun read(path: String): NoteFiles.Note? =
        api.file(path)?.let { NoteFiles.Note(it.sha, it.text) }

    override fun write(path: String, text: String, message: String, sha: String) =
        api.put(path, text, message, sha)
}

/**
 * The highlight half of a sync: for every pushed clip whose highlight has not reached its note, put the
 * quote into that note and mark it written.
 *
 * The mark carries the highlight that was actually written, not the row as it was read. He can share a
 * second highlight onto the same link while this is in flight, and the store only marks the newer one
 * synced if it is the one that reached the note.
 */
class HighlightWriter(private val store: BookmarkStore, private val notes: NoteFiles) {

    suspend fun write(): Int {
        var written = 0
        val waiting = store.all().filter {
            it.state == Bookmark.STATE_PUSHED && !it.highlightSynced &&
                it.highlight.isNotBlank() && !it.fileName.isNullOrBlank()
        }
        for (bookmark in waiting) {
            val path = bookmark.fileName ?: continue
            try {
                val note = notes.read(path) ?: continue
                val next = NoteBuilder.withHighlight(note.text, bookmark.highlight)
                if (next != null) {
                    notes.write(path, next, NoteBuilder.highlightMessage(path), note.sha)
                    written += 1
                }
                store.markHighlightSynced(bookmark.id, bookmark.highlight)
            } catch (e: Exception) {
                store.setError(bookmark.id, e.message ?: "Could not add the highlight to $path")
            }
        }
        return written
    }
}
