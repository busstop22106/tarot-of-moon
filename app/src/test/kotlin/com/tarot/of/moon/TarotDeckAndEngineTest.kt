package com.tarot.of.moon

import com.tarot.of.moon.core.audio.MoonSoundId
import com.tarot.of.moon.core.audio.MoonSoundSynth
import com.tarot.of.moon.core.designsystem.theme.MoonThemes
import com.tarot.of.moon.core.domain.DailyMoonRitual
import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.LocalTarotEngine
import com.tarot.of.moon.core.domain.MoonAppSettings
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.SavedCardRef
import com.tarot.of.moon.core.domain.SavedReadingRecord
import com.tarot.of.moon.core.domain.SavedThemeState
import com.tarot.of.moon.core.domain.SpreadPosition
import com.tarot.of.moon.core.domain.TarotDeck
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import kotlin.math.abs

class TarotDeckAndEngineTest {

    @Test
    fun deckHas78UniqueCardsAndCardBackExists() {
        val cards = TarotDeck.allCards
        assertEquals(78, cards.size)
        assertEquals(78, cards.map { it.id }.distinct().size)
        assertEquals(22, cards.count { it.isMajor })
        assertEquals(56, cards.count { !it.isMajor })

        cards.forEach { card ->
            assertTrue(card.upright.isNotBlank())
            assertTrue(card.reversed.isNotBlank())
            assertNotEquals(card.upright, card.reversed)
        }

        // Legacy ID compatibility check
        assertEquals("major-0", TarotDeck.findById("major_00_fool")?.id)
        assertEquals("wands-1", TarotDeck.findById("wands_01")?.id)

        val assetsDir = File("src/main/assets/cards")
        if (assetsDir.exists()) {
            assertTrue(File(assetsDir, "card_back.jpg").exists())
        }
    }

    @Test
    fun localEngineGeneratesReadingForAllIntentionsAndReconstructs() {
        val sample = TarotDeck.allCards.take(3)
        val drawn = listOf(
            DrawnCard(sample[0], isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(sample[1], isReversed = true, position = SpreadPosition.PRESENT),
            DrawnCard(sample[2], isReversed = false, position = SpreadPosition.FUTURE),
        )

        ReadingIntention.entries.forEach { intention ->
            val result = LocalTarotEngine.buildReading(drawn, intention)
            assertEquals(3, result.cardInsights.size)
            assertTrue(result.title.isNotBlank())
            assertTrue(result.arcSummary.isNotBlank())
            assertTrue(result.synthesisGuidance.isNotBlank())
            assertTrue(result.cardInsights[1].interpretation.contains(sample[1].reversed))
            assertTrue(result.cardInsights[0].headline.contains(intention.positionLabel(SpreadPosition.PAST)))
            assertTrue(result.cardInsights[1].headline.contains(intention.positionLabel(SpreadPosition.PRESENT)))
            assertTrue(result.cardInsights[2].headline.contains(intention.positionLabel(SpreadPosition.FUTURE)))
            result.cardInsights.forEach { insight ->
                assertTrue(insight.symbolismNote.isNotBlank())
                assertTrue(insight.chapterAdvice.isNotBlank())
                assertTrue(insight.cautionNote.isNotBlank())
                assertTrue(insight.interpretation.length >= 60)
            }
            assertTrue(result.connectionAnalysis.isNotBlank())
            assertEquals(3, result.actionChecklist.size)
            assertTrue(result.actionChecklist.all { it.isNotBlank() })
            assertTrue(result.cautionSummary.isNotBlank())
            assertTrue(result.balance.lunarResonance in 64..99)
        }

        // Verify every single card across all 78 cards builds rich deep lore cleanly
        TarotDeck.allCards.chunked(3).forEach { trio ->
            val padded = if (trio.size == 3) trio else (trio + TarotDeck.allCards).take(3)
            val d = listOf(
                DrawnCard(padded[0], isReversed = false, position = SpreadPosition.PAST),
                DrawnCard(padded[1], isReversed = true, position = SpreadPosition.PRESENT),
                DrawnCard(padded[2], isReversed = false, position = SpreadPosition.FUTURE),
            )
            val built = LocalTarotEngine.buildReading(d, ReadingIntention.WEALTH)
            assertEquals(3, built.actionChecklist.size)
            assertTrue(built.cardInsights.all { it.symbolismNote.isNotBlank() && it.cautionNote.isNotBlank() })
        }

        val saved = SavedReadingRecord(
            id = "test-id",
            timestampMillis = 1700000000000L,
            intention = ReadingIntention.LOVE,
            cards = drawn.map { SavedCardRef(it.card.id, it.isReversed, it.position) },
            userNote = "달빛 기록 테스트",
        )
        val restored = LocalTarotEngine.reconstruct(saved)
        assertNotNull(restored)
        assertEquals("달빛 기록 테스트", restored?.userNote)
        assertEquals(3, restored?.drawnCards?.size)

        // Verify all 4 updated chapter labels & slots and legacy SOUL deserialization compatibility
        assertEquals(listOf("흐름", "애정", "성취", "금전"), ReadingIntention.entries.map { it.label })
        assertEquals("금전 흐름", ReadingIntention.WEALTH.positionLabel(SpreadPosition.PAST))
        assertEquals("수입 기회", ReadingIntention.WEALTH.positionLabel(SpreadPosition.PRESENT))
        assertEquals("재정 전망", ReadingIntention.WEALTH.positionLabel(SpreadPosition.FUTURE))
        val legacyJson = """{"id":"legacy","timestampMillis":1700000000000,"intention":"SOUL","cards":[],"userNote":""}"""
        val decodedLegacy = Json.decodeFromString<SavedReadingRecord>(legacyJson)
        assertEquals(ReadingIntention.WEALTH, decodedLegacy.intention)
    }

    @Test
    fun dailyMoonRitualIsDeterministicPerDateAndBoundsMoonPhase() {
        val dateA = LocalDate.of(2026, 12, 5)
        val first = DailyMoonRitual.dailyDrawFor(dateA, revealedDateIso = null)
        val repeat = DailyMoonRitual.dailyDrawFor(dateA, revealedDateIso = "2026-12-05")
        val nextDay = DailyMoonRitual.dailyDrawFor(dateA.plusDays(1))

        assertEquals(first.card.id, repeat.card.id)
        assertEquals(first.isReversed, repeat.isReversed)
        assertEquals(false, first.isRevealed)
        assertEquals(true, repeat.isRevealed)
        assertTrue(first.moonPhase.illuminationPercent in 0..100)
        assertTrue(first.moonPhase.cycleFraction in 0.0..1.0)
        assertTrue(first.moonPhase.name.isNotBlank())
        assertTrue(nextDay.card.id in TarotDeck.allCards.map { it.id })

        val reversedSample = (0L..20L).map { offset ->
            DailyMoonRitual.dailyDrawFor(dateA.plusDays(offset), allowReversed = true)
        }
        val uprightOnlySample = (0L..20L).map { offset ->
            DailyMoonRitual.dailyDrawFor(dateA.plusDays(offset), allowReversed = false)
        }
        assertTrue(reversedSample.any { it.isReversed })
        assertTrue(uprightOnlySample.none { it.isReversed })
    }

    @Test
    fun archivePolicyCapsStorageAt100AndSummarizesArchive() {
        val sampleCards = TarotDeck.allCards.take(3)
        val drawn = listOf(
            DrawnCard(sampleCards[0], isReversed = false, position = SpreadPosition.PAST),
            DrawnCard(sampleCards[1], isReversed = false, position = SpreadPosition.PRESENT),
            DrawnCard(sampleCards[2], isReversed = true, position = SpreadPosition.FUTURE),
        )
        val ninetyNine = (1..99).map { idx ->
            LocalTarotEngine.buildReading(drawn, ReadingIntention.LOVE).copy(id = "r-$idx")
        }
        val hundredReadings = ninetyNine + LocalTarotEngine.buildReading(drawn, ReadingIntention.LOVE).copy(id = "r-100")

        assertEquals(100, MoonArchivePolicy.MAX_ARCHIVE_COUNT)
        assertEquals(false, MoonAppSettings().bgmEnabled)
        assertEquals(true, MoonAppSettings().soundEnabled)
        assertEquals(false, MoonAppSettings().hapticEnabled)
        assertEquals(false, MoonAppSettings().hasSeenSwipeHint)
        assertEquals(true, MoonArchivePolicy.canSaveReading(ninetyNine, "r-100"))
        assertEquals(false, MoonArchivePolicy.canSaveReading(hundredReadings, "r-101"))
        assertEquals(true, MoonArchivePolicy.canSaveReading(hundredReadings, "r-50"))

        val summary = MoonArchivePolicy.summarizeArchive(hundredReadings)
        assertNotNull(summary)
        assertEquals(100, summary?.totalReadings)
        assertEquals(ReadingIntention.LOVE, summary?.topIntention)
        assertTrue((summary?.uprightPercent ?: -1) in 60..70)

        assertEquals(45, MoonArchivePolicy.MAX_NOTE_LENGTH)
        val longMultiline = "오늘\n밤\r달빛 " + "가".repeat(60)
        val clamped = MoonArchivePolicy.clampNote(longMultiline)
        assertEquals(MoonArchivePolicy.MAX_NOTE_LENGTH, clamped.length)
        assertTrue(!clamped.contains('\n') && !clamped.contains('\r'))
    }

    @Test
    fun moonSoundSynthGeneratesValidClickFreeWaveforms() {
        MoonSoundId.entries.forEach { soundId ->
            val pcm = MoonSoundSynth.synthesize(soundId)
            assertTrue("${soundId.name} should have audio frames", pcm.size > 2000)
            // Start near zero and end at zero so SoundPool playback never clicks
            assertTrue("${soundId.name} start click check", abs(pcm.first().toInt()) <= 10)
            assertEquals("${soundId.name} end fade check", 0, pcm.last().toInt())
            assertTrue("${soundId.name} should be audible", pcm.any { abs(it.toInt()) > 500 })

            val wav = MoonSoundSynth.encodeWavBytes(pcm)
            assertEquals(44 + pcm.size * 2, wav.size)
            assertEquals("RIFF", String(wav.copyOfRange(0, 4)))
            assertEquals("WAVE", String(wav.copyOfRange(8, 12)))
        }
    }

    @Test
    fun allFourMoonThemesHaveDistinctAssetsPalettesAndPricing() {
        assertEquals(4, MoonThemes.all.size)
        assertEquals(3, MoonThemes.paidThemes.size)
        assertEquals("₩2,100", MoonThemes.BUNDLE_DISPLAY_PRICE)

        val defaultState = SavedThemeState()
        assertTrue(defaultState.isUnlocked(MoonThemeId.MIDNIGHT_MOON))
        assertEquals(false, defaultState.isUnlocked(MoonThemeId.CRIMSON_ECLIPSE))
        assertEquals(false, defaultState.isUnlocked(MoonThemeId.SAKURA_DAWN))
        assertEquals(false, defaultState.isUnlocked(MoonThemeId.AURORA_SANCTUARY))

        MoonThemes.all.forEach { theme ->
            assertEquals(5, theme.skyStops.size)
            assertTrue(theme.title.isNotBlank())
            assertTrue(theme.description.isNotBlank())
            val assetFile = File("src/main/assets/${theme.cardBackAssetPath}")
            val altAssetFile = File("app/src/main/assets/${theme.cardBackAssetPath}")
            assertTrue(
                "Card back asset missing: ${theme.cardBackAssetPath}",
                assetFile.exists() || altAssetFile.exists(),
            )
            if (!theme.isFree) {
                assertEquals("₩900", theme.priceDisplay)
            }
        }
    }
}
