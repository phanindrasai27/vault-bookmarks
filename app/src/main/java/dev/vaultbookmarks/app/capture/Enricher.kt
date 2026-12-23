package dev.vaultbookmarks.app.capture

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.sync.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Turns a saved link into a note's worth of material: a title, a byline, and the text.
 *
 * A post often only points at something. When it does, the one outbound link is fetched too and kept
 * under the post in the same note, marked so a reader can tell the post from the page. One link, one
 * hop: nothing is crawled, and a link that will not load is recorded as such instead of guessed at.
 */
class Enricher(private val http: Http = Http()) {

    sealed class Followed {
        object None : Followed()
        data class Page(val url: String, val title: String?, val text: String?) : Followed()
        data class Video(val url: String, val title: String?, val channel: String?) : Followed()
        data class Failed(val url: String, val reason: String) : Followed()
    }

    suspend fun enrich(bookmark: Bookmark): Bookmark = withContext(Dispatchers.IO) {
        if (bookmark.enriched) return@withContext bookmark
        // A file or a note he shared carries no page, so there is nothing to fetch and no reason to
        // ask an empty URL for one on every sync.
        if (bookmark.url.isBlank()) return@withContext bookmark.copy(enriched = true)
        val platform = Links.platform(bookmark.url)
        try {
            when (platform) {
                "x" -> {
                    val result = OEmbed.parseX(http.get(OEmbed.xEndpoint(bookmark.url)))
                    val post = result.text
                    bookmark.copy(
                        platform = "x",
                        kind = Bookmark.KIND_POST,
                        author = result.author,
                        title = titleFromText(post) ?: fallbackTitle(bookmark),
                        text = compose(post, follow(post)),
                        enriched = true,
                        fetchError = null,
                    )
                }

                "youtube" -> {
                    val result = OEmbed.parseYouTube(http.get(OEmbed.youtubeEndpoint(bookmark.url)))
                    bookmark.copy(
                        platform = "youtube",
                        kind = Bookmark.KIND_VIDEO,
                        author = result.author,
                        title = result.title?.trim()?.ifBlank { null } ?: fallbackTitle(bookmark),
                        text = null,
                        enriched = true,
                        fetchError = null,
                    )
                }

                "instagram" -> bookmark.copy(
                    platform = "instagram",
                    kind = Bookmark.KIND_POST,
                    title = fallbackTitle(bookmark),
                    text = null,
                    enriched = true,
                    fetchError = null,
                )

                else -> {
                    val html = http.get(bookmark.url)
                    val text = Html.readableText(html).take(MAX_TEXT)
                    bookmark.copy(
                        platform = platform,
                        kind = Links.kind(bookmark.url),
                        title = Html.title(html)?.ifBlank { null } ?: fallbackTitle(bookmark),
                        author = Html.author(html),
                        text = text.ifBlank { null },
                        enriched = true,
                        fetchError = null,
                    )
                }
            }
        } catch (e: Exception) {
            bookmark.copy(
                platform = platform,
                kind = Links.kind(bookmark.url),
                title = fallbackTitle(bookmark),
                // Not marked enriched: the next sync tries the fetch again, and the text is what search needs.
                enriched = false,
                fetchError = e.message ?: e::class.java.simpleName,
            )
        }
    }

    /** The first link in a post that does not point back into X. That is the one worth following. */
    fun outboundLink(post: String?): String? {
        if (post.isNullOrBlank()) return null
        val urls = Regex("https?://[^\\s<>\"']+")
            .findAll(post)
            .map { it.value.trimEnd('.', ',', ')', ']', '"', '\'', '>') }
            .toList()
        return urls.firstOrNull { url ->
            val host = Links.host(url)
            !(host == "x.com" || host.endsWith(".x.com") || host == "twitter.com" || host.endsWith(".twitter.com"))
        }
    }

    private suspend fun follow(post: String?): Followed {
        val url = outboundLink(post) ?: return Followed.None
        return try {
            if (Links.platform(url) == "youtube") {
                val meta = OEmbed.parseYouTube(http.get(OEmbed.youtubeEndpoint(url)))
                Followed.Video(url, meta.title, meta.author)
            } else {
                val html = http.get(url)
                val text = Html.readableText(html)
                Followed.Page(url, Html.title(html)?.ifBlank { null }, text.take(MAX_LINKED_TEXT).ifBlank { null })
            }
        } catch (e: Exception) {
            Followed.Failed(url, e.message ?: e::class.java.simpleName)
        }
    }

    fun compose(post: String?, followed: Followed): String? {
        val body = post?.trim().orEmpty()
        val builder = StringBuilder()
        if (body.isNotEmpty()) builder.append(body)
        when (followed) {
            is Followed.None -> return body.ifBlank { null }
            is Followed.Page -> {
                if (builder.isNotEmpty()) builder.append("\n\n---\n\n")
                builder.append("Linked page: ").append(followed.title ?: followed.url).append(" — ").append(followed.url).append("\n\n")
                builder.append(followed.text ?: "The linked page gave no readable text. It may be a login wall, a video, or a page that needs JavaScript.")
            }
            is Followed.Video -> {
                if (builder.isNotEmpty()) builder.append("\n\n---\n\n")
                builder.append("Linked video: ").append(followed.title ?: followed.url)
                if (!followed.channel.isNullOrBlank()) builder.append(" — ").append(followed.channel)
                builder.append('\n').append(followed.url).append("\n\nNo transcript was captured.")
            }
            is Followed.Failed -> {
                if (builder.isNotEmpty()) builder.append("\n\n---\n\n")
                builder.append("The linked page (").append(followed.url).append(") could not be fetched: ")
                builder.append(followed.reason).append(".\n\nOnly the post above is stored.")
            }
        }
        return builder.toString().ifBlank { null }
    }

    private fun fallbackTitle(bookmark: Bookmark): String =
        bookmark.title.ifBlank { Links.provisionalTitle(bookmark.url) }

    /** The first line of a post, cut at a word, becomes the note's name. */
    fun titleFromText(text: String?): String? {
        val line = text?.lineSequence()?.map { it.trim() }?.firstOrNull { it.isNotEmpty() } ?: return null
        if (line.length <= 70) return line
        val cut = line.substring(0, 70)
        return cut.substringBeforeLast(' ', cut).trim()
    }

    private companion object {
        const val MAX_TEXT = 20000
        const val MAX_LINKED_TEXT = 20000
    }
}
