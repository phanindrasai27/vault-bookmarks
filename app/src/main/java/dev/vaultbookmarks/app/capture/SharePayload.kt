package dev.vaultbookmarks.app.capture

/**
 * What a share handed the app, as plain values.
 *
 * Nothing here touches an Intent, so every rule about what a share means is testable on the JVM and
 * the capture path can be reasoned about without a phone. [ShareIntents] is the one place that reads
 * an Intent into this.
 */
object SharePayload {

    /** One file in a share. Still a URI: copying it needs a Context, and that is [Attachments]. */
    data class Media(val uri: String, val mimeType: String? = null, val name: String? = null)

    data class Shared(
        val text: String? = null,
        val html: String? = null,
        /** The share's subject or title, when the sharing app sent one. Often the page's own title. */
        val subject: String? = null,
        val mimeType: String? = null,
        val media: List<Media> = emptyList(),
    ) {
        /** What the sharing app sent as words, before anything is stripped. */
        private val raw: String = text?.trim().orEmpty()

        /**
         * The link this share pointed at, already stripped of the share sheet's tracking. It is looked
         * for in the words and in the HTML, because a browser that sends both sends the link in both,
         * and a reader that only reads the stripped text would lose it.
         */
        val url: String? = (Links.findUrl(raw) ?: html?.let { Links.findUrl(it) })?.let { Links.normalize(it) }

        /**
         * The words, with markup read down to text. A share typed `text/html` whose body is markup is
         * read as markup even when the sharing app sent no separate HTML: that is the only case where
         * keeping the tags would put `<p>` in his library.
         */
        val body: String = run {
            val markup = html ?: raw.takeIf { mimeType?.startsWith("text/html") == true && it.contains('<') }
            if (markup == null) raw else Html.readableText(markup).trim()
        }

        /** True when there is anything at all to keep: a link, some words, or a file. */
        val hasContent: Boolean get() = url != null || body.isNotBlank() || media.isNotEmpty()
    }
}
