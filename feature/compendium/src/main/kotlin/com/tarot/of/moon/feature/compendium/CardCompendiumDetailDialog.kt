package com.tarot.of.moon.feature.compendium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tarot.of.moon.core.designsystem.card.MoonCardFace
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.TarotCard

@Composable
internal fun CardCompendiumDetailDialog(
    cards: List<TarotCard>,
    initialIndex: Int,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var currentIndex by remember(initialIndex, cards) { mutableIntStateOf(initialIndex) }
    var previewReversed by remember { mutableStateOf(false) }
    val card = cards[currentIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8040712))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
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
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${currentIndex + 1} / ${cards.size}",
                            fontSize = 12.sp,
                            color = MoonColors.CrescentGold,
                        )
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

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))

                        MoonCardFace(
                            card = card,
                            reversed = previewReversed,
                            modifier = Modifier.width(136.dp),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Orientation toggle
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(false to "정방향", true to "역방향").forEach { (isRev, label) ->
                                val active = previewReversed == isRev
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        previewReversed = isRev
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (active) {
                                        (if (isRev) MoonColors.DustyRose else MoonColors.CrescentGold).copy(alpha = 0.22f)
                                    } else {
                                        MoonColors.CardGlass
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) {
                                            if (isRev) MoonColors.DustyRose else MoonColors.CrescentGold
                                        } else {
                                            MoonColors.CardGlassBorder
                                        },
                                    ),
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        color = if (active) {
                                            if (isRev) MoonColors.DustyRose else MoonColors.CrescentGold
                                        } else {
                                            MoonColors.MoonSilver
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${card.englishName} · ${
                                card.suit?.let { "${it.koreanName}(${it.element})" }
                                    ?: "메이저 아르카나 ${card.roman.orEmpty()}"
                            }",
                            fontSize = 12.sp,
                            color = MoonColors.MoonSilver,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        MeaningBox(
                            title = "정방향 해석",
                            text = card.upright,
                            highlighted = !previewReversed,
                            accentColor = MoonColors.CrescentGold,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        MeaningBox(
                            title = "역방향 해석",
                            text = card.reversed,
                            highlighted = previewReversed,
                            accentColor = MoonColors.DustyRose,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Previous / Next navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            onClick = {
                                if (currentIndex > 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentIndex -= 1
                                    previewReversed = false
                                }
                            },
                            enabled = currentIndex > 0,
                            shape = RoundedCornerShape(16.dp),
                            color = MoonColors.CardGlass.copy(alpha = if (currentIndex > 0) 1f else 0.4f),
                            border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
                        ) {
                            Text(
                                text = "‹ 이전 카드",
                                fontSize = 12.sp,
                                color = if (currentIndex > 0) MoonColors.MoonCream else MoonColors.MoonMuted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }

                        Surface(
                            onClick = {
                                if (currentIndex < cards.lastIndex) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    currentIndex += 1
                                    previewReversed = false
                                }
                            },
                            enabled = currentIndex < cards.lastIndex,
                            shape = RoundedCornerShape(16.dp),
                            color = MoonColors.CardGlass.copy(alpha = if (currentIndex < cards.lastIndex) 1f else 0.4f),
                            border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
                        ) {
                            Text(
                                text = "다음 카드 ›",
                                fontSize = 12.sp,
                                color = if (currentIndex < cards.lastIndex) MoonColors.MoonCream else MoonColors.MoonMuted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeaningBox(
    title: String,
    text: String,
    highlighted: Boolean,
    accentColor: Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) accentColor.copy(alpha = 0.09f) else MoonColors.CardGlass.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (highlighted) 1.dp else 0.7.dp,
            color = if (highlighted) accentColor.copy(alpha = 0.7f) else MoonColors.CardGlassBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
            )
            Text(
                text = text,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MoonColors.MoonCream,
            )
        }
    }
}
