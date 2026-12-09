package com.tarot.of.moon.core.domain

data class DeckEntry(
    val card: TarotCard,
    val isReversed: Boolean,
)

object TarotDeck {
    val allCards: List<TarotCard> = TarotDeckData.allCards

    private val byId: Map<String, TarotCard> = allCards.associateBy { it.id }

    fun findById(id: String): TarotCard? {
        byId[id]?.let { return it }
        // Support legacy IDs from earlier saved readings (e.g. major_00_fool -> major-0, wands_01 -> wands-1)
        val mapped = when {
            id.startsWith("major_") -> {
                val num = id.removePrefix("major_").substringBefore('_').toIntOrNull()
                num?.let { "major-$it" }
            }
            id.contains('_') -> {
                val parts = id.split('_')
                val num = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && num != null) "${parts[0]}-$num" else null
            }
            else -> null
        }
        return mapped?.let { byId[it] }
    }

    fun shuffledDeck(): List<TarotCard> = allCards.shuffled()
}
