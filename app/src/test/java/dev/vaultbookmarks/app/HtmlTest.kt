package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Html
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HtmlTest {

    @Test
    fun prefersTheOpenGraphTitle() {
        val html = """<html><head><title>Page</title>
            <meta property="og:title" content="Hello &amp; goodbye"></head><body></body></html>"""
        assertEquals("Hello & goodbye", Html.title(html))
    }

    @Test
    fun fallsBackToTheTitleTag() {
        assertEquals("Page", Html.title("<html><head><title>Page</title></head></html>"))
    }

    @Test
    fun readsTheByline() {
        val html = """<meta name="author" content="Steph Ango">"""
        assertEquals("Steph Ango", Html.author(html))
    }

    @Test
    fun noMetaMeansNoValue() {
        assertNull(Html.title("<html><body>nothing</body></html>"))
        assertNull(Html.author("<html><body>nothing</body></html>"))
    }

    @Test
    fun keepsTheProseAndDropsTheFurniture() {
        val html = """
            <html><head><style>p { color: red }</style><script>var x = 1</script></head>
            <body><nav>menu</nav>
            <article><p>One &amp; two.</p><p>Three.</p></article>
            <footer>foot</footer></body></html>
        """.trimIndent()
        assertEquals("One & two.\nThree.", Html.readableText(html))
    }

    @Test
    fun listItemsGetABullet() {
        val html = "<body><ul><li>first</li><li>second</li></ul></body>"
        assertEquals("- first\n- second", Html.readableText(html))
    }

    @Test
    fun decodesNumericEntities() {
        assertEquals("AB", Html.decodeEntities("&#65;&#x42;"))
        assertEquals("a b", Html.decodeEntities("a&nbsp;b"))
    }

    @Test
    fun stripsTagsFromAFragment() {
        assertEquals("hello there", Html.text("<b>hello</b> <i>there</i>"))
    }
}
