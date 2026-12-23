package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * A capture has to reach the classifier with nothing set up: no GitHub token, no repository, no model
 * key, no connection. And the classification has to land without undoing whatever happened to the row
 * while it ran.
 */
class CaptureClassifyTest {

    private fun newStore(): Pair<BookmarkStore, File> {
        val dir = Files.createTempDirectory("vault-bookmarks").toFile()
        return BookmarkStore(File(dir, "bookmarks.json")) to dir
    }

    private fun queue(dir: File) = ClassifyQueue(File(dir, "queue.json"))

    private fun ladder(dir: File) = Classify(queue(dir), model = { null })

    private fun saved(id: String = "b1") = Bookmark(
        id = id,
        url = "https://example.com/sourdough",
        title = "Sourdough bread: a recipe",
        text = "Flour, water, salt and yeast. Mix, rest, fold, prove and bake.",
        capturedAt = "2026-12-23T12:00:00",
    )

    @Test
    fun aSaveIsClassifiedWithNoTokenNoRepositoryAndNoKey() = runTest {
        val (store, dir) = newStore()
        val bookmark = saved()
        store.upsert(bookmark)

        Graph.categorize(bookmark, store, ladder(dir))

        val after = store.all().single()
        assertTrue(
            "the ladder should either tag it or queue it, got topics=${after.topics}",
            after.topics.isNotEmpty() || queue(dir).isQueued(bookmark.id),
        )
        assertEquals(Bookmark.STATE_PENDING, after.state)
    }

    @Test
    fun aClassificationThatLandsAfterASyncLeavesThePushedRowAlone() = runTest {
        val (store, dir) = newStore()
        val bookmark = saved()
        store.upsert(bookmark)
        store.markPushed(bookmark.id, "abc1234", "sourdough.md")

        Graph.categorize(bookmark, store, ladder(dir))

        val after = store.all().single()
        assertEquals(Bookmark.STATE_PUSHED, after.state)
        assertEquals("sourdough.md", after.fileName)
        assertEquals("abc1234", after.commitSha)
    }

    @Test
    fun aClassificationThatLandsAfterAnUndoDoesNotBringTheRowBack() = runTest {
        val (store, dir) = newStore()
        val bookmark = saved()
        store.upsert(bookmark)
        store.remove(bookmark.id)

        Graph.categorize(bookmark, store, ladder(dir))

        assertTrue(store.all().isEmpty())
    }
}
