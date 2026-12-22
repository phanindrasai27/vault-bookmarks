package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Enricher
import dev.vaultbookmarks.app.capture.OEmbed
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.sync.Http
import dev.vaultbookmarks.app.sync.HttpException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A post that only points at something is the common case, so the link is followed: one link, one
 * hop, and whatever happens to it is written down rather than guessed at.
 */
class EnricherTest {

    private class FakeHttp(private val pages: Map<String, String>) : Http() {
        val fetched = mutableListOf<String>()
        override fun get(url: String, headers: Map<String, String>): String {
            fetched.add(url)
            return pages[url] ?: throw HttpException(404, "no page for $url")
        }
    }

    private val postUrl = "https://x.com/someone/status/1"
    private val xKey = OEmbed.xEndpoint(postUrl)

    private fun oembedPost(text: String): String = buildJsonObject {
        put("author_name", "someone")
        put(
            "html",
            "<blockquote class=\"twitter-tweet\"><p lang=\"en\" dir=\"ltr\">" + text +
                "</p>&mdash; someone (@someone) <a href=\"" + postUrl + "\">December 21, 2026</a></blockquote>",
        )
    }.toString()

    private val article = "<html><head><title>An essay on ownership</title></head><body><article><p>" +
        "Ownership is a set of rules that govern how a Rust program manages memory. ".repeat(12) +
        "</p></article></body></html>"

    private fun bookmark() = Bookmark(id = "1", url = postUrl, capturedAt = "2026-12-21T10:00:00")

    @Test
    fun aPostThatPointsAtAPageKeepsBothThePostAndThePage() = runBlocking {
        val http = FakeHttp(
            mapOf(
                xKey to oembedPost("Worth reading https://example.com/essay"),
                "https://example.com/essay" to article,
            )
        )
        val text = Enricher(http).enrich(bookmark()).text!!

        assertTrue(text.startsWith("Worth reading https://example.com/essay"))
        assertTrue(text.contains("Linked page: An essay on ownership — https://example.com/essay"))
        assertTrue(text.contains("Ownership is a set of rules that govern how a Rust program manages memory."))
        assertEquals(listOf(xKey, "https://example.com/essay"), http.fetched)
    }

    @Test
    fun aYouTubeLinkInsideAPostGetsMetadataAndNoTranscript() = runBlocking {
        val video = "https://www.youtube.com/watch?v=abc"
        val http = FakeHttp(
            mapOf(
                xKey to oembedPost("watch this " + video),
                OEmbed.youtubeEndpoint(video) to """{"title":"A talk","author_name":"A channel"}""",
            )
        )
        val text = Enricher(http).enrich(bookmark()).text!!

        assertTrue(text.contains("Linked video: A talk — A channel"))
        assertTrue(text.contains("No transcript was captured."))
        assertEquals(listOf(xKey, OEmbed.youtubeEndpoint(video)), http.fetched)
    }

    @Test
    fun aLinkThatWillNotLoadIsWrittenDownAndThePostStays() = runBlocking {
        val http = FakeHttp(mapOf(xKey to oembedPost("broken https://example.com/missing")))
        val text = Enricher(http).enrich(bookmark()).text!!

        assertTrue(text.startsWith("broken https://example.com/missing"))
        assertTrue(text.contains("could not be fetched"))
        assertTrue(text.contains("Only the post above is stored."))
    }

    @Test
    fun aPageWithNothingReadableSaysSo() = runBlocking {
        val http = FakeHttp(
            mapOf(
                xKey to oembedPost("see https://example.com/empty"),
                "https://example.com/empty" to "<html><head><title>Nothing</title></head><body></body></html>",
            )
        )
        assertTrue(Enricher(http).enrich(bookmark()).text!!.contains("gave no readable text"))
    }

    @Test
    fun aPostWithNoLinkIsJustThePost() = runBlocking {
        val http = FakeHttp(mapOf(xKey to oembedPost("a thought, no link")))
        val text = Enricher(http).enrich(bookmark()).text!!
        assertEquals("a thought, no link", text)
        assertEquals(listOf(xKey), http.fetched)
    }

    @Test
    fun aLinkBackIntoXIsNotFollowed() = runBlocking {
        val http = FakeHttp(mapOf(xKey to oembedPost("replying to https://x.com/other/status/2 and https://twitter.com/other/status/3")))
        val text = Enricher(http).enrich(bookmark()).text!!
        assertEquals(listOf(xKey), http.fetched)
        assertFalse(text.contains("Linked page"))
    }

    @Test
    fun theFirstOutboundLinkWinsAndOnlyOneIsFollowed() {
        val enricher = Enricher()
        assertEquals(
            "https://example.com/one",
            enricher.outboundLink("https://x.com/a/status/1 then https://example.com/one and https://example.com/two"),
        )
        assertEquals(null, enricher.outboundLink("no links here"))
        assertEquals(null, enricher.outboundLink(null))
    }
}
