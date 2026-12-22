package dev.vaultbookmarks.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.CaptureBus
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.search.Retrieval
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark

/**
 * The capture sheet. It is the only screen on the save path, and saving it writes to disk and
 * closes: fetching the page and pushing to GitHub happen afterwards, in the background.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureSheet(
    shared: CaptureBus.Shared,
    onDismiss: () -> Unit,
    onSave: (String, String, List<String>, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var url by rememberSaveable { mutableStateOf(shared.url) }
    var line by rememberSaveable { mutableStateOf("") }
    var highlight by rememberSaveable { mutableStateOf(shared.highlight.orEmpty()) }
    var dismissed by remember { mutableStateOf(emptySet<String>()) }
    var added by remember { mutableStateOf(emptyList<String>()) }
    var custom by rememberSaveable { mutableStateOf("") }

    val highlightOnly = shared.highlight != null && shared.url.isBlank()
    val items by Graph.store.items.collectAsState()
    // A highlight with no link needs the page it came from. His own clips are the first place to look,
    // and the words he marked are the query.
    val matches = remember(shared.highlight, items) {
        val quote = shared.highlight.orEmpty()
        if (quote.isBlank()) emptyList()
        else Retrieval(Graph.clips()).search(quote, limit = 3).hits
            .mapNotNull { hit -> items.firstOrNull { it.id == hit.clip.id } }
    }

    val suggested = remember(url, line, highlight) { Tagger.suggest(preview(url, line, highlight)) }
    val chosen = (suggested.filter { it !in dismissed } + added).distinct().take(6)
    val canSave = Links.isHttp(url.trim())

    // The app's own add action starts with an empty field: a link on the clipboard is almost always the
    // link he means, so it is offered rather than typed. A share keeps its own URL and is never touched.
    val clipboard = LocalClipboardManager.current
    val linkFocus = remember { FocusRequester() }
    LaunchedEffect(shared) {
        if (shared.fromShare) return@LaunchedEffect
        if (url.isBlank()) {
            val pasted = runCatching { clipboard.getText()?.text }.getOrNull()
            val found = pasted?.let { Links.findUrl(it) ?: if (Links.isHttp(it.trim())) it.trim() else null }
            if (found != null) url = Links.normalize(found)
        }
        runCatching { linkFocus.requestFocus() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        // Tagged because the sheet is its own window: asking the test for "the root" returns whichever
        // window is first, and that is the screen behind the sheet, not the sheet.
        Column(Modifier.fillMaxWidth().testTag("capture-sheet")) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp),
            ) {
                Text(if (highlightOnly) "Save a highlight" else "Save a link", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                if (highlightOnly) {
                    Text(
                        "This share carried the text you selected and no link, which is how Chrome sends a " +
                            "highlight. Pick the clip it came from, or paste the link.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    for (match in matches) {
                        AssistChip(
                            onClick = { url = match.url },
                            label = { Text("Attach to ${match.fileName ?: match.title}") },
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Text(
                    when (Links.platform(url.trim())) {
                        "instagram" -> "Instagram gives the link and your line, not the caption. Nothing here pretends otherwise."
                        "x" -> "The post's text comes from X's own oEmbed, not from the page."
                        "youtube" -> "The title and the channel come from YouTube's own oEmbed."
                        else -> "The readable text of the page is fetched after you save."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(linkFocus),
                    label = { Text("Link") },
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = line,
                    onValueChange = { line = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Your line, in your words (optional)") },
                    minLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (canSave) onSave(url.trim(), line, chosen, highlight.trim()) }),
                )

                if (shared.highlight != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = highlight,
                        onValueChange = { highlight = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Text you highlighted on the page") },
                        minLines = 2,
                    )
                    Text(
                        "This is your mark on the page, so it goes in the note as a quote above the text. " +
                            "It is also what the app matches questions against first. Clear it if the share guessed wrong.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))

                Text("Tags", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (topic in (suggested + added).distinct()) {
                        FilterChip(
                            selected = chosen.contains(topic),
                            onClick = {
                                if (chosen.contains(topic)) {
                                    dismissed = dismissed + topic
                                    added = added - topic
                                } else {
                                    dismissed = dismissed - topic
                                    added = added + topic
                                }
                            },
                            label = { Text(topic) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { custom = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Another tag") },
                        singleLine = true,
                    )
                    AssistChip(
                        onClick = {
                            val clean = Tagger.clean(custom)
                            if (clean.isNotBlank()) {
                                added = added + clean
                                dismissed = dismissed - clean
                                custom = ""
                            }
                        },
                        label = { Text("Add") },
                    )
                }

            }

            // The action row is pinned outside the scroll. On a phone the fields fill the sheet, and a save
            // button at the end of a scroll is one he has to hunt for with the keyboard up. The emulator test
            // found this before he did: it tapped Save and nothing happened, because Save was below the fold.
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.weight(1f))
                Button(onClick = { onSave(url.trim(), line, chosen, highlight.trim()) }, enabled = canSave) { Text("Save") }
            }
        }
    }
}

private fun preview(url: String, line: String, highlight: String = ""): Bookmark = Bookmark(
    id = "preview",
    url = Links.normalize(url),
    title = Links.provisionalTitle(url),
    line = line,
    highlight = highlight,
    kind = Links.kind(url),
    platform = Links.platform(url),
    capturedAt = "2026-01-01T00:00:00",
)
