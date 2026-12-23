package dev.vaultbookmarks.app.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.classify.ClassifyWork
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.Prefs
import dev.vaultbookmarks.app.sync.GitHubApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(onSync: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var vault by remember { mutableStateOf(Graph.vaultState) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            // Read only, and remembered across launches. His notes are his; the app never writes here.
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Graph.prefs.vaultTree = uri.toString()
            Graph.refreshVault(context)
            vault = Graph.vaultState
        }
    }
    var token by rememberSaveable { mutableStateOf("") }
    var owner by rememberSaveable { mutableStateOf(Graph.prefs.owner) }
    var repo by rememberSaveable { mutableStateOf(Graph.prefs.repo) }
    var groqKey by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf(Graph.prefs.llmModel) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var hasToken by remember { mutableStateOf(Graph.github.has()) }
    var hasGroq by remember { mutableStateOf(Graph.groq.has()) }
    val items by Graph.store.items.collectAsState()
    val waiting = items.count { it.state != Bookmark.STATE_PUSHED }
    val inVault = items.count { it.state == Bookmark.STATE_PUSHED }
    val withText = items.count { !it.text.isNullOrBlank() }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(18.dp))
        Text("Your vault", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "Pick the folder that holds your notes. The app reads the markdown and answers from it, " +
                "with no account and no upload. It never writes to your vault.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { picker.launch(null) }) { Text("Pick a folder") }
        Spacer(Modifier.height(4.dp))
        Text(vault, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(18.dp))
        Text("GitHub", style = MaterialTheme.typography.titleSmall)
        Text(
            if (owner.isBlank() || repo.isBlank()) "Set a GitHub repository to turn on optional sync."
            else "Notes are written to $owner/$repo, in Sources/clippings, one commit per sync.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = token,
            onValueChange = { token = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(if (hasToken) "Replace the saved token" else "Paste the token") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(8.dp))
        Row {
            Button(
                onClick = {
                    if (token.isNotBlank()) {
                        Graph.github.save(token)
                        token = ""
                        hasToken = true
                        status = "GitHub token saved"
                    }
                },
                enabled = token.isNotBlank(),
            ) { Text("Save token") }
            Spacer(Modifier.padding(4.dp))
            OutlinedButton(
                onClick = {
                    Graph.github.clear()
                    hasToken = false
                    status = "GitHub token removed"
                },
            ) { Text("Remove") }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = owner,
            onValueChange = { owner = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Owner") },
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = repo,
            onValueChange = { repo = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repository") },
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        Row {
            Button(
                onClick = {
                    Graph.prefs.owner = owner
                    Graph.prefs.repo = repo
                    status = "Repository saved"
                },
            ) { Text("Save repository") }
            Spacer(Modifier.padding(4.dp))
            OutlinedButton(
                enabled = owner.isNotBlank() && repo.isNotBlank(),
                onClick = {
                    scope.launch {
                        status = "Checking the token against GitHub…"
                        status = withContext(Dispatchers.IO) {
                            runCatching {
                                GitHubApi(Graph.github.load().orEmpty(), Graph.prefs.owner, Graph.prefs.repo).check()
                            }.getOrElse { it.message ?: "Could not reach GitHub" }
                        }
                    }
                },
            ) { Text("Test connection") }
        }

        Spacer(Modifier.height(18.dp))
        HorizontalDivider()
        Spacer(Modifier.height(18.dp))

        Text("Answers", style = MaterialTheme.typography.titleSmall)
        Text(
            "Questions are answered from your own clips only, and every sentence is checked against the " +
                "passage it cites. Groq's free tier does the writing; retrieval runs on the phone.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = groqKey,
            onValueChange = { groqKey = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(if (hasGroq) "Replace the saved Groq key" else "Paste a Groq API key") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(8.dp))
        Row {
            Button(
                onClick = {
                    if (groqKey.isNotBlank()) {
                        Graph.groq.save(groqKey)
                        groqKey = ""
                        hasGroq = true
                        status = "Groq key saved"
                        // A key makes every queued item answerable now, so ask now rather than leaving
                        // them until each one's next scheduled attempt.
                        ClassifyWork.enqueue(context)
                    }
                },
                enabled = groqKey.isNotBlank(),
            ) { Text("Save key") }
            Spacer(Modifier.padding(4.dp))
            OutlinedButton(
                onClick = {
                    Graph.groq.clear()
                    hasGroq = false
                    status = "Groq key removed"
                },
            ) { Text("Remove") }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "With a key saved, the title, the link, your line if you wrote one, and up to 1,200 " +
                "characters of the page's text go to api.groq.com to pick tags. Nothing else leaves the phone.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Model") },
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                Graph.prefs.llmModel = model
                Graph.prefs.llmBaseUrl = Prefs.DEFAULT_BASE_URL
                model = Graph.prefs.llmModel
                status = "Model saved: ${Graph.prefs.llmModel}"
            },
        ) { Text("Save model") }

        Spacer(Modifier.height(18.dp))
        HorizontalDivider()
        Spacer(Modifier.height(18.dp))

        Text("State", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text("$waiting waiting · $inVault in the vault · $withText with text", style = MaterialTheme.typography.bodyMedium)
        Graph.prefs.lastSync?.let { last ->
            Text(
                "Last sync $last: ${Graph.prefs.lastSyncMessage.orEmpty()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onSync) { Text("Sync now") }

        status?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
