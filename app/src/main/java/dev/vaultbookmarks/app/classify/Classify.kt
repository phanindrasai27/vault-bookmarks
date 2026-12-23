package dev.vaultbookmarks.app.classify

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.data.BookmarkStore
import dev.vaultbookmarks.app.llm.Llm

/**
 * The three tiers in one place, in the order they are tried.
 *
 * 1. The rule table, always. No key, no network, no clock.
 * 2. The model, only when a key is saved. Its answer wins when it gives one.
 * 3. The queue, when neither produced something worth trusting. The item keeps its best guess and is
 *    asked about again later; it is saved and searchable the whole time.
 *
 * Everything here takes its model and its clock as suppliers, so the whole ladder runs in a unit test
 * with no Android, no network and no waiting.
 */
class Classify(
    private val queue: ClassifyQueue,
    private val model: () -> Llm? = { null },
    private val now: () -> Long = { System.currentTimeMillis() },
) {

    /** One item, through the tiers. Returns the bookmark to store; the queue is updated as a side effect. */
    suspend fun one(bookmark: Bookmark): Bookmark {
        // His own tags are his. The app never overrules them.
        if (bookmark.topicsManual) return bookmark

        val offline = Classifier.offline(bookmark)
        val llm = model()
        if (llm != null) {
            val fromModel = ModelClassifier(llm).classify(bookmark)
            if (fromModel != null) {
                queue.done(bookmark.id)
                return bookmark.copy(topics = fromModel.topics)
            }
        }

        val trusted = offline.confidence >= Classifier.CONFIDENCE_FLOOR && offline.topics.isNotEmpty()
        if (trusted) {
            queue.done(bookmark.id)
            return bookmark.copy(topics = offline.topics)
        }

        // Not good enough to trust, but better than nothing: keep the guess, and queue the item.
        if (queue.isQueued(bookmark.id)) {
            queue.retryLater(bookmark.id, now(), offline.because)
        } else {
            queue.schedule(bookmark.id, now(), offline.because)
        }
        return if (offline.topics.isEmpty()) bookmark else bookmark.copy(topics = offline.topics)
    }

    /**
     * Write a drain's results back. Topics only, onto the row as it is now: the drain took its snapshot
     * before the model calls, and a sync that pushed a row meanwhile must not be reverted to pending, and
     * a row he undid must not come back.
     */
    fun writeBack(store: BookmarkStore, classified: List<Bookmark>) {
        for (bookmark in classified) store.updateTopics(bookmark.id, bookmark.topics)
    }

    /**
     * Everything worth a pass right now: the queue entries that are due, and any saved item that has
     * no category and no entry at all (captured before this ran, or the app died mid-capture).
     */
    suspend fun drain(all: List<Bookmark>): List<Bookmark> {
        val byId = all.associateBy { it.id }
        val due = queue.due(now()).mapNotNull { byId[it.id] }
        val never = all.filter { it.topics.isEmpty() && !it.topicsManual && !queue.isQueued(it.id) }
        return (due + never).distinctBy { it.id }.map { one(it) }
    }
}
