package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.note.NoteBuilder
import dev.vaultbookmarks.app.sync.VaultSync
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A capture with no link: his own note, or a file. Two bugs used to lose these, and both are cheap to
 * prove gone: the duplicate check gave them all the same empty key, and the note called them articles.
 */
class TextCaptureTest {

    private fun capture(
        id: String,
        url: String = "",
        kind: String = NoteBuilder.KIND_NOTE,
        text: String? = "a thought I had",
        state: String = Bookmark.STATE_PENDING,
    ) = Bookmark(
        id = id,
        url = url,
        title = "A thought",
        kind = kind,
        text = text,
        capturedAt = "2026-12-23T10:00:00",
        state = state,
        fileName = "Sources/clippings/A thought.md",
    )

    @Test
    fun twoTextOnlyCapturesAreNeverDuplicatesOfEachOther() {
        val pushed = listOf(
            capture("1", state = Bookmark.STATE_PUSHED),
            capture("2", state = Bookmark.STATE_PUSHED),
        )
        assertTrue(VaultSync.pushedKeys(pushed).isEmpty())
    }

    @Test
    fun aLinkedCaptureStillGetsItsKey() {
        val keys = VaultSync.pushedKeys(
            listOf(capture("1", url = "https://example.com/a", kind = Bookmark.KIND_ARTICLE, state = Bookmark.STATE_PUSHED))
        )
        assertEquals(1, keys.size)
        assertEquals("1", keys.getValue("https://example.com/a").id)
    }

    @Test
    fun hisOwnNoteIsANoteAndCarriesNoUrlLine() {
        val note = NoteBuilder.note(capture("1"), created = "2026-12-23")
        assertTrue(note.contains("kind: note"))
        assertFalse(note.contains("url:"))
        assertFalse(note.contains("the page did not give readable text"))
    }

    @Test
    fun aFileIsAFileAndSaysSoInsteadOfBlamingThePage() {
        val note = NoteBuilder.note(capture("1", kind = NoteBuilder.KIND_FILE, text = null), created = "2026-12-23")
        assertTrue(note.contains("kind: file"))
        assertTrue(note.contains("this is a file, not a page"))
    }

    @Test
    fun anArticleStillWritesItsUrlAndKeepsItsKind() {
        val note = NoteBuilder.note(
            capture("1", url = "https://example.com/a", kind = Bookmark.KIND_ARTICLE),
            created = "2026-12-23",
        )
        assertTrue(note.contains("kind: article"))
        assertTrue(note.contains("url: https://example.com/a"))
    }
}
