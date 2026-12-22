package dev.vaultbookmarks.app

import dev.vaultbookmarks.app.ask.Grounding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroundingTest {

    private val passage = "Ownership is a set of rules that govern how a Rust program manages memory. " +
        "All programs have to manage the way they use a computer's memory while running."

    @Test
    fun aSentenceCarriedByItsPassageIsKept() {
        val outcome = Grounding.verify("Ownership is a set of rules for how a Rust program manages memory [1].", listOf(passage))
        assertNotNull(outcome.answer)
        assertEquals(listOf(1), outcome.citations)
        assertEquals(0, outcome.dropped)
    }

    @Test
    fun aSentenceThePassageDoesNotCarryIsDropped() {
        val sentence = "Rust was created at Mozilla in 2010 by Graydon Hoare [1]."
        val outcome = Grounding.verify(sentence, listOf(passage))
        assertNull(outcome.answer)
        assertEquals(1, outcome.dropped)
        assertFalse(Grounding.supported(sentence, passage))
    }

    @Test
    fun aSentenceThatCitesNothingIsDropped() {
        val outcome = Grounding.verify("Ownership is a set of rules.", listOf(passage))
        assertNull(outcome.answer)
        assertEquals(1, outcome.dropped)
    }

    @Test
    fun aMadeUpNumberIsDropped() {
        assertFalse(Grounding.supported("Ownership rules govern memory in 1999 [1].", passage))
    }

    @Test
    fun theGoodSentenceSurvivesAndTheBadOneGoes() {
        val outcome = Grounding.verify(
            "Ownership is a set of rules that govern how a Rust program manages memory [1]. " +
                "It was invented by the Rust team in 2015 [1].",
            listOf(passage),
        )
        assertNotNull(outcome.answer)
        assertEquals(1, outcome.dropped)
        assertTrue(outcome.answer!!.startsWith("Ownership is a set of rules"))
        assertFalse(outcome.answer!!.contains("2015"))
    }

    @Test
    fun aCitationToANoteThatIsNotThereIsDropped() {
        val outcome = Grounding.verify("Ownership is a set of rules [4].", listOf(passage))
        assertNull(outcome.answer)
    }
}
