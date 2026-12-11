package com.tarot.of.moon.core.domain

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
data class MoonAppSettings(
    val allowReversedCards: Boolean = true,
    val bgmEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = false,
    val preferDailyCardFooter: Boolean = false,
    val hasSeenSwipeHint: Boolean = false,
)

data class ElementShare(
    val element: TarotElement,
    val count: Int,
    val percent: Int,
)

data class ArchiveInsightsSummary(
    val totalReadings: Int,
    val topIntention: ReadingIntention,
    val dominantElement: TarotElement,
    val elementShares: List<ElementShare>,
    val mostFrequentCardName: String,
    val mostFrequentCardCount: Int,
    val uprightPercent: Int,
)

object MoonArchivePolicy {
    const val MAX_ARCHIVE_COUNT: Int = 100
    // Matches the 2-line reflection preview width in ArchiveScreen on compact phones.
    const val MAX_NOTE_LENGTH: Int = 45

    fun clampNote(note: String): String =
        note.replace('\r', ' ').replace('\n', ' ').take(MAX_NOTE_LENGTH)

    fun canSaveReading(
        currentReadings: List<TarotReadingResult>,
        targetReadingId: String,
    ): Boolean {
        if (currentReadings.any { it.id == targetReadingId }) return true
        return currentReadings.size < MAX_ARCHIVE_COUNT
    }

    fun summarizeArchive(readings: List<TarotReadingResult>): ArchiveInsightsSummary? {
        if (readings.isEmpty()) return null

        val allDrawn = readings.flatMap { it.drawnCards }
        if (allDrawn.isEmpty()) return null

        val topIntention = readings
            .groupingBy { it.intention }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: ReadingIntention.GENERAL

        val elementCounts = allDrawn
            .groupingBy { it.card.tarotElement() }
            .eachCount()
        val totalCards = allDrawn.size.coerceAtLeast(1)

        val elementShares = elementCounts.entries
            .sortedByDescending { it.value }
            .map { (el, cnt) ->
                ElementShare(
                    element = el,
                    count = cnt,
                    percent = ((cnt * 100f) / totalCards).roundToInt().coerceIn(1, 100),
                )
            }

        val dominantElement = elementShares.firstOrNull()?.element ?: TarotElement.AETHER

        val topCardEntry = allDrawn
            .groupingBy { it.card.name }
            .eachCount()
            .maxByOrNull { it.value }

        val uprightCount = allDrawn.count { !it.isReversed }
        val uprightPercent = ((uprightCount * 100f) / totalCards).roundToInt().coerceIn(0, 100)

        return ArchiveInsightsSummary(
            totalReadings = readings.size,
            topIntention = topIntention,
            dominantElement = dominantElement,
            elementShares = elementShares,
            mostFrequentCardName = topCardEntry?.key.orEmpty(),
            mostFrequentCardCount = topCardEntry?.value ?: 0,
            uprightPercent = uprightPercent,
        )
    }
}
