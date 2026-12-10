package com.tarot.of.moon.feature.sanctuary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.tarot.of.moon.core.designsystem.performance.LocalMoonPerformance
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import com.tarot.of.moon.core.domain.WorldThemeEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal const val PORTAL_HEXAGON_RATIO = 1.1547005f

internal val PortalHexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.50f, 0f)
    lineTo(w, h * 0.25f)
    lineTo(w, h * 0.75f)
    lineTo(w * 0.50f, h)
    lineTo(0f, h * 0.75f)
    lineTo(0f, h * 0.25f)
    close()
}

@Composable
internal fun SanctuaryTopCrescentMoon(
    moonColor: Color,
    moonTheme: MoonThemeSpec,
    breatheProvider: () -> Float,
    starClockProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val sparklePath = remember { Path() }
    val isEclipse = moonTheme.worldEffect == WorldThemeEffect.ECLIPSE_EMBERS
    Canvas(modifier = modifier) {
        val breathe = breatheProvider()
        val starClock = starClockProvider()
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val moonR = minOf(size.width, size.height) * 0.23f
        val haloR = minOf(size.width, size.height) * 0.49f
        if (isEclipse) {
            val haloPulseA = (sin(starClock * 4f) + 1f) * 0.5f
            val haloPulseB = (sin(starClock * 4f + PI.toFloat()) + 1f) * 0.5f

            // Animated crimson-amber moon halo (달무리 애니메이션)
            val dynamicHaloR = haloR * (0.98f + breathe * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moonTheme.haloPrimary.copy(alpha = 0.52f + breathe * 0.20f),
                        moonTheme.haloSecondary.copy(alpha = 0.24f + haloPulseA * 0.12f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = dynamicHaloR,
                ),
                radius = dynamicHaloR,
                center = center,
            )

            // Rippling dual corona halo rings expanding softly around the eclipsed moon
            drawCircle(
                color = moonTheme.haloPrimary.copy(alpha = (1f - haloPulseA) * 0.42f),
                radius = moonR * (1.16f + haloPulseA * 0.58f),
                center = center,
                style = Stroke(width = (1.6f - haloPulseA * 0.9f).coerceAtLeast(0.5f).dp.toPx()),
            )
            drawCircle(
                color = moonTheme.haloSecondary.copy(alpha = (1f - haloPulseB) * 0.34f),
                radius = moonR * (1.16f + haloPulseB * 0.58f),
                center = center,
                style = Stroke(width = (1.4f - haloPulseB * 0.8f).coerceAtLeast(0.5f).dp.toPx()),
            )

            // Total Lunar Eclipse disc: fiery corona rim + deep obsidian eclipsed core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moonTheme.moonCoreHighlight.copy(alpha = 0.88f),
                        moonTheme.haloPrimary.copy(alpha = 0.82f),
                        moonTheme.haloSecondary.copy(alpha = 0.28f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = moonR * 1.24f,
                ),
                radius = moonR * 1.24f,
                center = center,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0A0206),
                        moonTheme.moonShadowColor,
                        Color(0xFF3E0A18),
                    ),
                    center = center,
                    radius = moonR * 0.95f,
                ),
                radius = moonR * 0.95f,
                center = center,
            )
            drawCircle(
                color = moonTheme.moonCoreHighlight.copy(alpha = 0.72f + breathe * 0.24f),
                radius = moonR * 0.99f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Subtle diamond-ring corona glint shimmering gently along the upper-left eclipse rim
            val glintAngle = -2.25f + sin(starClock * 2f) * 0.16f
            val glintCenter = Offset(
                center.x + cos(glintAngle) * moonR * 0.99f,
                center.y + sin(glintAngle) * moonR * 0.99f,
            )
            val glintR = moonR * (0.28f + 0.14f * haloPulseA)
            drawVistaStarSparkle(
                sparklePath,
                glintCenter,
                glintR,
                moonTheme.moonCoreHighlight.copy(alpha = 0.65f + 0.30f * haloPulseA),
            )
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moonColor.copy(alpha = 0.34f + breathe * 0.10f),
                        moonColor.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = haloR,
                ),
                radius = haloR,
                center = center,
            )
            val bounds = Rect(
                center.x - moonR * 1.35f,
                center.y - moonR * 1.35f,
                center.x + moonR * 1.35f,
                center.y + moonR * 1.35f,
            )
            with(drawContext.canvas.nativeCanvas) {
                val checkpoint = saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, null)
                rotate(degrees = -26f, pivot = center) {
                    drawCircle(color = moonColor, radius = moonR, center = center)
                    drawCircle(
                        color = Color.Black,
                        radius = moonR * 0.84f,
                        center = Offset(center.x + moonR * 0.36f, center.y - moonR * 0.14f),
                        blendMode = BlendMode.DstOut,
                    )
                }
                restoreToCount(checkpoint)
            }
        }
    }
}

internal data class ChapterVistaTheme(
    val numeral: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val moonColor: Color,
    val accentGlow: Color,
    val stoneTop: Color,
    val stoneLeft: Color,
    val stoneRight: Color,
)

internal val chapterThemes = listOf(
    // I · 흐름
    ChapterVistaTheme(
        numeral = "I",
        skyTop = Color(0xFF0A102B),
        skyMid = Color(0xFF1B2352),
        skyHorizon = Color(0xFF4D3B6E),
        moonColor = Color(0xFFE4E1F8),
        accentGlow = Color(0xFF8B7EE8),
        stoneTop = Color(0xFFEDE0D4),
        stoneLeft = Color(0xFF887CAE),
        stoneRight = Color(0xFF3E3D6B),
    ),
    // II · 애정
    ChapterVistaTheme(
        numeral = "II",
        skyTop = Color(0xFF130B29),
        skyMid = Color(0xFF2B1C4B),
        skyHorizon = Color(0xFF723F64),
        moonColor = Color(0xFFF6BBD7),
        accentGlow = Color(0xFFD68B9C),
        stoneTop = Color(0xFFF5DFD8),
        stoneLeft = Color(0xFFC2798F),
        stoneRight = Color(0xFF532F4D),
    ),
    // III · 성취
    ChapterVistaTheme(
        numeral = "III",
        skyTop = Color(0xFF071124),
        skyMid = Color(0xFF142748),
        skyHorizon = Color(0xFF314D69),
        moonColor = Color(0xFFA8D8FF),
        accentGlow = Color(0xFF7EAEE8),
        stoneTop = Color(0xFFF2E6CD),
        stoneLeft = Color(0xFF7893B0),
        stoneRight = Color(0xFF283C5C),
    ),
    // IV · 금전
    ChapterVistaTheme(
        numeral = "IV",
        skyTop = Color(0xFF061317),
        skyMid = Color(0xFF0E2A2D),
        skyHorizon = Color(0xFF285549),
        moonColor = Color(0xFFFFD05B),
        accentGlow = Color(0xFFE5C16C),
        stoneTop = Color(0xFFF0E5C8),
        stoneLeft = Color(0xFF5D8F7F),
        stoneRight = Color(0xFF1E3E3B),
    ),
)

@Composable
internal fun ChamberWallBackdrop(
    rel: Float,
    focus: Float,
    theme: ChapterVistaTheme,
    moonTheme: MoonThemeSpec,
    breatheProvider: () -> Float,
    portalWidthDp: Float,
    portalHeightDp: Float,
    portalCenterYFraction: Float,
    modifier: Modifier = Modifier,
) {
    val perf = LocalMoonPerformance.current
    val linePath = remember { Path() }
    Canvas(modifier = modifier) {
        val breathe = breatheProvider()
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * portalCenterYFraction
        val pw = portalWidthDp.dp.toPx()
        val ph = portalHeightDp.dp.toPx()

        if (perf.enableSubtleGlowLayers || focus > 0.25f) {
            val portalGlowColor = lerp(theme.accentGlow, moonTheme.haloPrimary, 0.38f)
            val glowAlpha = (0.14f + focus * 0.24f + breathe * 0.05f * focus)
            val glowRadius = pw * 1.04f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to portalGlowColor.copy(alpha = glowAlpha),
                    0.55f to portalGlowColor.copy(alpha = glowAlpha * 0.36f),
                    1.0f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = Offset(cx, cy),
            )
        }

        val frameColor = moonTheme.uiTextSilver.copy(alpha = 0.14f + focus * 0.42f)
        val accentFrame = lerp(moonTheme.uiAccentPrimary, moonTheme.cardFrontFramePrimary, 0.45f)
            .copy(alpha = focus * 0.65f)

        for ((scale, strokeDp) in listOf(1.08f to 1.3f, 1.20f to 0.9f)) {
            val fw = pw * scale
            val fh = ph * scale
            linePath.reset()
            linePath.moveTo(cx, cy - fh * 0.5f)
            linePath.lineTo(cx + fw * 0.5f, cy - fh * 0.25f)
            linePath.lineTo(cx + fw * 0.5f, cy + fh * 0.25f)
            linePath.lineTo(cx, cy + fh * 0.5f)
            linePath.lineTo(cx - fw * 0.5f, cy + fh * 0.25f)
            linePath.lineTo(cx - fw * 0.5f, cy - fh * 0.25f)
            linePath.close()
            drawPath(
                path = linePath,
                color = if (scale < 1.12f) accentFrame.copy(alpha = 0.2f + focus * 0.45f) else frameColor,
                style = Stroke(width = strokeDp.dp.toPx()),
            )
        }
    }
}

@Composable
internal fun PortalNightSkyVista(
    chapterIndex: Int,
    theme: ChapterVistaTheme,
    moonTheme: MoonThemeSpec,
    parallaxShift: Float,
    starClockProvider: () -> Float,
    breatheProvider: () -> Float,
    penroseRotationProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier,
) {
    val perf = LocalMoonPerformance.current
    val stars = remember(chapterIndex, perf.portalStarCount) {
        val rng = Random(4200 + chapterIndex * 137)
        List(perf.portalStarCount) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat() * 0.62f,
                0.8f + rng.nextFloat() * 1.4f,
            )
        }
    }
    val polyPath = remember { Path() }
    val streamPath = remember { Path() }
    val auxPath = remember { Path() }

    Canvas(modifier = modifier) {
        val starClock = starClockProvider()
        val breathe = breatheProvider()
        val penroseRotationDeg = penroseRotationProvider()
        val w = size.width
        val h = size.height
        val shiftX = parallaxShift * 28.dp.toPx()

        val skyTopCol = lerp(theme.skyTop, moonTheme.skyStops[0], 0.36f)
        val skyMidCol = lerp(theme.skyMid, moonTheme.skyStops[2], 0.34f)
        val skyHorizonCol = lerp(theme.skyHorizon, moonTheme.skyStops[3], 0.32f)
        drawRect(
            brush = Brush.verticalGradient(
                0.00f to skyTopCol,
                0.26f to lerp(skyTopCol, skyMidCol, 0.45f),
                0.52f to skyMidCol,
                0.76f to lerp(skyMidCol, skyHorizonCol, 0.48f),
                1.00f to skyHorizonCol,
                startY = 0f,
                endY = h,
            ),
        )

        stars.forEachIndexed { i, (nx, ny, rDp) ->
            val sx = ((nx * w + shiftX * 0.35f) % w + w) % w
            val sy = ny * h
            val twinkle = 0.35f + 0.65f * ((sin(starClock * (1 + (i % 3)) + i) + 1f) * 0.5f)
            drawCircle(
                color = MoonColors.MoonCream.copy(alpha = twinkle * 0.85f),
                radius = rDp.dp.toPx(),
                center = Offset(sx, sy),
            )
        }

        val archBaseX = w * 0.5f + shiftX * 0.9f
        val unit = w * 0.145f
        when (chapterIndex) {
            0 -> {
                // Monument Valley Impossible Penrose Triangle ("흐름") — wider spread, same beam thickness, seamless surface fills
                val twinkleA = (sin(starClock * 6f) + 1f) * 0.5f
                val twinkleB = (sin(starClock * 8f + 1.5f) + 1f) * 0.5f

                val penroseR = unit * 2.48f
                val penroseCx = archBaseX
                val penroseCy = h * 0.50f

                // Serene moonlight aura softly illuminating behind the Penrose triangle monument
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            theme.accentGlow.copy(alpha = 0.28f + breathe * 0.10f),
                            theme.moonColor.copy(alpha = 0.14f * twinkleA),
                            Color.Transparent,
                        ),
                        center = Offset(archBaseX, penroseCy),
                        radius = penroseR * 1.26f,
                    ),
                    radius = penroseR * 1.26f,
                    center = Offset(archBaseX, penroseCy),
                )

                rotate(degrees = penroseRotationDeg, pivot = Offset(penroseCx, penroseCy)) {
                    drawMonumentPenroseTriangle(
                        mergedPath = polyPath,
                        partPathA = streamPath,
                        partPathB = auxPath,
                        cx = penroseCx,
                        cy = penroseCy,
                        radius = penroseR,
                        theme = theme,
                    )
                }

                // Clean minimal twinkling stars matching Love, Achievement & Wealth vistas
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX - unit * 1.48f, h * 0.30f),
                    (2.8f + twinkleB * 1.3f).dp.toPx(),
                    theme.moonColor.copy(alpha = 0.55f + twinkleB * 0.40f),
                )
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX + unit * 1.44f, h * 0.68f),
                    (3.1f + twinkleA * 1.5f).dp.toPx(),
                    Color.White.copy(alpha = 0.62f + twinkleA * 0.36f),
                )
            }

            1 -> {
                // Monument Valley Isometric Rose-Stone Altar + Clean Modern 3D Crystal Heart Monument
                val twinkleA = (sin(starClock * 6f) + 1f) * 0.5f
                val twinkleB = (sin(starClock * 8f + 1.5f) + 1f) * 0.5f

                // Stepped isometric stone pedestal matching Achievement & Wealth vistas
                drawVistaIsoBox(polyPath, archBaseX, h * 0.82f, unit * 2.10f, unit * 1.35f, unit * 0.44f, theme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.72f, unit * 1.40f, unit * 0.92f, unit * 0.40f, theme)

                val twoPi = 2f * kotlin.math.PI.toFloat()
                val beatPhase = ((starClock * 12f) % twoPi) / twoPi
                val beatPulse = when {
                    beatPhase < 0.18f -> sin((beatPhase / 0.18f) * kotlin.math.PI.toFloat())
                    beatPhase in 0.22f..0.38f ->
                        0.68f * sin(((beatPhase - 0.22f) / 0.16f) * kotlin.math.PI.toFloat())
                    else -> 0f
                }
                val beatScale = 1f + 0.09f * beatPulse

                val heartCx = archBaseX
                val heartCy = h * 0.415f
                val hs = unit * 1.38f * beatScale

                // Soft ruby-red aura behind the floating crystal heart
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE02434).copy(alpha = 0.26f + 0.12f * beatPulse + breathe * 0.08f),
                            theme.moonColor.copy(alpha = 0.12f * twinkleA),
                            Color.Transparent,
                        ),
                        center = Offset(heartCx, heartCy),
                        radius = hs * 1.85f,
                    ),
                    radius = hs * 1.85f,
                    center = Offset(heartCx, heartCy),
                )

                // Soft ambient shadow cast onto the top stone altar beneath the crystal heart tip
                val shadowW = unit * (1.22f + 0.14f * beatPulse)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(theme.stoneRight.copy(alpha = 0.55f + 0.10f * beatPulse), Color.Transparent),
                        center = Offset(heartCx, h * 0.628f),
                        radius = shadowW * 0.54f,
                    ),
                    topLeft = Offset(heartCx - shadowW * 0.5f, h * 0.606f),
                    size = Size(shadowW, unit * 0.44f),
                )

                drawMonumentFacetedHeart(
                    path = polyPath,
                    cx = heartCx,
                    cy = heartCy,
                    hs = hs,
                )

                // Clean minimal twinkling stars matching Achievement & Wealth
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX - unit * 1.18f, h * 0.53f),
                    (2.8f + twinkleB * 1.3f).dp.toPx(),
                    theme.moonColor.copy(alpha = 0.55f + twinkleB * 0.40f),
                )
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX + unit * 1.16f, h * 0.34f),
                    (3.1f + twinkleA * 1.5f).dp.toPx(),
                    Color.White.copy(alpha = 0.62f + twinkleA * 0.36f),
                )
            }

            2 -> {
                drawVistaIsoBox(polyPath, archBaseX, h * 0.82f, unit * 2.25f, unit * 1.45f, unit * 0.48f, theme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.71f, unit * 1.60f, unit * 1.05f, unit * 0.46f, theme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.61f, unit * 1.02f, unit * 0.68f, unit * 0.45f, theme)

                val spireBaseY = h * 0.58f
                val spireTipY = h * 0.34f
                val spireW = unit * 0.42f
                polyPath.reset()
                polyPath.moveTo(archBaseX, spireTipY)
                polyPath.lineTo(archBaseX - spireW, spireBaseY)
                polyPath.lineTo(archBaseX, spireBaseY + unit * 0.13f)
                polyPath.close()
                drawPath(polyPath, theme.stoneLeft)

                polyPath.reset()
                polyPath.moveTo(archBaseX, spireTipY)
                polyPath.lineTo(archBaseX + spireW, spireBaseY)
                polyPath.lineTo(archBaseX, spireBaseY + unit * 0.13f)
                polyPath.close()
                drawPath(polyPath, theme.stoneRight)

                // Twinkling Starlight above the Spire
                val starCenter = Offset(archBaseX, h * 0.24f)
                val twinkleA = (sin(starClock * 6f) + 1f) * 0.5f
                val twinkleB = (sin(starClock * 10f + 1.2f) + 1f) * 0.5f
                val starR = unit * (0.38f + twinkleA * 0.18f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MoonColors.CrescentGold.copy(alpha = 0.36f + twinkleA * 0.42f),
                            theme.accentGlow.copy(alpha = 0.18f * twinkleB),
                            Color.Transparent,
                        ),
                        center = starCenter,
                        radius = starR * 2.6f,
                    ),
                    radius = starR * 2.6f,
                    center = starCenter,
                )

                // Diagonal thin diffraction rays rotating/twinkling behind the main 4-point star
                val diagR = unit * (0.24f + twinkleB * 0.22f)
                val d = diagR * 0.707f
                drawLine(
                    color = Color(0xFFFFF6D6).copy(alpha = 0.35f + twinkleB * 0.55f),
                    start = Offset(starCenter.x - d, starCenter.y - d),
                    end = Offset(starCenter.x + d, starCenter.y + d),
                    strokeWidth = 1.1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color(0xFFFFF6D6).copy(alpha = 0.35f + twinkleB * 0.55f),
                    start = Offset(starCenter.x + d, starCenter.y - d),
                    end = Offset(starCenter.x - d, starCenter.y + d),
                    strokeWidth = 1.1.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                drawVistaStarSparkle(
                    polyPath,
                    starCenter,
                    starR,
                    Color(0xFFFFF4CE).copy(alpha = 0.84f + twinkleA * 0.16f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f + twinkleA * 0.35f),
                    radius = starR * 0.22f,
                    center = starCenter,
                )

                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX - unit * 1.15f, h * 0.55f),
                    (3.0f + twinkleB * 1.4f).dp.toPx(),
                    theme.moonColor.copy(alpha = 0.55f + twinkleB * 0.42f),
                )
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX + unit * 1.10f, h * 0.41f),
                    (3.2f + twinkleA * 1.6f).dp.toPx(),
                    Color.White.copy(alpha = 0.60f + twinkleA * 0.38f),
                )
            }

            else -> {
                // Monument Valley Architectural Jade-and-Ivory Treasure Vault brimming with Matte Gold Coins
                val sparkleA = (sin(starClock * 6f) + 1f) * 0.5f
                val sparkleB = (sin(starClock * 8f + 1.6f) + 1f) * 0.5f
                val sparkleC = (sin(starClock * 10f + 3.4f) + 1f) * 0.5f
                val sparkleD = (sin(starClock * 7f + 4.9f) + 1f) * 0.5f

                // True 30-degree isometric axes: distinctly wide front face (isoD > isoW) so it reads unmistakably as a Treasure Chest
                val cx = archBaseX + unit * 0.26f
                val isoD = unit * 2.12f
                val isoW = unit * 1.18f
                val lx = isoD * 0.866f
                val ly = isoD * 0.50f
                val rx = isoW * 0.866f
                val ry = isoW * 0.50f
                val boxH = unit * 0.94f

                val bF = Offset(cx, h * 0.785f)
                val bL = Offset(bF.x - lx, bF.y - ly)
                val bR = Offset(bF.x + rx, bF.y - ry)
                val rF = Offset(bF.x, bF.y - boxH)
                val rL = Offset(bL.x, bL.y - boxH)
                val rR = Offset(bR.x, bR.y - boxH)
                val rB = Offset(rF.x - lx + rx, rF.y - ly - ry)

                // Uniform Monument Valley carved masonry rim inset on all 4 sides
                val cCenterTop = Offset((rF.x + rB.x) * 0.5f, (rF.y + rB.y) * 0.5f)
                val uRim = (rF - rL) * 0.085f
                val vRim = (rR - rF) * 0.155f
                val inL = rL + uRim + vRim
                val inF = rF - uRim + vRim
                val inR = rR - uRim - vRim
                val inB = rB + uRim - vRim

                val stoneTop = theme.stoneTop
                val stoneLeft = theme.stoneLeft
                val stoneRight = theme.stoneRight
                val stoneLeftDeep = lerp(stoneLeft, stoneRight, 0.28f)
                val stoneRightDeep = lerp(stoneRight, Color(0xFF061317), 0.34f)
                val vaultDark = Color(0xFF0A1918)
                val goldBright = Color(0xFFFFF4BD)
                val goldMain = Color(0xFFEAC25A)
                val goldEdge = Color(0xFFB38028)

                // Soft Monument Valley sanctuary halo behind the wider open vault
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            goldMain.copy(alpha = 0.28f + breathe * 0.12f),
                            theme.accentGlow.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = Offset(archBaseX, rF.y - boxH * 0.42f),
                        radius = unit * 2.85f,
                    ),
                    radius = unit * 2.85f,
                    center = Offset(archBaseX, rF.y - boxH * 0.42f),
                )

                // Crisp soft ground shadow beneath the wider rectangular chest base
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x88040C10), Color.Transparent),
                        center = Offset(archBaseX, bF.y - unit * 0.24f),
                        radius = lx * 1.15f,
                    ),
                    topLeft = Offset(archBaseX - lx * 1.08f, bF.y - unit * 0.58f),
                    size = Size(lx * 2.16f, unit * 0.76f),
                )

                // 1. Clean 3D-Projected Semicircular Barrel-Vaulted Monument Valley Lid (no cluttered straps)
                val openRad = 102f * PI.toFloat() / 180f
                val dvChord = -cos(openRad)
                val dzChord = sin(openRad)
                val dvOut = sin(openRad)
                val dzOut = cos(openRad)
                val rBarrel = isoW * 0.5f
                val vMid = isoW + dvChord * rBarrel
                val zMid = boxH + dzChord * rBarrel

                fun isoPt(u: Float, v: Float, z: Float): Offset = Offset(
                    x = bF.x + (u - isoD) * 0.866f + v * 0.866f,
                    y = bF.y + (u - isoD) * 0.500f - v * 0.500f - z,
                )

                fun barrelPt(u: Float, th: Float): Offset {
                    val c = cos(th)
                    val s = sin(th)
                    val v = vMid - c * dvChord * rBarrel + s * dvOut * rBarrel
                    val z = zMid - c * dzChord * rBarrel + s * dzOut * rBarrel
                    return isoPt(u, v, z)
                }

                val lTopB = barrelPt(0f, PI.toFloat())
                val lTopR = barrelPt(isoD, PI.toFloat())

                // Find exact upper silhouette tangent angle along the barrel semicircle
                val barrelSteps = 24
                var silTh = PI.toFloat() * 0.72f
                var bestSilProj = Float.NEGATIVE_INFINITY
                for (k in 0..barrelSteps) {
                    val th = k.toFloat() * PI.toFloat() / barrelSteps
                    val pt = barrelPt(0f, th)
                    val proj = pt.x * 0.5f - pt.y * 0.866f
                    if (proj > bestSilProj) {
                        bestSilProj = proj
                        silTh = th
                    }
                }
                val ridgeMid = barrelPt(isoD * 0.5f, silTh)
                val topLipMid = Offset((lTopB.x + lTopR.x) * 0.5f, (lTopB.y + lTopR.y) * 0.5f)

                // Outer curved barrel dome roof (single seamless curved polygon from upper silhouette down to front lip)
                polyPath.reset()
                polyPath.moveTo(lTopB.x, lTopB.y)
                polyPath.lineTo(lTopR.x, lTopR.y)
                for (k in barrelSteps downTo 0) {
                    val th = silTh + (PI.toFloat() - silTh) * (k.toFloat() / barrelSteps)
                    val pR = barrelPt(isoD, th)
                    polyPath.lineTo(pR.x, pR.y)
                }
                for (k in 0..barrelSteps) {
                    val th = silTh + (PI.toFloat() - silTh) * (k.toFloat() / barrelSteps)
                    val p0 = barrelPt(0f, th)
                    polyPath.lineTo(p0.x, p0.y)
                }
                polyPath.close()
                drawPath(
                    path = polyPath,
                    brush = Brush.linearGradient(
                        0.0f to stoneTop,
                        0.55f to lerp(stoneTop, stoneLeft, 0.28f),
                        1.0f to stoneLeft,
                        start = topLipMid,
                        end = ridgeMid,
                    ),
                )

                // Semicircular right barrel gable end wall
                polyPath.reset()
                val hingeR = barrelPt(isoD, 0f)
                polyPath.moveTo(hingeR.x, hingeR.y)
                for (k in 1..barrelSteps) {
                    val th = k.toFloat() * PI.toFloat() / barrelSteps
                    val pR = barrelPt(isoD, th)
                    polyPath.lineTo(pR.x, pR.y)
                }
                polyPath.close()
                drawPath(polyPath, stoneRight)

                // Clean concave dark underside inside the barrel lid with natural interior shadow depth
                val mouthMid = Offset((rB.x + lTopR.x) * 0.5f, (rB.y + lTopR.y) * 0.5f)
                polyPath.reset()
                polyPath.moveTo(rB.x, rB.y)
                polyPath.lineTo(rR.x, rR.y)
                polyPath.lineTo(lTopR.x, lTopR.y)
                polyPath.lineTo(lTopB.x, lTopB.y)
                polyPath.close()
                drawPath(
                    path = polyPath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF061211), Color(0xFF132E2B)),
                        center = mouthMid,
                        radius = isoD * 0.62f,
                    ),
                )

                // Crisp stone rim thickness around the inside mouth of the lid (matches Monument Valley masonry)
                val dMouthH = rR - rB
                val dMouthV = lTopB - rB
                val inLidBL = rB + dMouthH * 0.055f + dMouthV * 0.08f
                val inLidBR = rR - dMouthH * 0.055f + dMouthV * 0.08f
                val inLidTL = lTopB + dMouthH * 0.055f - dMouthV * 0.105f
                val inLidTR = lTopR - dMouthH * 0.055f - dMouthV * 0.105f

                polyPath.reset()
                polyPath.moveTo(lTopB.x, lTopB.y)
                polyPath.lineTo(lTopR.x, lTopR.y)
                polyPath.lineTo(inLidTR.x, inLidTR.y)
                polyPath.lineTo(inLidTL.x, inLidTL.y)
                polyPath.close()
                drawPath(polyPath, stoneTop)

                polyPath.reset()
                polyPath.moveTo(rB.x, rB.y)
                polyPath.lineTo(lTopB.x, lTopB.y)
                polyPath.lineTo(inLidTL.x, inLidTL.y)
                polyPath.lineTo(inLidBL.x, inLidBL.y)
                polyPath.close()
                drawPath(polyPath, lerp(stoneTop, stoneLeft, 0.20f))

                polyPath.reset()
                polyPath.moveTo(rR.x, rR.y)
                polyPath.lineTo(lTopR.x, lTopR.y)
                polyPath.lineTo(inLidTR.x, inLidTR.y)
                polyPath.lineTo(inLidBR.x, inLidBR.y)
                polyPath.close()
                drawPath(polyPath, lerp(stoneTop, stoneRight, 0.24f))

                // 2. Dark Vault Well & Back Stone Rim Bevels
                polyPath.reset()
                polyPath.moveTo(rB.x, rB.y)
                polyPath.lineTo(rR.x, rR.y)
                polyPath.lineTo(rF.x, rF.y)
                polyPath.lineTo(rL.x, rL.y)
                polyPath.close()
                drawPath(polyPath, vaultDark)

                // Back-left & back-right ivory stone top rim faces
                polyPath.reset()
                polyPath.moveTo(rL.x, rL.y)
                polyPath.lineTo(rB.x, rB.y)
                polyPath.lineTo(inB.x, inB.y)
                polyPath.lineTo(inL.x, inL.y)
                polyPath.close()
                drawPath(polyPath, stoneTop)

                polyPath.reset()
                polyPath.moveTo(rB.x, rB.y)
                polyPath.lineTo(rR.x, rR.y)
                polyPath.lineTo(inR.x, inR.y)
                polyPath.lineTo(inB.x, inB.y)
                polyPath.close()
                drawPath(polyPath, stoneTop)

                // 3. Brimming Heap of Gold Coins & 3 Faceted Jewels Across Full Wide Chest
                // (a, b) in isometric vault coordinates: (-, -) = back corner rB, (+, +) = front corner rF
                val coinRadius = unit * 0.25f
                val vaultItems = listOf(
                    // Back collar row across wide mouth
                    VaultTreasureItem(Offset(-0.56f, -0.68f), 0.20f, -8f),
                    VaultTreasureItem(Offset(-0.46f, -0.26f), 0.36f, 6f),
                    VaultTreasureItem(Offset(-0.48f, 0.16f), 0.34f, -6f),
                    VaultTreasureItem(Offset(-0.52f, 0.58f), 0.22f, 9f),
                    // Mid brimming mound spanning full width (plus Amethyst crystal nestled in upper mound)
                    VaultTreasureItem(Offset(-0.18f, -0.62f), 0.34f, 10f),
                    VaultTreasureItem(Offset(-0.16f, -0.22f), 0.56f, -4f),
                    VaultTreasureItem(Offset(-0.30f, 0.22f), 0.54f, -8f, gemType = 1),
                    VaultTreasureItem(Offset(-0.14f, 0.20f), 0.52f, 12f),
                    VaultTreasureItem(Offset(-0.16f, 0.62f), 0.30f, -10f),
                    // Tall central golden crown ridge + Ruby & Sapphire jewels peeking out
                    VaultTreasureItem(Offset(0.06f, -0.46f), 0.52f, -10f, gemType = 0),
                    VaultTreasureItem(Offset(0.08f, -0.44f), 0.42f, -12f),
                    VaultTreasureItem(Offset(0.06f, -0.02f), 0.74f, 4f),
                    VaultTreasureItem(Offset(0.08f, 0.40f), 0.48f, 10f),
                    VaultTreasureItem(Offset(0.24f, 0.34f), 0.56f, 12f, gemType = 2),
                    // Front interior row resting behind front ivory collar
                    VaultTreasureItem(Offset(0.42f, -0.64f), 0.26f, -6f),
                    VaultTreasureItem(Offset(0.42f, -0.24f), 0.42f, 8f),
                    VaultTreasureItem(Offset(0.38f, 0.18f), 0.42f, -4f),
                    VaultTreasureItem(Offset(0.42f, 0.60f), 0.30f, 13f),
                )
                for ((idx, item) in vaultItems.sortedBy { it.ab.x * ry + it.ab.y * ly }.withIndex()) {
                    val cPos = Offset(
                        x = cCenterTop.x - item.ab.x * (rx * 0.46f) + item.ab.y * (lx * 0.47f),
                        y = cCenterTop.y + item.ab.x * (ry * 0.46f) + item.ab.y * (ly * 0.47f) - (item.heightScale * unit * 0.48f),
                    )
                    when (item.gemType) {
                        0 -> drawMonumentVaultGem(
                            polyPath = polyPath,
                            center = cPos,
                            radius = unit * 0.22f,
                            tiltDeg = item.tilt,
                            highlight = Color(0xFFFFA6AE),
                            primary = Color(0xFFE6394A),
                            shade = Color(0xFF8C1422),
                            gleamAlpha = 0.65f + sparkleA * 0.35f,
                        )
                        1 -> drawMonumentVaultGem(
                            polyPath = polyPath,
                            center = cPos,
                            radius = unit * 0.21f,
                            tiltDeg = item.tilt,
                            highlight = Color(0xFFE3C9FF),
                            primary = Color(0xFF9F5FF5),
                            shade = Color(0xFF4F2191),
                            gleamAlpha = 0.65f + sparkleC * 0.35f,
                        )
                        2 -> drawMonumentVaultGem(
                            polyPath = polyPath,
                            center = cPos,
                            radius = unit * 0.22f,
                            tiltDeg = item.tilt,
                            highlight = Color(0xFFB5ECFF),
                            primary = Color(0xFF39A0F2),
                            shade = Color(0xFF154E8F),
                            gleamAlpha = 0.65f + sparkleB * 0.35f,
                        )
                        else -> {
                            val stackCount = if (item.heightScale > 0.48f) 2 else 1
                            for (layer in 0 until stackCount) {
                                val layerPos = Offset(cPos.x, cPos.y + (stackCount - 1 - layer) * 2.1.dp.toPx())
                                drawSculptedIsoCoin(
                                    polyPath = polyPath,
                                    center = layerPos,
                                    rx = coinRadius,
                                    tiltDeg = item.tilt,
                                    goldBright = goldBright,
                                    goldMain = goldMain,
                                    goldEdge = goldEdge,
                                    shimmerAlpha = if (idx % 3 == 0) 0.56f + sparkleA * 0.40f else 0.36f,
                                )
                            }
                        }
                    }
                }

                // 4. Clean Monument Valley Isometric Stone Walls & Front Ivory Rim Collar
                // Front-left jade stone wall
                polyPath.reset()
                polyPath.moveTo(rL.x, rL.y)
                polyPath.lineTo(rF.x, rF.y)
                polyPath.lineTo(bF.x, bF.y)
                polyPath.lineTo(bL.x, bL.y)
                polyPath.close()
                drawPath(polyPath, stoneLeft)

                // Stepped lower stone plinth band on left wall
                val plinthFrac = 0.22f
                val pLTop = bL + (rL - bL) * plinthFrac
                val pFTop = bF + (rF - bF) * plinthFrac
                polyPath.reset()
                polyPath.moveTo(pLTop.x, pLTop.y)
                polyPath.lineTo(pFTop.x, pFTop.y)
                polyPath.lineTo(bF.x, bF.y)
                polyPath.lineTo(bL.x, bL.y)
                polyPath.close()
                drawPath(polyPath, stoneLeftDeep)

                // Front-right shadow stone wall
                polyPath.reset()
                polyPath.moveTo(rF.x, rF.y)
                polyPath.lineTo(rR.x, rR.y)
                polyPath.lineTo(bR.x, bR.y)
                polyPath.lineTo(bF.x, bF.y)
                polyPath.close()
                drawPath(polyPath, stoneRight)

                // Matching stepped lower plinth band on right wall
                val pRTop = bR + (rR - bR) * plinthFrac
                polyPath.reset()
                polyPath.moveTo(pFTop.x, pFTop.y)
                polyPath.lineTo(pRTop.x, pRTop.y)
                polyPath.lineTo(bR.x, bR.y)
                polyPath.lineTo(bF.x, bF.y)
                polyPath.close()
                drawPath(polyPath, stoneRightDeep)

                // Recessed Monument Valley arch doorway / niche on front-right wall
                val archCx = (rF.x + rR.x) * 0.5f
                val archBotY = (pFTop.y + pRTop.y) * 0.5f - unit * 0.04f
                val archHalfW = rx * 0.22f
                val archSlopeDy = ry * 0.22f
                val archStraightH = boxH * 0.24f
                val archTopMidY = archBotY - archStraightH - unit * 0.26f
                polyPath.reset()
                polyPath.moveTo(archCx - archHalfW, archBotY + archSlopeDy)
                polyPath.lineTo(archCx - archHalfW, archBotY + archSlopeDy - archStraightH)
                polyPath.quadraticTo(
                    archCx,
                    archTopMidY,
                    archCx + archHalfW,
                    archBotY - archSlopeDy - archStraightH,
                )
                polyPath.lineTo(archCx + archHalfW, archBotY - archSlopeDy)
                polyPath.close()
                drawPath(polyPath, vaultDark)

                // Front-left & front-right crisp ivory rim top strips (completes the hollow stone mouth)
                polyPath.reset()
                polyPath.moveTo(rL.x, rL.y)
                polyPath.lineTo(rF.x, rF.y)
                polyPath.lineTo(inF.x, inF.y)
                polyPath.lineTo(inL.x, inL.y)
                polyPath.close()
                drawPath(polyPath, stoneTop)

                polyPath.reset()
                polyPath.moveTo(rF.x, rF.y)
                polyPath.lineTo(rR.x, rR.y)
                polyPath.lineTo(inR.x, inR.y)
                polyPath.lineTo(inF.x, inF.y)
                polyPath.close()
                drawPath(polyPath, stoneTop)

                // Minimalist Monument Valley ivory-gold diamond lock escutcheon centered on wide front wall
                val lockCx = (rL.x + rF.x) * 0.5f
                val lockCy = (rL.y + rF.y) * 0.5f + boxH * 0.30f
                val lockDx = unit * 0.18f
                val lockDy = lockDx * 0.577f
                val lockH = unit * 0.21f
                polyPath.reset()
                polyPath.moveTo(lockCx, lockCy - lockH * 0.78f)
                polyPath.lineTo(lockCx + lockDx, lockCy + lockDy)
                polyPath.lineTo(lockCx, lockCy + lockH * 0.84f)
                polyPath.lineTo(lockCx - lockDx, lockCy - lockDy)
                polyPath.close()
                drawPath(polyPath, goldBright)

                // Keyhole dot + vertical slit inside gold escutcheon
                drawCircle(
                    color = vaultDark,
                    radius = unit * 0.044f,
                    center = Offset(lockCx, lockCy - lockH * 0.14f),
                )
                polyPath.reset()
                polyPath.moveTo(lockCx - unit * 0.025f, lockCy - lockH * 0.06f)
                polyPath.lineTo(lockCx + unit * 0.025f, lockCy - lockH * 0.06f)
                polyPath.lineTo(lockCx + unit * 0.038f, lockCy + lockH * 0.38f)
                polyPath.lineTo(lockCx - unit * 0.038f, lockCy + lockH * 0.38f)
                polyPath.close()
                drawPath(polyPath, vaultDark)

                // 5. Shimmering Sparkle Glints Animating Directly Over the Gold Coins + Flanking Vista Stars
                val coinSparkles = listOf(
                    Triple(
                        Offset(cCenterTop.x - unit * 0.68f, cCenterTop.y - unit * 0.38f),
                        (3.2f + sparkleA * 2.2f).dp.toPx(),
                        goldBright.copy(alpha = 0.22f + sparkleA * sparkleA * 0.78f),
                    ),
                    Triple(
                        Offset(cCenterTop.x + unit * 0.04f, cCenterTop.y - unit * 0.46f),
                        (3.9f + sparkleB * 2.5f).dp.toPx(),
                        Color.White.copy(alpha = 0.24f + sparkleB * sparkleB * 0.76f),
                    ),
                    Triple(
                        Offset(cCenterTop.x + unit * 0.64f, cCenterTop.y - unit * 0.14f),
                        (3.1f + sparkleC * 2.1f).dp.toPx(),
                        goldBright.copy(alpha = 0.20f + sparkleC * sparkleC * 0.80f),
                    ),
                    Triple(
                        Offset(cCenterTop.x - unit * 0.22f, cCenterTop.y - unit * 0.66f),
                        (2.9f + sparkleD * 2.0f).dp.toPx(),
                        Color.White.copy(alpha = 0.20f + sparkleD * sparkleD * 0.75f),
                    ),
                )
                for ((pos, sizePx, tint) in coinSparkles) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tint.copy(alpha = tint.alpha * 0.45f), Color.Transparent),
                            center = pos,
                            radius = sizePx * 2.2f,
                        ),
                        radius = sizePx * 2.2f,
                        center = pos,
                    )
                    drawVistaStarSparkle(polyPath, pos, sizePx, tint)
                }

                // Clean flanking vista stars framing the wider chest
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX - unit * 1.84f, h * 0.40f),
                    (2.8f + sparkleB * 1.3f).dp.toPx(),
                    theme.moonColor.copy(alpha = 0.52f + sparkleB * 0.42f),
                )
                drawVistaStarSparkle(
                    polyPath,
                    Offset(archBaseX + unit * 1.80f, h * 0.62f),
                    (3.0f + sparkleA * 1.4f).dp.toPx(),
                    Color.White.copy(alpha = 0.56f + sparkleA * 0.40f),
                )
            }
        }

        polyPath.reset()
        polyPath.moveTo(w * 0.50f, 0f)
        polyPath.lineTo(w, h * 0.25f)
        polyPath.lineTo(w, h * 0.75f)
        polyPath.lineTo(w * 0.50f, h)
        polyPath.lineTo(0f, h * 0.75f)
        polyPath.lineTo(0f, h * 0.25f)
        polyPath.close()
        drawPath(
            path = polyPath,
            color = lerp(MoonColors.CrescentGold, moonTheme.cardFrontFramePrimary, 0.55f).copy(alpha = 0.62f),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

private fun DrawScope.drawVistaIsoBox(
    path: Path,
    cx: Float,
    bottomY: Float,
    isoW: Float,
    isoD: Float,
    height: Float,
    theme: ChapterVistaTheme,
) {
    val dx = isoW * 0.866f
    val dy = isoW * 0.5f
    val dzx = isoD * 0.866f
    val dzy = isoD * 0.5f

    val bF = Offset(cx, bottomY)
    val bR = Offset(cx + dx, bottomY - dy)
    val bL = Offset(cx - dzx, bottomY - dzy)
    val tF = Offset(bF.x, bF.y - height)
    val tR = Offset(bR.x, bR.y - height)
    val tL = Offset(bL.x, bL.y - height)
    val tB = Offset(cx + dx - dzx, bottomY - dy - dzy - height)

    path.reset()
    path.moveTo(tL.x, tL.y); path.lineTo(tF.x, tF.y); path.lineTo(bF.x, bF.y); path.lineTo(bL.x, bL.y); path.close()
    drawPath(path, theme.stoneLeft)

    path.reset()
    path.moveTo(tF.x, tF.y); path.lineTo(tR.x, tR.y); path.lineTo(bR.x, bR.y); path.lineTo(bF.x, bF.y); path.close()
    drawPath(path, theme.stoneRight)

    path.reset()
    path.moveTo(tB.x, tB.y); path.lineTo(tR.x, tR.y); path.lineTo(tF.x, tF.y); path.lineTo(tL.x, tL.y); path.close()
    drawPath(path, theme.stoneTop)
}

private fun DrawScope.drawCrystalFacet(
    path: Path,
    a: Offset,
    b: Offset,
    c: Offset,
    color: Color,
) {
    path.reset()
    path.moveTo(a.x, a.y)
    path.lineTo(b.x, b.y)
    path.lineTo(c.x, c.y)
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawMonumentFacetedHeart(
    path: Path,
    cx: Float,
    cy: Float,
    hs: Float,
) {
    // Clean, balanced geometric crystal heart vertices
    val cTop = Offset(cx, cy - hs * 0.26f)
    val lTop = Offset(cx - hs * 0.54f, cy - hs * 0.80f)
    val lOut = Offset(cx - hs * 1.00f, cy - hs * 0.16f)
    val rTop = Offset(cx + hs * 0.54f, cy - hs * 0.80f)
    val rOut = Offset(cx + hs * 1.00f, cy - hs * 0.16f)
    val tip = Offset(cx, cy + hs * 0.94f)

    // Protruding 3D crystal ridge vertices (lit from upper-left like Achievement & Wealth)
    val pLeft = Offset(cx - hs * 0.48f, cy - hs * 0.28f)
    val pMid = Offset(cx - hs * 0.03f, cy + hs * 0.04f)
    val pRight = Offset(cx + hs * 0.46f, cy - hs * 0.26f)

    // Vivid crimson-ruby red crystal palette preserving crisp 3D value contrast
    val redPeak = Color(0xFFFF6E73)
    val redLit = Color(0xFFF23039)
    val redMidLit = Color(0xFFE01B26)
    val redWarm = Color(0xFFC9121E)
    val redDeep = Color(0xFFA80A16)
    val redShade = Color(0xFF820612)
    val redShadow = Color(0xFF5C030D)

    // Base undercoat prevents hairline anti-aliasing seams between crystal facets
    path.reset()
    path.moveTo(cTop.x, cTop.y)
    path.lineTo(lTop.x, lTop.y)
    path.lineTo(lOut.x, lOut.y)
    path.lineTo(tip.x, tip.y)
    path.lineTo(rOut.x, rOut.y)
    path.lineTo(rTop.x, rTop.y)
    path.close()
    drawPath(path, redDeep)

    // Lit left crystal facets
    drawCrystalFacet(path, lTop, cTop, pLeft, redPeak)
    drawCrystalFacet(path, lOut, lTop, pLeft, redLit)
    drawCrystalFacet(path, cTop, pMid, pLeft, redMidLit)
    drawCrystalFacet(path, lOut, pLeft, pMid, redWarm)
    drawCrystalFacet(path, lOut, pMid, tip, redDeep)

    // Shaded right crystal facets
    drawCrystalFacet(path, cTop, rTop, pRight, redMidLit)
    drawCrystalFacet(path, cTop, pRight, pMid, redDeep)
    drawCrystalFacet(path, rTop, rOut, pRight, redShade)
    drawCrystalFacet(path, pRight, rOut, pMid, redShade)
    drawCrystalFacet(path, pMid, rOut, tip, redShadow)

    // Subtle crisp crest highlights along primary crystal edges
    val ridgeStroke = 0.85.dp.toPx()
    val crestColor = Color.White.copy(alpha = 0.42f)
    drawLine(crestColor, lTop, pLeft, strokeWidth = ridgeStroke, cap = StrokeCap.Round)
    drawLine(crestColor, cTop, pMid, strokeWidth = ridgeStroke, cap = StrokeCap.Round)
    drawLine(crestColor.copy(alpha = 0.28f), pMid, tip, strokeWidth = ridgeStroke, cap = StrokeCap.Round)
    drawLine(crestColor.copy(alpha = 0.34f), pLeft, pMid, strokeWidth = ridgeStroke, cap = StrokeCap.Round)
    drawLine(crestColor.copy(alpha = 0.22f), pMid, pRight, strokeWidth = ridgeStroke, cap = StrokeCap.Round)
}

private fun DrawScope.drawMonumentPenroseTriangle(
    mergedPath: Path,
    partPathA: Path,
    partPathB: Path,
    cx: Float,
    cy: Float,
    radius: Float,
    theme: ChapterVistaTheme,
) {
    // 3 isometric outer triangle corners spread wider while keeping the same physical beam thickness
    val aCorner = Offset(cx - radius * 0.56f, cy - radius * 0.96f)
    val bCorner = Offset(cx - radius * 0.44f, cy + radius * 0.96f)
    val cCorner = Offset(cx + radius * 1.00f, cy - radius * 0.06f)
    val t = 0.111f

    fun bary(a: Float, b: Float, c: Float) = Offset(
        aCorner.x * a + bCorner.x * b + cCorner.x * c,
        aCorner.y * a + bCorner.y * b + cCorner.y * c,
    )

    fun drawSeamlessStrip(permute: Int, fill: Brush) {
        fun pt(a: Float, b: Float, c: Float) = when (permute) {
            0 -> bary(a, b, c)
            1 -> bary(b, c, a)
            else -> bary(c, a, b)
        }

        // Outer arm plank + beveled corner cap
        val o0 = pt(1f - t, 0f, t)
        val o1 = pt(t, 0f, 1f - t)
        val o2 = pt(0f, t, 1f - t)
        val o3 = pt(t, t, 1f - 2f * t)
        val o4 = pt(1f - 2f * t, t, t)
        partPathA.reset()
        partPathA.moveTo(o0.x, o0.y)
        partPathA.lineTo(o1.x, o1.y)
        partPathA.lineTo(o2.x, o2.y)
        partPathA.lineTo(o3.x, o3.y)
        partPathA.lineTo(o4.x, o4.y)
        partPathA.close()

        // Inner turning plank overlapping seamlessly via PathOperation.Union (zero internal boundary line)
        val i0 = o3
        val i1 = pt(t, 1f - 2f * t, t)
        val i2 = pt(2f * t, 1f - 4f * t, 2f * t)
        val i3 = pt(2f * t, 2f * t, 1f - 4f * t)
        partPathB.reset()
        partPathB.moveTo(i0.x, i0.y)
        partPathB.lineTo(i1.x, i1.y)
        partPathB.lineTo(i2.x, i2.y)
        partPathB.lineTo(i3.x, i3.y)
        partPathB.close()

        mergedPath.reset()
        mergedPath.op(partPathA, partPathB, PathOperation.Union)
        drawPath(mergedPath, fill)
    }

    val topLit = lerp(theme.stoneTop, Color(0xFFFFF8F2), 0.22f)
    val topWarm = theme.stoneTop
    val midBright = theme.stoneLeft
    val midDeep = lerp(theme.stoneLeft, theme.stoneRight, 0.34f)
    val darkMain = theme.stoneRight
    val darkDeep = lerp(theme.stoneRight, Color(0xFF1F1E42), 0.45f)

    // Strip 2 (Dark bottom-right & left inner wall), Strip 3 (Mid left & upper-inner wall), Strip 1 (Lit top walkway)
    drawSeamlessStrip(
        permute = 1,
        fill = Brush.linearGradient(listOf(darkMain, darkDeep), start = bCorner, end = cCorner),
    )
    drawSeamlessStrip(
        permute = 2,
        fill = Brush.linearGradient(listOf(midBright, midDeep), start = aCorner, end = bCorner),
    )
    drawSeamlessStrip(
        permute = 0,
        fill = Brush.linearGradient(listOf(topLit, topWarm), start = aCorner, end = cCorner),
    )
}

private fun DrawScope.drawVistaStarSparkle(path: Path, c: Offset, r: Float, color: Color) {
    path.reset()
    path.moveTo(c.x, c.y - r)
    path.quadraticTo(c.x + r * 0.16f, c.y - r * 0.16f, c.x + r, c.y)
    path.quadraticTo(c.x + r * 0.16f, c.y + r * 0.16f, c.x, c.y + r)
    path.quadraticTo(c.x - r * 0.16f, c.y + r * 0.16f, c.x - r, c.y)
    path.quadraticTo(c.x - r * 0.16f, c.y - r * 0.16f, c.x, c.y - r)
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawSculptedIsoCoin(
    polyPath: Path,
    center: Offset,
    rx: Float,
    tiltDeg: Float,
    goldBright: Color,
    goldMain: Color,
    goldEdge: Color,
    shimmerAlpha: Float,
) {
    val ry = rx * 0.64f
    val thickness = rx * 0.42f
    rotate(degrees = tiltDeg, pivot = center) {
        // Matte two-tone Monument Valley cylindrical rim (left lit / right shaded)
        polyPath.reset()
        polyPath.moveTo(center.x - rx, center.y)
        polyPath.lineTo(center.x - rx, center.y + thickness)
        polyPath.cubicTo(
            center.x - rx, center.y + thickness + ry * 0.92f,
            center.x, center.y + thickness + ry * 0.92f,
            center.x, center.y + thickness + ry * 0.92f,
        )
        polyPath.lineTo(center.x, center.y)
        polyPath.close()
        drawPath(polyPath, goldMain.copy(alpha = 0.88f))

        polyPath.reset()
        polyPath.moveTo(center.x, center.y)
        polyPath.lineTo(center.x, center.y + thickness + ry * 0.92f)
        polyPath.cubicTo(
            center.x, center.y + thickness + ry * 0.92f,
            center.x + rx, center.y + thickness + ry * 0.92f,
            center.x + rx, center.y + thickness,
        )
        polyPath.lineTo(center.x + rx, center.y)
        polyPath.close()
        drawPath(polyPath, goldEdge)

        // Clean matte top face with subtle upper-left Monument Valley facet highlight
        drawOval(
            color = goldMain,
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
        )
        drawOval(
            color = goldBright.copy(alpha = shimmerAlpha.coerceIn(0.28f, 0.78f)),
            topLeft = Offset(center.x - rx * 0.62f, center.y - ry * 0.62f),
            size = Size(rx * 1.24f, ry * 1.24f),
        )
        drawOval(
            color = goldMain,
            topLeft = Offset(center.x - rx * 0.44f, center.y - ry * 0.44f),
            size = Size(rx * 0.88f, ry * 0.88f),
        )
    }
}

private data class VaultTreasureItem(
    val ab: Offset,
    val heightScale: Float,
    val tilt: Float,
    val gemType: Int = -1,
)

private fun DrawScope.drawMonumentVaultGem(
    polyPath: Path,
    center: Offset,
    radius: Float,
    tiltDeg: Float,
    highlight: Color,
    primary: Color,
    shade: Color,
    gleamAlpha: Float,
) {
    rotate(degrees = tiltDeg, pivot = center) {
        val topY = center.y - radius * 0.92f
        val midTopY = center.y - radius * 0.34f
        val midBotY = center.y + radius * 0.32f
        val botY = center.y + radius * 0.88f
        val outerW = radius * 0.88f
        val tableW = radius * 0.44f

        // Upper-left bright crystal bevel
        polyPath.reset()
        polyPath.moveTo(center.x, topY)
        polyPath.lineTo(center.x - outerW, midTopY)
        polyPath.lineTo(center.x - tableW, center.y - radius * 0.22f)
        polyPath.lineTo(center.x, center.y - radius * 0.46f)
        polyPath.close()
        drawPath(polyPath, highlight)

        // Upper-right & side medium bevels
        polyPath.reset()
        polyPath.moveTo(center.x, topY)
        polyPath.lineTo(center.x + outerW, midTopY)
        polyPath.lineTo(center.x + tableW, center.y - radius * 0.22f)
        polyPath.lineTo(center.x, center.y - radius * 0.46f)
        polyPath.close()
        drawPath(polyPath, primary)

        // Left crown flank
        polyPath.reset()
        polyPath.moveTo(center.x - outerW, midTopY)
        polyPath.lineTo(center.x - outerW * 0.82f, midBotY)
        polyPath.lineTo(center.x - tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x - tableW, center.y - radius * 0.22f)
        polyPath.close()
        drawPath(polyPath, lerp(highlight, primary, 0.35f))

        // Right & lower shaded pavilion facets
        polyPath.reset()
        polyPath.moveTo(center.x + outerW, midTopY)
        polyPath.lineTo(center.x + outerW * 0.82f, midBotY)
        polyPath.lineTo(center.x, botY)
        polyPath.lineTo(center.x - outerW * 0.82f, midBotY)
        polyPath.lineTo(center.x - tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x + tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x + tableW, center.y - radius * 0.22f)
        polyPath.close()
        drawPath(polyPath, shade)

        // Lower-left mid facet
        polyPath.reset()
        polyPath.moveTo(center.x - outerW * 0.82f, midBotY)
        polyPath.lineTo(center.x - tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x, center.y + radius * 0.40f)
        polyPath.lineTo(center.x, botY)
        polyPath.close()
        drawPath(polyPath, primary)

        // Crisp flat luminous gem table
        polyPath.reset()
        polyPath.moveTo(center.x, center.y - radius * 0.46f)
        polyPath.lineTo(center.x + tableW, center.y - radius * 0.22f)
        polyPath.lineTo(center.x + tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x, center.y + radius * 0.40f)
        polyPath.lineTo(center.x - tableW * 0.85f, center.y + radius * 0.22f)
        polyPath.lineTo(center.x - tableW, center.y - radius * 0.22f)
        polyPath.close()
        drawPath(polyPath, lerp(primary, highlight, 0.58f))

        // Subtle animated specular glint dot on the gem crown
        drawCircle(
            color = Color.White.copy(alpha = gleamAlpha.coerceIn(0.35f, 0.95f)),
            radius = radius * 0.14f,
            center = Offset(center.x - tableW * 0.35f, center.y - radius * 0.24f),
        )
    }
}
