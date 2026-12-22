package dev.vaultbookmarks.app.capture

import java.net.URLEncoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class OEmbedResult(val title: String?, val author: String?, val text: String?)

/**
 * X and YouTube both publish an oEmbed endpoint that returns the post's own text or the video's
 * own metadata. That is the route the app uses; it never scrapes either site's page.
 *
 * Instagram has no open oEmbed: Meta's needs an app token, and since November 2025 it does not
 * return the caption anyway. So an Instagram link is stored with the link and his line, and
 * nothing pretends otherwise.
 */
object OEmbed {

    fun xEndpoint(url: String) = "https://publish.x.com/oembed?omit_script=1&dnt=true&url=" + encode(url)

    fun youtubeEndpoint(url: String) = "https://www.youtube.com/oembed?format=json&url=" + encode(url)

    fun parseX(json: String): OEmbedResult {
        val root = Json.parseToJsonElement(json).jsonObject
        val author = root["author_name"]?.jsonPrimitive?.contentOrNull
        val html = root["html"]?.jsonPrimitive?.contentOrNull.orEmpty()
        return OEmbedResult(title = null, author = author, text = paragraphs(html))
    }

    fun parseYouTube(json: String): OEmbedResult {
        val root = Json.parseToJsonElement(json).jsonObject
        return OEmbedResult(
            title = root["title"]?.jsonPrimitive?.contentOrNull,
            author = root["author_name"]?.jsonPrimitive?.contentOrNull,
            text = null,
        )
    }

    /** X returns the post as a blockquote with one <p> per paragraph; the byline sits outside them. */
    fun paragraphs(html: String): String? {
        val blocks = Regex("(?is)<p\\b[^>]*>(.*?)</p>").findAll(html)
            .map { Html.text(it.groupValues[1]) }
            .filter { it.isNotBlank() }
            .toList()
        return if (blocks.isEmpty()) null else blocks.joinToString("\n\n")
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}
