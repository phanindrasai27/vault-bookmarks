package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.search.CategorizationQueue
import dev.vaultbookmarks.app.search.LibraryIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LibraryIndexTest {

    private val today = LocalDate.of(2026, 12, 23)

    private fun item(
        id: String,
        url: String = "https://example.com/$id",
        title: String = "Title $id",
        line: String = "",
        highlight: String = "",
        topics: List<String> = emptyList(),
        text: String? = null,
        capturedAt: String = "2026-12-22T10:00:00",
        state: String = Bookmark.STATE_PENDING,
    ) = Bookmark(
        id = id,
        url = url,
        title = title,
        line = line,
        highlight = highlight,
        topics = topics,
        text = text,
        capturedAt = capturedAt,
        state = state,
    )

    @Test
    fun `an item with no category is found by a word from its body on the day it was saved`() {
        val saved = item("a", title = "Untitled", text = "The borrow checker rejects that program.")
        val found = LibraryIndex(listOf(saved)).search("checker", today = today)
        assertEquals(1, found.size)
        assertEquals("a", found[0].bookmark.id)
        assertEquals(listOf("text"), found[0].fields)
    }

    @Test
    fun `the same item is found again by category after a classification`() {
        val before = item("a", title = "Untitled", text = "The borrow checker rejects that program.")
        val index = LibraryIndex(listOf(before))
        assertTrue(index.search("rust", today = today).isEmpty())

        val classified = before.copy(topics = listOf("rust"))
        val after = LibraryIndex(listOf(classified))
        assertEquals(listOf("a"), after.search("rust", today = today).map { it.bookmark.id })
        assertEquals(
            listOf("a"),
            after.search(facet = LibraryIndex.Facet(topic = "rust"), today = today).map { it.bookmark.id },
        )
    }

    @Test
    fun `an item is findable by its domain and its link before any text is extracted`() {
        val saved = item(
            "a",
            url = "https://blog.rust-lang.org/2026/01/ownership.html",
            title = "",
            text = null,
        )
        val index = LibraryIndex(listOf(saved))
        assertEquals(listOf("a"), index.search("rust-lang.org", today = today).map { it.bookmark.id })
        assertEquals(listOf("a"), index.search("blog.rust-lang.org", today = today).map { it.bookmark.id })
        assertEquals(listOf("a"), index.search("ownership", today = today).map { it.bookmark.id })
    }

    @Test
    fun `what has no topic is its own group rather than hidden`() {
        val items = listOf(
            item("a", text = "A page about memory."),
            item("b", topics = listOf("rust"), text = "A page about ownership."),
        )
        val index = LibraryIndex(items)
        assertEquals(listOf(LibraryIndex.TopicCount("rust", 1)), index.topics())
        assertEquals(listOf("a"), index.uncategorized().map { it.id })
        assertEquals(
            listOf("a"),
            index.search(facet = LibraryIndex.Facet(uncategorizedOnly = true), today = today).map { it.bookmark.id },
        )
        // The categorized item is not hidden by the other group either: All shows both.
        assertEquals(2, index.search(today = today).size)
    }

    @Test
    fun `a date facet narrows to the days it says`() {
        val items = listOf(
            item("today", capturedAt = "2026-12-23T09:00:00"),
            item("week", capturedAt = "2026-12-18T09:00:00"),
            item("month", capturedAt = "2026-12-01T09:00:00"),
            item("old", capturedAt = "2026-10-01T09:00:00"),
        )
        val index = LibraryIndex(items)
        assertEquals(listOf("today"), index.search(facet = LibraryIndex.Facet(period = LibraryIndex.Period.TODAY), today = today).map { it.bookmark.id })
        assertEquals(
            listOf("today", "week"),
            index.search(facet = LibraryIndex.Facet(period = LibraryIndex.Period.WEEK), today = today).map { it.bookmark.id },
        )
        assertEquals(
            listOf("today", "week", "month"),
            index.search(facet = LibraryIndex.Facet(period = LibraryIndex.Period.MONTH), today = today).map { it.bookmark.id },
        )
    }

    @Test
    fun `a blank query browses newest first`() {
        val items = listOf(
            item("old", capturedAt = "2026-12-01T09:00:00"),
            item("new", capturedAt = "2026-12-22T09:00:00"),
        )
        assertEquals(listOf("new", "old"), LibraryIndex(items).search(today = today).map { it.bookmark.id })
    }

    @Test
    fun `a query of nothing but stop words still finds the literal word`() {
        val saved = item("a", line = "The point of it is to read the thing", text = null)
        assertEquals(listOf("a"), LibraryIndex(listOf(saved)).search("the", today = today).map { it.bookmark.id })
    }

    @Test
    fun `a word start finds the word it opens`() {
        val saved = item("a", title = "Kubernetes operators explained", text = null)
        assertEquals(listOf("a"), LibraryIndex(listOf(saved)).search("kubern", today = today).map { it.bookmark.id })
    }

    @Test
    fun `an item carrying every word ranks above one carrying half of them`() {
        val items = listOf(
            item("half", title = "Borrow checker", text = "Nothing else here."),
            item("all", title = "Borrow checker in Rust", text = "Ownership."),
        )
        assertEquals(listOf("all", "half"), LibraryIndex(items).search("borrow checker rust", today = today).map { it.bookmark.id })
    }

    @Test
    fun `his own line and his highlight are searchable before the page is read`() {
        val saved = item("a", line = "read this before the interview", highlight = "the compiler is the teacher", text = null)
        val index = LibraryIndex(listOf(saved))
        assertEquals(listOf("a"), index.search("interview", today = today).map { it.bookmark.id })
        assertEquals(listOf("a"), index.search("teacher", today = today).map { it.bookmark.id })
    }

    @Test
    fun `a result carries the line around the word that matched`() {
        val saved = item(
            "a",
            title = "Untitled",
            text = "A long page about many things. The borrow checker rejects the program when two owners exist. It says so plainly.",
        )
        val found = LibraryIndex(listOf(saved)).search("checker", today = today)
        assertEquals(1, found.size)
        assertTrue(found[0].snippet.contains("borrow checker"))
    }

    @Test
    fun `a word that is nowhere finds nothing`() {
        val saved = item("a", text = "A page about memory.")
        assertTrue(LibraryIndex(listOf(saved)).search("zebra", today = today).isEmpty())
    }

    @Test
    fun `the queue counts what is waiting and what came back with no topic`() {
        val items = listOf(
            item("waiting", text = "no topics yet"),
            item("pushed-none", text = "went through and found nothing", state = Bookmark.STATE_PUSHED),
            item("done", topics = listOf("rust")),
        )
        val status = CategorizationQueue.status(items)
        assertEquals(1, status.waiting)
        assertEquals(2, status.uncategorized)
        assertEquals(1, status.categorized)
        assertEquals(3, status.total)
        assertEquals(listOf("waiting"), status.waitingIds)
        assertFalse(status.idle)
    }

    @Test
    fun `an empty library has an idle queue`() {
        assertTrue(CategorizationQueue.status(emptyList()).idle)
    }
}
