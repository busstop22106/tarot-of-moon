package com.tarot.of.moon.feature.sanctuary

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.card.CARD_RATIO
import com.tarot.of.moon.core.designsystem.card.CardBackImage
import com.tarot.of.moon.core.designsystem.card.FlippableMoonCard
import com.tarot.of.moon.core.designsystem.card.drawCardScene
import com.tarot.of.moon.core.designsystem.card.scenePalette
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.DailyMoonDraw
import com.tarot.of.moon.core.domain.MoonPhaseInfo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MoonPhaseEmblem(
    phase: MoonPhaseInfo,
    size: Dp = 40.dp,
    glowAccent: Color = MoonColors.CrescentGold,
    breatheProvider: () -> Float = { 0.5f },
    modifier: Modifier = Modifier,
) {
    val litPath = remember { Path() }
    Canvas(modifier = modifier.size(size)) {
        val breathe = breatheProvider()
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = this.size.minDimension * 0.36f

        // Soft lunar aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glowAccent.copy(alpha = 0.24f + breathe * 0.12f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = r * 1.9f,
            ),
            radius = r * 1.9f,
            center = Offset(cx, cy),
        )

        // Shadowed disc
        drawCircle(
            color = Color(0xFF161D3D),
            radius = r,
            center = Offset(cx, cy),
        )

        // Illuminated lunar fraction (0.0..0.5 waxing right limb, 0.5..1.0 waning left limb)
        val f = phase.cycleFraction.toFloat()
        val k = cos(2.0 * PI * f).toFloat()
        val sideSign = if (f <= 0.5f) 1f else -1f
        val innerSign = if (f <= 0.5f) k else -k
        val steps = 28

        litPath.reset()
        for (i in 0..steps) {
            val t = (-PI / 2.0 + PI * i / steps).toFloat()
            val x = cx + sideSign * r * cos(t)
            val y = cy + r * sin(t)
            if (i == 0) litPath.moveTo(x, y) else litPath.lineTo(x, y)
        }
        for (i in steps downTo 0) {
            val t = (-PI / 2.0 + PI * i / steps).toFloat()
            val x = cx + innerSign * r * cos(t)
            val y = cy + r * sin(t)
            litPath.lineTo(x, y)
        }
        litPath.close()

        drawPath(
            path = litPath,
            brush = Brush.radialGradient(
                colors = listOf(MoonColors.MoonCream, MoonColors.CrescentGold),
                center = Offset(cx + sideSign * r * 0.25f, cy - r * 0.15f),
                radius = r * 1.4f,
            ),
        )

        // Thin astrolabe rim around disc
        drawCircle(
            color = MoonColors.CrescentGold.copy(alpha = 0.55f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
fun DailyMoonCardBar(
    dailyDraw: DailyMoonDraw,
    activeAccent: Color,
    breatheProvider: () -> Float = { 0.5f },
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val moonTheme = LocalMoonTheme.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            moonAudio.playSoftTouch()
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "오늘의 한 장 열기" },
        shape = RoundedCornerShape(22.dp),
        color = moonTheme.uiGlassSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (dailyDraw.isRevealed) {
                moonTheme.uiGlassBorder
            } else {
                moonTheme.uiAccentPrimary.copy(alpha = 0.54f)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MoonPhaseEmblem(
                phase = dailyDraw.moonPhase,
                size = 44.dp,
                glowAccent = activeAccent,
                breatheProvider = breatheProvider,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${dailyDraw.displayDate} · ${dailyDraw.moonPhase.name}",
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = MoonColors.CrescentGold.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (dailyDraw.isRevealed) {
                        val dir = if (dailyDraw.isReversed) "역방향" else "정방향"
                        "오늘의 한 장 · ${dailyDraw.card.name} ($dir)"
                    } else {
                        "오늘의 한 장 뽑기"
                    },
                    fontFamily = DisplaySerif,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MoonColors.MoonCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (dailyDraw.isRevealed) {
                        dailyDraw.card.meaning(dailyDraw.isReversed)
                    } else {
                        dailyDraw.moonPhase.hint
                    },
                    fontSize = 11.5.sp,
                    color = MoonColors.MoonSilver.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .width(42.dp)
                    .aspectRatio(CARD_RATIO)
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        width = 1.dp,
                        color = MoonColors.CrescentGold.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                    ),
            ) {
                if (dailyDraw.isRevealed) {
                    val palette = scenePalette(dailyDraw.card)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
                            .graphicsLayer { rotationZ = if (dailyDraw.isReversed) 180f else 0f }
                            .padding(3.dp),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCardScene(dailyDraw.card)
                        }
                    }
                } else {
                    CardBackImage(
                        sampleSize = 2,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
fun LunarAstrolabeOrbitWidget(
    chamberPosition: Float,
    swayDeg: Float,
    starClockProvider: () -> Float,
    breatheProvider: () -> Float,
    moonPhase: MoonPhaseInfo,
    displayDate: String,
    activeAccent: Color,
    onCenterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val moonTheme = LocalMoonTheme.current
    val astrolabeGold = moonTheme.astrolabeRingPrimary
    val orbitLavender = moonTheme.astrolabeRingSecondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "달 궤도 아스트롤라베" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    moonAudio.playSoftTouch()
                    onCenterClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val starClock = starClockProvider()
                val breathe = breatheProvider()
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val rx = 104.dp.toPx()
                val ry = 36.dp.toPx()

                // Elliptical ambient glow fitted strictly within the 104.dp bounds so fade transitions never clip
                val glowRadiusY = (size.height * 0.48f).coerceAtMost(50.dp.toPx())
                scale(scaleX = 1.56f, scaleY = 1.0f, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                activeAccent.copy(alpha = 0.24f + breathe * 0.10f),
                                MoonColors.CrescentGold.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = glowRadiusY,
                        ),
                        radius = glowRadiusY,
                        center = Offset(cx, cy),
                    )
                }

                // Outer tilted astrolabe ellipse
                drawOval(
                    color = astrolabeGold.copy(alpha = 0.28f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.dp.toPx()),
                )

                // Inner dashed counter-tilted lunar track (phase wraps by exact multiples of dash period 14f)
                val innerRx = rx * 0.72f
                val innerRy = ry * 0.72f
                val dashPeriodPx = 14f
                val dashPhase = (starClock / (2f * PI.toFloat())) * dashPeriodPx * 5f
                drawOval(
                    color = orbitLavender.copy(alpha = 0.26f),
                    topLeft = Offset(cx - innerRx, cy - innerRy),
                    size = androidx.compose.ui.geometry.Size(innerRx * 2f, innerRy * 2f),
                    style = Stroke(
                        width = 0.9.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), phase = dashPhase),
                    ),
                )

                // Thin vertical meridian line piercing the center orb
                drawLine(
                    color = astrolabeGold.copy(alpha = 0.24f),
                    start = Offset(cx, cy - ry * 1.28f),
                    end = Offset(cx, cy + ry * 1.28f),
                    strokeWidth = 0.8.dp.toPx(),
                )

                // Subtle rotating degree ticks along the outer ring (tracks horizontal drag)
                val baseAngleRad = (-chamberPosition * (PI / 2.0)) + swayDeg * 0.015
                val tickCount = 24
                for (i in 0 until tickCount) {
                    val ang = baseAngleRad + i * (2.0 * PI / tickCount)
                    val px = cx + (rx * cos(ang)).toFloat()
                    val py = cy + (ry * sin(ang)).toFloat()
                    val majorTick = i % 6 == 0
                    val tickR = if (majorTick) 2.2.dp.toPx() else 1.0.dp.toPx()
                    val alpha = if (majorTick) 0.65f else 0.22f
                    drawCircle(
                        color = astrolabeGold.copy(alpha = alpha),
                        radius = tickR,
                        center = Offset(px, py),
                    )
                }

                // Four chapter orbital beacons along the tilted orbit; active chapter locks to front!
                for (chIdx in 0..3) {
                    val ang = (PI / 2.0) + (chIdx - chamberPosition) * (PI / 2.0)
                    val nx = cx + (rx * cos(ang)).toFloat()
                    val ny = cy + (ry * sin(ang)).toFloat()
                    val proximity = (1f - kotlin.math.abs(chIdx - chamberPosition)).coerceIn(0f, 1f)
                    if (proximity > 0.05f) {
                        drawCircle(
                            color = activeAccent.copy(alpha = proximity * 0.35f),
                            radius = (7.dp.toPx()) * proximity + 2.dp.toPx(),
                            center = Offset(nx, ny),
                        )
                    }
                    drawCircle(
                        color = if (proximity > 0.5f) MoonColors.CrescentGold else orbitLavender.copy(alpha = 0.45f),
                        radius = (2.2.dp.toPx()) + proximity * 2.1.dp.toPx(),
                        center = Offset(nx, ny),
                    )
                }

                // Gentle drifting golden satellite along the inner track (exact 2π periodicity so loop never jumps)
                val satAng = starClock
                val sx = cx + innerRx * cos(satAng)
                val sy = cy + innerRy * sin(satAng)
                drawCircle(
                    color = MoonColors.MoonCream.copy(alpha = 0.85f),
                    radius = 1.9.dp.toPx(),
                    center = Offset(sx, sy),
                )
            }

            // Real Moon Phase nested in the middle of the orbital rings
            MoonPhaseEmblem(
                phase = moonPhase,
                size = 44.dp,
                glowAccent = activeAccent,
                breatheProvider = breatheProvider,
            )
        }

        Text(
            text = "$displayDate · ${moonPhase.name}",
            fontSize = 11.5.sp,
            letterSpacing = 1.4.sp,
            color = moonTheme.uiTextCream.copy(alpha = 0.88f),
        )
    }
}

@Composable
fun DailyMoonDetailDialog(
    dailyDraw: DailyMoonDraw,
    onReveal: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val dirLabel = if (dailyDraw.isReversed) "역방향" else "정방향"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xBC040712))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 22.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 660.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xF5111733),
                border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MoonPhaseEmblem(
                                phase = dailyDraw.moonPhase,
                                size = 30.dp,
                            )
                            Column {
                                Text(
                                    text = "${dailyDraw.displayDate} · ${dailyDraw.moonPhase.name}",
                                    fontSize = 11.5.sp,
                                    color = MoonColors.CrescentGold,
                                )
                                Text(
                                    text = "달 밝기 ${dailyDraw.moonPhase.illuminationPercent}%",
                                    fontSize = 10.5.sp,
                                    color = MoonColors.MoonSilver,
                                )
                            }
                        }

                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = MoonColors.CardGlass,
                            border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
                        ) {
                            Text(
                                text = "✕",
                                fontSize = 13.sp,
                                color = MoonColors.MoonCream,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "오늘의 한 장",
                        fontFamily = DisplaySerif,
                        fontSize = 19.sp,
                        letterSpacing = 2.sp,
                        color = MoonColors.MoonCream,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (dailyDraw.isRevealed) {
                            "${dailyDraw.card.name} · $dirLabel"
                        } else {
                            "카드를 터치해 오늘의 기운을 펼쳐보세요"
                        },
                        fontSize = 12.sp,
                        color = MoonColors.MoonSilver,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FlippableMoonCard(
                        card = dailyDraw.card,
                        isReversed = dailyDraw.isReversed,
                        isRevealed = dailyDraw.isRevealed,
                        onClick = {
                            if (!dailyDraw.isRevealed) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                moonAudio.playCardFlip()
                                onReveal()
                            }
                        },
                        modifier = Modifier
                            .width(156.dp)
                            .aspectRatio(CARD_RATIO),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedVisibility(
                        visible = dailyDraw.isRevealed,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                dailyDraw.card.keywords.forEach { keyword ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MoonColors.CrescentGold.copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, MoonColors.CrescentGold.copy(alpha = 0.35f)),
                                    ) {
                                        Text(
                                            text = "#$keyword",
                                            fontSize = 11.sp,
                                            color = MoonColors.CrescentGold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MoonColors.CardGlass,
                                border = BorderStroke(1.dp, MoonColors.CrescentGold.copy(alpha = 0.45f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${dailyDraw.card.name} ($dirLabel)",
                                        fontFamily = DisplaySerif,
                                        fontSize = 14.sp,
                                        color = if (dailyDraw.isReversed) MoonColors.DustyRose else MoonColors.CrescentGold,
                                    )
                                    Text(
                                        text = dailyDraw.card.meaning(dailyDraw.isReversed),
                                        fontSize = 13.5.sp,
                                        lineHeight = 20.sp,
                                        color = MoonColors.MoonCream,
                                    )
                                }
                            }

                            Text(
                                text = dailyDraw.moonPhase.hint,
                                fontSize = 11.5.sp,
                                color = MoonColors.MoonSilver.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    if (!dailyDraw.isRevealed) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                moonAudio.playCardFlip()
                                onReveal()
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MoonColors.CrescentGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, MoonColors.CrescentGold),
                        ) {
                            Text(
                                text = "카드 펼치기",
                                fontFamily = DisplaySerif,
                                fontSize = 13.sp,
                                letterSpacing = 1.5.sp,
                                color = MoonColors.MoonCream,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
