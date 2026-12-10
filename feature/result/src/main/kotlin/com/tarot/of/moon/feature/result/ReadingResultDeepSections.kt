package com.tarot.of.moon.feature.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.MoonAudioController
import com.tarot.of.moon.core.designsystem.components.ElementalConstellationChart
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.TarotReadingResult

@Composable
internal fun ResultCalloutSurface(
    title: String,
    body: String,
    accentColor: Color,
    bodyColor: Color,
    containerColor: Color = accentColor.copy(alpha = 0.08f),
    borderColor: Color = accentColor.copy(alpha = 0.40f),
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(0.8.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
            )
            Text(
                text = body,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = bodyColor,
            )
        }
    }
}

@Composable
internal fun ReadingCandidVerdictCard(
    result: TarotReadingResult,
    theme: MoonThemeSpec,
) {
    if (result.candidVerdict.isBlank()) return
    val signalColor = Color(result.flowSignal.accentHex)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = theme.uiGlassSurface,
        border = BorderStroke(1.dp, signalColor.copy(alpha = 0.48f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "✦ 솔직한 핵심 결론",
                    fontSize = 11.5.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = signalColor,
                )
                Surface(
                    shape = CircleShape,
                    color = signalColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, signalColor.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = result.flowSignal.badgeLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = signalColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = result.candidVerdict,
                fontSize = 13.5.sp,
                lineHeight = 21.5.sp,
                color = MoonColors.MoonCream.copy(alpha = 0.96f),
            )
        }
    }
}

@Composable
internal fun ReadingConnectionCard(
    connectionAnalysis: String,
    innerVsOuterNote: String,
    intention: ReadingIntention,
    theme: MoonThemeSpec,
) {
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
            Text(
                text = "✦ 세 카드의 조합 스토리텔링",
                fontSize = 12.sp,
                letterSpacing = 1.1.sp,
                color = MoonColors.CrescentGold,
            )
            Text(
                text = connectionAnalysis,
                fontSize = 13.5.sp,
                lineHeight = 22.sp,
                color = MoonColors.MoonCream.copy(alpha = 0.94f),
            )
            if (innerVsOuterNote.isNotBlank()) {
                ResultCalloutSurface(
                    title = if (intention == ReadingIntention.LOVE) {
                        "✦ 두 사람의 온도차 · 겉과 속"
                    } else {
                        "✦ 겉모습과 숨은 현실 변수"
                    },
                    body = innerVsOuterNote,
                    accentColor = MoonColors.PearlLavender,
                    bodyColor = MoonColors.MoonCream.copy(alpha = 0.92f),
                    containerColor = Color(0x660A0E22),
                    borderColor = MoonColors.PearlLavender.copy(alpha = 0.36f),
                )
            }
        }
    }
}

@Composable
internal fun ReadingSynthesisAndGuidanceCard(
    result: TarotReadingResult,
) {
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

            if (result.doNowAction.isNotBlank() && result.avoidNowAction.isNotBlank()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ResultCalloutSurface(
                        title = "✦ 지금 바로 할 한 가지",
                        body = result.doNowAction,
                        accentColor = MoonColors.SeafoamMint,
                        bodyColor = MoonColors.MoonCream,
                    )
                    ResultCalloutSurface(
                        title = "✕ 지금 절대 피할 한 가지",
                        body = result.avoidNowAction,
                        accentColor = MoonColors.DustyRose,
                        bodyColor = MoonColors.MoonCream.copy(alpha = 0.92f),
                    )
                }
            }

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
                ResultCalloutSurface(
                    title = "전체 흐름에서 경계할 점",
                    body = result.cautionSummary,
                    accentColor = MoonColors.DustyRose,
                    bodyColor = MoonColors.MoonSilver,
                )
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

            if (result.luckyNumber.isNotBlank() && result.luckyItem.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "✦ 오늘의 기운을 돕는 행운 요소",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MoonColors.CrescentGold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LuckyTalismanTile(
                            label = "행운의 숫자",
                            value = result.luckyNumber,
                            note = result.luckyNumberNote,
                            accentColor = MoonColors.CrescentGold,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        LuckyTalismanTile(
                            label = "행운의 아이템",
                            value = result.luckyItem,
                            note = result.luckyItemNote,
                            accentColor = MoonColors.SeafoamMint,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LuckyTalismanTile(
                            label = "행운의 장소",
                            value = result.luckyPlace,
                            note = "",
                            accentColor = MoonColors.PearlLavender,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        LuckyTalismanTile(
                            label = "행운의 시간",
                            value = result.luckyTime,
                            note = "",
                            accentColor = MoonColors.CoralWarm,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LuckyTalismanTile(
    label: String,
    value: String,
    note: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0x660A0E22),
        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.34f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
                color = MoonColors.MoonCream,
            )
            if (note.isNotBlank()) {
                Text(
                    text = note,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MoonColors.MoonSilver.copy(alpha = 0.82f),
                )
            }
        }
    }
}

@Composable
internal fun ReadingReflectionNoteCard(
    noteDraft: String,
    isSaved: Boolean,
    focusManager: FocusManager,
    haptic: HapticFeedback,
    moonAudio: MoonAudioController,
    onNoteChange: (String) -> Unit,
    onSaveReading: () -> Unit,
    onOpenArchive: () -> Unit,
    onNewRitual: () -> Unit,
) {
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
                            focusManager.clearFocus()
                            if (isSaved) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                moonAudio.playSoftTouch()
                                onOpenArchive()
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                moonAudio.playReadingSeal()
                                onSaveReading()
                            }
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
}
