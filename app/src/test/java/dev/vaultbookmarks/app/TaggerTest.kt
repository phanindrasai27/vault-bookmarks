package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaggerTest {

    @Test
    fun thePlatformComesFirstThenWhatTheTextIsAbout() {
        val bookmark = Bookmark(
            id = "1",
            url = "https://x.com/a/status/1",
            title = "Rust ownership explained",
            platform = "x",
            kind = Bookmark.KIND_POST,
            text = "The borrow checker is strict.",
            capturedAt = "2026-12-21T10:00:00",
        )
        val topics = Tagger.suggest(bookmark)
        assertEquals("x", topics.first())
        assertTrue(topics.contains("rust"))
    }

    @Test
    fun atMostThree() {
        val bookmark = Bookmark(
            id = "1",
            url = "https://example.com",
            title = "Rust python android design money",
            text = "llm database linux security",
            capturedAt = "2026-12-21T10:00:00",
        )
        assertEquals(3, Tagger.suggest(bookmark).size)
    }

    @Test
    fun aLineHeWroteWeighsMoreThanThePage() {
        val withLine = Bookmark(
            id = "1",
            url = "https://example.com",
            title = "",
            line = "this is about stoicism",
            text = "python python python",
            capturedAt = "2026-12-21T10:00:00",
        )
        assertTrue(Tagger.suggest(withLine).contains("philosophy"))
    }

    @Test
    fun nothingMatchesMeansNoTags() {
        val bookmark = Bookmark(id = "1", url = "https://example.com", title = "qwerty", capturedAt = "2026-12-21T10:00:00")
        assertEquals(emptyList<String>(), Tagger.suggest(bookmark))
    }

    @Test
    fun aTypedTagIsCleanedToTheSchemasShape() {
        assertEquals("note-taking", Tagger.clean("  Note-Taking!! "))
        assertEquals("ai", Tagger.clean("AI"))
    }
}
