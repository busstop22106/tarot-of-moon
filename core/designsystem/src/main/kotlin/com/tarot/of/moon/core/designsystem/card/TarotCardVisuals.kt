package com.tarot.of.moon.core.designsystem.card

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.designsystem.performance.LocalMoonPerformance
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import com.tarot.of.moon.core.domain.TarotCard
import com.tarot.of.moon.core.domain.displayNumeral
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CardBackImage(
    modifier: Modifier = Modifier,
    sampleSize: Int = 1,
    theme: MoonThemeSpec = LocalMoonTheme.current,
) {
    val bmp by rememberCardArtwork(theme.cardBackAssetPath, sampleSize = sampleSize)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(theme.cardBackFallbackBg)
            .border(1.3.dp, theme.cardFrontFramePrimary.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
    ) {
        val loaded = bmp
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun CardFrontImage(
    card: TarotCard,
    isReversed: Boolean,
    showCaption: Boolean = true,
    @Suppress("UNUSED_PARAMETER") sampleSize: Int = 1,
    theme: MoonThemeSpec = LocalMoonTheme.current,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isReversed) {
        theme.cardFrontFrameReversed.copy(alpha = 0.78f)
    } else {
        theme.cardFrontFramePrimary.copy(alpha = 0.90f)
    }
    val numeral = card.displayNumeral()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cardBackFallbackBg)
            .border(1.3.dp, borderColor, RoundedCornerShape(16.dp)),
    ) {
        MoonCardFace(
            card = card,
            reversed = isReversed,
            compact = true,
            modifier = Modifier.fillMaxSize(),
        )

        if (theme.cardFrontTintOverlay != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(theme.cardFrontTintOverlay),
            )
        }

        // Metallic collector inner filigree frame & corner stars matching active theme
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 5.5.dp.toPx()
            val innerW = (size.width - inset * 2f).coerceAtLeast(1f)
            val innerH = (size.height - inset * 2f).coerceAtLeast(1f)
            drawRoundRect(
                color = theme.cardFrontCornerFiligree.copy(alpha = 0.34f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(innerW, innerH),
                cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
                style = Stroke(width = 0.85.dp.toPx()),
            )
            if (!theme.isFree) {
                val starR = 3.2.dp.toPx()
                val starCorners = listOf(
                    Offset(inset + 5.dp.toPx(), inset + 5.dp.toPx()),
                    Offset(size.width - inset - 5.dp.toPx(), inset + 5.dp.toPx()),
                )
                val sp = Path()
                for (c in starCorners) {
                    sp.reset()
                    sp.moveTo(c.x, c.y - starR)
                    sp.quadraticTo(c.x + starR * 0.2f, c.y - starR * 0.2f, c.x + starR, c.y)
                    sp.quadraticTo(c.x + starR * 0.2f, c.y + starR * 0.2f, c.x, c.y + starR)
                    sp.quadraticTo(c.x - starR * 0.2f, c.y + starR * 0.2f, c.x - starR, c.y)
                    sp.quadraticTo(c.x - starR * 0.2f, c.y - starR * 0.2f, c.x, c.y - starR)
                    sp.close()
                    drawPath(sp, color = theme.cardFrontCornerFiligree.copy(alpha = 0.72f))
                }
            }
        }

        if (showCaption) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.24f to MoonColors.SkyAbyss.copy(alpha = 0.94f),
                            0.55f to MoonColors.SkyAbyss,
                            1f to MoonColors.SkyAbyss,
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val labelTop = when {
                        numeral.isNotEmpty() && isReversed -> "$numeral · 역"
                        isReversed -> "역방향"
                        else -> numeral
                    }
                    if (labelTop.isNotEmpty()) {
                        Text(
                            text = labelTop,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp,
                            color = if (isReversed) theme.cardFrontFrameReversed else theme.uiAccentPrimary,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = card.name,
                        fontFamily = DisplaySerif,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = theme.uiTextCream,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun FlippableMoonCard(
    card: TarotCard,
    isReversed: Boolean,
    isRevealed: Boolean,
    onClick: () -> Unit,
    theme: MoonThemeSpec = LocalMoonTheme.current,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 145f,
        ),
        label = "cardFlip",
    )

    // Shimmer & particle burst triggered when card flips open
    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(isRevealed) {
        if (isRevealed) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            )
        } else {
            burstProgress.snapTo(0f)
        }
    }

    val perf = LocalMoonPerformance.current
    val levitationState = if (perf.enableCardLevitation) {
        rememberInfiniteTransition(label = "cardFloat").animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "levitation",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier
            .aspectRatio(CARD_RATIO)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Golden aura behind card + burst particles on reveal
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val glowAlpha = if (isRevealed) 0.36f else 0.16f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isReversed && isRevealed) theme.cardFrontFrameReversed else theme.uiAccentPrimary).copy(alpha = glowAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = size.maxDimension * 0.75f,
                ),
                radius = size.maxDimension * 0.75f,
                center = Offset(cx, cy),
            )

            val p = burstProgress.value
            if (p > 0.01f && p < 0.99f) {
                val fade = (1f - p)
                for (i in 0 until 14) {
                    val ang = i * (2f * PI.toFloat() / 14f) + 0.2f
                    val dist = (size.minDimension * 0.38f) + p * size.minDimension * 0.45f
                    val px = cx + cos(ang) * dist
                    val py = cy + sin(ang) * dist * 1.25f
                    drawCircle(
                        color = theme.uiAccentPrimary.copy(alpha = fade * 0.85f),
                        radius = (3.2.dp.toPx()) * (1f - p * 0.5f),
                        center = Offset(px, py),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = levitationState.value * density
                    rotationY = rotation
                    cameraDistance = 16f * density
                    val scaleBoost = 1f + (if (rotation in 30f..150f) 0.06f else 0f)
                    scaleX = scaleBoost
                    scaleY = scaleBoost
                },
        ) {
            if (rotation <= 90f) {
                CardBackImage(modifier = Modifier.fillMaxSize(), theme = theme)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                ) {
                    CardFrontImage(
                        card = card,
                        isReversed = isReversed,
                        showCaption = true,
                        theme = theme,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Specular light ribbon sweep across face right after 90° flip
                    val p = burstProgress.value
                    if (p in 0.05f..0.95f) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            val sweepX = (-0.4f + p * 1.8f) * size.width
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        theme.uiAccentPrimary.copy(alpha = 0.28f * (1f - p)),
                                        Color.Transparent,
                                    ),
                                    start = Offset(sweepX - 80f, 0f),
                                    end = Offset(sweepX + 80f, size.height),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
