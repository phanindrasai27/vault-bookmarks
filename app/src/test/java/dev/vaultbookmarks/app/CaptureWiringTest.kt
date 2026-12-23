package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Capture
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The seam main asked about: a save must reach the classifier with nothing configured, and the row must
 * be on disk before the classifier runs, so a process death mid-classification cannot lose it.
 *
 * Runs on the JVM, so it needs Capture.record(store, draft, categorize): the local half of a save with
 * the classifier handed in. Capture.save is then attachments + record + Sync.enqueue.
 */
class CaptureWiringTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun store(): BookmarkStore = BookmarkStore(File(tmp.newFolder(), "bookmarks.json"))

    private fun draft(id: String = "cap-1", url: String = "https://example.com/xyz") = Bookmark(
        id = id,
        url = url,
        title = "example.com/xyz",
        capturedAt = "2026-12-23T10:00:00",
    )

    @Test
    fun aSaveIsOnDiskBeforeItIsClassifiedAndIsClassifiedWithNothingConfigured() {
        val store = store()
        var onDiskWhenClassified: List<String> = emptyList()
        var classified: Bookmark? = null

        val change = Capture.record(store, draft()) { bookmark ->
            classified = bookmark
            onDiskWhenClassified = store.all().map { it.id }
        }

        assertEquals("the row is written", listOf("cap-1"), store.all().map { it.id })
        assertEquals("and it is written before the classifier is asked", listOf("cap-1"), onDiskWhenClassified)
        assertEquals("cap-1", classified?.id)
        assertTrue(change.created)
    }

    @Test
    fun aClassifierThatBlowsUpCannotTakeTheRowWithIt() {
        val store = store()
        runCatching { Capture.record(store, draft()) { throw IllegalStateException("no key, no model") } }
        assertEquals("the save survives a classifier that fails", 1, store.all().size)
    }

    @Test
    fun aSecondSaveOfTheSameLinkClassifiesTheMergedRow() {
        val store = store()
        var classified: Bookmark? = null
        Capture.record(store, draft()) { }
        Capture.record(store, draft(id = "cap-2").copy(highlight = "a line he marked")) { classified = it }

        assertEquals("one row for one link", 1, store.all().size)
        assertEquals("the merged row is what gets classified", "a line he marked", classified?.highlight)
    }
}
