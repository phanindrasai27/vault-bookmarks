package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.search.Tokenize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenizeTest {

    @Test
    fun keepsTheWordsThatCarryMeaning() {
        assertEquals(listOf("ownership", "rust", "memory"), Tokenize.terms("Ownership, in Rust: memory!"))
    }

    @Test
    fun dropsStopWords() {
        val terms = Tokenize.terms("what is the point of it")
        assertFalse(terms.contains("the"))
        assertFalse(terms.contains("what"))
        assertTrue(terms.contains("point"))
    }

    @Test
    fun stripsTheSuffixSoWordFormsMeet() {
        assertEquals("own", Tokenize.stem("owning"))
        assertEquals("own", Tokenize.stem("ownership").take(3))
    }

    @Test
    fun splitsOnAnythingThatIsNotAWord() {
        assertEquals(listOf("a1", "b2"), Tokenize.terms("a1/b2"))
    }
}
