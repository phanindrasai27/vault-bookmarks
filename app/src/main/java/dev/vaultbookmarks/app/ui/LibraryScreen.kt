package dev.vaultbookmarks.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.classify.ClassifyWork
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.search.CategorizationQueue
import dev.vaultbookmarks.app.search.LibraryIndex
import dev.vaultbookmarks.app.sync.Sync
import kotlinx.coroutines.launch

/**
 * The library, searched over the raw save rather than over what has been made of it.
 *
 * The query goes to `LibraryIndex`, which covers the title, the link, the domain, his line, his
 * highlight, the page's text and the topics. That means a save is findable the moment it lands, before
 * its page has been fetched and before anything has tagged it, and it stays findable if a tagger never
 * runs. Topics are a filter on top, not a gate: what has none is shown under "Uncategorized" instead
 * of disappearing.
 */
@Composable
fun LibraryScreen(waiting: Int, topic: String?, onTopicChange: (String?) -> Unit, onSync: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by Graph.store.items.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var uncategorizedOnly by rememberSaveable { mutableStateOf(false) }
    var period by rememberSaveable { mutableStateOf(LibraryIndex.Period.ANY) }

    val index = remember(all) { LibraryIndex(all) }
    val queue = remember(all) { CategorizationQueue.status(all) }
    val topics = remember(index) { index.topics() }

    val facet = LibraryIndex.Facet(
        topic = topic,
        uncategorizedOnly = uncategorizedOnly,
        period = period,
    )
    // Browsing has no cap worth the name: the list is lazy, and a filter that silently hid the 51st
    // save would be the same disappearing act the Uncategorized group exists to prevent.
    val shown = remember(index, query, facet) {
        index.search(query, facet, limit = if (query.isBlank()) 500 else 50)
    }

    fun retryWaiting() {
        scope.launch {
            queue.waitingIds.forEach { Graph.store.requeue(it) }
            // Tagging, not pushing. A retry that went through sync needed a GitHub token and a repo,
            // which is exactly what a phone with the queue full may not have.
            ClassifyWork.enqueue(context)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Library", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            if (waiting > 0) {
                Text(
                    "$waiting waiting",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onSync) {
                Icon(Icons.Filled.Refresh, contentDescription = "Sync now")
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Any word, a title, a tag, a link or a domain") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
        )

        if (queue.uncategorized > 0) {
            ElevatedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (queue.waiting > 0) {
                                "${queue.waiting} saved ${if (queue.waiting == 1) "item" else "items"} waiting to be categorized"
                            } else {
                                "${queue.uncategorized} saved ${if (queue.uncategorized == 1) "item has" else "items have"} no topics yet"
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            if (queue.waiting > 0) {
                                "They are searchable now. Tagging runs on the next sync."
                            } else {
                                "They are searchable now. Tagging ran and found no topic."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (queue.waiting > 0) {
                        TextButton(onClick = { retryWaiting() }) { Text("Retry") }
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = topic == null && !uncategorizedOnly,
                    onClick = {
                        onTopicChange(null)
                        uncategorizedOnly = false
                    },
                    label = { Text("All") },
                )
            }
            if (queue.uncategorized > 0) {
                item {
                    FilterChip(
                        selected = uncategorizedOnly,
                        onClick = {
                            uncategorizedOnly = !uncategorizedOnly
                            if (uncategorizedOnly) onTopicChange(null)
                        },
                        label = { Text("Uncategorized ${queue.uncategorized}") },
                    )
                }
            }
            items(topics.take(20), key = { it.topic }) { count ->
                FilterChip(
                    selected = topic == count.topic,
                    onClick = {
                        uncategorizedOnly = false
                        onTopicChange(if (topic == count.topic) null else count.topic)
                    },
                    label = { Text("${count.topic} ${count.count}") },
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(periods(), key = { it.second.name }) { (name, value) ->
                FilterChip(
                    selected = period == value,
                    onClick = { period = value },
                    label = { Text(name) },
                )
            }
        }

        if (shown.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text(
                    when {
                        all.isEmpty() -> "Nothing saved yet. Share a link from X, Instagram or a browser and it lands here."
                        query.isNotBlank() -> "Nothing matches that. The search reads the whole save, so try one word from the page."
                        facet.active -> "Nothing in this filter yet."
                        else -> "Nothing matches that."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(shown, key = { it.bookmark.id }) { match ->
                    val bookmark = match.bookmark
                    BookmarkRow(
                        bookmark = bookmark,
                        snippet = if (query.isBlank()) "" else match.snippet,
                        onOpen = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bookmark.url))) }
                        },
                        onRetry = {
                            scope.launch {
                                Graph.store.requeue(bookmark.id)
                                Sync.enqueue(context)
                            }
                        },
                        onDelete = { scope.launch { Graph.store.remove(bookmark.id) } },
                    )
                }
            }
        }
    }
}

/**
 * Where a row came from, in the space one line has for it. A capture with no link has no host, and a
 * gap in front of the date reads as a bug rather than as a note he shared.
 */
private fun where(bookmark: Bookmark): String {
    val host = Links.host(bookmark.url)
    return when {
        host.isNotBlank() -> host
        bookmark.attachments.isNotEmpty() -> "file"
        else -> "note"
    }
}

private fun periods(): List<Pair<String, LibraryIndex.Period>> = listOf(
    "Any date" to LibraryIndex.Period.ANY,
    "Today" to LibraryIndex.Period.TODAY,
    "7 days" to LibraryIndex.Period.WEEK,
    "30 days" to LibraryIndex.Period.MONTH,
)

@Composable
private fun BookmarkRow(
    bookmark: Bookmark,
    snippet: String,
    onOpen: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
) {
    ElevatedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(
                bookmark.title.ifBlank { bookmark.url },
                style = MaterialTheme.typography.titleSmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${where(bookmark)} · ${bookmark.capturedAt.take(10)}" +
                    if (bookmark.topics.isEmpty()) " · uncategorized" else " · " + bookmark.topics.joinToString(" ") { "#$it" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (snippet.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    snippet,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (bookmark.line.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(bookmark.line, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                statusLine(bookmark),
                style = MaterialTheme.typography.labelSmall,
                color = when (bookmark.state) {
                    Bookmark.STATE_FAILED -> MaterialTheme.colorScheme.error
                    Bookmark.STATE_PUSHED -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.primary
                },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpen) { Text("Open") }
                if (bookmark.state != Bookmark.STATE_PUSHED) {
                    TextButton(onClick = onRetry) { Text("Push now") }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

private fun statusLine(bookmark: Bookmark): String = when (bookmark.state) {
    Bookmark.STATE_PUSHED -> "In the vault" + (bookmark.fileName?.let { " · " + it.substringAfterLast('/') } ?: "")
    Bookmark.STATE_FAILED -> "Push failed: " + (bookmark.error ?: "unknown")
    else -> "Waiting to push"
}
