package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.CapturePlan
import dev.vaultbookmarks.app.capture.SharePayload
import dev.vaultbookmarks.app.data.Attachment
import dev.vaultbookmarks.app.data.Bookmark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharePayloadTest {

    private fun plan(shared: SharePayload.Shared, attachments: List<Attachment> = emptyList()): Bookmark? =
        CapturePlan.bookmark(shared, attachments, id = "one", capturedAt = "2026-12-23T09:00:00")

    @Test
    fun aSharedLinkIsSavedWithItsLinkAndNothingElse() {
        val saved = plan(SharePayload.Shared(text = "How to Do Great Work https://paulgraham.com/greatwork.html"))
        assertEquals("https://paulgraham.com/greatwork.html", saved?.url)
        assertEquals("", saved?.line)
        assertEquals(Bookmark.KIND_ARTICLE, saved?.kind)
        assertEquals(Bookmark.STATE_PENDING, saved?.state)
        // The page's text is fetched later; a capture never waits for the network.
        assertNull(saved?.text)
    }

    @Test
    fun theShareSheetsTrackingNeverReachesTheLibrary() {
        val saved = plan(SharePayload.Shared(text = "https://x.com/a/status/1?s=20&t=abc"))
        assertEquals("https://x.com/a/status/1", saved?.url)
        assertEquals(Bookmark.KIND_POST, saved?.kind)
        assertEquals("x", saved?.platform)
    }

    @Test
    fun aSelectionSharedWithItsPageIsKeptAsAHighlight() {
        val saved = plan(
            SharePayload.Shared(
                text = "The best way to get a good idea is to get a lot of ideas. https://paulgraham.com/ideas.html",
            ),
        )
        assertEquals("https://paulgraham.com/ideas.html", saved?.url)
        assertEquals("The best way to get a good idea is to get a lot of ideas.", saved?.highlight)
    }

    @Test
    fun wordsWithNoLinkAreSavedAsWords() {
        val saved = plan(SharePayload.Shared(text = "Every no is a not yet.\n\nSo keep asking."))
        assertEquals("", saved?.url)
        assertEquals(Bookmark.KIND_NOTE, saved?.kind)
        assertEquals("Every no is a not yet.", saved?.title)
        assertEquals("Every no is a not yet.\n\nSo keep asking.", saved?.text)
        // Nothing will ever fetch this, so the enricher must not try on every sync.
        assertEquals(true, saved?.enriched)
    }

    @Test
    fun aLongFirstLineBecomesATitleCutAtAWord() {
        val words = "word ".repeat(30).trim()
        val saved = plan(SharePayload.Shared(text = words))
        assertTrue(saved?.title!!.length <= 70)
        assertTrue(saved!!.title.endsWith("word"))
    }

    @Test
    fun aShareOfHtmlWithNoPlainTextStillHasItsWords() {
        val saved = plan(SharePayload.Shared(html = "<html><body><p>Rust's borrow checker is not a garbage collector.</p></body></html>"))
        assertEquals(Bookmark.KIND_NOTE, saved?.kind)
        assertTrue(saved!!.text!!.contains("borrow checker"))
        assertTrue(!saved.text!!.contains("<p>"))
    }

    @Test
    fun aMarkupShareKeepsItsLinkAndLosesItsTags() {
        val saved = plan(
            SharePayload.Shared(
                text = "<p>Notes on <a href=\"https://example.com/notes\">sockets</a></p>",
                mimeType = "text/html",
            ),
        )
        // The link is read from the markup, and the words that reach the library are not markup.
        assertEquals("https://example.com/notes", saved?.url)
        assertNull(saved?.text)
        assertEquals("", saved?.highlight)
    }

    @Test
    fun aShareOfOnePhotoIsAFileCapture() {
        val photo = Attachment(path = "/data/files/attachments/a.jpg", mimeType = "image/jpeg", name = "IMG_4021.jpg", bytes = 2048)
        val saved = plan(
            SharePayload.Shared(mimeType = "image/jpeg", media = listOf(SharePayload.Media("content://media/1", "image/jpeg", "IMG_4021.jpg"))),
            attachments = listOf(photo),
        )
        assertEquals(Bookmark.KIND_FILE, saved?.kind)
        assertEquals("IMG_4021.jpg", saved?.title)
        assertEquals(listOf(photo), saved?.attachments)
        assertNull(saved?.text)
        assertEquals("", saved?.url)
    }

    @Test
    fun aSubjectIsTheTitleTheSharingAppAlreadyKnows() {
        val saved = plan(
            SharePayload.Shared(
                text = "https://example.com/post",
                subject = "A post about sockets",
            ),
        )
        assertEquals("A post about sockets", saved?.title)
    }

    @Test
    fun anEmptyShareSavesNothing() {
        assertNull(plan(SharePayload.Shared()))
        assertNull(plan(SharePayload.Shared(text = "   ")))
        assertEquals(false, SharePayload.Shared(text = "   ").hasContent)
    }

    @Test
    fun theTagsComeFromWhatArrivedWithNoModelAndNoNetwork() {
        val saved = plan(SharePayload.Shared(text = "Rust ownership and the borrow checker https://blog.rust-lang.org/x"))
        assertTrue(saved!!.topics.contains("rust"))
        assertEquals(false, saved.topicsManual)
    }
}
