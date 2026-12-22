package dev.vaultbookmarks.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.Graph

/** The topics as something to browse: one row per topic, with how many clips sit under it. */
@Composable
fun TopicsScreen(onPick: (String) -> Unit) {
    val items by Graph.store.items.collectAsState()
    val counts = remember(items) {
        items.flatMap { it.topics }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Topics", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "What your clips are about, most-used first. Tap one to see the clips under it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        if (counts.isEmpty()) {
            Text("No topics yet. They are assigned when a clip is saved.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn {
                items(counts, key = { it.key }) { entry ->
                    ElevatedCard(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onPick(entry.key) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(entry.key, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${entry.value}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
