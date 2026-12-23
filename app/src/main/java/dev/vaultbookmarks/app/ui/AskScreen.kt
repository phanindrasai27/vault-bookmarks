package dev.vaultbookmarks.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.ask.AskEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The question surface, in two phases. The cited extract appears the moment he asks, from the
 * retrieval order alone; the model's prose then streams in under it and is checked against the same
 * passages. Nothing on this screen waits for a model to show him something from his own clips.
 */
@Composable
fun AskScreen(onOpenNote: (AskEngine.Citation) -> Unit) {
    val scope = rememberCoroutineScope()
    var question by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var extract by remember { mutableStateOf<AskEngine.Extract?>(null) }
    var result by remember { mutableStateOf<AskEngine.Result?>(null) }
    // Bumped for every question. A reply that arrives for an older question is dropped instead of
    // landing under the new one, which is how an answer to a question he no longer asked appears.
    var askToken by remember { mutableStateOf(0) }
    val draftState = remember { MutableStateFlow("") }
    val draft by draftState.collectAsState()
    val items by Graph.store.items.collectAsState()
    val withText = items.count { !it.text.isNullOrBlank() }

    // The card under the search bar is the first paint: built from the index alone, so it appears as
    // he types and never waits for a model. Typing is debounced so a large vault is not re-indexed on
    // every keystroke.
    LaunchedEffect(question) {
        val asked = question.trim()
        // A new question invalidates what was on screen. The card and the prose below it were an answer
        // to a different question, and leaving them there while he types the next one reads as an answer
        // to the new one.
        result = null
        draftState.value = ""
        askToken += 1
        if (asked.length < 3) {
            extract = null
            return@LaunchedEffect
        }
        delay(140)
        extract = Graph.askEngine().preview(asked)
    }

    val page = rememberScrollState()

    // The checked answer is built below the extract card, which is already tall, so on a phone it
    // lands past the bottom of the screen: he asks a question, the extract appears, and the answer he
    // asked for is out of sight with nothing saying so. Bring it into view when it arrives.
    LaunchedEffect(result) {
        if (result !is AskEngine.Result.Answered) return@LaunchedEffect
        // The page is usually already scrollable before the answer arrives, so waiting for a positive
        // maxValue waits for nothing: the answer's card is what changes the height, and the scroll has to
        // happen after that change, not before it.
        val height = page.maxValue
        snapshotFlow { page.maxValue }.first { it != height }
        page.animateScrollTo(page.maxValue)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(page)
            .padding(16.dp),
    ) {
        Text("Ask your clips", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            if (items.isEmpty()) "Nothing saved yet. Share a link and it lands here, with its text."
            else "$withText of ${items.size} clips carry text. An answer comes only from those, and every " +
                "sentence is checked against the passage it cites.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("What do my clips say about…") },
            minLines = 2,
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                if (question.isBlank()) return@Button
                val asked = question
                val token = askToken + 1
                askToken = token
                val engine = Graph.askEngine()
                result = null
                draftState.value = ""
                // Phase 1 is already on screen from typing; recompute so the button is never stale.
                val first = engine.preview(asked)
                extract = first
                if (first is AskEngine.Extract.Shown) {
                    busy = true
                    scope.launch {
                        val outcome = engine.ask(asked) { delta ->
                            if (askToken == token) draftState.value = draftState.value + delta
                        }
                        if (askToken == token) {
                            result = outcome
                            // The checked card supersedes the streaming draft. Leaving the draft on screen
                            // showed the same sentence twice, once unchecked, which reads as a bug on the
                            // one screen where the app is claiming its sentences are checked.
                            if (outcome is AskEngine.Result.Answered) draftState.value = ""
                            busy = false
                        }
                    }
                }
            },
            enabled = !busy && question.isNotBlank(),
        ) { Text(if (busy) "Explain is writing…" else "Ask it") }

        Text(
            "The extract needs nothing but your clips. Explain runs on a key you add in Settings; " +
                "the app never runs a model on the phone.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )

        when (val phase = extract) {
            is AskEngine.Extract.Shown -> {
                Spacer(Modifier.height(16.dp))
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        // Never the word "answer": this card is passages from his notes, and the only
                        // thing allowed to call itself an answer is the model's checked prose below.
                        Text(
                            "From your clips",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(phase.text, style = MaterialTheme.typography.bodyMedium)
                        // Always shown, and never conditional. It used to be keyed to a coverage score,
                        // and the score does not separate a question phrased in the page's words from one
                        // phrased in his: measured over the passages shown, forty elliptical questions
                        // score 0.33 to 1.00 and so do the ordinary ones, with 12 of the 38 that were
                        // scored clearing the "confident" bar (two were refused by the 1.2 BM25 floor
                        // before coverage was computed). A caveat that disappears on exactly the questions
                        // it is for is worse than no caveat, so the card says the same thing every time.
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "These are the passages your question matched. They are where to look, not an " +
                                "answer: this app does not decide whether a passage answers you. A question " +
                                "phrased in your own words is the case it handles worst.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        for (citation in phase.citations) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onOpenNote(citation) }) {
                                    Text("[${citation.number}] ${citation.noteName}")
                                }
                            }
                        }
                    }
                }
            }

            is AskEngine.Extract.Refused -> {
                Spacer(Modifier.height(16.dp))
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Not in your clips", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(phase.reason, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Said before any model was called.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            null -> Unit
        }

        if (busy || draft.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        if (draft.isBlank()) "Explain is reading the passages above…" else "Explain, then checked",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(draft, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        when (val outcome = result) {
            is AskEngine.Result.Answered -> {
                Spacer(Modifier.height(16.dp))
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Explain, checked", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(outcome.answer.text, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        Text("Checked against", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        for (citation in outcome.answer.citations) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onOpenNote(citation) }) {
                                    Text("[${citation.number}] ${citation.noteName}")
                                }
                            }
                            Text(
                                citation.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (outcome.answer.dropped > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "${outcome.answer.dropped} sentence(s) could not be checked against your clips and were dropped.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            is AskEngine.Result.Refused -> {
                Spacer(Modifier.height(16.dp))
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Not in your clips", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text(outcome.reason, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            is AskEngine.Result.Failed -> {
                Spacer(Modifier.height(16.dp))
                Text(outcome.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }

            null -> Unit
        }
    }
}
