package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.llm.TopicAssigner
import dev.vaultbookmarks.app.llm.Topics
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicsTest {

    @Test
    fun keepsOnlyWordsFromTheControlledList() {
        assertEquals(listOf("rust", "software"), Topics.parse("rust, software, made-up-word"))
    }

    @Test
    fun atMostThreeAndNoDuplicates() {
        assertEquals(3, Topics.parse("rust, software, ai, books, money").size)
        assertEquals(listOf("rust"), Topics.parse("Rust, rust, RUST"))
    }

    @Test
    fun noneMeansNothing() {
        assertTrue(Topics.parse("none").isEmpty())
    }

    @Test
    fun hisVaultsOwnTopicWordsAreInTheList() {
        for (word in listOf("note-taking", "obsidian", "reflection", "stoicism", "software", "money", "decisions")) {
            assertTrue(word, Topics.VOCABULARY.contains(word))
        }
    }

    @Test
    fun withNoModelItFallsBackToTheRuleTable() = runBlocking {
        val bookmark = Bookmark(
            id = "1",
            url = "https://doc.rust-lang.org/book/",
            title = "Rust ownership explained",
            text = "The borrow checker.",
            capturedAt = "2026-12-21T10:00:00",
        )
        assertTrue(TopicAssigner(null).assign(bookmark).contains("rust"))
    }

    @Test
    fun thePromptCarriesTheVocabularyAndTheClip() {
        val bookmark = Bookmark(
            id = "1",
            url = "https://example.com/rust",
            title = "Ownership",
            line = "read this again",
            text = "borrow checker",
            capturedAt = "2026-12-21T10:00:00",
        )
        val prompt = Topics.prompt(bookmark)
        assertTrue(prompt.contains("note-taking"))
        assertTrue(prompt.contains("Title: Ownership"))
        assertTrue(prompt.contains("His note: read this again"))
    }
}
