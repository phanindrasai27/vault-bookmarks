package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.data.Bookmark
import org.junit.Assert.assertEquals
import org.junit.Test

class LinksTest {

    @Test
    fun findsTheLinkInASharedTitle() {
        assertEquals("https://x.com/a/status/1?s=20", Links.findUrl("Some title https://x.com/a/status/1?s=20"))
    }

    @Test
    fun dropsTheShareTracking() {
        assertEquals("https://x.com/a/status/1", Links.normalize("https://x.com/a/status/1?s=20&t=abc"))
        assertEquals("https://example.com/p?a=1&b=2", Links.normalize("https://example.com/p?a=1&utm_source=x&b=2"))
        assertEquals("https://example.com/p", Links.normalize("https://example.com/p#section"))
    }

    @Test
    fun aLinkThatEndsInAParenthesisKeepsIt() {
        // A shared Wikipedia link ends in a paren that belongs to the URL. Dropping it as
        // punctuation makes a link that no longer resolves.
        assertEquals(
            "https://en.wikipedia.org/wiki/Bracket_(disambiguation)",
            Links.findUrl("Bracket (disambiguation) https://en.wikipedia.org/wiki/Bracket_(disambiguation)")
        )
        assertEquals(
            "https://en.wikipedia.org/wiki/Bracket_(disambiguation)",
            Links.findUrl("see (https://en.wikipedia.org/wiki/Bracket_(disambiguation))")
        )
        // Punctuation that closes the sentence is still dropped.
        assertEquals("https://example.com/a", Links.findUrl("see https://example.com/a)"))
        assertEquals("https://example.com/a", Links.findUrl("see https://example.com/a."))
    }

    @Test
    fun readsTheHostWithoutWww() {
        assertEquals("instagram.com", Links.host("https://www.instagram.com/reel/abc/"))
        assertEquals("youtu.be", Links.host("https://youtu.be/abc"))
    }

    @Test
    fun namesThePlatform() {
        assertEquals("x", Links.platform("https://x.com/a/status/1"))
        assertEquals("youtube", Links.platform("https://youtu.be/abc"))
        assertEquals("instagram", Links.platform("https://www.instagram.com/reel/abc/"))
        assertEquals(null, Links.platform("https://example.com/post"))
    }

    @Test
    fun mapsThePlatformToTheVaultsKind() {
        assertEquals(Bookmark.KIND_VIDEO, Links.kind("https://www.youtube.com/watch?v=1"))
        assertEquals(Bookmark.KIND_POST, Links.kind("https://x.com/a/status/1"))
        assertEquals(Bookmark.KIND_POST, Links.kind("https://www.instagram.com/reel/abc/"))
        assertEquals(Bookmark.KIND_ARTICLE, Links.kind("https://example.com/post"))
    }

    @Test
    fun twoCapturesOfOneLinkShareAKey() {
        assertEquals(
            Links.canonicalKey("https://x.com/a/status/1?s=20"),
            Links.canonicalKey("https://x.com/a/status/1/"),
        )
    }

    @Test
    fun aStandInTitleBeforeThePageIsRead() {
        assertEquals("example.com/my-post", Links.provisionalTitle("https://example.com/blog/my-post"))
        assertEquals("example.com", Links.provisionalTitle("https://example.com/"))
    }

    @Test
    fun aChromeSelectionBecomesAHighlightAndNotThePost() {
        val share = "The best way to get a good idea is to get a lot of ideas. https://paulgraham.com/ideas.html"
        assertEquals("The best way to get a good idea is to get a lot of ideas.", Links.highlight(share))
        assertEquals("https://paulgraham.com/ideas.html", Links.findUrl(share))
    }

    @Test
    fun aPostShareIsNeverAHighlight() {
        assertEquals(null, Links.highlight("the post's own words https://x.com/jack/status/20"))
        assertEquals(null, Links.highlight("a video about rust ownership https://youtu.be/abc"))
    }

    @Test
    fun aPageTitleShareIsNotAHighlight() {
        assertEquals(null, Links.highlight("How to Do Great Work\nhttps://paulgraham.com/greatwork.html"))
        assertEquals(null, Links.highlight("File over app https://stephango.com/file-over-app"))
    }

    @Test
    fun aShareWithNoSelectionHasNoHighlight() {
        assertEquals(null, Links.highlight("https://stephango.com/file-over-app"))
        assertEquals(null, Links.highlight(""))
    }


    @Test
    fun aSelectionShareWithNoLinkIsAHighlightWaitingForItsPage() {
        val selection = "The best way to get a good idea is to get a lot of ideas."
        assertEquals(selection, Links.selection(selection))
        assertEquals(null, Links.findUrl(selection))
        assertEquals(null, Links.selection("two words"))
        assertEquals(null, Links.selection(""))
    }

}
