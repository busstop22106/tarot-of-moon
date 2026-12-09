package com.tarot.of.moon.feature.archive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.ArchiveInsightsSummary

@Composable
internal fun ArchiveInsightsCard(insights: ArchiveInsightsSummary) {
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
