package com.tarot.of.moon.feature.draw

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.designsystem.card.CARD_RATIO
import com.tarot.of.moon.core.designsystem.card.CardBackImage
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LunarOrbitalShuffleOverlay(
    progress: Float,
    theme: MoonThemeSpec = LocalMoonTheme.current,
    modifier: Modifier = Modifier,
) {
    val t = progress.coerceIn(0f, 1f)
    val density = LocalDensity.current.density

    // Smoothly opens from center (0..0.18), orbits (0.18..0.60), then gathers cleanly into the center deck (0.60..1.0)
    val orbitEnvelope = when {
        t < 0.18f -> {
            val u = t / 0.18f
            1f - (1f - u) * (1f - u) * (1f - u)
        }
        t < 0.60f -> 1f
        else -> {
            val u = ((t - 0.60f) / 0.40f).coerceIn(0f, 1f)
            val eased = u * u * (3f - 2f * u)
            1f - eased
        }
    }

    // Decelerating spin: fast & fluid early, settles upright as t -> 1
    val spinEase = 1f - (1f - t) * (1f - t)
    val spinAngle = spinEase * (2.5f * PI.toFloat())
    val tiltWeight = orbitEnvelope
    val labelAlpha = when {
        t < 0.15f -> t / 0.15f
        t < 0.72f -> 1f
        else -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
    }
    // At the very end (0.86..1.0), crossfade seamlessly with the center stack of LazyRow
    val overlayFadeOut = if (t > 0.86f) ((1f - t) / 0.14f).coerceIn(0f, 1f) else 1f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val cardCount = 10
        for (i in 0 until cardCount) {
            val baseAng = i * (2f * PI.toFloat() / cardCount)
            val ang = baseAng + spinAngle
            val rx = cos(ang) * 116f * orbitEnvelope
            val ry = sin(ang) * 44f * orbitEnvelope
            val depthFactor = (sin(ang) + 1f) * 0.5f
            val orbitScale = 0.74f + 0.30f * depthFactor
            val convergedScale = 1.10f
            val finalScale = orbitScale * orbitEnvelope + convergedScale * (1f - orbitEnvelope)
            val depthAlpha = ((0.42f + 0.58f * depthFactor) * orbitEnvelope + (1f - orbitEnvelope)) * overlayFadeOut

            CardBackImage(
                sampleSize = 2,
                theme = theme,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(CARD_RATIO)
                    .graphicsLayer {
                        translationX = rx * density
                        translationY = ry * density
                        rotationZ = (sin(ang) * 22f) * tiltWeight
                        scaleX = finalScale
                        scaleY = finalScale
                        alpha = depthAlpha
                    },
            )
        }

        Column(
            modifier = Modifier
                .padding(top = 220.dp)
                .graphicsLayer { alpha = labelAlpha },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "별빛을 엮는 중",
                fontFamily = DisplaySerif,
                fontSize = 15.sp,
                letterSpacing = 2.sp,
                color = theme.uiAccentPrimary,
            )
        }
    }
}
