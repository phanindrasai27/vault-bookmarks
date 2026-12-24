package dev.vaultbookmarks.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.data.Bookmark
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Shows one saved item without requiring a search query.
 *
 * [day] is a parameter rather than a call to [LocalDate.now] so that a render can pin it. The header
 * prints the date and the card rotates with the epoch day, so a render taken from the wall clock shows
 * a different screen at midnight: the screenshot test passes a fixed date and asserts the card it
 * expects, which is the only way a committed image stays true.
 */
@Composable
fun TodayScreen(
    onOpen: (Bookmark) -> Unit,
    onAdd: () -> Unit,
    onSearch: () -> Unit,
    day: LocalDate = LocalDate.now(),
) {
    val items by Graph.store.items.collectAsState()
    val waiting = items.count { it.state != Bookmark.STATE_PUSHED }
    val card = remember(items, day) { Today.pick(items, day.toEpochDay()) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Today", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.UK)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))

        if (card == null) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "Nothing saved yet",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Share a link from any app, or add one below, and it lands here with the line " +
                            "you write about it.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "One of your saves",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        card.title.ifBlank { card.url },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val body = when {
                        card.line.isNotBlank() -> card.line
                        card.highlight.isNotBlank() -> card.highlight
                        else -> Today.opening(card.text)
                    }
                    if (body.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(body, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (card.topics.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            card.topics.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { onOpen(card) }) { Text("Open the note") }
                }
            }
        }

        // A way in that does not depend on another app listing us in its share sheet. Some senders
        // build their own list and never ask the system, so a link has to be able to enter here too.
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Add a link") }

        if (waiting > 0) {
            Spacer(Modifier.height(8.dp))
            Text(
                "$waiting waiting to reach your vault.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(28.dp))
        Text("Search your clips", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Search finds passages by the words a page uses, so it works when you ask in the page's words and " +
                "poorly when you ask in your own. It shows you where to look, and says so when it finds nothing.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onSearch) { Text("Open search") }
    }
}

/** The two pieces of the card that are worth testing without a screen. */
object Today {

    /**
     * One save, the same one all day and a different one tomorrow. Deterministic rather than random, so
     * the card does not change under him between two glances, and stable across a restart.
     */
    fun pick(items: List<Bookmark>, epochDay: Long): Bookmark? {
        if (items.isEmpty()) return null
        val withText = items.filter { !it.text.isNullOrBlank() }
        val pool = (if (withText.isEmpty()) items else withText).sortedBy { it.id }
        return pool[Math.floorMod(epochDay, pool.size.toLong()).toInt()]
    }

    /**
     * The opening sentence of a page, for a save with no line and no highlight of his own. Cut at a
     * sentence end where there is one, and at a word boundary otherwise.
     */
    fun opening(text: String?, limit: Int = 220): String {
        val flat = text.orEmpty().replace(Regex("\\s+"), " ").trim()
        if (flat.isEmpty()) return ""
        val stop = flat.indexOfFirst { it == '.' || it == '!' || it == '?' }
        val sentence = if (stop >= 20) flat.substring(0, stop + 1) else flat
        if (sentence.length <= limit) return sentence
        val cut = sentence.take(limit)
        val space = cut.lastIndexOf(' ')
        return (if (space > limit / 2) cut.substring(0, space) else cut).trimEnd() + "…"
    }
}
