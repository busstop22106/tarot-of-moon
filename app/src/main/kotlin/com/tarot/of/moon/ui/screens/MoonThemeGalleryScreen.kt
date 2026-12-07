package com.tarot.of.moon.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.audio.LocalMoonAudio
import com.tarot.of.moon.data.TarotDeck
import com.tarot.of.moon.domain.MoonThemeId
import com.tarot.of.moon.domain.MoonThemes
import com.tarot.of.moon.domain.SavedThemeState
import com.tarot.of.moon.ui.CARD_RATIO
import com.tarot.of.moon.ui.components.CardBackImage
import com.tarot.of.moon.ui.components.FlippableMoonCard
import com.tarot.of.moon.ui.components.MoonBackCircleButton
import com.tarot.of.moon.ui.theme.DisplaySerif

@Composable
fun MoonThemeGalleryScreen(
    themeState: SavedThemeState,
    previewThemeId: MoonThemeId,
    onSelectPreview: (MoonThemeId) -> Unit,
    onApplyTheme: (MoonThemeId) -> Unit,
    onPurchaseTheme: (MoonThemeId) -> Unit,
    onPurchaseAllBundle: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val previewTheme = MoonThemes.of(previewThemeId)
    val isUnlocked = themeState.isUnlocked(previewThemeId)
    val isEquipped = themeState.selectedThemeId == previewThemeId
    val lockedPaidCount = MoonThemes.paidThemes.count { !themeState.isUnlocked(it.id) }
    val unlockedTotal = MoonThemes.all.count { themeState.isUnlocked(it.id) }

    var heroCardRevealed by remember(previewThemeId) { mutableStateOf(false) }
    val showcaseCard = remember(previewThemeId) {
        val targetId = when (previewThemeId) {
            MoonThemeId.MIDNIGHT_MOON -> "major-18" // 달
            MoonThemeId.CRIMSON_ECLIPSE -> "major-19" // 태양
            MoonThemeId.SAKURA_DAWN -> "major-6" // 연인
            MoonThemeId.AURORA_SANCTUARY -> "major-17" // 별
        }
        TarotDeck.allCards.find { it.id == targetId } ?: TarotDeck.allCards.first()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(onClick = onBack)

            Text(
                text = "달빛 테마",
                fontFamily = DisplaySerif,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = previewTheme.uiTextCream,
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = previewTheme.uiGlassSurface,
                border = BorderStroke(1.dp, previewTheme.uiGlassBorder),
            ) {
                Text(
                    text = "$unlockedTotal / ${MoonThemes.all.size} 소장",
                    fontSize = 11.sp,
                    color = previewTheme.uiAccentPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        // Interactive Hero Card Deck Showcase floating over live world background
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                // Fanned deck cards peeking behind hero card so it feels like a real physical deck
                CardBackImage(
                    theme = previewTheme,
                    sampleSize = 2,
                    modifier = Modifier
                        .width(108.dp)
                        .aspectRatio(CARD_RATIO)
                        .offset(x = (-28).dp, y = 6.dp)
                        .graphicsLayer {
                            rotationZ = -9f
                            alpha = 0.62f
                        },
                )
                CardBackImage(
                    theme = previewTheme,
                    sampleSize = 2,
                    modifier = Modifier
                        .width(108.dp)
                        .aspectRatio(CARD_RATIO)
                        .offset(x = 28.dp, y = 6.dp)
                        .graphicsLayer {
                            rotationZ = 9f
                            alpha = 0.62f
                        },
                )

                // Flippable hero preview card showing bespoke card back & themed front foil frame
                FlippableMoonCard(
                    card = showcaseCard,
                    isReversed = false,
                    isRevealed = heroCardRevealed,
                    theme = previewTheme,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        moonAudio.playCardFlip()
                        heroCardRevealed = !heroCardRevealed
                    },
                    modifier = Modifier.width(124.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (heroCardRevealed) "카드를 터치하면 뒷면으로 돌아갑니다" else "카드를 터치해 앞·뒷면 살펴보기",
                fontSize = 11.sp,
                letterSpacing = 0.6.sp,
                color = previewTheme.uiTextSilver.copy(alpha = 0.78f),
            )
        }

        // Theme Picker Swatch Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MoonThemes.all.forEach { spec ->
                val selected = spec.id == previewThemeId
                val owned = themeState.isUnlocked(spec.id)
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moonAudio.playSoftTouch()
                        onSelectPreview(spec.id)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) spec.uiAccentPrimary.copy(alpha = 0.22f) else previewTheme.uiGlassSurface,
                    border = BorderStroke(
                        width = if (selected) 1.4.dp else 1.dp,
                        color = if (selected) spec.uiAccentPrimary else previewTheme.uiGlassBorder,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(spec.uiAccentPrimary, spec.haloPrimary),
                                    ),
                                )
                                .border(1.dp, spec.uiTextCream.copy(alpha = 0.7f), CircleShape),
                        )
                        Text(
                            text = when (spec.id) {
                                MoonThemeId.MIDNIGHT_MOON -> "깊은 밤"
                                MoonThemeId.CRIMSON_ECLIPSE -> "붉은 달"
                                MoonThemeId.SAKURA_DAWN -> "벚꽃 정원"
                                MoonThemeId.AURORA_SANCTUARY -> "오로라"
                            },
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) spec.uiTextCream else previewTheme.uiTextSilver,
                            maxLines = 1,
                        )
                        Text(
                            text = when {
                                themeState.selectedThemeId == spec.id -> "적용 중"
                                owned -> "소장함"
                                else -> spec.priceDisplay
                            },
                            fontSize = 9.5.sp,
                            color = if (owned) spec.uiAccentPrimary else previewTheme.uiTextSilver.copy(alpha = 0.72f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Collector Info & Purchase / Apply Glass Card
        AnimatedContent(
            targetState = previewTheme,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "themeDetailCard",
        ) { spec ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = spec.uiGlassSurface,
                border = BorderStroke(1.1.dp, spec.uiAccentPrimary.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = spec.uiAccentPrimary.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, spec.uiAccentPrimary.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = "✦ ${spec.badge}",
                                fontSize = 10.5.sp,
                                color = spec.uiAccentPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = spec.subtitle,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = spec.uiTextSilver.copy(alpha = 0.72f),
                        )
                    }

                    Text(
                        text = spec.title,
                        fontFamily = DisplaySerif,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp,
                        color = spec.uiTextCream,
                    )

                    Text(
                        text = spec.description,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = spec.uiTextSilver,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isEquipped) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(spec.uiAccentPrimary.copy(alpha = 0.14f))
                                .border(1.dp, spec.uiAccentPrimary.copy(alpha = 0.65f), CircleShape)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "✦ 현재 적용 중인 테마",
                                fontFamily = DisplaySerif,
                                fontSize = 13.5.sp,
                                letterSpacing = 1.sp,
                                color = spec.uiAccentPrimary,
                            )
                        }
                    } else if (isUnlocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            spec.uiAccentPrimary.copy(alpha = 0.30f),
                                            spec.uiAccentSecondary.copy(alpha = 0.28f),
                                        ),
                                    ),
                                )
                                .border(1.2.dp, spec.uiAccentPrimary, CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    moonAudio.playReadingSeal()
                                    onApplyTheme(spec.id)
                                }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "이 테마 적용하기",
                                fontFamily = DisplaySerif,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.2.sp,
                                color = spec.uiTextCream,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            spec.uiAccentPrimary.copy(alpha = 0.34f),
                                            spec.uiAccentSecondary.copy(alpha = 0.32f),
                                        ),
                                    ),
                                )
                                .border(1.2.dp, spec.uiAccentPrimary, CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    moonAudio.playReadingSeal()
                                    onPurchaseTheme(spec.id)
                                }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "이 테마 소장하기 · ${spec.priceDisplay}",
                                fontFamily = DisplaySerif,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp,
                                color = spec.uiTextCream,
                            )
                        }

                        if (lockedPaidCount >= 2) {
                            Text(
                                text = "프리미엄 3종 모두 소장 · ${MoonThemes.BUNDLE_DISPLAY_PRICE} ›",
                                fontSize = 11.5.sp,
                                color = spec.uiAccentPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        moonAudio.playReadingSeal()
                                        onPurchaseAllBundle()
                                    }
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
