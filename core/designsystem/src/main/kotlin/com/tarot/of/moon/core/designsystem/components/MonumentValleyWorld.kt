package com.tarot.of.moon.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.isActive
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.tarot.of.moon.core.designsystem.performance.LocalMoonPerformance
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import com.tarot.of.moon.core.domain.WorldThemeEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class WorldPhase {
    SANCTUARY,
    SHUFFLE_DRAW,
    REVEAL,
    RESULT,
    ARCHIVE,
    SETTINGS,
}

private data class StarSpec(
    val nx: Float,
    val ny: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float,
    val isSparkle: Boolean,
    val isGold: Boolean,
)

private data class ShootingStarSpec(
    val periodSec: Double,
    val offsetSec: Double,
    val startX: Float,
    val startY: Float,
    val dirX: Float,
    val dirY: Float,
    val travelFrac: Float,
    val tailDp: Float,
)

private data class PetalSpec(
    val nx: Float,
    val startY: Float,
    val fallSpeed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val spinSpeed: Float,
    val sizeDp: Float,
    val phase: Float,
    val variant: Int,
)

@Composable
fun MonumentValleyWorld(
    phase: WorldPhase,
    parallaxOffset: Offset = Offset.Zero,
    highlightCrescent: Boolean = false,
    theme: MoonThemeSpec = LocalMoonTheme.current,
    modifier: Modifier = Modifier,
) {
    val perf = LocalMoonPerformance.current
    val stars = remember {
        val rng = Random(20261203)
        List(44) { idx ->
            StarSpec(
                nx = rng.nextFloat(),
                ny = rng.nextFloat() * 0.84f,
                radiusDp = 0.8f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                speed = 0.6f + rng.nextFloat() * 1.6f,
                isSparkle = idx % 9 == 0,
                isGold = idx % 4 == 0,
            )
        }
    }

    val shootingStars = remember {
        listOf(
            ShootingStarSpec(
                periodSec = 7.2,
                offsetSec = 5.4,
                startX = 0.88f,
                startY = 0.06f,
                dirX = -0.84f,
                dirY = 0.54f,
                travelFrac = 0.54f,
                tailDp = 74f,
            ),
            ShootingStarSpec(
                periodSec = 8.6,
                offsetSec = 2.0,
                startX = 0.44f,
                startY = 0.14f,
                dirX = -0.82f,
                dirY = 0.57f,
                travelFrac = 0.46f,
                tailDp = 64f,
            ),
            ShootingStarSpec(
                periodSec = 9.8,
                offsetSec = 7.6,
                startX = 0.95f,
                startY = 0.24f,
                dirX = -0.86f,
                dirY = 0.51f,
                travelFrac = 0.58f,
                tailDp = 82f,
            ),
            ShootingStarSpec(
                periodSec = 10.9,
                offsetSec = 4.1,
                startX = 0.52f,
                startY = 0.32f,
                dirX = -0.81f,
                dirY = 0.58f,
                travelFrac = 0.44f,
                tailDp = 62f,
            ),
            ShootingStarSpec(
                periodSec = 12.1,
                offsetSec = 9.4,
                startX = 0.86f,
                startY = 0.40f,
                dirX = -0.84f,
                dirY = 0.54f,
                travelFrac = 0.50f,
                tailDp = 70f,
            ),
            ShootingStarSpec(
                periodSec = 13.4,
                offsetSec = 1.1,
                startX = 0.66f,
                startY = 0.47f,
                dirX = -0.85f,
                dirY = 0.53f,
                travelFrac = 0.46f,
                tailDp = 66f,
            ),
        )
    }

    val petals = remember {
        val rng = Random(20260405)
        List(28) { idx ->
            PetalSpec(
                nx = rng.nextFloat(),
                startY = rng.nextFloat(),
                fallSpeed = 0.06f + rng.nextFloat() * 0.06f,
                swayAmp = 0.035f + rng.nextFloat() * 0.045f,
                swayFreq = 1.2f + rng.nextFloat() * 1.8f,
                spinSpeed = (if (idx % 2 == 0) 1f else -1f) * (1.2f + rng.nextFloat() * 1.6f),
                sizeDp = 4.5f + rng.nextFloat() * 5.0f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                variant = idx % 3,
            )
        }
    }

    // Smoothly morph colors when switching themes
    val colorAnimSpec = tween<Color>(durationMillis = 680, easing = FastOutSlowInEasing)
    val sky0 by animateColorAsState(theme.skyStops[0], colorAnimSpec, label = "sky0")
    val sky1 by animateColorAsState(theme.skyStops[1], colorAnimSpec, label = "sky1")
    val sky2 by animateColorAsState(theme.skyStops[2], colorAnimSpec, label = "sky2")
    val sky3 by animateColorAsState(theme.skyStops[3], colorAnimSpec, label = "sky3")
    val sky4 by animateColorAsState(theme.skyStops[4], colorAnimSpec, label = "sky4")
    val mistColor by animateColorAsState(theme.mistColor, colorAnimSpec, label = "mist")
    val moonCoreColor by animateColorAsState(theme.moonCoreHighlight, colorAnimSpec, label = "moonCore")
    val moonBodyColor by animateColorAsState(theme.moonBodyColor, colorAnimSpec, label = "moonBody")
    val moonShadowColor by animateColorAsState(theme.moonShadowColor, colorAnimSpec, label = "moonShadow")
    val haloPrimary by animateColorAsState(theme.haloPrimary, colorAnimSpec, label = "halo1")
    val haloSecondary by animateColorAsState(theme.haloSecondary, colorAnimSpec, label = "halo2")
    val ringPrimary by animateColorAsState(theme.astrolabeRingPrimary, colorAnimSpec, label = "ring1")
    val ringSecondary by animateColorAsState(theme.astrolabeRingSecondary, colorAnimSpec, label = "ring2")
    val starPrimary by animateColorAsState(theme.starTintPrimary, colorAnimSpec, label = "star1")
    val starAccent by animateColorAsState(theme.starTintAccent, colorAnimSpec, label = "star2")
    val silColorAnim by animateColorAsState(theme.horizonSilhouetteColor, colorAnimSpec, label = "sil")
    val stoneLit by animateColorAsState(theme.architectureLitColor, colorAnimSpec, label = "stoneLit")
    val stoneMid by animateColorAsState(theme.architectureMidColor, colorAnimSpec, label = "stoneMid")
    val stoneShadow by animateColorAsState(theme.architectureShadowColor, colorAnimSpec, label = "stoneShadow")
    val archEdge by animateColorAsState(theme.architectureEdgeColor, colorAnimSpec, label = "archEdge")
    val waterSurface by animateColorAsState(theme.waterSurfaceColor, colorAnimSpec, label = "waterSurface")
    val waterDeep by animateColorAsState(theme.waterDeepColor, colorAnimSpec, label = "waterDeep")
    val waterHorizonLine by animateColorAsState(theme.waterHorizonLineColor, colorAnimSpec, label = "waterHorizon")
    val waterRipple by animateColorAsState(theme.waterRippleColor, colorAnimSpec, label = "waterRipple")

    val starlightFactor by animateFloatAsState(
        targetValue = if (theme.worldEffect == WorldThemeEffect.STARLIGHT) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "starlightFactor",
    )
    val eclipseFactor by animateFloatAsState(
        targetValue = if (theme.worldEffect == WorldThemeEffect.ECLIPSE_EMBERS) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "eclipseFactor",
    )
    val sakuraFactor by animateFloatAsState(
        targetValue = if (theme.worldEffect == WorldThemeEffect.SAKURA_PETALS) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "sakuraFactor",
    )
    val auroraFactor by animateFloatAsState(
        targetValue = if (theme.worldEffect == WorldThemeEffect.AURORA_CURTAINS) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "auroraFactor",
    )

    val activeStars = remember(stars, perf.starCount) { stars.take(perf.starCount) }
    val activePetals = remember(petals, perf.sakuraCount) { petals.take(perf.sakuraCount) }

    val activeBackgroundFps = when (phase) {
        WorldPhase.RESULT,
        WorldPhase.ARCHIVE,
        WorldPhase.SETTINGS, -> perf.readingPhaseBackgroundFps
        WorldPhase.SANCTUARY,
        WorldPhase.SHUFFLE_DRAW,
        WorldPhase.REVEAL, -> perf.targetBackgroundFps
    }

    val breatheState = if (perf.enableAmbientMotion && activeBackgroundFps > 0) {
        val infinite = rememberInfiniteTransition(label = "moon_world")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "breathe",
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    // Monotonic elapsed-time clock deferred to Canvas draw phase (avoids 60fps recomposition)
    val elapsedSecState = remember { mutableDoubleStateOf(0.0) }
    val currentEclipseFactor by rememberUpdatedState(eclipseFactor)
    LaunchedEffect(activeBackgroundFps, perf.enableAmbientMotion) {
        if (!perf.enableAmbientMotion || activeBackgroundFps <= 0) return@LaunchedEffect
        val minIntervalSec = if (activeBackgroundFps >= 60) 0.0 else 1.0 / activeBackgroundFps.toDouble()
        var lastNanos = withInfiniteAnimationFrameNanos { it }
        var pendingDt = 0.0
        while (isActive) {
            val now = withInfiniteAnimationFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000.0).coerceIn(0.0, 0.05)
            lastNanos = now
            val motionWeight = (1.0 - currentEclipseFactor).coerceIn(0.0, 1.0)
            if (motionWeight > 0.001) {
                pendingDt += dt * motionWeight
                if (pendingDt >= minIntervalSec) {
                    elapsedSecState.doubleValue += pendingDt
                    pendingDt = 0.0
                }
            }
        }
    }

    // Smooth world choreography across screens
    val gateOpenTarget = when (phase) {
        WorldPhase.SANCTUARY -> 0f
        WorldPhase.SHUFFLE_DRAW -> 1f
        WorldPhase.REVEAL -> 0.88f
        WorldPhase.RESULT -> 1.1f
        WorldPhase.ARCHIVE -> 0.95f
        WorldPhase.SETTINGS -> 1.0f
    }
    val moonYTarget = when (phase) {
        WorldPhase.SANCTUARY -> 0.23f
        WorldPhase.SHUFFLE_DRAW -> 0.125f
        WorldPhase.REVEAL -> 0.145f
        WorldPhase.RESULT -> 0.10f
        WorldPhase.ARCHIVE -> 0.10f
        WorldPhase.SETTINGS -> 0.10f
    }
    val moonScaleTarget = when (phase) {
        WorldPhase.SANCTUARY -> 1.0f
        WorldPhase.SHUFFLE_DRAW -> 0.70f
        WorldPhase.REVEAL -> 0.76f
        WorldPhase.RESULT -> 0.56f
        WorldPhase.ARCHIVE -> 0.56f
        WorldPhase.SETTINGS -> 0.56f
    }
    val moonAlphaTarget = when (phase) {
        WorldPhase.SANCTUARY -> 0f
        WorldPhase.SHUFFLE_DRAW, WorldPhase.REVEAL -> 1.0f
        WorldPhase.RESULT, WorldPhase.ARCHIVE, WorldPhase.SETTINGS -> 0.28f
    }
    val sanctuaryDimTarget = when (phase) {
        WorldPhase.SANCTUARY -> 0f
        WorldPhase.SHUFFLE_DRAW -> 0.55f
        WorldPhase.REVEAL -> 0.50f
        WorldPhase.RESULT -> 0.32f
        WorldPhase.ARCHIVE -> 0.38f
        WorldPhase.SETTINGS -> 0f
    }
    val waterAndHorizonAlpha by animateFloatAsState(
        targetValue = if (phase == WorldPhase.SETTINGS || phase == WorldPhase.SANCTUARY) 0f else 1f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "waterAndHorizonAlpha",
    )

    val gateOpen by animateFloatAsState(
        targetValue = gateOpenTarget,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "gateOpen",
    )
    val moonYFraction by animateFloatAsState(
        targetValue = moonYTarget,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow),
        label = "moonY",
    )
    val moonScale by animateFloatAsState(
        targetValue = moonScaleTarget,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessLow),
        label = "moonScale",
    )
    val moonAlpha by animateFloatAsState(
        targetValue = moonAlphaTarget,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "moonAlpha",
    )
    val architectureAlpha by animateFloatAsState(
        targetValue = sanctuaryDimTarget,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "archAlpha",
    )
    val sparkleBoost by animateFloatAsState(
        targetValue = if (highlightCrescent) 1f else 0f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "crescentSparkleBoost",
    )

    // Reusable paths to avoid per-frame allocations
    val starPath = remember { Path() }
    val polyPath = remember { Path() }
    val archPath = remember { Path() }
    val petalPath = remember { Path() }
    val auroraPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val px = parallaxOffset.x
        val py = parallaxOffset.y
        val tSec = elapsedSecState.doubleValue
        val bgBreathe = breatheState.value * (1f - eclipseFactor) + 0.45f * eclipseFactor
        val activeSparkleBoost = sparkleBoost * (1f - eclipseFactor)

        // 1. Deep nocturnal Monument Valley sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to sky0,
                0.36f to sky1,
                0.66f to sky2,
                0.84f to sky3,
                1.0f to sky4,
            ),
        )

        // Atmospheric twilight mist bands (skipped on low-spec/reduced to save GPU fill-rate)
        if (perf.enableSubtleGlowLayers) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        mistColor.copy(alpha = 0.14f + eclipseFactor * 0.10f + bgBreathe * 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f + px * 8f, h * 0.72f),
                    radius = w * 0.78f,
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.5f + px * 8f, h * 0.72f),
            )
        }

        // Theme Effect A: Undulating Northern Lights Aurora Curtains
        if (auroraFactor > 0.01f) {
            drawAuroraCurtains(
                w = w,
                h = h,
                tSec = tSec,
                px = px,
                alphaFactor = auroraFactor,
                path = auroraPath,
                ribbonCount = perf.auroraRibbons,
                steps = perf.auroraSteps,
            )
        }

        // 2. Starfield & Constellation Threads (twinkling softly only in Starlight; steady in Eclipse/Sakura/Aurora)
        for (star in activeStars) {
            if (phase == WorldPhase.SETTINGS && star.nx in 0.30f..0.70f && star.ny in 0.22f..0.84f) {
                continue
            }
            if (phase == WorldPhase.SANCTUARY && star.nx in 0.18f..0.82f && star.ny >= 0.71f) {
                continue
            }
            val sx = star.nx * w + px * 6f
            val sy = star.ny * h + py * 6f
            val rawTwinkle = 0.35f + 0.65f * ((sin(continuousRad(tSec, star.speed.toDouble(), star.phase)) + 1f) * 0.5f)
            val twinkle = 0.72f + (rawTwinkle - 0.72f) * starlightFactor
            val color = (if (star.isGold) starAccent else starPrimary)
                .copy(alpha = twinkle * 0.88f)
            val r = star.radiusDp.dp.toPx()

            if (star.isSparkle || (auroraFactor > 0.4f && star.isGold)) {
                val s = r * (if (auroraFactor > 0.4f) 3.6f else 3.1f)
                starPath.reset()
                starPath.moveTo(sx, sy - s)
                starPath.quadraticTo(sx + s * 0.16f, sy - s * 0.16f, sx + s, sy)
                starPath.quadraticTo(sx + s * 0.16f, sy + s * 0.16f, sx, sy + s)
                starPath.quadraticTo(sx - s * 0.16f, sy + s * 0.16f, sx - s, sy)
                starPath.quadraticTo(sx - s * 0.16f, sy - s * 0.16f, sx, sy - s)
                starPath.close()
                drawPath(starPath, color = color)
            } else {
                drawCircle(color = color, radius = r, center = Offset(sx, sy))
            }
        }

        // Theme Effect S: Graceful Diagonal Shooting Stars for Midnight Moon (Starlight)
        if (starlightFactor > 0.01f && perf.enableAmbientMotion) {
            drawShootingStars(
                w = w,
                h = h,
                tSec = tSec,
                px = px,
                py = py,
                alphaFactor = starlightFactor,
                starPrimary = starPrimary,
                starAccent = starAccent,
                shootingStars = shootingStars,
            )
        }

        // Subtle constellation threads in upper-left & upper-right sky
        drawConstellation(w, h, px, py, ringSecondary)

        // 3. Sculptural Glowing Moon / Total Eclipse + Rotating Astrolabe Rings
        // Skipped completely when hidden (e.g. Sanctuary uses its own top crescent) to avoid offscreen saveLayer
        if (moonAlpha > 0.01f) {
            val moonCenter = Offset(w * 0.5f + px * 14f, h * moonYFraction + py * 12f)
            val sparkleWave = (sin(continuousRad(tSec, 6.5)) + 1f) * 0.5f
            val secondaryWave = (sin(continuousRad(tSec, 11.0, 1.2f)) + 1f) * 0.5f
            val pulseScale = 1f + activeSparkleBoost * (0.045f * sparkleWave)
            val baseMoonR = (w * 0.115f).coerceIn(34.dp.toPx(), 54.dp.toPx()) * moonScale * pulseScale

            // Outer lunar halo
            val haloRadius = baseMoonR * (3.8f + activeSparkleBoost * (0.55f * sparkleWave) + eclipseFactor * 0.45f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        haloPrimary.copy(
                            alpha = ((0.30f + bgBreathe * 0.08f) + activeSparkleBoost * (0.16f + 0.16f * sparkleWave) + eclipseFactor * 0.12f).coerceIn(0f, 0.78f) * moonAlpha,
                        ),
                        haloSecondary.copy(alpha = (0.11f + activeSparkleBoost * 0.08f * secondaryWave) * moonAlpha),
                        Color.Transparent,
                    ),
                    center = moonCenter,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = moonCenter,
            )

            // Rotating geometric astrolabe rings around moon (completely static in Eclipse)
            rotate(degrees = ((tSec * 3.0) % 360.0).toFloat(), pivot = moonCenter) {
                drawCircle(
                    color = ringPrimary.copy(alpha = (0.24f + activeSparkleBoost * (0.26f * sparkleWave)) * moonAlpha),
                    radius = baseMoonR * 1.55f,
                    center = moonCenter,
                    style = Stroke(width = (1f + activeSparkleBoost * 0.45f).dp.toPx()),
                )
                drawCircle(
                    color = ringSecondary.copy(alpha = (0.16f + activeSparkleBoost * (0.22f * secondaryWave)) * moonAlpha),
                    radius = baseMoonR * 1.95f,
                    center = moonCenter,
                    style = Stroke(width = 0.8.dp.toPx()),
                )
                // Orbiting tiny moonstones
                for (i in 0 until 3) {
                    val a = i * (2f * PI.toFloat() / 3f)
                    val ox = moonCenter.x + cos(a) * baseMoonR * 1.55f
                    val oy = moonCenter.y + sin(a) * baseMoonR * 1.55f
                    drawCircle(
                        color = ringPrimary.copy(alpha = (0.76f + activeSparkleBoost * 0.24f) * moonAlpha),
                        radius = (2.2f + activeSparkleBoost * (1.1f * sparkleWave)).dp.toPx(),
                        center = Offset(ox, oy),
                    )
                }
            }

            // Crisp Crescent Moon or Dramatic Blood-Moon Total Eclipse
            val layerBounds = Rect(
                moonCenter.x - baseMoonR * 1.45f,
                moonCenter.y - baseMoonR * 1.45f,
                moonCenter.x + baseMoonR * 1.45f,
                moonCenter.y + baseMoonR * 1.45f,
            )
            with(drawContext.canvas.nativeCanvas) {
                val checkpoint = saveLayer(layerBounds.left, layerBounds.top, layerBounds.right, layerBounds.bottom, null)
                rotate(degrees = -24f, pivot = moonCenter) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                moonCoreColor.copy(alpha = moonAlpha * (0.94f + 0.06f * sparkleWave * sparkleBoost)),
                                moonBodyColor.copy(alpha = moonAlpha),
                                haloPrimary.copy(alpha = moonAlpha * 0.92f),
                            ),
                            center = Offset(moonCenter.x - baseMoonR * 0.22f, moonCenter.y - baseMoonR * 0.18f),
                            radius = baseMoonR * 1.35f,
                        ),
                        radius = baseMoonR,
                        center = moonCenter,
                    )
                    // Smoothly interpolates cutout offset toward center during Total Eclipse
                    val cutoutDx = baseMoonR * (0.36f * (1f - eclipseFactor * 0.88f))
                    val cutoutDy = -baseMoonR * (0.16f * (1f - eclipseFactor * 0.88f))
                    val cutoutR = baseMoonR * (0.84f + eclipseFactor * 0.08f)
                    drawCircle(
                        color = Color.Black,
                        radius = cutoutR,
                        center = Offset(moonCenter.x + cutoutDx, moonCenter.y + cutoutDy),
                        blendMode = BlendMode.DstOut,
                    )
                }
                restoreToCount(checkpoint)
            }

            // For Crimson Eclipse: draw dark obsidian inner moon disc inside the molten fiery ring + diamond glint
            if (eclipseFactor > 0.05f) {
                val innerObsidianR = baseMoonR * 0.90f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            moonShadowColor.copy(alpha = 0.96f * eclipseFactor * moonAlpha),
                            Color(0xFF280812).copy(alpha = 0.88f * eclipseFactor * moonAlpha),
                        ),
                        center = moonCenter,
                        radius = innerObsidianR,
                    ),
                    radius = innerObsidianR,
                    center = moonCenter,
                )
                drawCircle(
                    color = moonCoreColor.copy(alpha = (0.45f + 0.28f * bgBreathe) * eclipseFactor * moonAlpha),
                    radius = baseMoonR * 1.01f,
                    center = moonCenter,
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }

            // Enchanted four-pointed sparkles twinkling around the crescent when ready
            if (activeSparkleBoost > 0.01f) {
                val sparkleAngles = floatArrayOf(-2.25f, -0.65f, 0.45f, 1.55f, 2.55f)
                val sparkleDistances = floatArrayOf(1.22f, 1.48f, 1.32f, 1.56f, 1.38f)
                val sparkleSizes = floatArrayOf(7.5f, 5.5f, 8.5f, 5.0f, 6.5f)
                for (i in sparkleAngles.indices) {
                    val rawTwinkle = (sin(continuousRad(tSec, 8.2, i * 1.35f)) + 1f) * 0.5f
                    val twinkle = rawTwinkle * rawTwinkle
                    val angle = sparkleAngles[i] + continuousRad(tSec, 0.14)
                    val dist = baseMoonR * sparkleDistances[i]
                    val cx = moonCenter.x + cos(angle) * dist
                    val cy = moonCenter.y + sin(angle) * dist
                    val s = sparkleSizes[i].dp.toPx() * (0.45f + 0.75f * twinkle) * activeSparkleBoost
                    val sparkleColor = if (i % 2 == 0) moonCoreColor else haloPrimary

                    starPath.reset()
                    starPath.moveTo(cx, cy - s)
                    starPath.quadraticTo(cx + s * 0.18f, cy - s * 0.18f, cx + s, cy)
                    starPath.quadraticTo(cx + s * 0.18f, cy + s * 0.18f, cx, cy + s)
                    starPath.quadraticTo(cx - s * 0.18f, cy + s * 0.18f, cx - s, cy)
                    starPath.quadraticTo(cx - s * 0.18f, cy - s * 0.18f, cx, cy - s)
                    starPath.close()
                    drawPath(
                        path = starPath,
                        color = sparkleColor.copy(alpha = (0.25f + 0.72f * twinkle) * activeSparkleBoost * moonAlpha),
                    )
                }
            }
        }

        if (waterAndHorizonAlpha > 0.02f) {
            // 4. Distant Monument Valley Skyline Silhouettes (Floating Spires & Bridges)
            val horizonY = h * 0.81f
            drawDistantValleySilhouettes(
                w = w,
                h = h,
                horizonY = horizonY,
                px = px,
                py = py,
                alphaScale = architectureAlpha * waterAndHorizonAlpha,
                silBase = silColorAnim,
                rimTint = ringSecondary,
            )

            // 5. Reflective Still Water Pool at Bottom
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to waterSurface.copy(alpha = 0.94f * waterAndHorizonAlpha),
                    0.5f to waterDeep.copy(alpha = waterAndHorizonAlpha),
                    1.0f to sky0.copy(alpha = waterAndHorizonAlpha),
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY),
            )
            // Horizon golden/theme shimmer seam
            drawLine(
                color = waterHorizonLine.copy(alpha = 0.36f * waterAndHorizonAlpha),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 1.dp.toPx(),
            )
            // Aurora mirror glow on water when Aurora theme is active
            if (auroraFactor > 0.05f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF4CF0B8).copy(alpha = 0.12f * auroraFactor * waterAndHorizonAlpha),
                            Color(0xFF5DE2FA).copy(alpha = 0.15f * auroraFactor * waterAndHorizonAlpha),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = Offset(0f, horizonY),
                    size = Size(w, (h - horizonY) * 0.65f),
                )
            }
            // Rippling moon reflection on water
            for (i in 1..6) {
                val ry = horizonY + i * ((h - horizonY) / 8f)
                val rippleW = (w * 0.24f - i * 14.dp.toPx()).coerceAtLeast(24.dp.toPx())
                val waveShift = sin(continuousRad(tSec, 1.5, i.toFloat())) * 4.dp.toPx() * (1f - eclipseFactor)
                drawLine(
                    color = waterRipple.copy(alpha = (0.28f - i * 0.032f).coerceAtLeast(0.05f) * waterAndHorizonAlpha),
                    start = Offset(w * 0.5f - rippleW + waveShift, ry),
                    end = Offset(w * 0.5f + rippleW + waveShift, ry),
                    strokeWidth = 1.3.dp.toPx(),
                )
            }

            // 6. Living Midground Isometric Monument Valley Sanctuary
            drawIsometricSanctuary(
                w = w,
                h = h,
                horizonY = horizonY,
                gateOpen = gateOpen,
                breathe = bgBreathe,
                alphaScale = architectureAlpha * waterAndHorizonAlpha,
                parallax = Offset(px * 22f, py * 14f),
                polyPath = polyPath,
                archPath = archPath,
                topStoneColor = stoneLit,
                leftStoneColor = stoneMid,
                rightStoneColor = stoneShadow,
                roseAccent = haloSecondary,
                goldEdgeColor = archEdge,
                creamColor = theme.uiTextCream,
            )
        }

        // Theme Effect B: Falling Swirling Sakura Petals
        if (sakuraFactor > 0.01f) {
            drawFallingSakuraPetals(
                w = w,
                h = h,
                tSec = tSec,
                px = px,
                alphaFactor = sakuraFactor,
                petals = activePetals,
                petalPath = petalPath,
            )
        }
    }
}

private fun DrawScope.drawShootingStars(
    w: Float,
    h: Float,
    tSec: Double,
    px: Float,
    py: Float,
    alphaFactor: Float,
    starPrimary: Color,
    starAccent: Color,
    shootingStars: List<ShootingStarSpec>,
) {
    val activeWindowSec = 1.15
    for (s in shootingStars) {
        val localSec = (tSec + s.offsetSec) % s.periodSec
        if (localSec < activeWindowSec) {
            val u = (localSec / activeWindowSec).toFloat().coerceIn(0f, 1f)
            val easedPos = u * (1.28f - 0.28f * u)
            val alpha = sin(u * PI.toFloat()).coerceIn(0f, 1f).pow(0.7f) * alphaFactor
            val travelPx = w * s.travelFrac * easedPos

            val hx = s.startX * w + s.dirX * travelPx + px * 8f
            val hy = s.startY * h + s.dirY * travelPx + py * 8f
            val tailLen = s.tailDp.dp.toPx() * (0.28f + 0.72f * sin(u * PI.toFloat()))
            val tx = hx - s.dirX * tailLen
            val ty = hy - s.dirY * tailLen

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        starAccent.copy(alpha = 0.42f * alpha),
                        starPrimary.copy(alpha = 0.90f * alpha),
                    ),
                    start = Offset(tx, ty),
                    end = Offset(hx, hy),
                ),
                start = Offset(tx, ty),
                end = Offset(hx, hy),
                strokeWidth = 1.55.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f * alpha),
                        starAccent.copy(alpha = 0.35f * alpha),
                        Color.Transparent,
                    ),
                    center = Offset(hx, hy),
                    radius = 5.2.dp.toPx(),
                ),
                radius = 5.2.dp.toPx(),
                center = Offset(hx, hy),
            )
        }
    }
}

private fun continuousRad(tSec: Double, speedPer18s: Double, phase: Float = 0f): Float {
    val rad = (tSec * (2.0 * PI / 18.0) * speedPer18s + phase) % (2.0 * PI)
    return (if (rad < 0.0) rad + 2.0 * PI else rad).toFloat()
}

private fun DrawScope.drawAuroraCurtains(
    w: Float,
    h: Float,
    tSec: Double,
    px: Float,
    alphaFactor: Float,
    path: Path,
    ribbonCount: Int = 3,
    steps: Int = 32,
) {
    val bands = listOf(
        Triple(0.11f, Color(0xFF4CF0B8), 1.0f),
        Triple(0.19f, Color(0xFF5DE2FA), 0.72f),
        Triple(0.27f, Color(0xFFA08BFF), 0.55f),
    ).take(ribbonCount.coerceIn(1, 3))
    val safeSteps = steps.coerceAtLeast(8)
    val bandHeight = h * 0.26f
    val xs = FloatArray(safeSteps + 1)
    val botYs = FloatArray(safeSteps + 1)

    bands.forEachIndexed { bandIdx, (baseYFrac, color, phaseShift) ->
        path.reset()
        val baseY = h * baseYFrac
        for (i in 0..safeSteps) {
            val t = i.toFloat() / safeSteps
            val x = t * w + px * (6f + bandIdx * 3f)
            val wave1 = sin(continuousRad(tSec, 0.9, t * 5.2f + bandIdx * 1.4f)) * (18.dp.toPx())
            val wave2 = cos(continuousRad(tSec, -0.65, t * 8.6f + phaseShift)) * (10.dp.toPx())
            val archLift = -sin(t * PI.toFloat()) * (22.dp.toPx())
            val yTop = baseY + wave1 + wave2 * 0.5f + archLift
            val yBot = yTop + bandHeight * (0.65f + 0.35f * sin(continuousRad(tSec, 1.0, t * 3.8f + bandIdx)))
            xs[i] = x
            botYs[i] = yBot
            if (i == 0) path.moveTo(x, yTop) else path.lineTo(x, yTop)
        }
        for (i in safeSteps downTo 0) {
            path.lineTo(xs[i], botYs[i])
        }
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.30f to color.copy(alpha = 0.24f * alphaFactor),
                0.70f to color.copy(alpha = 0.14f * alphaFactor),
                1.0f to Color.Transparent,
                startY = baseY - 24.dp.toPx(),
                endY = baseY + bandHeight,
            ),
        )
    }
}

private fun DrawScope.drawFallingSakuraPetals(
    w: Float,
    h: Float,
    tSec: Double,
    px: Float,
    alphaFactor: Float,
    petals: List<PetalSpec>,
    petalPath: Path,
) {
    val colors = arrayOf(
        Color(0xFFFFD8E6),
        Color(0xFFF7ACC7),
        Color(0xFFFFF0F5),
    )
    for (p in petals) {
        val progress = ((p.startY + tSec * (p.fallSpeed * (5.5 / 14.0))) % 1.0).toFloat()
        val sway = sin(continuousRad(tSec, p.swayFreq.toDouble(), p.phase)) * p.swayAmp
        val cx = ((p.nx + sway + px * 0.01f).let { raw ->
            val mod = raw % 1f
            if (mod < 0f) mod + 1f else mod
        }) * w
        val cy = progress * (h * 0.88f)
        val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
        val r = p.sizeDp.dp.toPx()
        val rotDeg = ((tSec * (20.0 * p.spinSpeed) + p.phase * 40.0) % 360.0).toFloat()
        val petalScaleX = 0.45f + 0.55f * ((cos(continuousRad(tSec, p.spinSpeed.toDouble(), p.phase)) + 1f) * 0.5f)

        rotate(degrees = rotDeg, pivot = Offset(cx, cy)) {
            petalPath.reset()
            val rx = r * petalScaleX
            petalPath.moveTo(cx, cy - r * 0.75f)
            petalPath.cubicTo(
                cx + rx * 0.95f, cy - r * 0.35f,
                cx + rx * 0.70f, cy + r * 0.65f,
                cx, cy + r * 0.90f,
            )
            petalPath.cubicTo(
                cx - rx * 0.70f, cy + r * 0.65f,
                cx - rx * 0.95f, cy - r * 0.35f,
                cx, cy - r * 0.75f,
            )
            petalPath.close()
            drawPath(
                path = petalPath,
                color = colors[p.variant].copy(alpha = fade * 0.72f * alphaFactor),
            )
        }
    }
}

private fun DrawScope.drawConstellation(
    w: Float,
    h: Float,
    px: Float,
    py: Float,
    lineTint: Color,
) {
    val ptsLeft = listOf(
        Offset(w * 0.14f + px * 6f, h * 0.14f + py * 6f),
        Offset(w * 0.22f + px * 6f, h * 0.11f + py * 6f),
        Offset(w * 0.28f + px * 6f, h * 0.17f + py * 6f),
        Offset(w * 0.21f + px * 6f, h * 0.22f + py * 6f),
    )
    for (i in 0 until ptsLeft.lastIndex) {
        drawLine(
            color = lineTint.copy(alpha = 0.16f),
            start = ptsLeft[i],
            end = ptsLeft[i + 1],
            strokeWidth = 0.8.dp.toPx(),
        )
    }
    val ptsRight = listOf(
        Offset(w * 0.74f + px * 6f, h * 0.13f + py * 6f),
        Offset(w * 0.83f + px * 6f, h * 0.16f + py * 6f),
        Offset(w * 0.88f + px * 6f, h * 0.10f + py * 6f),
    )
    for (i in 0 until ptsRight.lastIndex) {
        drawLine(
            color = lineTint.copy(alpha = 0.16f),
            start = ptsRight[i],
            end = ptsRight[i + 1],
            strokeWidth = 0.8.dp.toPx(),
        )
    }
}

private fun DrawScope.drawDistantValleySilhouettes(
    w: Float,
    h: Float,
    horizonY: Float,
    px: Float,
    py: Float,
    alphaScale: Float,
    silBase: Color,
    rimTint: Color,
) {
    val silColor = silBase.copy(alpha = 0.84f * alphaScale + 0.14f)
    val rimColor = rimTint.copy(alpha = 0.18f * alphaScale)
    val shiftX = px * 10f
    val shiftY = py * 6f

    // Distant left spire
    val lx = w * 0.12f + shiftX
    val lw = w * 0.13f
    val lh = h * 0.16f
    drawRect(silColor, topLeft = Offset(lx, horizonY - lh + shiftY), size = Size(lw, lh))
    drawLine(rimColor, Offset(lx, horizonY - lh + shiftY), Offset(lx + lw, horizonY - lh + shiftY), 1.dp.toPx())

    // Distant right stepped citadel
    val rx = w * 0.76f + shiftX
    val rw = w * 0.15f
    val rh = h * 0.19f
    drawRect(silColor, topLeft = Offset(rx, horizonY - rh + shiftY), size = Size(rw, rh))
    drawRect(silColor, topLeft = Offset(rx + rw * 0.25f, horizonY - rh - 22.dp.toPx() + shiftY), size = Size(rw * 0.5f, 22.dp.toPx()))
}

private fun DrawScope.drawIsoPrism(
    path: Path,
    cx: Float,
    bottomY: Float,
    isoW: Float,
    isoD: Float,
    height: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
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
    path.moveTo(tL.x, tL.y)
    path.lineTo(tF.x, tF.y)
    path.lineTo(bF.x, bF.y)
    path.lineTo(bL.x, bL.y)
    path.close()
    drawPath(path, leftColor)

    path.reset()
    path.moveTo(tF.x, tF.y)
    path.lineTo(tR.x, tR.y)
    path.lineTo(bR.x, bR.y)
    path.lineTo(bF.x, bF.y)
    path.close()
    drawPath(path, rightColor)

    path.reset()
    path.moveTo(tB.x, tB.y)
    path.lineTo(tR.x, tR.y)
    path.lineTo(tF.x, tF.y)
    path.lineTo(tL.x, tL.y)
    path.close()
    drawPath(path, topColor)
}

private fun DrawScope.drawIsometricSanctuary(
    w: Float,
    h: Float,
    horizonY: Float,
    gateOpen: Float,
    breathe: Float,
    alphaScale: Float,
    parallax: Offset,
    polyPath: Path,
    archPath: Path,
    topStoneColor: Color,
    leftStoneColor: Color,
    rightStoneColor: Color,
    roseAccent: Color,
    goldEdgeColor: Color,
    creamColor: Color,
) {
    val unit = (w * 0.14f).coerceIn(44.dp.toPx(), 64.dp.toPx())
    val slideOut = gateOpen * w * 0.34f
    val sinkDown = gateOpen * h * 0.05f
    val center = Offset(w * 0.5f + parallax.x, horizonY + sinkDown + parallax.y * 0.4f)

    val topStone = topStoneColor.copy(alpha = alphaScale)
    val leftStone = leftStoneColor.copy(alpha = alphaScale)
    val rightStone = rightStoneColor.copy(alpha = alphaScale)
    val roseLeft = roseAccent.copy(alpha = 0.85f * alphaScale)

    // Left sliding temple tower
    val leftTowerX = center.x - unit * 1.45f - slideOut
    val leftTowerY = center.y + unit * 0.12f
    drawIsoPrism(
        polyPath,
        cx = leftTowerX,
        bottomY = leftTowerY,
        isoW = unit * 0.85f,
        isoD = unit * 0.85f,
        height = unit * 2.5f,
        topColor = topStone,
        leftColor = leftStone,
        rightColor = rightStone,
    )
    drawIsoPrism(
        polyPath,
        cx = leftTowerX,
        bottomY = leftTowerY - unit * 2.5f,
        isoW = unit * 0.52f,
        isoD = unit * 0.52f,
        height = unit * 0.7f,
        topColor = goldEdgeColor.copy(alpha = 0.78f * alphaScale),
        leftColor = roseLeft,
        rightColor = rightStone,
    )

    // Right sliding temple tower
    val rightTowerX = center.x + unit * 1.45f + slideOut
    val rightTowerY = center.y + unit * 0.12f
    drawIsoPrism(
        polyPath,
        cx = rightTowerX,
        bottomY = rightTowerY,
        isoW = unit * 0.85f,
        isoD = unit * 0.85f,
        height = unit * 2.5f,
        topColor = topStone,
        leftColor = leftStone,
        rightColor = rightStone,
    )
    drawIsoPrism(
        polyPath,
        cx = rightTowerX,
        bottomY = rightTowerY - unit * 2.5f,
        isoW = unit * 0.52f,
        isoD = unit * 0.52f,
        height = unit * 0.7f,
        topColor = goldEdgeColor.copy(alpha = 0.78f * alphaScale),
        leftColor = roseLeft,
        rightColor = rightStone,
    )

    // Central Sanctuary Pedestal & Ascending Monument Valley Steps
    val centralAlpha = (1f - gateOpen * 0.9f).coerceIn(0f, 1f) * alphaScale
    if (centralAlpha > 0.02f) {
        val cTop = topStoneColor.copy(alpha = centralAlpha)
        val cLeft = leftStoneColor.copy(alpha = centralAlpha)
        val cRight = rightStoneColor.copy(alpha = centralAlpha)

        drawIsoPrism(
            polyPath,
            cx = center.x,
            bottomY = center.y + unit * 0.55f,
            isoW = unit * 1.95f,
            isoD = unit * 1.95f,
            height = unit * 0.65f,
            topColor = cTop,
            leftColor = cLeft,
            rightColor = cRight,
        )

        val archBottom = center.y - unit * 0.1f
        val archHalfW = unit * 1.05f
        val archH = unit * 2.35f
        archPath.reset()
        archPath.moveTo(center.x - archHalfW, archBottom)
        archPath.lineTo(center.x - archHalfW, archBottom - (archH - archHalfW))
        archPath.arcTo(
            rect = Rect(
                center.x - archHalfW,
                archBottom - archH,
                center.x + archHalfW,
                archBottom - archH + archHalfW * 2f,
            ),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false,
        )
        archPath.lineTo(center.x + archHalfW, archBottom)
        drawPath(
            path = archPath,
            color = goldEdgeColor.copy(alpha = centralAlpha * (0.65f + breathe * 0.25f)),
            style = Stroke(width = 2.dp.toPx()),
        )

        for (step in 0 until 5) {
            val s = 1f - step * 0.12f
            drawIsoPrism(
                polyPath,
                cx = center.x,
                bottomY = center.y + unit * 0.2f - step * unit * 0.18f,
                isoW = unit * 0.9f * s,
                isoD = unit * 0.9f * s,
                height = unit * 0.18f,
                topColor = cTop,
                leftColor = roseAccent.copy(alpha = centralAlpha * 0.9f),
                rightColor = cRight,
            )
        }

        val figFoot = Offset(center.x, center.y - unit * 0.9f)
        val figH = unit * 0.62f
        val figW = figH * 0.36f
        polyPath.reset()
        polyPath.moveTo(figFoot.x - figW * 0.55f, figFoot.y)
        polyPath.lineTo(figFoot.x + figW * 0.55f, figFoot.y)
        polyPath.lineTo(figFoot.x + figW * 0.14f, figFoot.y - figH * 0.62f)
        polyPath.lineTo(figFoot.x - figW * 0.14f, figFoot.y - figH * 0.62f)
        polyPath.close()
        drawPath(polyPath, creamColor.copy(alpha = centralAlpha))

        val headR = figH * 0.11f
        val headY = figFoot.y - figH * 0.68f
        drawCircle(
            color = creamColor.copy(alpha = centralAlpha),
            radius = headR,
            center = Offset(figFoot.x, headY),
        )
        polyPath.reset()
        polyPath.moveTo(figFoot.x - headR * 1.4f, headY - headR * 0.2f)
        polyPath.lineTo(figFoot.x + headR * 1.4f, headY - headR * 0.2f)
        polyPath.lineTo(figFoot.x, figFoot.y - figH)
        polyPath.close()
        drawPath(polyPath, goldEdgeColor.copy(alpha = centralAlpha))
    }
}
