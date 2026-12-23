package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The call site, not just the store method: Graph.categorize must leave a row that has already been
 * pushed exactly as it is, and must not bring back a row that was undone.
 */
class CategorizeCallSiteTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun draft() = Bookmark(
        id = "b1",
        url = "https://example.com/xyz",
        title = "example.com/xyz",
        capturedAt = "2026-12-23T10:00:00",
    )

    private fun store() = BookmarkStore(File(tmp.newFolder(), "bookmarks.json"))
    private fun ladder() = Classify(ClassifyQueue(File(tmp.newFolder(), "queue.json")), model = { null })

    @Test
    fun categorizeOnAPushedRowLeavesItPushed() = runBlocking {
        val store = store()
        val draft = draft()
        store.upsert(draft)
        store.markPushed(draft.id, "abc1234", "Sources/clippings/example.md")

        Graph.categorize(draft, store, ladder())

        val after = store.all().single()
        assertEquals(Bookmark.STATE_PUSHED, after.state)
        assertEquals("abc1234", after.commitSha)
        assertEquals("Sources/clippings/example.md", after.fileName)
    }

    @Test
    fun categorizeOnAnUndoneRowDoesNotBringItBack() = runBlocking {
        val store = store()
        val draft = draft()
        store.upsert(draft)
        store.remove(draft.id)

        Graph.categorize(draft, store, ladder())

        assertEquals(0, store.all().size)
    }
}
