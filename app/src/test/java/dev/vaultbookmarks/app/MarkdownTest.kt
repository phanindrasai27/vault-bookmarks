package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.search.Markdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** His vault's markdown, reduced to the words a question is matched against. */
class MarkdownTest {

    @Test
    fun theFrontmatterIsNotPartOfWhatAQuestionSees() {
        val raw = """
            ---
            type: source
            topics:
              - rust
            ---
            ## What it says

            Ownership is a set of rules.
        """.trimIndent()
        val note = Markdown.parse("Sources/ownership.md", raw)
        assertTrue(note != null)
        assertTrue(note!!.text, !note.text.contains("type: source"))
        assertTrue(note.text, note.text.contains("Ownership is a set of rules"))
    }

    @Test
    fun aNoteThatOpensWithAHorizontalRuleKeepsItsText() {
        // A rule between paragraphs is also a leading `---`. Treating it as frontmatter silently threw
        // away everything above the second rule.
        val note = Markdown.parse("note.md", "---\n\nOwnership is a set of rules.\n\n---\n\nMore body.")!!
        assertTrue(note.text, note.text.contains("Ownership is a set of rules"))
        assertTrue(note.text, note.text.contains("More body"))
    }

    @Test
    fun theTitleComesFromTheFirstHeadingOrTheFileName() {
        assertEquals("Ownership", Markdown.parse("a/b/ownership.md", "# Ownership\n\nbody text")!!.title)
        assertEquals("ownership", Markdown.parse("a/b/ownership.md", "no heading here, just body")!!.title)
    }

    @Test
    fun wikiLinksKeepTheirTextAndDropTheirTarget() {
        val note = Markdown.parse("note.md", "See [[File over app]] and [[Lines worth keeping|the quotes]].")!!
        assertEquals("See File over app and the quotes.", note.text)
    }

    @Test
    fun headingsAndEmphasisBecomePlainWords() {
        val note = Markdown.parse("note.md", "## A heading\n\nSome **bold** and `code` words.")!!
        assertTrue(note.text, note.text.contains("A heading"))
        assertTrue(note.text, note.text.contains("Some bold and code words"))
        assertTrue(note.text, !note.text.contains("**"))
    }

    @Test
    fun anEmptyNoteIsNotAClip() {
        assertEquals(null, Markdown.parse("empty.md", "---\ntype: note\n---\n\n"))
    }
}
