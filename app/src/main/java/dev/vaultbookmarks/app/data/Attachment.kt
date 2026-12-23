package dev.vaultbookmarks.app.data

import kotlinx.serialization.Serializable

/**
 * A file a share carried, copied into the app's own storage the moment it arrived.
 *
 * The content URI a share hands over is readable only while the activity that took the share is alive,
 * so a capture that kept the URI would hold a pointer to nothing by the time the note is written. The
 * copy is what lets an image or a PDF be saved with no network and no further taps.
 */
@Serializable
data class Attachment(
    /** Absolute path inside the app's own files directory. */
    val path: String,
    val mimeType: String = "",
    /** The name the sharing app gave it, when it gave one. */
    val name: String = "",
    val bytes: Long = 0,
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
}
