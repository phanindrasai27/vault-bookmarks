package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.note.NoteBuilder
import dev.vaultbookmarks.app.sync.HighlightWriter
import dev.vaultbookmarks.app.sync.NoteFiles
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * The call site, not the store: a sync must mark the highlight it actually wrote. The store-level test
 * cannot see this, because it starts from a store call rather than from a sync writing a note.
 */
class HighlightWriteTest {

    private class FakeNotes(var note: String) : NoteFiles {
        val writes = mutableListOf<String>()
        var beforeRead: (() -> Unit)? = null
        override fun read(path: String): NoteFiles.Note? {
            beforeRead?.invoke()
            return NoteFiles.Note("sha1", note)
        }
        override fun write(path: String, text: String, message: String, sha: String) {
            writes += text
            note = text
        }
    }

    private fun store(): BookmarkStore =
        BookmarkStore(File(Files.createTempDirectory("vault-bookmarks").toFile(), "bookmarks.json"))

    private fun pushed(highlight: String) = Bookmark(
        id = "b1",
        url = "https://example.com/sourdough",
        title = "Sourdough",
        highlight = highlight,
        highlightSynced = false,
        fileName = "sourdough.md",
        state = Bookmark.STATE_PUSHED,
        capturedAt = "2026-12-23T12:00:00",
    )

    private fun note() = NoteBuilder.note(
        Bookmark(id = "b1", url = "https://example.com/sourdough", text = "Flour, water, salt and yeast.",
            capturedAt = "2026-12-23T12:00:00"),
        created = "2026-12-23 12:00",
    )

    @Test
    fun aSyncWritesTheHighlightIntoTheNoteAndMarksItSynced() = runTest {
        val store = store()
        store.upsert(pushed("a line he kept"))
        val notes = FakeNotes(note())

        val written = HighlightWriter(store, notes).write()

        assertEquals(1, written)
        assertEquals(1, notes.writes.size)
        assertTrue("the quote reaches the note", notes.writes.single().contains("> a line he kept"))
        assertTrue("and the row says it landed", store.all().single().highlightSynced)
    }

    @Test
    fun aHighlightThatArrivesWhileTheSyncIsWritingIsNotMarkedSynced() = runTest {
        val store = store()
        store.upsert(pushed("the first line"))
        val notes = FakeNotes(note())
        // He shares a second highlight onto the same link while this sync is in flight.
        notes.beforeRead = { store.upsert(store.all().single().copy(highlight = "a newer line")) }

        HighlightWriter(store, notes).write()

        val after = store.all().single()
        assertEquals("a newer line", after.highlight)
        assertFalse("the newer line never reached the note, so it is not synced", after.highlightSynced)
    }

    @Test
    fun aClipWithNothingToAddIsLeftAlone() = runTest {
        val store = store()
        store.upsert(pushed(""))
        val notes = FakeNotes(note())

        val written = HighlightWriter(store, notes).write()

        assertEquals(0, written)
        assertTrue(notes.writes.isEmpty())
    }

    @Test
    fun aClipThatIsNotPushedYetIsNotTouched() = runTest {
        val store = store()
        store.upsert(pushed("a line he kept").copy(state = Bookmark.STATE_PENDING))
        val notes = FakeNotes(note())

        assertEquals(0, HighlightWriter(store, notes).write())
        assertFalse(store.all().single().highlightSynced)
    }
}
