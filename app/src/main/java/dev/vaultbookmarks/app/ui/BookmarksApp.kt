package dev.vaultbookmarks.app.ui

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.vaultbookmarks.app.CaptureBus
import dev.vaultbookmarks.app.ask.AskEngine
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.sync.Sync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

// Open on a saved card. Search is a separate screen.
private const val TAB_TODAY = 0
private const val TAB_ASK = 1
private const val TAB_LIBRARY = 2
private const val TAB_TOPICS = 3
private const val TAB_SETTINGS = 4

@Composable
fun BookmarksApp() {
    val context = LocalContext.current
    val classifyScope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableStateOf(TAB_TODAY) }
    var topicFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val incoming by CaptureBus.incoming.collectAsState()
    val items by Graph.store.items.collectAsState()
    val waiting = items.count { it.state != Bookmark.STATE_PUSHED }

    // A capture made offline is still waiting the next time the app opens.
    LaunchedEffect(Unit) {
        if (items.any { it.state != Bookmark.STATE_PUSHED }) Sync.enqueue(context)
    }

    // His vault is read once at launch, through the folder he picked, so the first question has
    // something to answer from without a capture pipeline.
    // Off the main thread: a vault of a few thousand notes is a lot of file reads to do while the
    // first frame is being drawn.
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { Graph.refreshVault(context) } }

    /**
     * A citation opens the thing it cites. A clipping lives in his repo, so it opens on GitHub. A vault
     * note is a file on this phone: it opens through the document URI the folder read recorded, and a
     * GitHub blob URL for it would be a 404 because the vault is not the repo.
     *
     * A tap that opens nothing is worse than no tap, so a failure says why instead of doing nothing.
     */
    fun openNote(citation: AskEngine.Citation) {
        val path = citation.vaultPath
        if (path != null) {
            val uri = Graph.vaultUri(path)
            if (uri == null) {
                Toast.makeText(
                    context,
                    "That note is in your vault folder, which the app can no longer reach. Pick the folder again in Settings.",
                    Toast.LENGTH_LONG,
                ).show()
                return
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (!runCatching { context.startActivity(intent) }.isSuccess) {
                Toast.makeText(
                    context,
                    "No app on this phone opens markdown. The note is at $path in your vault.",
                    Toast.LENGTH_LONG,
                ).show()
            }
            return
        }
        val name = Uri.encode(citation.noteName)
        val url = "https://github.com/${Graph.prefs.owner}/${Graph.prefs.repo}/blob/main/Sources/clippings/$name"
        if (!runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isSuccess) {
            Toast.makeText(context, "No app on this phone opens that link.", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * A save on the card opens the note it wrote, which lives in his repo. A save that never reached the
     * vault has no note yet, so it opens the page it points at instead of a 404.
     */
    fun openBookmark(bookmark: Bookmark) {
        val file = bookmark.fileName
        val url = if (file.isNullOrBlank()) {
            bookmark.url
        } else {
            "https://github.com/${Graph.prefs.owner}/${Graph.prefs.repo}/blob/main/Sources/clippings/${Uri.encode(file)}"
        }
        if (!runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isSuccess) {
            Toast.makeText(context, "No app on this phone opens that link.", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == TAB_TODAY,
                    onClick = { tab = TAB_TODAY },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Home") },
                )
                NavigationBarItem(
                    selected = tab == TAB_LIBRARY,
                    onClick = { tab = TAB_LIBRARY },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Library") },
                )
                NavigationBarItem(
                    selected = tab == TAB_TOPICS,
                    onClick = { tab = TAB_TOPICS },
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                    label = { Text("Topics") },
                )
                NavigationBarItem(
                    selected = tab == TAB_SETTINGS,
                    onClick = { tab = TAB_SETTINGS },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                )
            }
        },
        floatingActionButton = {
            if (tab == TAB_LIBRARY) {
                FloatingActionButton(onClick = { CaptureBus.manual() }) {
                    Icon(Icons.Filled.Add, contentDescription = "Save a link")
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                TAB_TODAY -> TodayScreen(
                    onOpen = { openBookmark(it) },
                    onAdd = { CaptureBus.manual(linkOnTheClipboard(context)) },
                    onSearch = { tab = TAB_ASK },
                )
                TAB_ASK -> AskScreen(onOpenNote = { openNote(it) })
                TAB_LIBRARY -> LibraryScreen(
                    waiting = waiting,
                    topic = topicFilter,
                    onTopicChange = { topicFilter = it },
                    onSync = { Sync.enqueue(context) },
                )
                TAB_TOPICS -> TopicsScreen(onPick = { picked ->
                    topicFilter = picked
                    tab = TAB_LIBRARY
                })
                else -> SettingsScreen(onSync = { Sync.enqueue(context) })
            }
        }
    }

    val shared = incoming
    if (shared != null) {
        CaptureSheet(
            shared = shared,
            onDismiss = { CaptureBus.clear() },
            onSave = { url, line, topics, highlight ->
                // Written synchronously, on purpose. A save that waits for a coroutine to be
                // scheduled can be lost when a scope is cancelled, and that is how a person types a
                // line, presses Save and watches nothing happen.
                val capture = bookmarkFor(url, line, topics, highlight)
                // The same page saved twice is one row: a highlight for a page already in the
                // library belongs to that row, and the note it points at.
                val existing = Graph.store.all()
                    .firstOrNull { Links.canonicalKey(it.url) == Links.canonicalKey(capture.url) }
                val merged = mergeAdd(existing, capture, line, highlight, topics)
                Graph.store.upsert(merged)
                // A link added by hand is categorised the way a shared one is. The sheet does not wait
                // for it: the row is already on disk, and the worker drains anything this pass misses.
                classifyScope.launch { runCatching { Graph.categorize(merged) } }
                CaptureBus.clear()
                Sync.enqueue(context)
            },
        )
    }
}

/**
 * The row a hand-added link becomes: the new row, or the row already saved with what the form said
 * applied. A tag he typed is his, so an existing row keeps its tags unless the form carried some, and
 * a highlight replaces the old one only when he supplied it.
 */
fun mergeAdd(
    existing: Bookmark?,
    capture: Bookmark,
    line: String,
    highlight: String,
    topics: List<String>,
): Bookmark {
    if (existing == null) return capture
    val typed = topics.map { Tagger.clean(it) }.filter { it.isNotEmpty() }.distinct()
    return existing.copy(
        line = line.trim().ifBlank { existing.line },
        highlight = if (highlight.isBlank()) existing.highlight else highlight.trim(),
        highlightSynced = if (highlight.isBlank()) existing.highlightSynced else false,
        topics = if (typed.isEmpty()) existing.topics else typed,
        topicsManual = existing.topicsManual || typed.isNotEmpty(),
    )
}

/** What the sheet hands back becomes a bookmark immediately; the network happens later. */
fun bookmarkFor(url: String, line: String, topics: List<String>, highlight: String = ""): Bookmark {
    val normalized = Links.normalize(url)
    val draft = Bookmark(
        id = UUID.randomUUID().toString(),
        url = normalized,
        title = Links.provisionalTitle(normalized),
        line = line.trim(),
        highlight = highlight.trim(),
        topics = topics,
        topicsManual = topics.isNotEmpty(),
        kind = Links.kind(normalized),
        platform = Links.platform(normalized),
        capturedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")),
    )
    return if (draft.topics.isEmpty()) draft.copy(topics = Tagger.suggest(draft)) else draft
}

/**
 * The link on the clipboard, if there is one. It is read while this window has focus, at the tap, and
 * never later: Android refuses a clipboard read to a window without focus, and the sheet is a second
 * window that only gains focus a frame or two after it is shown.
 */
private fun linkOnTheClipboard(context: Context): String? = runCatching {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val pasted = manager.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
    val found = pasted?.let { Links.findUrl(it) ?: if (Links.isHttp(it.trim())) it.trim() else null }
    found?.let { Links.normalize(it) }
}.getOrNull()
