package com.tarot.of.moon

import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.LocalTarotEngine
import com.tarot.of.moon.core.domain.ReadingFlowSignal
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.SpreadPosition
import com.tarot.of.moon.core.domain.TarotDeck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TarotCombinationReadingTest {

    private fun card(id: String) = requireNotNull(TarotDeck.findById(id)) { "Card not found: $id" }

    @Test
    fun favorableTrioProducesFavorableSignalAndDoAvoidPrescription() {
        val drawn = listOf(
            DrawnCard(card("major-19"), isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(card("cups-10"), isReversed = false, position = SpreadPosition.PRESENT),
            DrawnCard(card("pentacles-10"), isReversed = false, position = SpreadPosition.FUTURE),
        )
        val result = LocalTarotEngine.buildReading(drawn, ReadingIntention.LOVE)

        assertEquals(ReadingFlowSignal.FAVORABLE, result.flowSignal)
        assertTrue(result.candidVerdict.isNotBlank())
        assertTrue(result.innerVsOuterNote.isNotBlank())
        assertTrue(result.doNowAction.isNotBlank())
        assertTrue(result.avoidNowAction.isNotBlank())
        assertTrue(result.cardInsights.all { it.reversedLens.isEmpty() })
    }

    @Test
    fun challengingTrioProducesCandidCautiousSignalWithoutSugarcoating() {
        val drawn = listOf(
            DrawnCard(card("swords-3"), isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(card("major-16"), isReversed = false, position = SpreadPosition.PRESENT),
            DrawnCard(card("swords-9"), isReversed = false, position = SpreadPosition.FUTURE),
        )
        val result = LocalTarotEngine.buildReading(drawn, ReadingIntention.LOVE)

        assertEquals(ReadingFlowSignal.CAUTIOUS, result.flowSignal)
        assertTrue(result.candidVerdict.contains("거리 두기") || result.candidVerdict.contains("주도권"))
        assertTrue(result.avoidNowAction.isNotBlank())
    }

    @Test
    fun challengingPastToPositiveFutureProducesTurningPointCombo() {
        val drawn = listOf(
            DrawnCard(card("swords-3"), isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(card("major-14"), isReversed = false, position = SpreadPosition.PRESENT),
            DrawnCard(card("pentacles-1"), isReversed = false, position = SpreadPosition.FUTURE),
        )
        val result = LocalTarotEngine.buildReading(drawn, ReadingIntention.WORK)

        assertEquals(ReadingFlowSignal.TURNING_POINT, result.flowSignal)
        assertTrue(result.connectionAnalysis.contains("반전"))
    }

    @Test
    fun reversedCardsExposeNuancedReversedLens() {
        val drawn = listOf(
            DrawnCard(card("major-15"), isReversed = true, position = SpreadPosition.PAST),
            DrawnCard(card("cups-2"), isReversed = true, position = SpreadPosition.PRESENT),
            DrawnCard(card("pentacles-3"), isReversed = true, position = SpreadPosition.FUTURE),
        )
        val result = LocalTarotEngine.buildReading(drawn, ReadingIntention.LOVE)

        assertTrue(result.cardInsights[0].reversedLens.contains("해방"))
        assertTrue(result.cardInsights[1].reversedLens.contains("내면화"))
        assertTrue(result.cardInsights[2].reversedLens.contains("지연"))
    }

    @Test
    fun luckyTalismanGeneratesConsistentNumberItemPlaceAndTime() {
        val repeatedDrawn = listOf(
            DrawnCard(card("cups-7"), isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(card("wands-7"), isReversed = false, position = SpreadPosition.PRESENT),
            DrawnCard(card("pentacles-3"), isReversed = false, position = SpreadPosition.FUTURE),
        )
        ReadingIntention.entries.forEach { intention ->
            val first = LocalTarotEngine.buildReading(repeatedDrawn, intention)
            val second = LocalTarotEngine.buildReading(repeatedDrawn, intention)
            assertEquals("7", first.luckyNumber)
            assertTrue(first.luckyNumberNote.contains("공명"))
            assertTrue(first.luckyItem.isNotBlank())
            assertTrue(first.luckyItemNote.isNotBlank())
            assertTrue(first.luckyPlace.isNotBlank())
            assertTrue(first.luckyTime.isNotBlank())
            assertEquals(first.luckyItem, second.luckyItem)
            assertEquals(first.luckyPlace, second.luckyPlace)
        }
    }
}
