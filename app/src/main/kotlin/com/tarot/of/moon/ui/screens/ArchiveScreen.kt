package com.tarot.of.moon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.audio.LocalMoonAudio
import com.tarot.of.moon.domain.ArchiveInsightsSummary
import com.tarot.of.moon.domain.MoonArchivePolicy
import com.tarot.of.moon.domain.TarotReadingResult
import com.tarot.of.moon.ui.CARD_RATIO
import com.tarot.of.moon.ui.components.CardFrontImage
import com.tarot.of.moon.ui.components.IntentionSigil
import com.tarot.of.moon.ui.components.MoonBackCircleButton
import com.tarot.of.moon.ui.components.MoonConfirmDialog
import com.tarot.of.moon.ui.theme.DisplaySerif
import com.tarot.of.moon.ui.theme.MoonColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ArchiveScreen(
    readings: List<TarotReadingResult>,
    insights: ArchiveInsightsSummary?,
    onOpenReading: (TarotReadingResult) -> Unit,
    onDeleteReading: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val dateFormat = remember { SimpleDateFormat("yyyy.MM.dd · HH:mm", Locale.KOREA) }
    var pendingDeleteReading by remember { mutableStateOf<TarotReadingResult?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(onClick = onBack)

            Text(
                text = "달빛 기록함",
                fontFamily = DisplaySerif,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = MoonColors.MoonCream,
            )

            val isFull = readings.size >= MoonArchivePolicy.MAX_ARCHIVE_COUNT
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isFull) MoonColors.CrescentGold.copy(alpha = 0.14f) else MoonColors.CardGlass,
                border = BorderStroke(
                    1.dp,
                    if (isFull) MoonColors.CrescentGold.copy(alpha = 0.65f) else MoonColors.CardGlassBorder,
                ),
            ) {
                Text(
                    text = "${readings.size} / ${MoonArchivePolicy.MAX_ARCHIVE_COUNT}",
                    fontSize = 11.sp,
                    color = if (isFull) MoonColors.CrescentGold else MoonColors.MoonSilver,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        if (readings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "아직 새겨진 달빛이 없습니다",
                        fontFamily = DisplaySerif,
                        fontSize = 17.sp,
                        color = MoonColors.MoonCream,
                    )
                    Text(
                        text = "세 장의 카드를 뽑고 오늘 밤의 이야기를 간직해 보세요",
                        fontSize = 13.sp,
                        color = MoonColors.MoonSilver,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (insights != null) {
                    item(key = "archive_insights_header") {
                        ArchiveInsightsCard(insights = insights)
                    }
                }
                items(readings, key = { it.id }) { reading ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenReading(reading)
                            },
                        shape = RoundedCornerShape(22.dp),
                        color = MoonColors.CardGlass,
                        border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                    IntentionSigil(
                                        intention = reading.intention,
                                        selected = true,
                                        size = 16.dp,
                                    )
                                    Text(
                                        text = "${reading.intention.label} · ${dateFormat.format(Date(reading.timestampMillis))}",
                                        fontSize = 11.sp,
                                        color = MoonColors.CrescentGold,
                                    )
                                }
                                Text(
                                    text = "지우기",
                                    fontSize = 11.sp,
                                    color = MoonColors.MoonMuted,
                                    modifier = Modifier
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            moonAudio.playSoftTouch()
                                            pendingDeleteReading = reading
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }

                            Text(
                                text = reading.title,
                                fontFamily = DisplaySerif,
                                fontSize = 18.sp,
                                color = MoonColors.MoonCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                reading.drawnCards.forEach { drawn ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(CARD_RATIO),
                                    ) {
                                        CardFrontImage(
                                            card = drawn.card,
                                            isReversed = drawn.isReversed,
                                            showCaption = true,
                                            sampleSize = 2,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }
                            }

                            if (reading.userNote.isNotBlank()) {
                                Text(
                                    text = "“${reading.userNote}”",
                                    fontSize = 12.5.sp,
                                    color = MoonColors.MoonSilver,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    val targetReading = pendingDeleteReading
    if (targetReading != null) {
        MoonConfirmDialog(
            title = "달빛 기록을 지울까요?",
            subjectQuote = "‘${targetReading.title}’",
            body = "이 밤의 기록과 메모를 지우면 다시 꺼내 볼 수 없습니다.",
            confirmLabel = "지우기",
            confirmAccent = MoonColors.DustyRose,
            dismissLabel = "남겨두기",
            crest = {
                IntentionSigil(
                    intention = targetReading.intention,
                    selected = true,
                    size = 24.dp,
                )
            },
            onConfirm = {
                onDeleteReading(targetReading.id)
                pendingDeleteReading = null
            },
            onDismiss = { pendingDeleteReading = null },
        )
    }
}

@Composable
private fun ArchiveInsightsCard(insights: ArchiveInsightsSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xCC141B38),
        border = BorderStroke(1.dp, MoonColors.CrescentGold.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "✦ 나의 달빛 통계",
                    fontFamily = DisplaySerif,
                    fontSize = 15.sp,
                    color = MoonColors.CrescentGold,
                )
                Text(
                    text = "총 ${insights.totalReadings}회 기록 · 정방향 ${insights.uprightPercent}%",
                    fontSize = 11.sp,
                    color = MoonColors.MoonSilver,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InsightStatPill(
                    label = "자주 찾은 달",
                    value = insights.topIntention.label,
                    modifier = Modifier.weight(1f),
                )
                InsightStatPill(
                    label = "최다 등장 카드",
                    value = "${insights.mostFrequentCardName} (${insights.mostFrequentCardCount}회)",
                    modifier = Modifier.weight(1.4f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                insights.elementShares.take(4).forEach { share ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = share.element.koreanName,
                            fontSize = 11.sp,
                            color = MoonColors.MoonSilver,
                            modifier = Modifier.width(34.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MoonColors.CardGlass),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((share.percent / 100f).coerceIn(0.08f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(share.element.accentHex)),
                            )
                        }
                        Text(
                            text = "${share.percent}%",
                            fontSize = 11.sp,
                            color = Color(share.element.accentHex),
                            modifier = Modifier.width(32.dp),
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MoonColors.CardGlass,
        border = BorderStroke(0.8.dp, MoonColors.CardGlassBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MoonColors.MoonMuted,
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MoonColors.MoonCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
