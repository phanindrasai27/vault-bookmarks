package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** A model answer must never replace tags he typed himself. */
class TopicsGuardTest {

    private fun store(): BookmarkStore {
        val dir = Files.createTempDirectory("vault-bookmarks").toFile()
        return BookmarkStore(File(dir, "bookmarks.json"))
    }

    private fun bookmark(manual: Boolean) = Bookmark(
        id = "b1",
        url = "https://example.com/sourdough",
        topics = listOf("baking"),
        topicsManual = manual,
        capturedAt = "2026-12-23T12:00:00",
    )

    @Test
    fun aClassificationDoesNotReplaceTagsHeTypedHimself() {
        val store = store()
        store.upsert(bookmark(manual = true))

        store.updateTopics("b1", listOf("food", "recipe"))

        assertEquals(listOf("baking"), store.all().single().topics)
    }

    @Test
    fun aClassificationDoesFillInTagsNobodyTyped() {
        val store = store()
        store.upsert(bookmark(manual = false).copy(topics = emptyList()))

        store.updateTopics("b1", listOf("food", "recipe"))

        assertEquals(listOf("food", "recipe"), store.all().single().topics)
    }
}
