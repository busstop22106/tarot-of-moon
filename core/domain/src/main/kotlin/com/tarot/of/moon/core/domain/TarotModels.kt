package com.tarot.of.moon.core.domain

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
enum class TarotElement(
    val koreanName: String,
    val poeticEssence: String,
    val accentHex: Long,
) {
    FIRE("불", "의지와 빛", 0xFFE5987E),
    WATER("물", "직관과 마음", 0xFF7BC4BE),
    AIR("바람", "사유와 진실", 0xFFB8C4EC),
    EARTH("흙", "결실과 안식", 0xFFD9BE82),
    AETHER("달빛", "운명의 원형", 0xFFE8C987),
}

fun TarotCard.tarotElement(): TarotElement = when (suit) {
    TarotSuit.WANDS -> TarotElement.FIRE
    TarotSuit.CUPS -> TarotElement.WATER
    TarotSuit.SWORDS -> TarotElement.AIR
    TarotSuit.PENTACLES -> TarotElement.EARTH
    null -> TarotElement.AETHER
}

fun TarotCard.numericRank(): Int =
    rank ?: id.removePrefix("major-").toIntOrNull() ?: 0

fun TarotCard.displayNumeral(): String =
    roman ?: rankLabel

@OptIn(ExperimentalSerializationApi::class)
@Serializable
enum class ReadingIntention(
    val label: String,
    val minimalHint: String,
) {
    GENERAL("흐름", "오늘 하루 나를 둘러싼 기운과 흐름을 살펴보세요"),
    LOVE("애정", "나와 상대의 마음, 다가올 사랑의 흐름을 확인해보세요"),
    WORK("성취", "일과 목표를 향한 지금의 위치와 결실을 살펴보세요"),
    @JsonNames("SOUL")
    WEALTH("금전", "재물의 흐름과 다가올 풍요의 신호를 살펴보세요");

    fun positionLabel(position: SpreadPosition): String = when (this) {
        GENERAL -> when (position) {
            SpreadPosition.PAST -> "과거"
            SpreadPosition.PRESENT -> "현재"
            SpreadPosition.FUTURE -> "미래"
        }
        LOVE -> when (position) {
            SpreadPosition.PAST -> "나의 마음"
            SpreadPosition.PRESENT -> "상대의 마음"
            SpreadPosition.FUTURE -> "관계의 흐름"
        }
        WORK -> when (position) {
            SpreadPosition.PAST -> "현재"
            SpreadPosition.PRESENT -> "기회"
            SpreadPosition.FUTURE -> "결실"
        }
        WEALTH -> when (position) {
            SpreadPosition.PAST -> "금전 흐름"
            SpreadPosition.PRESENT -> "수입 기회"
            SpreadPosition.FUTURE -> "재정 전망"
        }
    }

    fun drawPrompt(pickedCount: Int): String = when (pickedCount) {
        0 -> when (this) {
            GENERAL -> "첫 번째 카드 · 과거의 흐름을 고르세요"
            LOVE -> "첫 번째 카드 · 나의 마음을 고르세요"
            WORK -> "첫 번째 카드 · 현재의 기반을 고르세요"
            WEALTH -> "첫 번째 카드 · 지금의 금전 흐름을 고르세요"
        }
        1 -> when (this) {
            GENERAL -> "두 번째 카드 · 현재의 흐름을 고르세요"
            LOVE -> "두 번째 카드 · 상대의 마음을 고르세요"
            WORK -> "두 번째 카드 · 잡아볼 기회를 고르세요"
            WEALTH -> "두 번째 카드 · 다가올 수입 기회를 고르세요"
        }
        2 -> when (this) {
            GENERAL -> "세 번째 카드 · 미래의 흐름을 고르세요"
            LOVE -> "세 번째 카드 · 관계의 흐름을 고르세요"
            WORK -> "세 번째 카드 · 맞이할 결실을 고르세요"
            WEALTH -> "세 번째 카드 · 앞으로의 재정 전망을 고르세요"
        }
        else -> "세 장이 모두 모였습니다"
    }
}

@Serializable
enum class SpreadPosition(
    val slotIndex: Int,
    val label: String,
    val subtitle: String,
) {
    PAST(0, "과거", "Past"),
    PRESENT(1, "현재", "Present"),
    FUTURE(2, "미래", "Future"),
}

data class DrawnCard(
    val card: TarotCard,
    val isReversed: Boolean,
    val position: SpreadPosition,
) {
    val activeKeywords: List<String>
        get() = card.keywords
}

enum class ReadingFlowSignal(
    val badgeLabel: String,
    val accentHex: Long,
) {
    FAVORABLE("추진 · 긍정 흐름", 0xFF7BC4BE),
    TURNING_POINT("반전 · 전환 국면", 0xFFF3D593),
    MEASURED("속도 조절 · 조건 확인", 0xFFB8C4EC),
    CAUTIOUS("잠시 멈춤 · 현실 점검", 0xFFE5989B),
}

data class CardPositionInsight(
    val drawnCard: DrawnCard,
    val headline: String,
    val interpretation: String,
    val reversedLens: String = "",
    val symbolismNote: String = "",
    val chapterAdvice: String = "",
    val cautionNote: String = "",
)

data class ElementalBalance(
    val fire: Float,
    val water: Float,
    val air: Float,
    val earth: Float,
    val lunarResonance: Int,
)

data class TarotReadingResult(
    val id: String,
    val timestampMillis: Long,
    val intention: ReadingIntention,
    val drawnCards: List<DrawnCard>,
    val title: String,
    val arcSummary: String,
    val flowSignal: ReadingFlowSignal = ReadingFlowSignal.MEASURED,
    val candidVerdict: String = "",
    val cardInsights: List<CardPositionInsight>,
    val connectionAnalysis: String = "",
    val innerVsOuterNote: String = "",
    val synthesisGuidance: String,
    val doNowAction: String = "",
    val avoidNowAction: String = "",
    val actionChecklist: List<String> = emptyList(),
    val cautionSummary: String = "",
    val luckyColorName: String,
    val luckyColorHex: Long,
    val luckyMoment: String,
    val luckyNumber: String = "",
    val luckyNumberNote: String = "",
    val luckyItem: String = "",
    val luckyItemNote: String = "",
    val luckyPlace: String = "",
    val luckyTime: String = "",
    val balance: ElementalBalance,
    val userNote: String = "",
)

@Serializable
data class SavedCardRef(
    val cardId: String,
    val isReversed: Boolean,
    val position: SpreadPosition,
)

@Serializable
data class SavedReadingRecord(
    val id: String,
    val timestampMillis: Long,
    val intention: ReadingIntention,
    val cards: List<SavedCardRef>,
    val userNote: String = "",
)
