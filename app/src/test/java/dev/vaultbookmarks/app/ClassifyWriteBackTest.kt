package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * A drain takes its snapshot before the model calls and writes back after them, so it must never
 * write a whole row: a sync can have pushed a row meanwhile, and he can have undone one.
 */
class ClassifyWriteBackTest {

    private fun dir() = Files.createTempDirectory("vault-bookmarks").toFile()

    private fun store(dir: File) = BookmarkStore(File(dir, "bookmarks.json"))

    private fun runner(dir: File) = Classify(ClassifyQueue(File(dir, "queue.json")), model = { null })

    private fun saved() = Bookmark(
        id = "b1",
        url = "https://example.com/sourdough",
        title = "Sourdough bread: a recipe",
        text = "Flour, water, salt and yeast.",
        capturedAt = "2026-12-23T12:00:00",
    )

    @Test
    fun aDrainDoesNotRevertARowThatWasPushedWhileItRan() = runTest {
        val dir = dir()
        val store = store(dir)
        val bookmark = saved()
        store.upsert(bookmark)
        val snapshot = store.all()
        store.markPushed(bookmark.id, "abc1234", "sourdough.md")

        runner(dir).writeBack(store, runner(dir).drain(snapshot))

        val after = store.all().single()
        assertEquals(Bookmark.STATE_PUSHED, after.state)
        assertEquals("sourdough.md", after.fileName)
        assertEquals("abc1234", after.commitSha)
    }

    @Test
    fun aDrainDoesNotBringBackARowHeUndid() = runTest {
        val dir = dir()
        val store = store(dir)
        val bookmark = saved()
        store.upsert(bookmark)
        val snapshot = store.all()
        store.remove(bookmark.id)

        runner(dir).writeBack(store, runner(dir).drain(snapshot))

        assertTrue(store.all().isEmpty())
    }

    @Test
    fun aDrainStillFillsInTopicsNobodyTyped() = runTest {
        val dir = dir()
        val store = store(dir)
        val bookmark = saved()
        store.upsert(bookmark)

        val drained = runner(dir).drain(store.all())
        runner(dir).writeBack(store, drained)

        val after = store.all().single()
        assertTrue("the drain should have found a topic for this row", drained.single().topics.isNotEmpty())
        assertEquals("what the drain wrote is what the store holds", drained.single().topics, after.topics)
        assertNull(after.error)
        assertEquals(Bookmark.STATE_PENDING, after.state)
    }
}
