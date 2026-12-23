package dev.vaultbookmarks.app

import android.graphics.Bitmap


import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import dev.vaultbookmarks.app.ask.AskEngine
import dev.vaultbookmarks.app.data.Bookmark
import dev.vaultbookmarks.app.ui.AskScreen
import dev.vaultbookmarks.app.ui.BookmarksTheme
import dev.vaultbookmarks.app.ui.LibraryScreen
import dev.vaultbookmarks.app.ui.SettingsScreen
import dev.vaultbookmarks.app.ui.Today
import dev.vaultbookmarks.app.ui.TodayScreen
import dev.vaultbookmarks.app.ui.TopicsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Renders the app's own screens on the JVM and writes them to PNGs.
 *
 * The composables are the app's, laid out by Compose at a phone's size and rasterised to a bitmap,
 * so the pictures are what a person would see. No device is involved. The README uses these images,
 * which is why the test refuses a blank frame: an image of a screen the app does not draw would be
 * worse than no image at all.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi", application = TestApp::class)
class ScreenshotTest {

    private val width = 1080
    private val height = 2340

    /**
     * The day every render is taken on.
     *
     * The Today screen prints the date and picks its card by epoch day, so a render taken from the wall
     * clock is a different picture tomorrow: the test would fail at midnight for a reason nobody caused,
     * and the committed image would stop matching for the same reason. Pinning the day keeps the render
     * true on any date.
     */
    private val pinnedDay: LocalDate = LocalDate.of(2026, 12, 24)

    @Before
    fun seed() {
        val app = RuntimeEnvironment.getApplication()
        Graph.init(app)
        listOf(
            Bookmark(
                id = "s1",
                url = "https://example.com/a-piece-on-vaults",
                title = "Notes that outlive the app that made them",
                line = "The point of a vault is that the tool is replaceable.",
                topics = listOf("Tools", "Writing"),
                text = "A short piece arguing that the notes should be plain files in a folder you own.",
                capturedAt = "2026-12-21T09:14:02",
                state = Bookmark.STATE_PUSHED,
                fileName = "notes-that-outlive.md",
                commitSha = "1a2b3c4"
            ),
            Bookmark(
                id = "s2",
                url = "https://example.com/interview-transcript",
                title = "Interview: building a small tool for yourself",
                line = "Ship the version you would use on a Tuesday.",
                topics = listOf("Craft"),
                text = "A transcript about building tools with a small surface area.",
                capturedAt = "2026-12-21T18:40:11",
                state = Bookmark.STATE_PUSHED,
                fileName = "interview-transcript.md"
            ),
            Bookmark(
                id = "s3",
                url = "https://example.com/reading-list",
                title = "A reading list that survived three years",
                line = "",
                topics = listOf("Reading"),
                text = "Forty books, with the ones that did not last struck through.",
                capturedAt = "2026-12-22T07:05:59",
                state = Bookmark.STATE_PENDING
            ),
            Bookmark(
                id = "s4",
                url = "https://example.com/video-on-search",
                title = "Why full-text search still beats embeddings for small corpora",
                line = "Recall is cheap; the ranking is the work.",
                topics = listOf("Search", "Tools"),
                text = "A talk with numbers from three small corpora.",
                capturedAt = "2026-12-22T21:12:40",
                state = Bookmark.STATE_PUSHED,
                fileName = "video-on-search.md"
            ),
            Bookmark(
                id = "s5",
                url = "https://example.com/photo-essay",
                title = "A photo essay on harbour mornings",
                line = "",
                topics = emptyList(),
                text = null,
                capturedAt = "2026-12-23T06:30:00",
                state = Bookmark.STATE_FAILED,
                error = "The page could not be read"
            )
        ).forEach { Graph.store.upsert(it) }
    }

    private fun render(name: String, content: @Composable () -> Unit) {
        val controller = Robolectric.buildActivity(ScreenshotActivity::class.java).setup()
        val activity = controller.get()
        val view = ComposeView(activity).apply {
            setContent {
                BookmarksTheme {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        content()
                    }
                }
            }
        }
        activity.setContentView(view)
        val looper = shadowOf(Looper.getMainLooper())
        looper.idle()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, width, height)
        repeat(12) {
            looper.idleFor(java.time.Duration.ofMillis(100))
            view.invalidate()
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val out = File("/tmp/shots").apply { mkdirs() }
        val file = File(out, "$name.png")
        FileOutputStream(file).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        controller.pause().stop().destroy()

        assertTrue("$name.png was not written", file.exists())
        assertTrue("$name.png is only ${file.length()} bytes, which is a blank frame", file.length() > 2_000)
        val decoded = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
        assertTrue("$name.png does not decode", decoded != null)
        assertEquals("$name.png is not $width px wide", width, decoded.width)
        assertEquals("$name.png is not $height px tall", height, decoded.height)
        val colours = buildSet {
            var y = 0
            while (y < decoded.height) {
                var x = 0
                while (x < decoded.width) {
                    add(decoded.getPixel(x, y))
                    x += 17
                }
                y += 23
            }
        }
        assertTrue("$name.png has only ${colours.size} colours, so it is not a rendered screen", colours.size > 3)
    }

    @Test
    fun today() {
        // The card rotates with the epoch day, so the test names the save it expects rather than
        // letting the data source decide which one the image is of. If the seed data or the rotation
        // changes, this fails here instead of writing a picture that quietly differs from the one in
        // docs/screens.
        assertEquals(
            "the pinned day no longer picks the save 01-today was taken from",
            "Why full-text search still beats embeddings for small corpora",
            Today.pick(Graph.store.items.value, pinnedDay.toEpochDay())?.title,
        )
        render("01-today") {
            TodayScreen(onOpen = {}, onAdd = {}, onSearch = {}, day = pinnedDay)
        }
    }

    @Test
    fun library() {
        render("02-library") {
            LibraryScreen(waiting = 2, topic = null, onTopicChange = {}, onSync = {})
        }
    }

    @Test
    fun libraryFilteredByTopic() {
        render("03-library-topic") {
            LibraryScreen(waiting = 2, topic = "Tools", onTopicChange = {}, onSync = {})
        }
    }

    @Test
    fun topics() {
        render("04-topics") {
            TopicsScreen(onPick = {})
        }
    }

    @Test
    fun ask() {
        render("05-ask") {
            AskScreen(onOpenNote = { _: AskEngine.Citation -> })
        }
    }

    @Test
    fun settings() {
        render("07-settings") {
            SettingsScreen(onSync = {})
        }
    }
}
