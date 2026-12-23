package dev.vaultbookmarks.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.sync.Sync
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(waiting: Int, topic: String?, onTopicChange: (String?) -> Unit, onSync: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by Graph.store.items.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    val topics = remember(all) {
        all.flatMap { it.topics }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(14)
    }

    val shown = remember(all, query, topic) {
        all.filter { bookmark ->
            val matchesTopic = topic == null || bookmark.topics.contains(topic)
            val haystack = bookmark.title + " " + bookmark.line + " " + bookmark.url + " " + bookmark.topics.joinToString(" ")
            matchesTopic && (query.isBlank() || haystack.contains(query, ignoreCase = true))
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
                Text("$waiting waiting", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onSync) {
                Icon(Icons.Filled.Refresh, contentDescription = "Sync now")
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search a title, a line, a tag, a link") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
        )

        if (topics.isNotEmpty()) {
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(topics) { name ->
                    FilterChip(
                        selected = topic == name,
                        onClick = { onTopicChange(if (topic == name) null else name) },
                        label = { Text(name) },
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text(
                    if (all.isEmpty()) "Nothing saved yet. Share a link from X, Instagram or a browser and it lands here."
                    else "Nothing matches that.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(shown, key = { it.id }) { bookmark ->
                    BookmarkRow(
                        bookmark = bookmark,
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

@Composable
private fun BookmarkRow(
    bookmark: Bookmark,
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
                    if (bookmark.topics.isEmpty()) "" else " · " + bookmark.topics.joinToString(" ") { "#$it" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
