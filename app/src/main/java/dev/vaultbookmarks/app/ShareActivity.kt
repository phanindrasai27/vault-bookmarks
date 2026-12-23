package dev.vaultbookmarks.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.capture.Capture
import dev.vaultbookmarks.app.capture.ShareIntents
import dev.vaultbookmarks.app.ui.BookmarksTheme
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

/**
 * The share target, and the whole of the zero-typing capture: something arrives, it is on disk before
 * this activity shows anything, and the sheet he shared from is behind him again in a couple of seconds.
 *
 * There is no form. A share carries what it carries, and asking him for a title, a line or a tag would
 * be asking him to do the app's work while he is reading something else. The card that appears is a
 * receipt with one way out of it: undo, for the share that went to the wrong app.
 */
class ShareActivity : ComponentActivity() {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var change by mutableStateOf<Capture.Change?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Graph.init(applicationContext)

        // A recreated activity hands the same intent back. Saving it again would file the same share
        // twice, so only the first creation captures.
        if (savedInstanceState != null) {
            finish()
            return
        }
        // A selection share saves the words and leaves the text where it was. Nothing is replaced.
        if (intent.action == Intent.ACTION_PROCESS_TEXT) setResult(RESULT_CANCELED)
        val shareIntent = intent

        setContent {
            BookmarksTheme {
                val saved = change
                if (saved != null) {
                    CaptureDone(
                        title = saved.bookmark.title.ifBlank { "Saved to your library" },
                        onUndo = {
                            Capture.undo(saved)
                            change = null
                            Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show()
                            finish()
                        },
                        onDone = { finish() },
                    )
                }
            }
        }

        // Reading the share and writing the row both happen off the main thread: a share of a long
        // page arrives as a lot of HTML to read, and the frame that shows nothing should not wait for it.
        worker.execute {
            val shared = ShareIntents.read(this, shareIntent)
            val result = if (shared == null) null else runCatching { Capture.save(this, shared) }.getOrNull()
            main.post {
                if (result == null) {
                    Toast.makeText(this, "Nothing in that share could be saved", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    change = result
                }
            }
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun CaptureDone(title: String, onUndo: () -> Unit, onDone: () -> Unit) {
    // Long enough to read, short enough that it is gone before he wonders why it is still there.
    LaunchedEffect(Unit) {
        delay(2200)
        onDone()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        title,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(onClick = onUndo) { Text("Undo") }
            }
        }
    }
}
