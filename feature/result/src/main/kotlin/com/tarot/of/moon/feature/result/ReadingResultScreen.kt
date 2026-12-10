package com.tarot.of.moon.feature.result

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.card.CARD_RATIO
import com.tarot.of.moon.core.designsystem.card.CardFrontImage
import com.tarot.of.moon.core.designsystem.components.MoonBackArrowIcon
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.TarotReadingResult
import com.tarot.of.moon.core.domain.tarotElement

@Composable
fun ReadingResultScreen(
    result: TarotReadingResult,
    focusedCardIndex: Int,
    noteDraft: String,
    isSaved: Boolean,
    openedFromArchive: Boolean,
    onFocusCard: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveReading: () -> Unit,
    onOpenArchive: () -> Unit = {},
    onNewRitual: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    val scroll = rememberScrollState()
    val focusedInsight = result.cardInsights.getOrNull(focusedCardIndex) ?: result.cardInsights.first()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Minimal top navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    moonAudio.playSoftTouch()
                    onBack()
                },
                shape = CircleShape,
                color = theme.uiGlassSurface,
                border = BorderStroke(1.dp, theme.uiGlassBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MoonBackArrowIcon(size = 15.dp)
                    Text(
                        text = if (openedFromArchive) "기록" else "처음으로",
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        color = theme.uiTextCream,
                    )
                }
            }

            Surface(
                color = theme.uiGlassSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, theme.uiAccentPrimary.copy(alpha = 0.50f)),
            ) {
                Text(
                    text = "${result.intention.label} · 공명 ${result.balance.lunarResonance}%",
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = theme.uiAccentPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Poetic Title & Arc Synthesis
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = result.title,
                    fontFamily = DisplaySerif,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.4.sp,
                    color = MoonColors.MoonCream,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = result.arcSummary,
                    fontSize = 13.5.sp,
                    lineHeight = 22.sp,
                    color = MoonColors.MoonSilver,
                    textAlign = TextAlign.Center,
                )
            }

            ReadingCandidVerdictCard(
                result = result,
                theme = theme,
            )

            // Interactive 3-Card Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                result.drawnCards.forEachIndexed { idx, drawn ->
                    val selected = idx == focusedCardIndex
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.04f else 0.92f,
                        animationSpec = spring(dampingRatio = 0.74f),
                        label = "resultCardScale",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                alpha = if (selected) 1f else 0.72f
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                moonAudio.playSoftTouch()
                                onFocusCard(idx)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(CARD_RATIO)
                                .then(
                                    if (selected) Modifier.border(
                                        1.8.dp,
                                        theme.uiAccentPrimary,
                                        RoundedCornerShape(14.dp),
                                    ) else Modifier
                                ),
                        ) {
                            CardFrontImage(
                                card = drawn.card,
                                isReversed = drawn.isReversed,
                                showCaption = true,
                                sampleSize = 1,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Text(
                            text = result.intention.positionLabel(drawn.position),
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = if (selected) theme.uiAccentPrimary else MoonColors.MoonMuted,
                        )
                    }
                }
            }

            // Focused Card Deep Interpretation Glass Tablet
            AnimatedContent(
                targetState = focusedInsight,
                transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(180)) },
                label = "focusedInsight",
            ) { insight ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = theme.uiGlassSurface,
                    border = BorderStroke(1.dp, theme.uiGlassBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = insight.headline,
                                fontSize = 12.sp,
                                letterSpacing = 1.1.sp,
                                color = MoonColors.CrescentGold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${focusedCardIndex + 1} / ${result.cardInsights.size}",
                                fontSize = 11.sp,
                                color = MoonColors.MoonSilver.copy(alpha = 0.72f),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "${insight.drawnCard.card.name} · ${insight.drawnCard.card.englishName}",
                                fontFamily = DisplaySerif,
                                fontSize = 19.sp,
                                color = MoonColors.MoonCream,
                            )
                            val c = insight.drawnCard.card
                            val el = c.tarotElement()
                            Text(
                                text = "${c.arcana} · ${el.koreanName}(${el.poeticEssence})",
                                fontSize = 11.5.sp,
                                color = MoonColors.MoonSilver.copy(alpha = 0.78f),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            insight.drawnCard.activeKeywords.forEach { kw ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MoonColors.SkyTwilight.copy(alpha = 0.72f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "#$kw",
                                        fontSize = 11.sp,
                                        color = MoonColors.MoonSilver,
                                    )
                                }
                            }
                        }

                        if (insight.symbolismNote.isNotBlank()) {
                            ResultCalloutSurface(
                                title = "카드의 상징과 원형",
                                body = insight.symbolismNote,
                                accentColor = MoonColors.PearlLavender,
                                bodyColor = MoonColors.MoonSilver,
                                containerColor = Color(0x660A0E22),
                                borderColor = MoonColors.CardGlassBorder,
                            )
                        }

                        if (insight.reversedLens.isNotBlank()) {
                            ResultCalloutSurface(
                                title = "✧ 역방향의 실제 작동 방식",
                                body = insight.reversedLens,
                                accentColor = MoonColors.DustyRose,
                                bodyColor = MoonColors.MoonCream.copy(alpha = 0.92f),
                            )
                        }

                        Text(
                            text = insight.interpretation,
                            fontSize = 14.sp,
                            lineHeight = 23.sp,
                            color = MoonColors.MoonCream.copy(alpha = 0.94f),
                        )

                        if (insight.chapterAdvice.isNotBlank()) {
                            ResultCalloutSurface(
                                title = "✦ 이 자리의 실천 조언",
                                body = insight.chapterAdvice,
                                accentColor = MoonColors.CrescentGold,
                                bodyColor = MoonColors.MoonCream,
                            )
                        }

                        if (insight.cautionNote.isNotBlank()) {
                            ResultCalloutSurface(
                                title = "✧ 함께 살필 점",
                                body = insight.cautionNote,
                                accentColor = MoonColors.DustyRose,
                                bodyColor = MoonColors.MoonSilver,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (focusedCardIndex > 0) "‹ 이전 카드" else "",
                                fontSize = 11.5.sp,
                                color = MoonColors.CrescentGold,
                                modifier = Modifier
                                    .clickable(enabled = focusedCardIndex > 0) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        moonAudio.playSoftTouch()
                                        onFocusCard(focusedCardIndex - 1)
                                    }
                                    .padding(vertical = 4.dp),
                            )
                            Text(
                                text = "카드를 눌러 각각 확인해 보세요",
                                fontSize = 10.5.sp,
                                color = MoonColors.MoonMuted,
                            )
                            Text(
                                text = if (focusedCardIndex < result.cardInsights.lastIndex) "다음 카드 ›" else "",
                                fontSize = 11.5.sp,
                                color = MoonColors.CrescentGold,
                                modifier = Modifier
                                    .clickable(enabled = focusedCardIndex < result.cardInsights.lastIndex) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        moonAudio.playSoftTouch()
                                        onFocusCard(focusedCardIndex + 1)
                                    }
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (result.connectionAnalysis.isNotBlank()) {
                ReadingConnectionCard(
                    connectionAnalysis = result.connectionAnalysis,
                    innerVsOuterNote = result.innerVsOuterNote,
                    intention = result.intention,
                    theme = theme,
                )
            }

            ReadingSynthesisAndGuidanceCard(result = result)

            ReadingReflectionNoteCard(
                noteDraft = noteDraft,
                isSaved = isSaved,
                focusManager = focusManager,
                haptic = haptic,
                moonAudio = moonAudio,
                onNoteChange = onNoteChange,
                onSaveReading = onSaveReading,
                onOpenArchive = onOpenArchive,
                onNewRitual = onNewRitual,
            )

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
