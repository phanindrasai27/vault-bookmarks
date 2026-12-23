package dev.vaultbookmarks.app

import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import dev.vaultbookmarks.app.capture.Capture
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.capture.SharePayload
import java.util.concurrent.Executors

/**
 * A capture with no screen: the launcher shortcut and the quick-settings tile both land here.
 *
 * It reads the clipboard and saves the link on it, which is the one capture that needs no share sheet
 * at all: copy a link in any app, pull down, tap. The clipboard is read only once this window has
 * focus, because Android refuses it to a window that does not, and a tile tap on its own is exactly
 * that window. There is nothing to fill in and nothing to confirm: a link is saved, anything else is
 * left alone with one line saying so.
 */
class QuickCaptureActivity : ComponentActivity() {

    private val worker = Executors.newSingleThreadExecutor()
    private var handled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Graph.init(applicationContext)
        // Recreated after a rotation, which means this capture already happened.
        if (savedInstanceState != null) handled = true
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || handled) return
        handled = true

        val link = linkOnTheClipboard()
        if (link == null) {
            Toast.makeText(this, "No link on the clipboard", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        worker.execute {
            val saved = runCatching { Capture.save(this, SharePayload.Shared(text = link)) }.getOrNull()
            runOnUiThread {
                val title = saved?.bookmark?.title?.ifBlank { null }
                Toast.makeText(
                    this,
                    if (saved == null) "Nothing saved" else "Saved" + if (title == null) "" else ": $title",
                    Toast.LENGTH_SHORT,
                ).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    /**
     * The link on the clipboard, if the clipboard holds one. A window without focus is refused the
     * clipboard, which is why this is read here and not from the tile itself.
     */
    private fun linkOnTheClipboard(): String? = runCatching {
        val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val pasted = manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
        val found = pasted?.let { Links.findUrl(it) ?: if (Links.isHttp(it.trim())) it.trim() else null }
        found?.let { Links.normalize(it) }
    }.getOrNull()
}
