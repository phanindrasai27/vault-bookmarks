package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.ui.Today
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TodayTest {

    private fun clip(id: String, text: String? = "A page about something. It has a second sentence.", line: String = "") =
        Bookmark(
            id = id,
            url = "https://example.com/$id",
            title = "Title $id",
            line = line,
            text = text,
            capturedAt = "2026-12-22T10:00:00",
        )

    @Test
    fun `the same day picks the same save, and the next day picks another`() {
        val items = listOf(clip("a"), clip("b"), clip("c"))
        assertEquals("c", Today.pick(items, 20_000)?.id)
        assertEquals("c", Today.pick(items, 20_000)?.id)
        assertEquals("a", Today.pick(items, 20_001)?.id)
    }

    @Test
    fun `a save with text is preferred over one without`() {
        val items = listOf(clip("a", text = null), clip("b"))
        assertEquals("b", Today.pick(items, 0)?.id)
        assertEquals("b", Today.pick(items, 1)?.id)
    }

    @Test
    fun `nothing saved is no card at all`() {
        assertNull(Today.pick(emptyList(), 20_000))
    }

    @Test
    fun `a single save with no text is still the card`() {
        assertEquals("a", Today.pick(listOf(clip("a", text = null)), 0)?.id)
    }

    @Test
    fun `the opening sentence stops at the first sentence end`() {
        assertEquals(
            "The vault is the file system.",
            Today.opening("The vault is the file system. The app is disposable."),
        )
    }

    @Test
    fun `a long sentence is cut at a word and marked`() {
        val long = "word ".repeat(80).trim()
        val cut = Today.opening(long, limit = 40)
        assertEquals(true, cut.endsWith("…"))
        assertEquals(true, cut.length <= 41)
        assertEquals(false, cut.contains("  "))
    }

    @Test
    fun `no text is an empty card body, not the word null`() {
        assertEquals("", Today.opening(null))
        assertEquals("", Today.opening("   "))
    }
}
