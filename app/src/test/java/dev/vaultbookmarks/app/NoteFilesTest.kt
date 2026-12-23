package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Attachment
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.note.NoteBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

/** A file the capture carried must be named in the note, whatever else the capture carries. */
class NoteFilesTest {

    private val file = Attachment(path = "/data/app/files/attachments/photo.jpg", mimeType = "image/jpeg", name = "photo.jpg")

    @Test
    fun aCaptureThatIsOnlyAFileSaysTheFileStaysOnThePhone() {
        val note = NoteBuilder.note(
            Bookmark(
                id = "b1",
                url = "",
                kind = Bookmark.KIND_FILE,
                attachments = listOf(file),
                capturedAt = "2026-12-23T12:00:00",
            ),
            created = "2026-12-23 12:00",
        )

        assertTrue(note.contains("## Files"))
        assertTrue(note.contains("photo.jpg"))
        assertTrue(note.contains("kept on the phone, not in the vault"))
    }

    @Test
    fun aPageSharedWithAFileNamesTheFileToo() {
        val note = NoteBuilder.note(
            Bookmark(
                id = "b2",
                url = "https://example.com/sourdough",
                title = "Sourdough",
                text = "Flour, water, salt and yeast.",
                attachments = listOf(file),
                capturedAt = "2026-12-23T12:00:00",
            ),
            created = "2026-12-23 12:00",
        )

        assertTrue("the page's own text is still there", note.contains("Flour, water, salt and yeast."))
        assertTrue("and the file is named", note.contains("## Files"))
        assertTrue(note.contains("photo.jpg"))
    }

    @Test
    fun aCaptureWithNoFileHasNoFilesSection() {
        val note = NoteBuilder.note(
            Bookmark(
                id = "b3",
                url = "https://example.com/sourdough",
                text = "Flour, water, salt and yeast.",
                capturedAt = "2026-12-23T12:00:00",
            ),
            created = "2026-12-23 12:00",
        )

        assertTrue(!note.contains("## Files"))
    }
}
