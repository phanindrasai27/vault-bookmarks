package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.capture.Enricher
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.sync.Http
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A capture with no page has nothing to fetch, and must not ask for one on every sync. */
class EnricherNoUrlTest {

    private class RefusingHttp : Http() {
        var asked = 0
        override fun get(url: String, headers: Map<String, String>): String {
            asked += 1
            throw AssertionError("fetched $url")
        }
    }

    @Test
    fun aCaptureWithNoUrlIsNeverFetched() = runTest {
        val http = RefusingHttp()
        val bookmark = Bookmark(
            id = "b1",
            url = "",
            kind = Bookmark.KIND_FILE,
            capturedAt = "2026-12-23T12:00:00",
        )

        val done = Enricher(http).enrich(bookmark)

        assertEquals(0, http.asked)
        assertTrue(done.enriched)
        assertEquals(Bookmark.KIND_FILE, done.kind)
    }
}
