package com.tarot.of.moon.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.data.PickedCard
import com.tarot.of.moon.data.TarotCard
import com.tarot.of.moon.ui.theme.MoonColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** 카드 비율. 타로 카드의 5:8 비율이다. */
const val CARD_RATIO = 5f / 8f

/** 카드 뒷면. 깊은 밤색 바탕에 금빛 테두리, 가운데 초승달과 별.
 *  글자는 쓰지 않는다. 장면은 [drawCardScene]과 짝을 이룬다. */
@Composable
fun MoonCardBack(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(CARD_RATIO)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(MoonColors.Stone, MoonColors.StoneDeep)
                )
            )
            .border(1.dp, MoonColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val inset = 14f
            drawRoundRect(
                color = MoonColors.Gold.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = size.copy(
                    width = size.width - inset * 2,
                    height = size.height - inset * 2
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
            val rng = Random(3)
            repeat(24) {
                val x = inset + rng.nextFloat() * (size.width - inset * 2)
                val y = inset + rng.nextFloat() * (size.height - inset * 2)
                drawCircle(
                    Color.White.copy(alpha = 0.12f + rng.nextFloat() * 0.25f),
                    radius = 1.2f + rng.nextFloat() * 1.6f,
                    center = Offset(x, y)
                )
            }
            val center = Offset(size.width / 2f, size.height * 0.42f)
            val radius = size.width * 0.21f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MoonColors.Moonlight, Color(0xFFE8D9B0)),
                    center = center,
                    radius = radius * 1.3f
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = MoonColors.Stone,
                radius = radius,
                center = center + Offset(-radius * 0.85f, -radius * 0.15f)
            )
            // 초승달 아래 작은 별 하나.
            val star = Offset(size.width / 2f, size.height * 0.66f)
            drawLine(
                MoonColors.Gold.copy(alpha = 0.8f),
                star - Offset(10f, 0f),
                star + Offset(10f, 0f),
                strokeWidth = 2f
            )
            drawLine(
                MoonColors.Gold.copy(alpha = 0.8f),
                star - Offset(0f, 10f),
                star + Offset(0f, 10f),
                strokeWidth = 2f
            )
            drawCircle(MoonColors.Gold, 3f, star)
        }
    }
}

/** 카드 앞면. 재활용한 78장 장면([drawCardScene])을 가운데에 두고,
 *  이름·수트·키워드를 아래에 얹는다. [compact]면 장면과 영문 이름만. */
@Composable
fun MoonCardFace(
    card: TarotCard,
    reversed: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = scenePalette(card)
    Box(
        modifier = modifier
            .aspectRatio(CARD_RATIO)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(listOf(palette.top, palette.bottom))
            )
            .border(1.dp, MoonColors.Gold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .graphicsLayer { rotationZ = if (reversed) 180f else 0f }
            .padding(if (compact) 6.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = card.englishName.uppercase(),
                fontFamily = FontFamily.Serif,
                fontSize = if (compact) 7.sp else 10.sp,
                letterSpacing = 1.5.sp,
                color = MoonColors.Moonlight,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(Modifier.height(if (compact) 3.dp else 6.dp))
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MoonColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                Canvas(Modifier.fillMaxSize()) { drawCardScene(card) }
            }
            if (!compact) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = card.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = MoonColors.Ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = card.suit?.let { "${it.koreanName} · ${it.element}" } ?: card.arcana,
                    fontSize = 11.sp,
                    color = MoonColors.Mist,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Row {
                    card.keywords.forEachIndexed { index, keyword ->
                        if (index > 0) {
                            Text(" · ", color = MoonColors.Mist, fontSize = 12.sp)
                        }
                        Text(keyword, color = MoonColors.Gold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

/** 뒤집기 카드. [flipped]가 되면 1100ms 동안 Y축으로 돌아
 *  뒷면에서 앞면으로 넘어간다. */
@Composable
fun FlipCard(
    picked: PickedCard,
    flipped: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 200.dp
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "cardFlip"
    )
    Box(
        modifier = modifier
            .width(width)
            .height(width / CARD_RATIO)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            MoonCardBack(Modifier.fillMaxSize())
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                MoonCardFace(picked.card, picked.reversed, Modifier.fillMaxSize())
            }
        }
    }
}

/** 카드를 뒤집는 순간 퍼지는 금빛 먼지. [trigger]가 바뀔 때마다 한 번. */
@Composable
fun Stardust(trigger: Int, modifier: Modifier = Modifier, calm: Boolean = false) {
    if (calm || trigger <= 0) return
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
    }
    val particles = remember {
        val rng = Random(11)
        List(26) {
            val angle = rng.nextFloat() * (2f * Math.PI).toFloat()
            DustParticle(
                dx = cos(angle),
                dy = sin(angle),
                distance = 0.55f + rng.nextFloat() * 0.45f,
                size = 2f + rng.nextFloat() * 3.5f
            )
        }
    }
    val value = progress.value
    Canvas(modifier) {
        if (value <= 0f || value >= 1f) return@Canvas
        val maxRadius = size.minDimension * 0.62f
        drawCircle(
            color = MoonColors.Gold.copy(alpha = (1f - value) * 0.45f),
            radius = maxRadius * value,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
        for (p in particles) {
            val radius = maxRadius * p.distance * value
            drawCircle(
                color = MoonColors.Gold.copy(alpha = (1f - value) * 0.9f),
                radius = p.size * (1f - value * 0.4f),
                center = center + Offset(p.dx * radius, p.dy * radius)
            )
        }
    }
}

private data class DustParticle(val dx: Float, val dy: Float, val distance: Float, val size: Float)
