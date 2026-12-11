package com.tarot.of.moon.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.ElementalBalance
import com.tarot.of.moon.core.domain.ReadingIntention
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IntentionSigil(
    intention: ReadingIntention,
    selected: Boolean,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val strokeColor = if (selected) MoonColors.CrescentGold else MoonColors.MoonSilver.copy(alpha = 0.65f)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val stroke = Stroke(width = 1.5.dp.toPx())

        when (intention) {
            ReadingIntention.GENERAL -> {
                // Crescent + orbit ring
                drawCircle(color = strokeColor, radius = w * 0.36f, center = Offset(cx, cy), style = stroke)
                drawCircle(color = strokeColor, radius = w * 0.14f, center = Offset(cx, cy))
            }
            ReadingIntention.LOVE -> {
                // Interlocking twin diamond/rings
                drawCircle(color = strokeColor, radius = w * 0.24f, center = Offset(cx - w * 0.11f, cy), style = stroke)
                drawCircle(color = strokeColor, radius = w * 0.24f, center = Offset(cx + w * 0.11f, cy), style = stroke)
            }
            ReadingIntention.WORK -> {
                // Ascending architectural obelisk triangle
                val p = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.82f, h * 0.82f)
                    lineTo(w * 0.18f, h * 0.82f)
                    close()
                }
                drawPath(p, color = strokeColor, style = stroke)
                drawLine(strokeColor, Offset(cx, h * 0.14f), Offset(cx, h * 0.82f), strokeWidth = 1.1.dp.toPx())
            }
            ReadingIntention.WEALTH -> {
                // Coin emblem with inner diamond resonance
                drawCircle(color = strokeColor, radius = w * 0.36f, center = Offset(cx, cy), style = stroke)
                val r = w * 0.16f
                val d = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(d, color = strokeColor, style = Stroke(width = 1.2.dp.toPx()))
            }
        }
    }
}

@Composable
fun ArchiveMonolithIcon(
    tint: Color = MoonColors.CrescentGold,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.4.dp.toPx())
        // Three stacked lunar tablets
        drawRect(tint, topLeft = Offset(w * 0.22f, h * 0.18f), size = Size(w * 0.56f, h * 0.64f), style = stroke)
        drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.5f, h * 0.42f))
        drawLine(tint, Offset(w * 0.34f, h * 0.62f), Offset(w * 0.66f, h * 0.62f), strokeWidth = 1.2.dp.toPx())
    }
}

@Composable
fun CompendiumDeckIcon(
    tint: Color = MoonColors.CrescentGold,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.3.dp.toPx())
        // Back offset card edge
        drawLine(tint.copy(alpha = 0.6f), Offset(w * 0.34f, h * 0.14f), Offset(w * 0.80f, h * 0.14f), strokeWidth = 1.2.dp.toPx())
        drawLine(tint.copy(alpha = 0.6f), Offset(w * 0.80f, h * 0.14f), Offset(w * 0.80f, h * 0.72f), strokeWidth = 1.2.dp.toPx())
        // Front card with mini moon dot
        drawRect(tint, topLeft = Offset(w * 0.20f, h * 0.24f), size = Size(w * 0.48f, h * 0.62f), style = stroke)
        drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.44f, h * 0.50f))
    }
}

@Composable
fun SettingsAstrolabeIcon(
    tint: Color = MoonColors.CrescentGold,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val stroke = Stroke(width = 1.3.dp.toPx())
        drawCircle(color = tint, radius = w * 0.20f, center = Offset(cx, cy), style = stroke)
        val innerR = w * 0.31f
        val outerR = w * 0.43f
        for (i in 0 until 6) {
            val ang = i * (PI / 3.0)
            drawLine(
                color = tint,
                start = Offset(cx + (innerR * cos(ang)).toFloat(), cy + (innerR * sin(ang)).toFloat()),
                end = Offset(cx + (outerR * cos(ang)).toFloat(), cy + (outerR * sin(ang)).toFloat()),
                strokeWidth = 1.4.dp.toPx(),
            )
        }
    }
}

@Composable
fun ElementalConstellationChart(
    balance: ElementalBalance,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxR = (minOf(w, h) * 0.29f)

        // Concentric geometric rings
        for (ring in listOf(0.35f, 0.68f, 1.0f)) {
            drawCircle(
                color = MoonColors.CrescentGold.copy(alpha = 0.16f),
                radius = maxR * ring,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Four elemental axes: Top=Fire, Right=Air, Bottom=Water, Left=Earth
        val axes = listOf(
            -PI / 2.0 to balance.fire,
            0.0 to balance.air,
            PI / 2.0 to balance.water,
            PI to balance.earth,
        )
        val poly = Path()
        axes.forEachIndexed { idx, (ang, value) ->
            val r = maxR * (0.22f + value.coerceIn(0f, 1f) * 0.78f)
            val px = cx + cos(ang).toFloat() * r
            val py = cy + sin(ang).toFloat() * r
            val endX = cx + cos(ang).toFloat() * maxR
            val endY = cy + sin(ang).toFloat() * maxR
            drawLine(
                color = MoonColors.PearlLavender.copy(alpha = 0.22f),
                start = Offset(cx, cy),
                end = Offset(endX, endY),
                strokeWidth = 1.dp.toPx(),
            )
            if (idx == 0) poly.moveTo(px, py) else poly.lineTo(px, py)
        }
        poly.close()

        drawPath(
            path = poly,
            brush = Brush.radialGradient(
                colors = listOf(
                    MoonColors.CrescentGold.copy(alpha = 0.45f),
                    MoonColors.SeafoamMint.copy(alpha = 0.18f),
                ),
                center = Offset(cx, cy),
                radius = maxR,
            ),
        )
        drawPath(
            path = poly,
            color = MoonColors.CrescentGold.copy(alpha = 0.85f),
            style = Stroke(width = 1.8.dp.toPx()),
        )

        axes.forEach { (ang, value) ->
            val r = maxR * (0.22f + value.coerceIn(0f, 1f) * 0.78f)
            val px = cx + cos(ang).toFloat() * r
            val py = cy + sin(ang).toFloat() * r
            drawCircle(color = MoonColors.MoonCream, radius = 3.2.dp.toPx(), center = Offset(px, py))
        }
    }
}

@Composable
fun MoonBackArrowIcon(
    tint: Color = MoonColors.MoonCream,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cy = h * 0.5f
        val strokePx = 1.65.dp.toPx()

        val tipX = w * 0.22f
        val tailX = w * 0.78f
        val headDx = w * 0.27f
        val headDy = h * 0.26f

        // Center shaft
        drawLine(
            color = tint,
            start = Offset(tipX + strokePx * 0.4f, cy),
            end = Offset(tailX, cy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        // Symmetrical chevron arms centered vertically on cy
        val chevron = Path().apply {
            moveTo(tipX + headDx, cy - headDy)
            lineTo(tipX, cy)
            lineTo(tipX + headDx, cy + headDy)
        }
        drawPath(
            path = chevron,
            color = tint,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
fun MoonBackCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            moonAudio.playSoftTouch()
            onClick()
        },
        modifier = modifier
            .size(40.dp)
            .semantics { contentDescription = "뒤로 가기" },
        shape = CircleShape,
        color = MoonColors.CardGlass,
        border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            MoonBackArrowIcon(size = 18.dp)
        }
    }
}

@Composable
fun SettingsSoundNoteIcon(
    enabled: Boolean,
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val color = if (enabled) tint else tint.copy(alpha = 0.45f)
        val strokePx = 1.8.dp.toPx()

        // Eighth-note oval head + vertical stem + graceful top flag (Monument Valley style)
        drawOval(
            color = color,
            topLeft = Offset(w * 0.24f, h * 0.62f),
            size = Size(w * 0.26f, h * 0.20f),
        )
        drawLine(
            color = color,
            start = Offset(w * 0.47f, h * 0.71f),
            end = Offset(w * 0.47f, h * 0.16f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        val flag = Path().apply {
            moveTo(w * 0.47f, h * 0.16f)
            quadraticTo(w * 0.76f, h * 0.24f, w * 0.68f, h * 0.42f)
        }
        drawPath(
            path = flag,
            color = color,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        if (!enabled) {
            drawLine(
                color = MoonColors.DustyRose,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun SettingsSfxWaveIcon(
    enabled: Boolean,
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val color = if (enabled) tint else tint.copy(alpha = 0.45f)
        val strokePx = 1.7.dp.toPx()

        // Minimalist geometric speaker cone + twin celestial sound ripples
        val cone = Path().apply {
            moveTo(w * 0.17f, h * 0.41f)
            lineTo(w * 0.32f, h * 0.41f)
            lineTo(w * 0.50f, h * 0.25f)
            lineTo(w * 0.50f, h * 0.75f)
            lineTo(w * 0.32f, h * 0.59f)
            lineTo(w * 0.17f, h * 0.59f)
            close()
        }
        drawPath(
            path = cone,
            color = color,
            style = Stroke(width = strokePx, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )

        // Inner & outer acoustic wave arcs
        drawArc(
            color = color,
            startAngle = -42f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = Offset(w * 0.48f, h * 0.34f),
            size = Size(w * 0.22f, h * 0.32f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = -46f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(w * 0.55f, h * 0.22f),
            size = Size(w * 0.30f, h * 0.56f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        if (!enabled) {
            drawLine(
                color = MoonColors.DustyRose,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun SettingsResetArrowIcon(
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.52f
        val radius = w * 0.30f
        val strokePx = 1.65.dp.toPx()

        // Clockwise circular arc ending cleanly at upper-right (-45° / 315°)
        val startAngleDeg = 20f
        val sweepAngleDeg = 295f
        val endAngleRad = (startAngleDeg + sweepAngleDeg) * (PI / 180.0)

        drawArc(
            color = tint,
            startAngle = startAngleDeg,
            sweepAngle = sweepAngleDeg,
            useCenter = false,
            topLeft = Offset(cx - radius, cy - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        // Arrowhead anchored directly at the arc endpoint, aligned with the clockwise approach
        val tip = Offset(
            x = cx + (radius * cos(endAngleRad)).toFloat(),
            y = cy + (radius * sin(endAngleRad)).toFloat(),
        )
        val headLen = w * 0.145f
        val upperWingRad = -95.0 * (PI / 180.0)
        val innerWingRad = -185.0 * (PI / 180.0)
        val head = Path().apply {
            moveTo(
                tip.x + (headLen * cos(upperWingRad)).toFloat(),
                tip.y + (headLen * sin(upperWingRad)).toFloat(),
            )
            lineTo(tip.x, tip.y)
            lineTo(
                tip.x + (headLen * cos(innerWingRad)).toFloat(),
                tip.y + (headLen * sin(innerWingRad)).toFloat(),
            )
        }
        drawPath(
            path = head,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun SettingsThemeCrescentIcon(
    accentColor: Color = MoonColors.CrescentGold,
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w * 0.5f, h * 0.5f)
        val strokePx = 1.6.dp.toPx()

        // Outer delicate ring
        drawCircle(
            color = tint.copy(alpha = 0.85f),
            radius = w * 0.33f,
            center = c,
            style = Stroke(width = strokePx),
        )
        // Four tiny diamond cardinal sparkles on ring
        val dotR = 1.4.dp.toPx()
        for ((dx, dy) in listOf(0f to -w * 0.33f, 0f to w * 0.33f, -w * 0.33f to 0f, w * 0.33f to 0f)) {
            drawCircle(color = accentColor, radius = dotR, center = Offset(c.x + dx, c.y + dy))
        }
        // Inner luminous tilted 4-point star
        val starR = w * 0.17f
        val star = Path().apply {
            moveTo(c.x, c.y - starR)
            quadraticTo(c.x + starR * 0.22f, c.y - starR * 0.22f, c.x + starR, c.y)
            quadraticTo(c.x + starR * 0.22f, c.y + starR * 0.22f, c.x, c.y + starR)
            quadraticTo(c.x - starR * 0.22f, c.y + starR * 0.22f, c.x - starR, c.y)
            quadraticTo(c.x - starR * 0.22f, c.y - starR * 0.22f, c.x, c.y - starR)
            close()
        }
        drawPath(star, color = accentColor)
    }
}

@Composable
fun SettingsPrivacyShieldIcon(
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = 1.6.dp.toPx()
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.28f)
            lineTo(w * 0.78f, h * 0.50f)
            quadraticTo(w * 0.76f, h * 0.73f, w * 0.5f, h * 0.85f)
            quadraticTo(w * 0.24f, h * 0.73f, w * 0.22f, h * 0.50f)
            lineTo(w * 0.22f, h * 0.28f)
            close()
        }
        drawPath(shield, color = tint, style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color = MoonColors.CrescentGold, radius = 2.dp.toPx(), center = Offset(w * 0.5f, h * 0.49f))
    }
}

@Composable
fun SettingsAppVersionIcon(
    tint: Color = MoonColors.MoonCream,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val strokePx = 1.6.dp.toPx()
        drawCircle(color = tint, radius = w * 0.32f, center = Offset(cx, cy), style = Stroke(width = strokePx))
        drawCircle(color = MoonColors.CrescentGold, radius = 1.7.dp.toPx(), center = Offset(cx, h * 0.34f))
        drawLine(
            color = tint,
            start = Offset(cx, h * 0.45f),
            end = Offset(cx, h * 0.67f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }
}
