package dev.vaultbookmarks.app.capture

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dev.vaultbookmarks.app.data.Attachment
import dev.vaultbookmarks.app.data.Bookmark
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/**
 * Files a share carried, copied into the app before the share window closes.
 *
 * The copy is synchronous and local: no network, no waiting on a coroutine, because the read permission
 * on the sharing app's URI dies with the activity that took the share. A file that cannot be read, or
 * that is larger than the cap, is skipped and the capture is still saved without it.
 */
object Attachments {

    /** A share of a whole album is still one capture; these keep it from being an unbounded one. */
    const val MAX_FILES = 10
    const val MAX_BYTES = 25L * 1024 * 1024

    private const val FOLDER = "attachments"

    fun copy(context: Context, media: SharePayload.Media): Attachment? = try {
        val uri = Uri.parse(media.uri)
        val resolver = context.contentResolver
        val mime = media.mimeType?.takeIf { it.isNotBlank() } ?: resolver.getType(uri).orEmpty()
        val name = media.name?.takeIf { it.isNotBlank() } ?: queryName(resolver, uri)
        val folder = File(context.filesDir, FOLDER)
        if (!folder.exists() && !folder.mkdirs()) {
            null
        } else {
            val target = File(folder, UUID.randomUUID().toString() + extension(name, mime))
            val copied = resolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> copyCapped(input, output) }
            } ?: 0L
            if (copied <= 0L) {
                // Over the cap, or nothing came out of the stream: no half a file on disk.
                target.delete()
                null
            } else {
                Attachment(path = target.absolutePath, mimeType = mime, name = name.orEmpty(), bytes = copied)
            }
        }
    } catch (e: Exception) {
        null
    }

    /** Removes the copies a capture made. Used when a capture is undone before it reaches the vault. */
    fun delete(bookmark: Bookmark) {
        for (attachment in bookmark.attachments) {
            runCatching { File(attachment.path).delete() }
        }
    }

    private fun copyCapped(input: InputStream, output: OutputStream): Long {
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            total += read
            if (total > MAX_BYTES) return -1L
            output.write(buffer, 0, read)
        }
        return total
    }

    private fun queryName(resolver: ContentResolver, uri: Uri): String? = try {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }

    private fun extension(name: String?, mime: String): String {
        val fromName = name?.substringAfterLast('.', "")?.lowercase().orEmpty()
        if (fromName.length in 1..5 && fromName.all { it.isLetterOrDigit() }) return ".$fromName"
        val fromMime = mime.substringAfter('/', "").substringBefore('+').lowercase()
        return if (fromMime.length in 1..5 && fromMime.all { it.isLetterOrDigit() }) ".$fromMime" else ""
    }
}
