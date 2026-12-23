package dev.vaultbookmarks.app.sync

import dev.vaultbookmarks.app.capture.Enricher
import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.capture.Links
import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.data.Prefs
import dev.vaultbookmarks.app.data.SecretStore
import dev.vaultbookmarks.app.llm.GroqLlm
import dev.vaultbookmarks.app.llm.Llm
import dev.vaultbookmarks.app.note.NoteBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * One sync, in this order: fill in any missing text (the older clips, and anything whose fetch failed),
 * read each waiting clip and name its topics, then write every waiting note in a single commit.
 */
class VaultSync(
    private val store: BookmarkStore,
    private val prefs: Prefs,
    private val github: SecretStore,
    private val groq: SecretStore,
    private val enricher: Enricher = Enricher(),
    private val http: Http = Http(),
    private val queue: ClassifyQueue,
) {

    data class Outcome(val pushed: Int, val failed: Int, val message: String)

    suspend fun sync(): Outcome = withContext(Dispatchers.IO) {
        val token = github.load() ?: return@withContext Outcome(0, 0, "No GitHub token saved yet")
        if (prefs.owner.isBlank() || prefs.repo.isBlank()) {
            return@withContext Outcome(0, 0, "Set your GitHub owner and repository in Settings first")
        }
        fillMissingText()
        val pending = store.pending()

        val classifier = Classify(queue, model = { model() })
        val enriched = pending.map { bookmark ->
            val done = enricher.enrich(bookmark)
            // Tags he set are his; everything else goes through the three tiers, now that the text is in hand.
            classifier.one(done)
        }
        // Topics only, onto the row as it is now: a sync that finishes while the classifier thinks
        // must not undo a push, and a drain must not undo a sync.
        for (bookmark in enriched) store.updateTopics(bookmark.id, bookmark.topics)

        // Only a capture with a link can be a duplicate. Links.canonicalKey("") is the empty string, so
        // leaving blank links in here made every text-only capture share one key: the first note pushed
        // claimed it, and each later one was marked pushed with that note's filename and never written.
        val pushedKeys = pushedKeys(store.all())
        val duplicates = enriched.filter { it.url.isNotBlank() && pushedKeys.containsKey(Links.canonicalKey(it.url)) }
        for (duplicate in duplicates) {
            val existing = pushedKeys.getValue(Links.canonicalKey(duplicate.url))
            store.markPushed(duplicate.id, existing.commitSha ?: "", existing.fileName ?: "")
        }
        val queue = enriched.filter { it.url.isBlank() || !pushedKeys.containsKey(Links.canonicalKey(it.url)) }

        val api = GitHubApi(token, prefs.owner, prefs.repo, http)
        // A highlight that arrived for a note already in the vault is written into that note, on its own,
        // before any new note is created. It is the one thing this app ever edits in a note of his.
        val updated = writeHighlights(api)
        if (queue.isEmpty()) {
            return@withContext Outcome(
                0,
                0,
                when {
                    updated > 0 -> "Added his highlight to $updated note${if (updated == 1) "" else "s"}"
                    pending.isEmpty() -> "Nothing waiting"
                    else -> "Already in the vault"
                },
            )
        }

        var attempt = 0
        while (true) {
            try {
                val head = api.head()
                val taken = api.listNames(NoteBuilder.FOLDER).map { "$FOLDER_LOWER/$it" }.toMutableSet()
                val entries = mutableListOf<GitHubApi.Entry>()
                val planned = mutableMapOf<String, String>()
                for (bookmark in queue) {
                    val path = NoteBuilder.fileName(bookmark, taken)
                    taken.add(path.lowercase())
                    val note = NoteBuilder.note(bookmark, created = bookmark.capturedAt.take(10))
                    entries.add(GitHubApi.Entry(path, api.blob(note)))
                    planned[bookmark.id] = path
                }
                val treeSha = api.tree(head.treeSha, entries)
                val commitSha = api.commit(NoteBuilder.commitMessage(queue), treeSha, listOf(head.commitSha))
                api.updateRef(commitSha)
                for (bookmark in queue) store.markPushed(bookmark.id, commitSha, planned[bookmark.id].orEmpty())
                val where = "${prefs.owner}/${prefs.repo}"
                return@withContext Outcome(
                    queue.size,
                    0,
                    "Pushed ${queue.size} note${if (queue.size == 1) "" else "s"} to $where at ${commitSha.take(7)}",
                )
            } catch (e: HttpException) {
                if (e.code == 422 && attempt == 0) {
                    // main moved between reading the head and writing the ref: read it again and retry once
                    attempt += 1
                    continue
                }
                for (bookmark in queue) store.markFailed(bookmark.id, e.message ?: "GitHub returned ${e.code}")
                return@withContext Outcome(0, queue.size, e.message ?: "GitHub returned ${e.code}")
            } catch (e: Exception) {
                val message = e.message ?: "Could not reach GitHub"
                for (bookmark in queue) store.markFailed(bookmark.id, message)
                return@withContext Outcome(0, queue.size, message)
            }
        }
        return@withContext Outcome(0, queue.size, "Could not push")
    }

    /**
     * Notes that are already in the vault and have a highlight they have not carried yet. Each one is
     * read, the quote is inserted only if it is not already there, and the note is written back with
     * the sha it came with. A failure leaves the clip pushed and waiting, never failed, because a note
     * that is in the vault must never be re-created as a second one.
     */
    private suspend fun writeHighlights(api: GitHubApi): Int {
        var written = 0
        val waiting = store.all().filter {
            it.state == Bookmark.STATE_PUSHED && !it.highlightSynced &&
                it.highlight.isNotBlank() && !it.fileName.isNullOrBlank()
        }
        for (bookmark in waiting) {
            val path = bookmark.fileName ?: continue
            try {
                val file = api.file(path) ?: continue
                val next = NoteBuilder.withHighlight(file.text, bookmark.highlight)
                if (next != null) {
                    api.put(path, next, NoteBuilder.highlightMessage(path), file.sha)
                    written += 1
                }
                store.markHighlightSynced(bookmark.id, bookmark.highlight)
            } catch (e: Exception) {
                store.setError(bookmark.id, e.message ?: "Could not add the highlight to $path")
            }
        }
        return written
    }

    /**
     * Every clip keeps its text, because that is what a question is answered from. Clips saved before
     * the text was kept, and clips whose page failed to load, get another try here. Instagram has no
     * text to fetch, by Meta's design, and is left alone.
     */
    private suspend fun fillMissingText() {
        val missing = store.all().filter { it.text.isNullOrBlank() && it.platform != "instagram" }
        for (bookmark in missing) {
            val done = enricher.enrich(bookmark.copy(enriched = false))
            if (!done.text.isNullOrBlank() || done.fetchError == null) store.applyEnrichment(bookmark.id, done)
        }
    }

    private fun model(): Llm? = groq.load()?.let { key ->
        GroqLlm(http, key, prefs.llmModel, prefs.llmBaseUrl)
    }

    fun stampNow(): String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))

    companion object {
        private const val FOLDER_LOWER = "sources/clippings"

        /**
         * The notes already in the vault, by canonical link. A capture with no link has no key:
         * `Links.canonicalKey("")` is the empty string, so keeping blank links in this map made every
         * text-only capture look like a duplicate of the first one pushed, and the rest were marked
         * pushed with its filename and never written. Two text-only captures are never duplicates.
         */
        fun pushedKeys(all: List<Bookmark>): Map<String, Bookmark> = all
            .filter { it.state == Bookmark.STATE_PUSHED && it.url.isNotBlank() }
            .associateBy { Links.canonicalKey(it.url) }
    }
}
