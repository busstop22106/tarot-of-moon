package com.tarot.of.moon

import com.tarot.of.moon.feature.settings.formatMoonAppVersionName
import org.junit.Assert.assertEquals
import org.junit.Test

class MoonVersionFormatTest {

    @Test
    fun versionCodeMapsToExpectedVersionName() {
        assertEquals("1.0.1", formatMoonAppVersionName(1L))
        assertEquals("1.0.2", formatMoonAppVersionName(2L))
        assertEquals("1.0.9", formatMoonAppVersionName(9L))
        assertEquals("1.1.0", formatMoonAppVersionName(10L))
        assertEquals("1.1.1", formatMoonAppVersionName(11L))
        assertEquals("1.9.9", formatMoonAppVersionName(99L))
        assertEquals("2.0.0", formatMoonAppVersionName(100L))
    }
}
