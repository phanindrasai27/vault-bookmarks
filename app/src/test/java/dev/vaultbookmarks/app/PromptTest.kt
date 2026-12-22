package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.ask.Prompt
import dev.vaultbookmarks.app.search.Clip
import dev.vaultbookmarks.app.search.Retrieval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptTest {

    private val hits = listOf(
        Retrieval.Hit(Clip("1", "How I use Obsidian.md", "How I use Obsidian", "", listOf("obsidian"), "body one"), "the vault is a folder of files", 4.0),
        Retrieval.Hit(Clip("2", "What is ownership.md", "What is ownership?", "", listOf("rust"), "body two"), "each value has one owner", 3.0),
    )

    @Test
    fun numbersEveryNoteItHandsOver() {
        val prompt = Prompt.build("how do I keep notes", hits)
        assertTrue(prompt.contains("<note 1>"))
        assertTrue(prompt.contains("name: How I use Obsidian.md"))
        assertTrue(prompt.contains("passage: the vault is a folder of files"))
        assertTrue(prompt.contains("<note 2>"))
        assertTrue(prompt.contains("name: What is ownership.md"))
    }

    @Test
    fun tellsTheModelHowToRefuseAndWhereTheQuestionGoes() {
        val prompt = Prompt.build("how do I keep notes", hits)
        assertTrue(prompt.contains(Prompt.REFUSAL_TOKEN))
        assertTrue(prompt.trimEnd().endsWith("Question: how do I keep notes"))
        assertTrue(prompt.contains("Every sentence must end with the number"))
    }

    @Test
    fun theRefusalTokenIsTheOneTheEngineLooksFor() {
        assertEquals("NOT_IN_CLIPS", Prompt.REFUSAL_TOKEN)
    }
}
