package com.tarot.of.moon.core.billing

import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.MoonThemeProducts

data class ResolvedMoonEntitlements(
    val unlockAll: Boolean,
    val unlockedThemes: Set<MoonThemeId>,
) {
    val hasAny: Boolean get() = unlockAll || unlockedThemes.isNotEmpty()
}

internal object MoonPurchaseMapper {
    fun resolveEntitlements(productIds: Collection<String>): ResolvedMoonEntitlements {
        val unlockAll = MoonThemeProducts.BUNDLE_PRODUCT_ID in productIds
        val themes = productIds
            .mapNotNull { MoonThemeProducts.themeIdForProductId(it) }
            .toSet()
        return ResolvedMoonEntitlements(
            unlockAll = unlockAll,
            unlockedThemes = themes,
        )
    }
}
