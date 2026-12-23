package dev.vaultbookmarks.app.classify

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * The items that did not get a category good enough to trust, and when to try them again.
 *
 * An item is never held back by this file: it is saved, it is searchable, and it carries whatever the
 * rule table guessed. The queue only says "ask again later", so a phone with no key today can still
 * classify the backlog the day a key is saved, or the day the page's text finally arrives.
 *
 * It lives beside the library rather than inside a bookmark so a queue write can never damage the
 * capture path's record of what was saved.
 */
@Serializable
data class Queued(
    val id: String,
    /** How many times a model was asked and could not answer. Drives the backoff. */
    val attempts: Int = 0,
    /** Epoch millis. The item is due again at or after this. */
    val nextAttemptAt: Long = 0L,
    /** Why it is still waiting, for the app to show and for a test to assert. */
    val reason: String? = null,
    /**
     * True once [ClassifyQueue.MAX_ATTEMPTS] was spent. The entry stays so the row is not mistaken for
     * one that was never attempted: a drain re-queues anything absent from the queue.
     */
    val givenUp: Boolean = false,
)

class ClassifyQueue(private val file: File) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val lock = Any()

    fun all(): List<Queued> = read()

    fun entry(id: String): Queued? = read().firstOrNull { it.id == id }

    fun isQueued(id: String): Boolean = read().any { it.id == id }

    /** The entries whose next attempt has come, earliest first. Given-up entries never come due. */
    fun due(now: Long): List<Queued> =
        read().filter { !it.givenUp && it.nextAttemptAt <= now }.sortedBy { it.nextAttemptAt }

    /** When the worker should next wake, or null when nothing is waiting. */
    fun nextWakeAt(): Long? = read().filterNot { it.givenUp }.minOfOrNull { it.nextAttemptAt }

    /** First attempt: 15 minutes from now, so a fresh capture is not retried in a tight loop. */
    fun schedule(id: String, now: Long, reason: String?) = synchronized(lock) {
        persist(read().filterNot { it.id == id } + Queued(id, 0, now + backoffMillis(0), reason))
    }

    /**
     * A later attempt failed or came back weak. The delay grows to a day and stays there, and after
     * [MAX_ATTEMPTS] the item is dropped from the queue: it keeps the category it has, and the app
     * stops spending the user's battery on it.
     */
    fun retryLater(id: String, now: Long, reason: String?) = synchronized(lock) {
        val current = read().firstOrNull { it.id == id }
        val attempts = (current?.attempts ?: 0) + 1
        val rest = read().filterNot { it.id == id }
        // The cap has to leave something behind: an entry that is gone reads as "never attempted", and
        // the next drain would queue the row again with a fresh count and spend the battery again.
        if (attempts > MAX_ATTEMPTS) {
            persist(rest + Queued(id, attempts, Long.MAX_VALUE, reason, givenUp = true))
            return@synchronized
        }
        persist(rest + Queued(id, attempts, now + backoffMillis(attempts), reason))
    }

    fun done(id: String) = synchronized(lock) { persist(read().filterNot { it.id == id }) }

    fun clear() = synchronized(lock) { persist(emptyList()) }

    private fun read(): List<Queued> {
        if (!file.exists()) return emptyList()
        return try {
            json.decodeFromString<List<Queued>>(file.readText())
        } catch (e: Exception) {
            // An unreadable file is kept, not overwritten with an empty list on the next write.
            val aside = File(file.parentFile, file.name + ".corrupt")
            runCatching {
                if (aside.exists()) aside.delete()
                file.renameTo(aside)
            }
            emptyList()
        }
    }

    /** Callers hold [lock] across the read and the write, so two writers cannot lose each other's work. */
    private fun persist(next: List<Queued>) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.encodeToString(next))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }

    companion object {
        const val MAX_ATTEMPTS = 8

        /** 15 min, 1 h, 6 h, then a day: long enough to outlast a tunnel or an empty account. */
        private val DELAYS = longArrayOf(15 * 60_000L, 60 * 60_000L, 6 * 60 * 60_000L, 24 * 60 * 60_000L)

        fun backoffMillis(attempts: Int): Long = DELAYS[minOf(attempts, DELAYS.size - 1)]
    }
}
