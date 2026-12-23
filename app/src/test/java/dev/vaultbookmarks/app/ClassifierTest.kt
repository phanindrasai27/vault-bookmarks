package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Tagger
import dev.vaultbookmarks.app.classify.Classify
import dev.vaultbookmarks.app.classify.ClassifyQueue
import dev.vaultbookmarks.app.classify.Classifier
import dev.vaultbookmarks.app.classify.ModelClassifier
import dev.vaultbookmarks.app.classify.Source
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.llm.Llm
import dev.vaultbookmarks.app.llm.Topics
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The tier boundaries, proved without a network: no key and no connection, a dead model, a model that
 * arrives later, and a queue that survives all of it.
 */
class ClassifierTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun queue(): ClassifyQueue = ClassifyQueue(File(tmp.newFolder(), "classify-queue.json"))

    /** A model that is not there: every call fails, the way a phone in a tunnel behaves. */
    private class DeadModel : Llm {
        override val label: String = "dead"
        override suspend fun stream(prompt: String, onDelta: (String) -> Unit): String =
            throw IllegalStateException("offline")
        override suspend fun complete(prompt: String, maxTokens: Int): String =
            throw IllegalStateException("offline")
    }

    private class FixedModel(private val reply: String) : Llm {
        override val label: String = "fixed"
        var asked: String? = null
        override suspend fun stream(prompt: String, onDelta: (String) -> Unit): String = reply
        override suspend fun complete(prompt: String, maxTokens: Int): String {
            asked = prompt
            return reply
        }
    }

    private fun bookmark(
        url: String,
        title: String = "",
        line: String = "",
        text: String? = null,
        id: String = "b1",
        manual: Boolean = false,
        topics: List<String> = emptyList(),
    ) = Bookmark(
        id = id,
        url = url,
        title = title,
        line = line,
        text = text,
        topics = topics,
        topicsManual = manual,
        capturedAt = "2026-12-23T10:00:00",
    )

    @Test
    fun withNoKeyAndNoConnectionTheLinkAloneStillGetsACategory() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { null }).one(bookmark("https://github.com/phanindrasai27/vault-bookmarks"))
        assertEquals("software", saved.topics.first())
        assertTrue(queue.all().isEmpty())
    }

    @Test
    fun thePathAndTitleAreEnoughForAPlainHost() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { null }).one(
            bookmark("https://example.com/blog/stoicism-and-the-art-of-not-caring", title = "Stoicism and the art of not caring")
        )
        assertEquals("philosophy", saved.topics.first())
        assertTrue(queue.all().isEmpty())
    }

    @Test
    fun aBareLinkWithNothingToGoOnIsQueuedNotDropped() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { null }).one(bookmark("https://example.com/xyz"))
        assertTrue(saved.topics.isEmpty())
        val entry = queue.entry(saved.id)
        assertNotNull(entry)
        assertTrue(entry!!.nextAttemptAt > 0L)
        assertNotNull(entry.reason)
    }

    @Test
    fun aWeakGuessIsKeptForSearchAndQueuedForLater() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { null }).one(
            bookmark("https://example.com/xyz", text = "Some paragraphs that mention python once and nothing else.")
        )
        assertEquals(listOf("python"), saved.topics)
        assertNotNull(queue.entry(saved.id))
    }

    @Test
    fun aQueuedItemIsRetriedAndClassifiedOnceAModelIsAvailable() = runBlocking {
        val queue = queue()
        var now = 1_000_000L
        val first = Classify(queue, model = { null }, now = { now }).one(bookmark("https://example.com/xyz"))
        assertTrue(first.topics.isEmpty())
        val due = queue.entry(first.id)!!.nextAttemptAt

        // Nothing has changed yet: the item is not due, so the worker leaves it alone.
        now = due - 1
        val early = Classify(queue, model = { FixedModel("philosophy") }, now = { now }).drain(listOf(first))
        assertTrue(early.isEmpty())
        assertNotNull(queue.entry(first.id))

        // A key is saved and the retry comes due.
        val model = FixedModel("philosophy, books")
        now = due
        val later = Classify(queue, model = { model }, now = { now }).drain(listOf(first))
        assertEquals(1, later.size)
        assertEquals(listOf("philosophy", "books"), later.first().topics)
        assertNull(queue.entry(first.id))
        assertTrue(model.asked!!.contains("Link: https://example.com/xyz"))
    }

    @Test
    fun aQueuedItemIsClassifiedOfflineOnceTheTextArrives() = runBlocking {
        val queue = queue()
        var now = 5_000L
        val first = Classify(queue, model = { null }, now = { now }).one(bookmark("https://example.com/xyz"))
        assertNotNull(queue.entry(first.id))

        // The enricher filled the text in the meantime, so the rule table can now answer on its own.
        val filled = first.copy(title = "Rust ownership and the borrow checker", text = "The borrow checker is strict about ownership.")
        now = queue.entry(first.id)!!.nextAttemptAt
        val done = Classify(queue, model = { null }, now = { now }).drain(listOf(filled))
        assertEquals("rust", done.first().topics.first())
        assertNull(queue.entry(first.id))
    }

    @Test
    fun aDeadModelFallsBackToTheRuleTableInsteadOfLosingTheCapture() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { DeadModel() }).one(bookmark("https://doc.rust-lang.org/book/", title = "Rust ownership"))
        assertEquals("rust", saved.topics.first())
        assertTrue(queue.all().isEmpty())
    }

    @Test
    fun aModelThatAnswersWithNothingUsefulFallsBackToo() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { FixedModel("none") }).one(bookmark("https://goodreads.com/book/show/1", title = "A book"))
        assertEquals("books", saved.topics.first())
    }

    @Test
    fun hisOwnTagsAreNeverOverwritten() = runBlocking {
        val queue = queue()
        val saved = Classify(queue, model = { FixedModel("philosophy") }).one(
            bookmark("https://github.com/x", manual = true, topics = listOf("career"))
        )
        assertEquals(listOf("career"), saved.topics)
        assertTrue(queue.all().isEmpty())
    }

    @Test
    fun theQueueBacksOffAndThenStopsSpendingBattery() {
        val queue = queue()
        var now = 0L
        queue.schedule("b1", now, "weak")
        assertEquals(ClassifyQueue.backoffMillis(0), queue.entry("b1")!!.nextAttemptAt - now)

        val seen = mutableListOf<Long>()
        for (attempt in 1..(ClassifyQueue.MAX_ATTEMPTS + 1)) {
            now += 1_000_000L
            queue.retryLater("b1", now, "still weak")
            queue.entry("b1")?.takeIf { !it.givenUp }?.let { seen.add(it.nextAttemptAt - now) }
        }
        assertEquals(ClassifyQueue.MAX_ATTEMPTS, seen.size)
        assertEquals(ClassifyQueue.backoffMillis(1), seen.first())
        assertEquals(ClassifyQueue.backoffMillis(ClassifyQueue.MAX_ATTEMPTS), seen.last())
        assertTrue(seen.last() > seen.first())
        // Past the cap the app stops asking: the item keeps its guess and stops costing battery. The
        // entry stays behind as a marker, because an absent entry reads as "never attempted" and the
        // next drain would queue the row again with a fresh count.
        val spent = queue.entry("b1")
        assertTrue(spent!!.givenUp)
        assertTrue(queue.due(now + 100_000_000L).none { it.id == "b1" })
    }

    @Test
    fun theOfflineTierNeverClaimsMoreThanTheRulesSupport() {
        val verdict = Classifier.offline(bookmark("https://example.com/xyz"))
        assertEquals(Source.OFFLINE, verdict.source)
        assertTrue(verdict.topics.isEmpty())
        assertEquals(0.0, verdict.confidence, 0.0001)
    }

    @Test
    fun theModelOnlyEverSeesAnExcerpt() {
        val long = "word ".repeat(2000)
        val prompt = ModelClassifier(FixedModel("ai")).prompt(bookmark("https://example.com/a", title = "A", text = long))
        val textLine = prompt.lines().first { it.startsWith("Text: ") }
        assertEquals(ModelClassifier.EXCERPT_CHARS, textLine.removePrefix("Text: ").length)
    }

    @Test
    fun everyWordTheRulesProduceIsAWordHisVaultAlreadyUses() {
        for (word in Tagger.vocabulary) {
            assertTrue("$word is not in the vault vocabulary", Topics.VOCABULARY.contains(word))
        }
    }

    @Test
    fun aModelReplyOutsideTheListIsIgnored() {
        assertEquals(listOf("rust"), Topics.parse("rust, made-up, also-made-up"))
        assertFalse(Topics.parse("made-up").isNotEmpty())
    }
}
