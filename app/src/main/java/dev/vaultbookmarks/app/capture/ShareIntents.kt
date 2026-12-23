package dev.vaultbookmarks.app.capture

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.IntentCompat

/**
 * Reads an Intent into [SharePayload], the only place in the capture path that knows what an Intent is.
 *
 * It answers for the three ways something arrives with no typing: a share sheet (`SEND`,
 * `SEND_MULTIPLE`), a text selection (`PROCESS_TEXT`), and nothing at all beyond what the caller passed.
 */
object ShareIntents {

    fun read(context: Context, intent: Intent?): SharePayload.Shared? {
        if (intent == null) return null
        val action = intent.action ?: return null
        if (action != Intent.ACTION_SEND &&
            action != Intent.ACTION_SEND_MULTIPLE &&
            action != Intent.ACTION_PROCESS_TEXT
        ) {
            return null
        }

        val text = when (action) {
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            else -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        }
        val html = intent.getCharSequenceExtra(Intent.EXTRA_HTML_TEXT)?.toString()
        val subject = (intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_TITLE))?.toString()
        val mime = intent.type

        val shared = SharePayload.Shared(
            text = text,
            html = html,
            subject = subject,
            mimeType = mime,
            media = streams(intent).map { media(context, it, mime) },
        )
        return if (shared.hasContent) shared else null
    }

    /**
     * The files in a share. A single share puts one URI in `EXTRA_STREAM`; a share of several puts a
     * list there under `SEND_MULTIPLE`, and both are read because apps are loose about which they send.
     */
    private fun streams(intent: Intent): List<Uri> {
        val single = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        val many = IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        return (listOfNotNull(single) + many.orEmpty()).distinct()
    }

    private fun media(context: Context, uri: Uri, intentMime: String?): SharePayload.Media {
        val resolver = context.contentResolver
        val type = runCatching { resolver.getType(uri) }.getOrNull() ?: intentMime
        val name = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
            }
        }.getOrNull()
        return SharePayload.Media(uri = uri.toString(), mimeType = type, name = name)
    }
}
