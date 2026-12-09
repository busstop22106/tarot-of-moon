package com.tarot.of.moon.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonArchivePolicyTest {

    @Test
    fun clampNoteCollapsesNewlinesAndCapsLength() {
        val raw = "오늘\n밤\r마음 " + "가".repeat(60)
        val clamped = MoonArchivePolicy.clampNote(raw)
        assertEquals(MoonArchivePolicy.MAX_NOTE_LENGTH, clamped.length)
        assertFalse(clamped.contains('\n'))
        assertFalse(clamped.contains('\r'))
    }

    @Test
    fun legacyCardIdsResolveToCurrentDeck() {
        assertEquals("major-0", TarotDeck.findById("major_00_fool")?.id)
        assertEquals("wands-1", TarotDeck.findById("wands_01")?.id)
        assertTrue(TarotDeck.allCards.size == 78)
    }
}
