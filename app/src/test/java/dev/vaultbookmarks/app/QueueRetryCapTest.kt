package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** The cap has to actually stop the model calls, and two writers must not lose each other's entries. */
class QueueRetryCapTest {

    private fun dir() = Files.createTempDirectory("vault-bookmarks").toFile()

    private fun queue(dir: File) = ClassifyQueue(File(dir, "queue.json"))

    @Test
    fun anItemThatSpentItsAttemptsIsNotQueuedAgainByTheNextDrain() = runTest {
        val dir = dir()
        val queue = queue(dir)
        val now = 1_000_000L
        queue.schedule("b1", now, "a weak guess")
        repeat(ClassifyQueue.MAX_ATTEMPTS + 1) { queue.retryLater("b1", now, "a weak guess") }

        assertFalse("a spent item is not due again", queue.due(now + 100_000_000L).any { it.id == "b1" })
        assertNull("and it does not schedule a wake", queue.nextWakeAt())
        assertTrue("but it stays on the books", queue.isQueued("b1"))

        val store = BookmarkStore(File(dir, "bookmarks.json"))
        val bookmark = Bookmark(id = "b1", url = "", kind = Bookmark.KIND_NOTE, capturedAt = "2026-12-23T12:00:00")
        store.upsert(bookmark)
        val runner = Classify(queue, model = { null })
        runner.writeBack(store, runner.drain(store.all()))

        val entry = queue.entry("b1")
        assertEquals(ClassifyQueue.MAX_ATTEMPTS + 1, entry?.attempts)
    }

    @Test
    fun twoWritersDoNotLoseEachOthersEntries() {
        val dir = dir()
        val queue = queue(dir)
        val threads = (1..4).map { n ->
            Thread {
                repeat(25) { i -> queue.schedule("item-$n-$i", 0L, null) }
            }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }

        assertEquals(100, queue.all().size)
    }

    @Test
    fun anUnreadableQueueFileIsKeptAsideRatherThanOverwritten() {
        val dir = dir()
        val file = File(dir, "queue.json")
        file.writeText("{ not json")
        val queue = ClassifyQueue(file)

        assertTrue(queue.all().isEmpty())
        queue.schedule("b1", 0L, null)

        assertTrue("the unreadable file is still on disk", File(dir, "queue.json.corrupt").exists())
        assertEquals(1, queue.all().size)
    }
}
