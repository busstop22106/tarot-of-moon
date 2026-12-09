package com.tarot.of.moon.core.domain

import kotlinx.serialization.Serializable

enum class MoonThemeId {
    MIDNIGHT_MOON,
    CRIMSON_ECLIPSE,
    SAKURA_DAWN,
    AURORA_SANCTUARY,
}

enum class WorldThemeEffect {
    STARLIGHT,
    ECLIPSE_EMBERS,
    SAKURA_PETALS,
    AURORA_CURTAINS,
}

@Serializable
data class SavedThemeState(
    val selectedThemeId: MoonThemeId = MoonThemeId.MIDNIGHT_MOON,
    val unlockedThemeIds: Set<MoonThemeId> = setOf(MoonThemeId.MIDNIGHT_MOON),
) {
    fun isUnlocked(themeId: MoonThemeId): Boolean =
        themeId == MoonThemeId.MIDNIGHT_MOON || themeId in unlockedThemeIds
}

object MoonThemeProducts {
    const val BUNDLE_PRODUCT_ID: String = "moon_theme_all_bundle"

    private val themeProductIds: Map<MoonThemeId, String> = mapOf(
        MoonThemeId.CRIMSON_ECLIPSE to "moon_theme_crimson_eclipse",
        MoonThemeId.SAKURA_DAWN to "moon_theme_sakura_dawn",
        MoonThemeId.AURORA_SANCTUARY to "moon_theme_aurora_sanctuary",
    )

    val paidThemeProductIds: Set<String> = themeProductIds.values.toSet()

    val allOneTimeProductIds: List<String> = themeProductIds.values.toList() + BUNDLE_PRODUCT_ID

    fun productIdFor(themeId: MoonThemeId): String? = themeProductIds[themeId]

    fun themeIdForProductId(productId: String): MoonThemeId? =
        themeProductIds.entries.firstOrNull { it.value == productId }?.key
}

data class MoonBillingState(
    val isStoreAvailable: Boolean = false,
    val isQueryingCatalog: Boolean = false,
    val isPurchasing: Boolean = false,
    val isPurchasePending: Boolean = false,
    val formattedPrices: Map<String, String> = emptyMap(),
    val availableProductIds: Set<String> = emptySet(),
    val statusMessage: String? = null,
) {
    fun formattedPriceFor(productId: String, fallback: String): String =
        formattedPrices[productId] ?: fallback
}
