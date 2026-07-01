package com.englishapp.polish

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolishEngineTest {

    @Test
    fun capitalizesEnglishAndSentenceAndAddsPeriod() {
        val r = PolishEngine.polish("i want to improve my english pronunciation")
        assertEquals("I want to improve my English pronunciation.", r.polished)
        assertTrue(r.changes.isNotEmpty())
    }

    @Test
    fun tightensWordyPhrase() {
        val r = PolishEngine.polish("I did it in order to learn.")
        assertEquals("I did it to learn.", r.polished)
    }

    @Test
    fun removesFillerWords() {
        val r = PolishEngine.polish("This is basically really good.")
        assertEquals("This is good.", r.polished)
    }

    @Test
    fun replacesUtilizeWithUse() {
        val r = PolishEngine.polish("We utilize this tool.")
        assertEquals("We use this tool.", r.polished)
    }

    @Test
    fun capitalizesStandaloneI() {
        val r = PolishEngine.polish("yesterday i went home")
        assertEquals("Yesterday I went home.", r.polished)
    }

    @Test
    fun emptyInputReturnsEmpty() {
        val r = PolishEngine.polish("   ")
        assertEquals("   ", r.polished)
        assertTrue(r.changes.isEmpty())
    }
}
