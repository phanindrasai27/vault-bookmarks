package dev.vaultbookmarks.app.capture

import dev.vaultbookmarks.app.data.Bookmark
import java.net.URI

/** Everything the app knows about a URL before it fetches anything. */
object Links {

    private val URL_PATTERN = Regex("https?://[^\\s<>\"']+")

    /** Share sheets send "Title https://link", or just the link. This finds the link. */
    fun findUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val raw = URL_PATTERN.find(text)?.value ?: return null
        // A trailing bracket is punctuation unless the URL opened it itself. Wikipedia's
        // /wiki/Bracket_(disambiguation) ends in a paren that belongs to the address, and
        // trimming it turns a working link into one that resolves nowhere.
        var url = raw
        val closers = mapOf(')' to '(', ']' to '[')
        while (url.isNotEmpty()) {
            val last = url.last()
            if (last !in ".,)]\"'>") break
            val opener = closers[last]
            if (opener != null && url.count { it == opener } >= url.count { it == last }) break
            url = url.dropLast(1)
        }
        return url
    }

    fun isHttp(url: String): Boolean = url.startsWith("http://") || url.startsWith("https://")

    /**
     * Drop the tracking parameters a share sheet attaches. X appends ?s=20&t=..., Instagram ?igsh=...,
     * and every site appends utm_*. The rest of the query is kept, because it is often the page.
     */
    fun normalize(raw: String): String {
        val url = raw.trim()
        val at = url.indexOf('?')
        if (at < 0) return url.substringBefore('#')
        val base = url.substring(0, at)
        val fragment = if (url.contains('#')) url.substringAfter('#') else ""
        val kept = url.substring(at + 1)
            .split('&')
            .filter { it.isNotBlank() }
            .filter { part ->
                val key = part.substringBefore('=').lowercase()
                key !in DROPPED && !key.startsWith("utm_")
            }
        val query = if (kept.isEmpty()) "" else "?" + kept.joinToString("&")
        val hash = if (fragment.isBlank()) "" else "#$fragment"
        return base + query + hash
    }

    /** Two captures of the same link should not make two notes. */
    fun canonicalKey(raw: String): String = normalize(raw).lowercase().removeSuffix("/")

    fun host(url: String): String = try {
        val host = URI(url).host ?: ""
        host.removePrefix("www.").lowercase()
    } catch (e: Exception) {
        ""
    }

    fun platform(url: String): String? {
        val host = host(url)
        return when {
            host == "x.com" || host.endsWith(".x.com") || host == "twitter.com" || host.endsWith(".twitter.com") -> "x"
            host == "instagram.com" || host.endsWith(".instagram.com") -> "instagram"
            host == "youtube.com" || host.endsWith(".youtube.com") || host == "youtu.be" -> "youtube"
            host == "linkedin.com" || host.endsWith(".linkedin.com") -> "linkedin"
            host == "reddit.com" || host.endsWith(".reddit.com") || host == "redd.it" -> "reddit"
            host == "bsky.app" -> "bluesky"
            host == "threads.net" || host.endsWith(".threads.net") -> "threads"
            else -> null
        }
    }

    fun kind(url: String): String = when (platform(url)) {
        "youtube" -> Bookmark.KIND_VIDEO
        "x", "instagram", "linkedin", "reddit", "bluesky", "threads" -> Bookmark.KIND_POST
        else -> Bookmark.KIND_ARTICLE
    }

    /** A short, readable stand-in title before the page has been fetched. */
    fun provisionalTitle(url: String): String {
        val host = host(url)
        if (host.isEmpty()) return url
        val path = try {
            URI(url).path.orEmpty()
        } catch (e: Exception) {
            ""
        }
        val tail = path.trim('/').substringAfterLast('/').take(40)
        return if (tail.isBlank() || tail.all { it.isDigit() }) host else "$host/$tail"
    }

    /**
     * Chrome shares a highlight as the selected text, a space, then the page's URL. That selection is
     * his own judgment about what matters on the page, so it is kept against the source and never
     * merged into the page's text. A share of a post is the post's own words, not a highlight, so a
     * known post host never produces one, and neither does a share that separates a title from the
     * link with a newline, which is how the share sheet sends a whole page.
     */
    fun highlight(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val trimmed = text.trim()
        val last = URL_PATTERN.findAll(trimmed).lastOrNull() ?: return null
        val url = last.value.trimEnd('.', ',', ')', ']', '"', '\'', '>')
        if (platform(url) != null) return null
        val before = trimmed.substring(0, last.range.first)
        val separator = before.takeLastWhile { it == ' ' || it == '\n' || it == '\t' || it == '\r' }
        if (separator.contains('\n')) return null
        val quote = before.trim().trimEnd('\u2014', '-', ':', '|', '\u00b7').trim()
        if (quote.isEmpty()) return null
        if (quote.split(Regex("\\s+")).count { it.isNotBlank() } < 4) return null
        val readsLikeProse = quote.any { it == '.' || it == '!' || it == '?' || it == ',' } || quote.length >= 40
        return if (readsLikeProse) quote else null
    }

    /**
     * A share that carries text and no link. Chrome's own selection share does exactly this: the
     * selected text goes in the intent and the page's URL does not, which is why a highlight can
     * arrive with nothing to anchor it to.
     */
    fun selection(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val trimmed = text.trim()
        if (trimmed.split(Regex("\\s+")).count { it.isNotBlank() } < 4) return null
        val readsLikeProse = trimmed.any { it == '.' || it == '!' || it == '?' || it == ',' } || trimmed.length >= 40
        return if (readsLikeProse) trimmed else null
    }

    private val DROPPED = setOf(
        "s", "t", "si", "igsh", "igshid", "fbclid", "gclid", "dclid", "msclkid", "mc_cid", "mc_eid",
        "ref", "ref_src", "ref_url", "share_id", "share", "sh", "src", "source", "campaign",
        "spm", "yclid", "_hsenc", "_hsmi", "vero_id", "wickedid", "twclid", "ttclid", "trk",
    )
}
