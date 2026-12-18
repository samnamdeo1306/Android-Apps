package dev.notesmaker.core.domain.session

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class TitleCollatorTest {

    @Test
    fun ignoresCase() {
        val sorted = listOf("biology", "Algebra", "chemistry").sortedWith(TitleCollator(Locale.ENGLISH))
        assertEquals(listOf("Algebra", "biology", "chemistry"), sorted)
    }

    @Test
    fun accentedLettersSortWithTheirBaseLetterInFrench() {
        val sorted = listOf("cote", "côté", "coté", "côte", "dé").sortedWith(TitleCollator(Locale.FRENCH))
        // Accents still distinguish titles (SECONDARY strength), but never move a word past "d".
        assertEquals("dé", sorted.last())
        assertEquals("cote", sorted.first())
    }

    @Test
    fun followsTheTurkishAlphabet() {
        // In Turkish, "ç" is its own letter after "c", and dotless "ı" comes before "i".
        val sorted = listOf("dil", "çiçek", "cam", "ılık", "iğne").sortedWith(TitleCollator(Locale.forLanguageTag("tr")))
        assertEquals(listOf("cam", "çiçek", "dil", "ılık", "iğne"), sorted)
    }
}
