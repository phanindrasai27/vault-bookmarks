package dev.vaultbookmarks.app

import android.content.Context
import android.net.Uri
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.data.Prefs
import dev.vaultbookmarks.app.ask.AskEngine
import dev.vaultbookmarks.app.capture.Enricher
import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.data.SecretStore
import dev.vaultbookmarks.app.llm.GroqLlm
import dev.vaultbookmarks.app.llm.Llm
import dev.vaultbookmarks.app.note.NoteBuilder
import dev.vaultbookmarks.app.data.VaultFolder
import dev.vaultbookmarks.app.search.Clip
import dev.vaultbookmarks.app.search.Markdown
import dev.vaultbookmarks.app.sync.Http
import dev.vaultbookmarks.app.sync.VaultSync
import java.io.File

/** One place that owns the app's long-lived objects, so a screen is just a view over them. */
object Graph {

    lateinit var prefs: Prefs
        private set
    lateinit var store: BookmarkStore
        private set
    lateinit var github: SecretStore
        private set
    lateinit var groq: SecretStore
        private set
    /** What did not get a category worth trusting, and when to ask again. */
    lateinit var classifyQueue: ClassifyQueue
        private set
    /** Set only by the instrumented test, which needs the network and the model to be stand-ins. */
    var httpOverride: Http? = null
    var llmOverride: Llm? = null

    fun init(context: Context) {
        if (this::store.isInitialized) return
        prefs = Prefs(context)
        store = BookmarkStore(File(context.filesDir, "bookmarks.json"))
        github = SecretStore(context, "github")
        groq = SecretStore(context, "groq")
        classifyQueue = ClassifyQueue(File(context.filesDir, "classify-queue.json"))
    }

    /** The three tiers over whatever the store holds, with the model read fresh so a new key applies. */
    fun classify(): Classify = Classify(classifyQueue, model = { llm() })

    /**
     * Categorize one saved item right now and write it back. This is what the capture path calls, and
     * it needs nothing configured: no GitHub token, no owner, no repository, no connection. Sync calls
     * the same Classify later for anything the enricher gave more text to.
     */
    suspend fun categorize(
        bookmark: dev.vaultbookmarks.app.data.Bookmark,
        store: BookmarkStore = this.store,
        ladder: Classify = classify(),
    ) {
        // Only the topics go back. The row may have been pushed, failed or undone while the ladder was
        // thinking, and writing the whole stale row back undoes that work.
        store.updateTopics(bookmark.id, ladder.one(bookmark).topics)
    }

    fun vaultSync(): VaultSync {
        val http = httpOverride ?: Http()
        return VaultSync(store, prefs, github, groq, Enricher(http), http, classifyQueue)
    }

    /** Null when no key is saved: the app then says so instead of pretending to answer. */
    fun llm(): Llm? {
        llmOverride?.let { return it }
        val key = groq.load() ?: return null
        return GroqLlm(httpOverride ?: Http(), key, prefs.llmModel, prefs.llmBaseUrl)
    }

    /**
     * Always available: the cited extract needs no key. `llm()` is null without a saved key, and then
     * only Explain is off, which the Ask screen says in one line.
     *
     * One engine for the process, and it takes the model as a supplier rather than a value. The screen
     * asks on every debounced keystroke, so an engine built per call would throw away the retrieval
     * index every time: 5,000 clips cost about 550 ms to index, which is a visible stall per keystroke
     * and exactly the thing the index cache exists to prevent. A supplier also means a key added in
     * Settings works without the engine being rebuilt.
     */
    private val engine by lazy { AskEngine({ llm() }) { clips() } }

    fun askEngine(): AskEngine = engine

    /** His vault, read through the folder he picked. Empty until he picks one. */
    private var vaultNotes: List<Markdown.Note> = emptyList()

    /** Vault path to the document URI that opens it, so a citation can open his own file. */
    private var vaultUris: Map<String, String> = emptyMap()

    var vaultState: String = "No vault folder picked yet"
        private set

    fun vaultUri(path: String): String? = vaultUris[path]

    /**
     * Reads the picked folder again. Called when he picks it, and when the app starts.
     *
     * A lost permission and an empty folder are different problems with different fixes, so they are
     * caught apart. One `runCatching` here used to turn a revoked grant after a reboot or a restore
     * into "that folder gave no markdown", which sends him looking for a missing folder instead of a
     * permission he has to grant again.
     */
    fun refreshVault(context: Context) {
        val tree = prefs.vaultTree?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (tree == null) {
            vaultNotes = emptyList()
            vaultUris = emptyMap()
            vaultState = "No vault folder picked yet"
            return
        }
        val read = try {
            VaultFolder.read(context, tree)
        } catch (e: SecurityException) {
            vaultNotes = emptyList()
            vaultUris = emptyMap()
            vaultState = "The app lost permission to that folder, so it cannot read your notes. " +
                "Pick the folder again in Settings."
            return
        } catch (e: Exception) {
            vaultNotes = emptyList()
            vaultUris = emptyMap()
            vaultState = "That folder could not be read: " + (e.message ?: e.javaClass.simpleName)
            return
        }
        vaultNotes = read.notes
        vaultUris = read.uris
        vaultState = when {
            read.notes.isEmpty() -> "That folder gave no markdown the app could read"
            read.capped -> "${read.notes.size} notes read, then the app stopped at its limit of " +
                "${VaultFolder.MAX_FILES}. Part of your vault is not searchable."
            else -> "${read.notes.size} notes from his vault"
        }
    }

    /**
     * What a question is allowed to see: his saved clips and his vault, both only where there is text.
     *
     * The list is rebuilt only when the clips or the vault actually change. Identity is enough because
     * the store publishes a new list on every change and the vault list is replaced on every read, so
     * a keystroke costs two reference comparisons instead of rebuilding thousands of clips.
     */
    private var clipCache: List<Clip>? = null
    private var clipMarks: Pair<Any, Any>? = null

    fun clips(): List<Clip> {
        val saved = store.all()
        val cached = clipCache
        val marks = clipMarks
        if (cached != null && marks != null && marks.first === saved && marks.second === vaultNotes) return cached
        val built = bookmarks(saved) + vaultClips()
        clipCache = built
        clipMarks = saved to vaultNotes
        return built
    }

    private fun vaultClips(): List<Clip> {
        // Two notes called "Rust.md" in different folders are common in a vault, and a citation that
        // names only the file name opens whichever one happens to resolve. When a name is not unique
        // the path is used, which is unique by construction.
        val counts = vaultNotes.groupingBy { it.name }.eachCount()
        return vaultNotes.map { note ->
            val label = if ((counts[note.name] ?: 0) > 1) note.path else note.name + ".md"
            Clip(
                id = AskEngine.VAULT_PREFIX + note.path,
                noteName = label,
                title = note.title,
                line = "",
                topics = emptyList(),
                text = note.text,
            )
        }
    }

    private fun bookmarks(saved: List<dev.vaultbookmarks.app.data.Bookmark>): List<Clip> = saved
        .filter { !it.text.isNullOrBlank() }
        .map { bookmark ->
            Clip(
                id = bookmark.id,
                noteName = bookmark.fileName?.substringAfterLast('/') ?: (NoteBuilder.displayTitle(bookmark) + ".md"),
                title = bookmark.title,
                line = bookmark.line,
                highlight = bookmark.highlight,
                topics = bookmark.topics,
                text = bookmark.text.orEmpty(),
            )
        }
}
