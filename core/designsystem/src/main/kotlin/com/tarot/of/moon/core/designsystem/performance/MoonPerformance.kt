package com.tarot.of.moon.core.designsystem.performance

import android.app.ActivityManager
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

enum class MoonPerformanceTier {
    STANDARD,
    LOW_SPEC,
    REDUCED,
}

@Immutable
data class MoonPerformanceProfile(
    val tier: MoonPerformanceTier,
    val targetBackgroundFps: Int,
    val readingPhaseBackgroundFps: Int,
    val starCount: Int,
    val sakuraCount: Int,
    val auroraRibbons: Int,
    val auroraSteps: Int,
    val portalStarCount: Int,
    val enableAmbientMotion: Boolean,
    val enableSubtleGlowLayers: Boolean,
    val enableCardLevitation: Boolean,
    val enablePortalAmbientMotion: Boolean,
) {
    val isLowSpecOrReduced: Boolean get() = tier != MoonPerformanceTier.STANDARD

    companion object {
        private const val LOW_RAM_THRESHOLD_BYTES = 3_500_000_000L
        private const val LOW_CORE_THRESHOLD = 4

        val Standard = MoonPerformanceProfile(
            tier = MoonPerformanceTier.STANDARD,
            targetBackgroundFps = 60,
            readingPhaseBackgroundFps = 20,
            starCount = 44,
            sakuraCount = 28,
            auroraRibbons = 3,
            auroraSteps = 32,
            portalStarCount = 28,
            enableAmbientMotion = true,
            enableSubtleGlowLayers = true,
            enableCardLevitation = true,
            enablePortalAmbientMotion = true,
        )

        val LowSpec = MoonPerformanceProfile(
            tier = MoonPerformanceTier.LOW_SPEC,
            targetBackgroundFps = 24,
            readingPhaseBackgroundFps = 0,
            starCount = 22,
            sakuraCount = 12,
            auroraRibbons = 2,
            auroraSteps = 18,
            portalStarCount = 14,
            enableAmbientMotion = true,
            enableSubtleGlowLayers = false,
            enableCardLevitation = false,
            enablePortalAmbientMotion = true,
        )

        val Reduced = MoonPerformanceProfile(
            tier = MoonPerformanceTier.REDUCED,
            targetBackgroundFps = 0,
            readingPhaseBackgroundFps = 0,
            starCount = 26,
            sakuraCount = 12,
            auroraRibbons = 2,
            auroraSteps = 18,
            portalStarCount = 16,
            enableAmbientMotion = false,
            enableSubtleGlowLayers = false,
            enableCardLevitation = false,
            enablePortalAmbientMotion = false,
        )

        fun resolve(
            isLowRamDevice: Boolean,
            totalRamBytes: Long,
            cpuCores: Int,
            isPowerSaveMode: Boolean,
            animatorDurationScale: Float,
        ): MoonPerformanceProfile {
            if (animatorDurationScale <= 0f) {
                return Reduced
            }
            val isConstrainedHardware = isLowRamDevice ||
                (totalRamBytes in 1L..LOW_RAM_THRESHOLD_BYTES) ||
                (cpuCores in 1..LOW_CORE_THRESHOLD)
            return if (isConstrainedHardware || isPowerSaveMode) {
                LowSpec
            } else {
                Standard
            }
        }

        fun detect(context: Context): MoonPerformanceProfile {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val isLowRam = activityManager?.isLowRamDevice == true
            val totalRamBytes = runCatching {
                val memInfo = ActivityManager.MemoryInfo()
                activityManager?.getMemoryInfo(memInfo)
                memInfo.totalMem
            }.getOrDefault(0L)
            val cpuCores = Runtime.getRuntime().availableProcessors()
            val isPowerSave = runCatching { powerManager?.isPowerSaveMode == true }.getOrDefault(false)
            val animatorScale = runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                )
            }.getOrDefault(1f)

            return resolve(
                isLowRamDevice = isLowRam,
                totalRamBytes = totalRamBytes,
                cpuCores = cpuCores,
                isPowerSaveMode = isPowerSave,
                animatorDurationScale = animatorScale,
            )
        }
    }
}

val LocalMoonPerformance = staticCompositionLocalOf { MoonPerformanceProfile.Standard }
