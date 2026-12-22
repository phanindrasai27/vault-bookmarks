package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.note.Slug
import org.junit.Assert.assertEquals
import org.junit.Test

class SlugTest {

    @Test
    fun keepsTheWordsAndDropsThePunctuation() {
        assertEquals("Why Rust is fast", Slug.of("Why Rust is fast?"))
    }

    @Test
    fun collapsesSlashesAndSpaces() {
        assertEquals("a b", Slug.of("  a//b  "))
    }

    @Test
    fun emptyStaysEmpty() {
        assertEquals("", Slug.of("   "))
    }

    @Test
    fun capsTheLength() {
        assertEquals(10, Slug.of("x".repeat(200), max = 10).length)
    }

    @Test
    fun keepsUnicodeLetters() {
        assertEquals("Café notes", Slug.of("Café notes"))
    }
}
