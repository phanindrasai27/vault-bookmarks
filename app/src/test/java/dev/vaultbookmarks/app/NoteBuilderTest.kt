package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.note.NoteBuilder
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Assert.assertTrue

class NoteBuilderTest {

    private fun post() = Bookmark(
        id = "1",
        url = "https://x.com/jack/status/20",
        title = "just setting up my twttr",
        line = "sample annotation",
        topics = listOf("x", "software"),
        kind = Bookmark.KIND_POST,
        platform = "x",
        author = "jack",
        text = "just setting up my twttr",
        capturedAt = "2026-12-21T14:50:03",
    )

    @Test
    fun aPostWithHisLine() {
        val expected = listOf(
            "---",
            "type: source",
            "kind: post",
            "author:",
            "  - \"[[jack]]\"",
            "url: https://x.com/jack/status/20",
            "created: 2026-12-21",
            "topics:",
            "  - x",
            "  - software",
            "tags:",
            "  - written-by-vault-bookmarks",
            "---",
            "## What it says",
            "",
            "## Why I kept it",
            "",
            "sample annotation",
            "",
            "## Clipped text",
            "",
            "just setting up my twttr",
            "",
        ).joinToString("\n")
        assertEquals(expected, NoteBuilder.note(post(), created = "2026-12-21"))
    }

    @Test
    fun anInstagramLinkSaysWhatItIs() {
        val bookmark = Bookmark(
            id = "2",
            url = "https://www.instagram.com/reel/abc/",
            title = "Instagram post",
            line = "worth a look",
            kind = Bookmark.KIND_POST,
            platform = "instagram",
            capturedAt = "2026-12-21T15:00:00",
        )
        val expected = listOf(
            "---",
            "type: source",
            "kind: post",
            "url: https://www.instagram.com/reel/abc/",
            "created: 2026-12-21",
            "tags:",
            "  - written-by-vault-bookmarks",
            "---",
            "## What it says",
            "",
            "## Why I kept it",
            "",
            "worth a look",
            "",
            "## Clipped text",
            "",
            "Nothing was extracted: Instagram does not serve a post's caption to a link. " +
                "The link and the line above are the record.",
            "",
        ).joinToString("\n")
        assertEquals(expected, NoteBuilder.note(bookmark, created = "2026-12-21"))
    }

    @Test
    fun noAuthorMeansNoAuthorKey() {
        val note = NoteBuilder.note(post().copy(author = null), created = "2026-12-21")
        assertEquals(false, note.contains("author:"))
    }

    @Test
    fun atMostThreeTopics() {
        val note = NoteBuilder.note(post().copy(topics = listOf("a", "b", "c", "d")), created = "2026-12-21")
        assertEquals(true, note.contains("  - c"))
        assertEquals(false, note.contains("  - d"))
    }

    @Test
    fun aSecondNoteWithTheSameNameGetsANumber() {
        val taken = setOf("sources/clippings/just setting up my twttr.md")
        assertEquals(
            "Sources/clippings/just setting up my twttr (2).md",
            NoteBuilder.fileName(post(), taken),
        )
    }

    @Test
    fun theFileNameCarriesTheFolderAndTheTitle() {
        assertEquals(
            "Sources/clippings/just setting up my twttr.md",
            NoteBuilder.fileName(post(), emptySet()),
        )
    }

    @Test
    fun commitMessagesFollowTheVaultsConvention() {
        assertEquals("sources: add bookmark just setting up my twttr", NoteBuilder.commitMessage(listOf(post())))
        assertEquals("sources: add 2 bookmarks", NoteBuilder.commitMessage(listOf(post(), post())))
    }

    @Test
    fun hisHighlightIsAQuoteAboveThePageTextAndNowhereElse() {
        val note = NoteBuilder.note(
            post().copy(text = "the page text", highlight = "the line he marked\nand its second line"),
            created = "2026-12-21",
        )
        assertTrue(
            note,
            note.contains("## Clipped text\n\n> the line he marked\n> and its second line\n\nthe page text\n"),
        )
        // Two lines marked, two lines quoted, and nothing else in the note is a blockquote.
        assertEquals(2, Regex("^> ", RegexOption.MULTILINE).findAll(note).count())
    }

    @Test
    fun aClipWithoutAHighlightIsUnchanged() {
        val note = NoteBuilder.note(post(), created = "2026-12-21")
        assertTrue(note, note.contains("## Clipped text\n\njust setting up my twttr\n"))
    }


    @Test
    fun aHighlightIsAddedToANoteThatIsAlreadyInTheVault() {
        val existing = listOf(
            "---",
            "type: source",
            "---",
            "## What it says",
            "",
            "his own summary",
            "## Why I kept it",
            "",
            "his reason",
            "## Clipped text",
            "",
            "the page text",
        ).joinToString("\n")
        val next = NoteBuilder.withHighlight(existing, "the line he marked")
        assertTrue(next, next != null)
        assertTrue(next!!, next.contains("## Clipped text\n\n> the line he marked\n\nthe page text"))
        // His own sections are untouched.
        assertTrue(next, next.contains("## What it says\n\nhis own summary"))
        assertTrue(next, next.contains("## Why I kept it\n\nhis reason"))
    }

    @Test
    fun theSameHighlightIsNeverWrittenTwice() {
        val once = NoteBuilder.withHighlight("## Clipped text\n\nthe page text\n", "the line he marked")
        assertTrue(once, once != null)
        assertEquals(null, NoteBuilder.withHighlight(once!!, "the line he marked"))
    }

}
