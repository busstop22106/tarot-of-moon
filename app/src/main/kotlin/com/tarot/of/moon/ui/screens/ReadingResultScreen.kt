package com.tarot.of.moon.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.audio.LocalMoonAudio
import com.tarot.of.moon.domain.LocalMoonTheme
import com.tarot.of.moon.domain.MoonArchivePolicy
import com.tarot.of.moon.domain.TarotReadingResult
import com.tarot.of.moon.domain.tarotElement
import com.tarot.of.moon.ui.CARD_RATIO
import com.tarot.of.moon.ui.components.CardFrontImage
import com.tarot.of.moon.ui.components.ElementalConstellationChart
import com.tarot.of.moon.ui.components.MoonBackArrowIcon
import com.tarot.of.moon.ui.theme.DisplaySerif
import com.tarot.of.moon.ui.theme.MoonColors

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
            .navigationBarsPadding(),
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
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0x660A0E22),
                                border = BorderStroke(0.7.dp, MoonColors.CardGlassBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "카드의 상징과 원형",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MoonColors.PearlLavender,
                                    )
                                    Text(
                                        text = insight.symbolismNote,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = MoonColors.MoonSilver,
                                    )
                                }
                            }
                        }

                        Text(
                            text = insight.interpretation,
                            fontSize = 14.sp,
                            lineHeight = 23.sp,
                            color = MoonColors.MoonCream.copy(alpha = 0.94f),
                        )

                        if (insight.chapterAdvice.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MoonColors.CrescentGold.copy(alpha = 0.08f),
                                border = BorderStroke(0.8.dp, MoonColors.CrescentGold.copy(alpha = 0.42f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "✦ 이 자리의 실천 조언",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MoonColors.CrescentGold,
                                    )
                                    Text(
                                        text = insight.chapterAdvice,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = MoonColors.MoonCream,
                                    )
                                }
                            }
                        }

                        if (insight.cautionNote.isNotBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MoonColors.DustyRose.copy(alpha = 0.08f),
                                border = BorderStroke(0.8.dp, MoonColors.DustyRose.copy(alpha = 0.40f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "✧ 함께 살필 점",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MoonColors.DustyRose,
                                    )
                                    Text(
                                        text = insight.cautionNote,
                                        fontSize = 12.5.sp,
                                        lineHeight = 19.sp,
                                        color = MoonColors.MoonSilver,
                                    )
                                }
                            }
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

            // Three-Card Connection & Pattern Analysis Tablet
            if (result.connectionAnalysis.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = theme.uiGlassSurface,
                    border = BorderStroke(1.dp, theme.uiGlassBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "✦ 세 카드의 연결과 패턴 분석",
                            fontSize = 12.sp,
                            letterSpacing = 1.1.sp,
                            color = MoonColors.CrescentGold,
                        )
                        Text(
                            text = result.connectionAnalysis,
                            fontSize = 13.5.sp,
                            lineHeight = 22.sp,
                            color = MoonColors.MoonCream.copy(alpha = 0.94f),
                        )
                    }
                }
            }

            // Elemental Constellation & Lunar Synthesis Tablet
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MoonColors.CardGlass,
                border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "✦ 달빛의 종합 조언 & 실천 가이드",
                        fontSize = 12.sp,
                        letterSpacing = 1.2.sp,
                        color = MoonColors.CrescentGold,
                    )
                    Text(
                        text = result.synthesisGuidance,
                        fontSize = 14.sp,
                        lineHeight = 23.sp,
                        color = MoonColors.MoonCream,
                    )

                    if (result.actionChecklist.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "오늘 실천할 3가지 행동",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MoonColors.CrescentGold,
                            )
                            result.actionChecklist.forEachIndexed { idx, action ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0x660A0E22),
                                    border = BorderStroke(0.7.dp, MoonColors.CardGlassBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MoonColors.CrescentGold.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MoonColors.CrescentGold,
                                            )
                                        }
                                        Text(
                                            text = action,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.5.sp,
                                            color = MoonColors.MoonCream,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (result.cautionSummary.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MoonColors.DustyRose.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, MoonColors.DustyRose.copy(alpha = 0.38f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "전체 흐름에서 경계할 점",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MoonColors.DustyRose,
                                )
                                Text(
                                    text = result.cautionSummary,
                                    fontSize = 12.5.sp,
                                    lineHeight = 19.sp,
                                    color = MoonColors.MoonSilver,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ElementalConstellationChart(
                                balance = result.balance,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Text(
                                text = "불",
                                fontSize = 9.sp,
                                color = MoonColors.CoralWarm,
                                modifier = Modifier.align(Alignment.TopCenter),
                            )
                            Text(
                                text = "물",
                                fontSize = 9.sp,
                                color = MoonColors.SeafoamMint,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                            Text(
                                text = "흙",
                                fontSize = 9.sp,
                                color = MoonColors.CrescentGold,
                                modifier = Modifier.align(Alignment.CenterStart),
                            )
                            Text(
                                text = "바람",
                                fontSize = 9.sp,
                                color = MoonColors.PearlLavender,
                                modifier = Modifier.align(Alignment.CenterEnd),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(result.luckyColorHex))
                                        .border(1.dp, MoonColors.MoonCream.copy(alpha = 0.6f), CircleShape),
                                )
                                Text(
                                    text = result.luckyColorName,
                                    fontSize = 13.sp,
                                    color = MoonColors.MoonCream,
                                )
                            }
                            Text(
                                text = result.luckyMoment,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MoonColors.MoonSilver,
                            )
                        }
                    }
                }
            }

            // Personal Reflection & Local Save Seal
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MoonColors.CardGlass,
                border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val clampedDraft = MoonArchivePolicy.clampNote(noteDraft)
                        OutlinedTextField(
                            value = clampedDraft,
                            onValueChange = { onNoteChange(MoonArchivePolicy.clampNote(it)) },
                            placeholder = {
                                Text(
                                    text = "오늘 밤의 마음을 한 줄로 남겨 보세요",
                                    fontSize = 13.sp,
                                    color = MoonColors.MoonMuted,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MoonColors.MoonCream,
                                unfocusedTextColor = MoonColors.MoonCream,
                                focusedBorderColor = MoonColors.CrescentGold.copy(alpha = 0.7f),
                                unfocusedBorderColor = MoonColors.PearlLavender.copy(alpha = 0.25f),
                                cursorColor = MoonColors.CrescentGold,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "${clampedDraft.length} / ${MoonArchivePolicy.MAX_NOTE_LENGTH}",
                            fontSize = 11.sp,
                            color = if (clampedDraft.length >= MoonArchivePolicy.MAX_NOTE_LENGTH) {
                                MoonColors.CrescentGold
                            } else {
                                MoonColors.MoonMuted
                            },
                            modifier = Modifier.align(Alignment.End),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (isSaved) Brush.horizontalGradient(
                                        listOf(
                                            MoonColors.SeafoamMint.copy(alpha = 0.22f),
                                            MoonColors.SeafoamMint.copy(alpha = 0.16f),
                                        ),
                                    )
                                    else Brush.horizontalGradient(
                                        listOf(
                                            MoonColors.CrescentGold.copy(alpha = 0.28f),
                                            MoonColors.DustyRose.copy(alpha = 0.28f),
                                        ),
                                    ),
                                )
                                .border(
                                    1.dp,
                                    if (isSaved) MoonColors.SeafoamMint.copy(alpha = 0.8f) else MoonColors.CrescentGold.copy(alpha = 0.8f),
                                    CircleShape,
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    moonAudio.playReadingSeal()
                                    onSaveReading()
                                }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isSaved) "✦ 달빛에 새겨짐" else "달빛에 새기기",
                                fontSize = 13.sp,
                                letterSpacing = 1.2.sp,
                                color = if (isSaved) MoonColors.SeafoamMint else MoonColors.MoonCream,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MoonColors.SkyTwilight.copy(alpha = 0.65f))
                                .border(1.dp, MoonColors.CardGlassBorder, CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onNewRitual()
                                }
                                .padding(horizontal = 20.dp, vertical = 13.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "새로 뽑기",
                                fontSize = 13.sp,
                                color = MoonColors.MoonSilver,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
