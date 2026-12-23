package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * What a classification may and may not touch. The classifier runs off the save path, so it can land
 * after a push or after an Undo; copying only the topics is what makes both harmless.
 *
 * Needs BookmarkStore.updateTopics(id, topics). Graph.categorize must go through it instead of
 * store.upsert(classify().one(bookmark)).
 */
class ClassifyWriteBackTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun store(): BookmarkStore = BookmarkStore(File(tmp.newFolder(), "bookmarks.json"))

    private fun draft() = Bookmark(
        id = "b1",
        url = "https://example.com/xyz",
        title = "example.com/xyz",
        capturedAt = "2026-12-23T10:00:00",
    )

    @Test
    fun aClassificationLandedAfterAPushLeavesTheRowPushed() {
        val store = store()
        val draft = draft()
        store.upsert(draft)
        store.markPushed(draft.id, "abc1234", "Sources/clippings/example.md")

        store.updateTopics(draft.id, listOf("software", "ai"))

        val after = store.all().single()
        assertEquals(Bookmark.STATE_PUSHED, after.state)
        assertEquals("abc1234", after.commitSha)
        assertEquals("Sources/clippings/example.md", after.fileName)
        assertEquals(listOf("software", "ai"), after.topics)
    }

    @Test
    fun aClassificationLandedAfterUndoDoesNotBringTheRowBack() {
        val store = store()
        val draft = draft()
        store.upsert(draft)
        store.remove(draft.id)

        store.updateTopics(draft.id, listOf("software"))

        assertEquals("Undo removed it, and it must stay removed", 0, store.all().size)
    }

    @Test
    fun aClassificationLandedAfterTheRowChangedKeepsTheNewerRow() {
        val store = store()
        val draft = draft()
        store.upsert(draft)
        store.markFailed(draft.id, "GitHub said 422")

        store.updateTopics(draft.id, listOf("software"))

        val after = store.all().single()
        assertEquals(Bookmark.STATE_FAILED, after.state)
        assertEquals("GitHub said 422", after.error)
        assertEquals(listOf("software"), after.topics)
    }
}
