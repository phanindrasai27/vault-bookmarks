package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** A sync reads a page over the network, so its write-backs must touch only what the sync owns. */
class StoreFieldWritesTest {

    private fun store(): BookmarkStore =
        BookmarkStore(File(Files.createTempDirectory("vault-bookmarks").toFile(), "bookmarks.json"))

    private fun saved(highlight: String = "") = Bookmark(
        id = "b1",
        url = "https://example.com/sourdough",
        title = "Sourdough",
        highlight = highlight,
        capturedAt = "2026-12-23T12:00:00",
    )

    @Test
    fun aHighlightThatArrivedDuringTheSyncIsNotMarkedSynced() {
        val store = store()
        store.upsert(saved())
        val snapshot = store.all().single()
        // He shared a highlight onto the same link while the sync was working.
        store.upsert(snapshot.copy(highlight = "a line he kept", highlightSynced = false))

        store.markHighlightSynced(snapshot.id, snapshot.highlight)

        val after = store.all().single()
        assertEquals("a line he kept", after.highlight)
        assertTrue(!after.highlightSynced)
    }

    @Test
    fun aHighlightThatIsStillTheOneWrittenIsMarkedSynced() {
        val store = store()
        store.upsert(saved(highlight = "a line he kept"))

        store.markHighlightSynced("b1", "a line he kept")

        assertTrue(store.all().single().highlightSynced)
    }

    @Test
    fun enrichmentKeepsAHighlightThatArrivedMeanwhile() {
        val store = store()
        val bookmark = saved()
        store.upsert(bookmark)
        store.upsert(bookmark.copy(highlight = "a line he kept"))

        store.applyEnrichment("b1", bookmark.copy(text = "the page's text", enriched = true))

        val after = store.all().single()
        assertEquals("the page's text", after.text)
        assertEquals("a line he kept", after.highlight)
    }

    @Test
    fun aWriteBackForARowHeUndidDoesNothing() {
        val store = store()
        store.upsert(saved())
        store.remove("b1")

        store.applyEnrichment("b1", saved().copy(text = "text"))
        store.markHighlightSynced("b1", "")
        store.setError("b1", "boom")

        assertTrue(store.all().isEmpty())
    }

    @Test
    fun anErrorCanBeSetWithoutChangingTheState() {
        val store = store()
        store.upsert(saved())
        store.markPushed("b1", "abc1234", "sourdough.md")

        store.setError("b1", "Could not add the highlight")

        val after = store.all().single()
        assertEquals(Bookmark.STATE_PUSHED, after.state)
        assertEquals("Could not add the highlight", after.error)
    }

    @Test
    fun anErrorCanBeClearedAgain() {
        val store = store()
        store.upsert(saved().copy(error = "boom"))

        store.setError("b1", null)

        assertNull(store.all().single().error)
    }
}
