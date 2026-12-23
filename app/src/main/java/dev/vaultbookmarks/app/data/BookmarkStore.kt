package dev.vaultbookmarks.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * The library on disk: one JSON file, written atomically. Small enough to keep in memory, and the
 * write happens before the capture sheet closes, so nothing is lost when the app dies.
 *
 * Every write here is synchronous on purpose. The save path is the one place the app cannot afford to
 * depend on a coroutine being scheduled: a capture that is typed and then silently dropped because a
 * scope was cancelled is the worst failure this app has. The file is a few kilobytes and the write
 * already happens on the thread that drew the frame.
 */
class BookmarkStore(private val file: File) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val lock = Any()
    private val _items = MutableStateFlow(read())
    val items: StateFlow<List<Bookmark>> = _items

    fun all(): List<Bookmark> = _items.value

    fun pending(): List<Bookmark> = _items.value.filter { it.state != Bookmark.STATE_PUSHED }

    fun upsert(bookmark: Bookmark) = synchronized(lock) {
        val next = _items.value.toMutableList()
        val at = next.indexOfFirst { it.id == bookmark.id }
        if (at >= 0) next[at] = bookmark else next.add(0, bookmark)
        write(next)
    }

    fun remove(id: String) = synchronized(lock) {
        write(_items.value.filterNot { it.id == id })
    }

    fun markPushed(id: String, commitSha: String, fileName: String) = synchronized(lock) {
        write(_items.value.map {
            if (it.id == id) it.copy(
                state = Bookmark.STATE_PUSHED,
                commitSha = commitSha,
                fileName = fileName,
                error = null,
                // A note written from a capture already carries that capture's highlight.
                highlightSynced = it.highlightSynced || it.highlight.isNotBlank(),
            ) else it
        })
    }

    /**
     * Set one row's topics and nothing else. The classifier works from the row as it was when the save
     * happened, and the row may have moved on since: a sync can have pushed it, or he can have undone
     * it. Writing the whole classified row back would flip a pushed row to pending and clear its file
     * name and commit, which makes the next sync write a second note for the same link, and it would
     * bring back a row he deleted. So only the topics are copied, onto whatever the row says now, and a
     * row that is gone stays gone.
     */
    fun updateTopics(id: String, topics: List<String>) = synchronized(lock) {
        val current = _items.value.firstOrNull { it.id == id } ?: return@synchronized
        // His own tags win. The classifier works from a snapshot taken at save time, and he can have
        // typed tags for this link in the sheet while a model call for an earlier save was in flight.
        if (current.topicsManual) return@synchronized
        write(_items.value.map { if (it.id == id) it.copy(topics = topics) else it })
    }

    fun markFailed(id: String, message: String) = synchronized(lock) {
        write(_items.value.map {
            if (it.id == id) it.copy(state = Bookmark.STATE_FAILED, error = message) else it
        })
    }

    fun requeue(id: String) = synchronized(lock) {
        write(_items.value.map {
            if (it.id == id) it.copy(state = Bookmark.STATE_PENDING, error = null) else it
        })
    }

    private fun write(next: List<Bookmark>) {
        _items.value = next.sortedByDescending { it.capturedAt }
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.encodeToString(_items.value))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }

    private fun read(): List<Bookmark> {
        if (!file.exists()) return emptyList()
        return try {
            json.decodeFromString<List<Bookmark>>(file.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }
}
