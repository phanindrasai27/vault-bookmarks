package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.OEmbed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OEmbedTest {

    @Test
    fun readsThePostOutOfTheBlockquote() {
        val json = """{"author_name":"jack","html":"\u003Cblockquote class=\"twitter-tweet\">\u003Cp lang=\"en\" dir=\"ltr\">just setting up my twttr\u003C/p>&mdash; jack (@jack) \u003Ca href=\"https://x.com/jack/status/20\">November 21, 2006\u003C/a>\u003C/blockquote>"}"""
        val result = OEmbed.parseX(json)
        assertEquals("jack", result.author)
        assertEquals("just setting up my twttr", result.text)
    }

    @Test
    fun keepsParagraphBreaks() {
        val json = """{"author_name":"someone","html":"\u003Cp\u003Efirst\u003C/p\u003E\u003Cp\u003Esecond\u003C/p\u003E"}"""
        assertEquals("first\n\nsecond", OEmbed.parseX(json).text)
    }

    @Test
    fun readsYouTubeMetadata() {
        val json = """{"title":"A video","author_name":"A channel"}"""
        val result = OEmbed.parseYouTube(json)
        assertEquals("A video", result.title)
        assertEquals("A channel", result.author)
        assertNull(result.text)
    }

    @Test
    fun encodesTheUrl() {
        assertEquals(
            "https://publish.x.com/oembed?omit_script=1&dnt=true&url=https%3A%2F%2Fx.com%2Fa%2Fstatus%2F1%3Fs%3D20",
            OEmbed.xEndpoint("https://x.com/a/status/1?s=20"),
        )
    }
}
