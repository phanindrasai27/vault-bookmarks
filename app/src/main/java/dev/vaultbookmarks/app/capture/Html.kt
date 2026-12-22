package dev.vaultbookmarks.app.capture

/**
 * A small, honest HTML reader: enough to pull a title, a byline and the readable body out of an
 * article. It is a heuristic, not a readability engine, and the README says so.
 */
object Html {

    private val STRIP_BLOCKS = listOf(
        "script", "style", "noscript", "svg", "nav", "header", "footer", "aside",
        "form", "iframe", "template", "button", "select",
    )

    fun title(html: String): String? =
        meta(html, "og:title") ?: meta(html, "twitter:title") ?: tagText(html, "title")?.trim()

    fun author(html: String): String? =
        meta(html, "author") ?: meta(html, "article:author") ?: meta(html, "og:article:author")

    fun description(html: String): String? =
        meta(html, "og:description") ?: meta(html, "description") ?: meta(html, "twitter:description")

    fun meta(html: String, name: String): String? {
        val tag = Regex("(?is)<meta[^>]*>").findAll(html).firstOrNull { candidate ->
            val value = candidate.value
            Regex("(?is)(?:property|name)\\s*=\\s*[\"']" + Regex.escape(name) + "[\"']").containsMatchIn(value)
        }?.value ?: return null
        val content = Regex("(?is)content\\s*=\\s*(\"([^\"]*)\"|'([^']*)')").find(tag) ?: return null
        val value = content.groupValues[2].ifBlank { content.groupValues[3] }
        return decodeEntities(value).trim().ifBlank { null }
    }

    fun readableText(html: String): String {
        var body = html.replace(Regex("(?is)<!--.*?-->"), " ")
        for (tag in STRIP_BLOCKS) {
            body = body.replace(Regex("(?is)<$tag\\b[^>]*>.*?</$tag>"), " ")
        }
        val article = Regex("(?is)<article\\b[^>]*>(.*?)</article>").find(body)?.groupValues?.get(1)
        val main = Regex("(?is)<main\\b[^>]*>(.*?)</main>").find(body)?.groupValues?.get(1)
        val root = article?.takeIf { it.length > 600 }
            ?: main?.takeIf { it.length > 600 }
            ?: Regex("(?is)<body\\b[^>]*>(.*?)</body>").find(body)?.groupValues?.get(1)
            ?: body

        var text = root
        text = text.replace(Regex("(?i)<br\\s*/?>"), "\n")
        text = text.replace(Regex("(?i)<li\\b[^>]*>"), "\n- ")
        text = text.replace(Regex("(?i)</(p|div|li|h[1-6]|blockquote|tr|section|article|pre|ul|ol|table|figure|figcaption)>"), "\n")
        text = text.replace(Regex("(?is)<[^>]+>"), "")
        text = decodeEntities(text)

        val lines = text.split('\n')
            .map { it.replace(Regex("[ \\t\\u00a0]+"), " ").trim() }
            .filter { it.isNotEmpty() }
        return lines.joinToString("\n")
    }

    /** The text inside a fragment, for the blockquote X returns from oEmbed. */
    fun text(fragment: String): String {
        var text = fragment.replace(Regex("(?i)<br\\s*/?>"), "\n")
        text = text.replace(Regex("(?is)<[^>]+>"), "")
        return decodeEntities(text).trim()
    }

    fun tagText(html: String, tag: String): String? =
        Regex("(?is)<$tag\\b[^>]*>(.*?)</$tag>").find(html)?.groupValues?.get(1)?.let { text(it) }

    fun decodeEntities(input: String): String {
        if (!input.contains('&')) return input
        var out = input
        out = out.replace("&nbsp;", " ")
        out = out.replace("&amp;", "&")
        out = out.replace("&lt;", "<")
        out = out.replace("&gt;", ">")
        out = out.replace("&quot;", "\"")
        out = out.replace("&apos;", "'")
        out = out.replace("&#39;", "'")
        out = out.replace("&#x27;", "'")
        out = out.replace("&hellip;", "…")
        out = out.replace("&mdash;", "—")
        out = out.replace("&ndash;", "–")
        out = out.replace("&rsquo;", "’")
        out = out.replace("&lsquo;", "‘")
        out = out.replace("&ldquo;", "“")
        out = out.replace("&rdquo;", "”")
        out = Regex("&#(\\d{1,7});").replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else match.value
        }
        out = Regex("&#[xX]([0-9a-fA-F]{1,6});").replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull(16)
            if (code != null && code in 1..0x10FFFF) String(Character.toChars(code)) else match.value
        }
        return out
    }
}
