package com.tarot.of.moon

import com.tarot.of.moon.core.designsystem.performance.MoonPerformanceProfile
import com.tarot.of.moon.core.designsystem.performance.MoonPerformanceTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonPerformanceProfileTest {

    @Test
    fun flagshipHardwareResolvesToStandard() {
        val profile = MoonPerformanceProfile.resolve(
            isLowRamDevice = false,
            totalRamBytes = 8_000_000_000L,
            cpuCores = 8,
            isPowerSaveMode = false,
            animatorDurationScale = 1f,
        )
        assertEquals(MoonPerformanceTier.STANDARD, profile.tier)
        assertEquals(60, profile.targetBackgroundFps)
        assertEquals(60, profile.readingPhaseBackgroundFps)
        assertTrue(profile.enableCardLevitation)
    }

    @Test
    fun lowRamOrPowerSaveResolvesToLowSpec() {
        val lowRam = MoonPerformanceProfile.resolve(
            isLowRamDevice = true,
            totalRamBytes = 4_000_000_000L,
            cpuCores = 8,
            isPowerSaveMode = false,
            animatorDurationScale = 1f,
        )
        assertEquals(MoonPerformanceTier.LOW_SPEC, lowRam.tier)
        assertEquals(24, lowRam.targetBackgroundFps)
        assertEquals(0, lowRam.readingPhaseBackgroundFps)
        assertFalse(lowRam.enableCardLevitation)

        val smallMemory = MoonPerformanceProfile.resolve(
            isLowRamDevice = false,
            totalRamBytes = 3_000_000_000L,
            cpuCores = 8,
            isPowerSaveMode = false,
            animatorDurationScale = 1f,
        )
        assertEquals(MoonPerformanceTier.LOW_SPEC, smallMemory.tier)

        val quadCore = MoonPerformanceProfile.resolve(
            isLowRamDevice = false,
            totalRamBytes = 6_000_000_000L,
            cpuCores = 4,
            isPowerSaveMode = false,
            animatorDurationScale = 1f,
        )
        assertEquals(MoonPerformanceTier.LOW_SPEC, quadCore.tier)

        val powerSave = MoonPerformanceProfile.resolve(
            isLowRamDevice = false,
            totalRamBytes = 8_000_000_000L,
            cpuCores = 8,
            isPowerSaveMode = true,
            animatorDurationScale = 1f,
        )
        assertEquals(MoonPerformanceTier.LOW_SPEC, powerSave.tier)
    }

    @Test
    fun zeroAnimatorScaleResolvesToReduced() {
        val reduced = MoonPerformanceProfile.resolve(
            isLowRamDevice = false,
            totalRamBytes = 12_000_000_000L,
            cpuCores = 8,
            isPowerSaveMode = false,
            animatorDurationScale = 0f,
        )
        assertEquals(MoonPerformanceTier.REDUCED, reduced.tier)
        assertEquals(0, reduced.targetBackgroundFps)
        assertFalse(reduced.enableAmbientMotion)
        assertFalse(reduced.enablePortalAmbientMotion)
    }
}
