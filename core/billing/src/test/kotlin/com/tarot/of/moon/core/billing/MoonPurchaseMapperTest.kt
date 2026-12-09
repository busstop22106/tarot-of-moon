package com.tarot.of.moon.core.billing

import com.tarot.of.moon.core.domain.MoonBillingState
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.MoonThemeProducts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonPurchaseMapperTest {

    @Test
    fun resolvesIndividualOneTimeThemeProductsAndCollectorBundle() {
        val single = MoonPurchaseMapper.resolveEntitlements(
            listOf(MoonThemeProducts.productIdFor(MoonThemeId.CRIMSON_ECLIPSE)!!),
        )
        assertFalse(single.unlockAll)
        assertEquals(setOf(MoonThemeId.CRIMSON_ECLIPSE), single.unlockedThemes)
        assertTrue(single.hasAny)

        val bundle = MoonPurchaseMapper.resolveEntitlements(
            listOf(MoonThemeProducts.BUNDLE_PRODUCT_ID),
        )
        assertTrue(bundle.unlockAll)
        assertTrue(bundle.unlockedThemes.isEmpty())
        assertTrue(bundle.hasAny)

        val unknown = MoonPurchaseMapper.resolveEntitlements(listOf("unknown_sku"))
        assertFalse(unknown.hasAny)
    }

    @Test
    fun catalogMapsPaidThemesOnlyAndFormatsStorePricesWithFallback() {
        assertNull(MoonThemeProducts.productIdFor(MoonThemeId.MIDNIGHT_MOON))
        assertEquals(4, MoonThemeProducts.allOneTimeProductIds.size)

        val crimsonId = MoonThemeProducts.productIdFor(MoonThemeId.CRIMSON_ECLIPSE)!!
        val sakuraId = MoonThemeProducts.productIdFor(MoonThemeId.SAKURA_DAWN)!!
        val state = MoonBillingState(
            formattedPrices = mapOf(crimsonId to "$0.99"),
        )
        assertEquals("$0.99", state.formattedPriceFor(crimsonId, "₩900"))
        assertEquals("₩900", state.formattedPriceFor(sakuraId, "₩900"))
    }
}
