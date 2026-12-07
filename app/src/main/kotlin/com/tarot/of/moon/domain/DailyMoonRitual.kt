package com.tarot.of.moon.domain

import com.tarot.of.moon.data.TarotCard
import com.tarot.of.moon.data.TarotDeck
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.random.Random

data class MoonPhaseInfo(
    val name: String,
    val hint: String,
    val cycleFraction: Double,
    val illuminationPercent: Int,
)

data class DailyMoonDraw(
    val dateIso: String,
    val displayDate: String,
    val moonPhase: MoonPhaseInfo,
    val card: TarotCard,
    val isReversed: Boolean,
    val isRevealed: Boolean = false,
)

object DailyMoonRitual {

    private const val SYNODIC_MONTH_DAYS = 29.53058867
    private const val REFERENCE_NEW_MOON_EPOCH_DAY = 10962.76 // 2000-01-06 18:14 UTC
    private val displayFormatter = DateTimeFormatter.ofPattern("M월 d일 E요일", Locale.KOREAN)

    fun moonPhaseFor(date: LocalDate): MoonPhaseInfo {
        val daysSinceRef = (date.toEpochDay() + 0.5) - REFERENCE_NEW_MOON_EPOCH_DAY
        val raw = (daysSinceRef / SYNODIC_MONTH_DAYS) % 1.0
        val fraction = if (raw < 0.0) raw + 1.0 else raw
        val illumination = ((1.0 - cos(2.0 * PI * fraction)) * 50.0).roundToInt().coerceIn(0, 100)

        val (name, hint) = when {
            fraction < 0.0625 || fraction >= 0.9375 -> "삭 · 새달" to "새로운 마음을 조용히 심는 밤"
            fraction < 0.1875 -> "초승달" to "작은 설렘과 결심이 깨어나는 밤"
            fraction < 0.3125 -> "상현달" to "마음을 다잡고 앞으로 내딛기 좋은 밤"
            fraction < 0.4375 -> "차오르는 달" to "준비한 기운이 서서히 무르익는 밤"
            fraction < 0.5625 -> "보름달" to "감정과 직관이 가장 환하게 비치는 밤"
            fraction < 0.6875 -> "기우는 달" to "지나온 하루를 차분히 정리하는 밤"
            fraction < 0.8125 -> "하현달" to "덜어낼 것과 지킬 것을 가려내는 밤"
            else -> "그믐달" to "고요히 비우고 숨을 고르며 내일을 여는 밤"
        }

        return MoonPhaseInfo(
            name = name,
            hint = hint,
            cycleFraction = fraction,
            illuminationPercent = illumination,
        )
    }

    fun dailyDrawFor(
        date: LocalDate = LocalDate.now(),
        cards: List<TarotCard> = TarotDeck.allCards,
        revealedDateIso: String? = null,
        allowReversed: Boolean = true,
    ): DailyMoonDraw {
        val dateIso = date.toString()
        val seed = date.toEpochDay() * 6364136223846793005L + 1442695040888963407L
        val rng = Random(seed)
        val picked = cards[rng.nextInt(cards.size)]
        val reversed = allowReversed && (rng.nextFloat() < 0.25f)

        return DailyMoonDraw(
            dateIso = dateIso,
            displayDate = date.format(displayFormatter),
            moonPhase = moonPhaseFor(date),
            card = picked,
            isReversed = reversed,
            isRevealed = revealedDateIso == dateIso,
        )
    }
}
