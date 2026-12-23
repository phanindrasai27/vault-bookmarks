package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.ui.mergeAdd
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The form is the only place he can type a tag, so a tag typed there must not be dropped. */
class MergeAddTest {

    private fun existing() = Bookmark(
        id = "b1",
        url = "https://example.com/sourdough",
        title = "Sourdough",
        line = "the old line",
        topics = listOf("baking"),
        topicsManual = false,
        capturedAt = "2026-12-23T12:00:00",
    )

    private fun capture() = Bookmark(
        id = "b2",
        url = "https://example.com/sourdough",
        title = "Sourdough",
        capturedAt = "2026-12-23T12:30:00",
    )

    @Test
    fun tagsTypedForALinkAlreadySavedReplaceTheOldOnes() {
        val merged = mergeAdd(existing(), capture(), line = "", highlight = "", topics = listOf("Bread", "recipe"))

        assertEquals(listOf("bread", "recipe"), merged.topics)
        assertTrue(merged.topicsManual)
        assertEquals("b1", merged.id)
    }

    @Test
    fun anEmptyTagFieldLeavesTheOldTagsAlone() {
        val merged = mergeAdd(existing(), capture(), line = "", highlight = "", topics = emptyList())

        assertEquals(listOf("baking"), merged.topics)
        assertFalse(merged.topicsManual)
    }

    @Test
    fun aLineTypedForALinkAlreadySavedReplacesTheOldOne() {
        val merged = mergeAdd(existing(), capture(), line = "a better line", highlight = "", topics = emptyList())

        assertEquals("a better line", merged.line)
        assertEquals("the old line", existing().line)
    }

    @Test
    fun aNewLinkIsSavedAsItWasTyped() {
        val fresh = capture()

        assertEquals(fresh, mergeAdd(null, fresh, line = "", highlight = "", topics = emptyList()))
    }
}
