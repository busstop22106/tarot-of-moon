package com.tarot.of.moon.core.designsystem.card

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.TarotCard

/** 타로 카드의 5:8 비율 상수. */
const val CARD_RATIO = 5f / 8f

/**
 * 카드 앞면 일러스트 및 정보 렌더러.
 * [compact]가 true이면 78장 도감/결과 썸네일용으로 장면과 영문 이름만 표시한다.
 */
@Composable
fun MoonCardFace(
    card: TarotCard,
    reversed: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val palette = scenePalette(card)
    Box(
        modifier = modifier
            .aspectRatio(CARD_RATIO)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(listOf(palette.top, palette.bottom)),
            )
            .border(1.dp, MoonColors.Gold.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .graphicsLayer { rotationZ = if (reversed) 180f else 0f }
            .padding(if (compact) 6.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = card.englishName.uppercase(),
                fontFamily = FontFamily.Serif,
                fontSize = if (compact) 7.sp else 10.sp,
                letterSpacing = 1.5.sp,
                color = MoonColors.Moonlight,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Spacer(Modifier.height(if (compact) 3.dp else 6.dp))
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MoonColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(4.dp),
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
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = card.suit?.let { "${it.koreanName} · ${it.element}" } ?: card.arcana,
                    fontSize = 11.sp,
                    color = MoonColors.Mist,
                    textAlign = TextAlign.Center,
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
