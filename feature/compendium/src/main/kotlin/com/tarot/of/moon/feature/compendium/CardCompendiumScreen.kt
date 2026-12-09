package com.tarot.of.moon.feature.compendium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.card.MoonCardFace
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.TarotCard
import com.tarot.of.moon.core.domain.TarotSuit

private enum class CompendiumFilter(
    val label: String,
    val matches: (TarotCard) -> Boolean,
) {
    ALL("전체", { true }),
    MAJOR("메이저", { it.isMajor }),
    WANDS("완드", { it.suit == TarotSuit.WANDS }),
    CUPS("컵", { it.suit == TarotSuit.CUPS }),
    SWORDS("소드", { it.suit == TarotSuit.SWORDS }),
    PENTACLES("펜타클", { it.suit == TarotSuit.PENTACLES }),
}

@Composable
fun CardCompendiumScreen(
    cards: List<TarotCard>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    var activeFilter by remember { mutableStateOf(CompendiumFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilteredIndex by remember { mutableStateOf<Int?>(null) }

    val filteredCards = remember(cards, activeFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        cards.filter { card ->
            if (!activeFilter.matches(card)) return@filter false
            if (q.isEmpty()) return@filter true
            card.name.lowercase().contains(q) ||
                card.englishName.lowercase().contains(q) ||
                card.keywords.any { it.lowercase().contains(q) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(onClick = onBack)

            Text(
                text = "카드 도감",
                fontFamily = DisplaySerif,
                fontSize = 18.sp,
                letterSpacing = 2.sp,
                color = MoonColors.MoonCream,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MoonColors.CardGlass,
                border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
            ) {
                Text(
                    text = "${filteredCards.size}장",
                    fontSize = 11.5.sp,
                    color = MoonColors.CrescentGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        // Search input
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            color = MoonColors.CardGlass,
            border = BorderStroke(1.dp, MoonColors.CardGlassBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "카드 이름·영문·키워드 검색",
                            fontSize = 13.sp,
                            color = MoonColors.MoonMuted,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            selectedFilteredIndex = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.5.sp,
                            color = MoonColors.MoonCream,
                        ),
                        cursorBrush = SolidColor(MoonColors.CrescentGold),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "✕",
                        fontSize = 13.sp,
                        color = MoonColors.MoonSilver,
                        modifier = Modifier
                            .clickable {
                                searchQuery = ""
                                selectedFilteredIndex = null
                            }
                            .padding(horizontal = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Arcana & Suit filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(CompendiumFilter.entries) { filter ->
                val selected = filter == activeFilter
                val count = remember(cards, filter) { cards.count(filter.matches) }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeFilter = filter
                        selectedFilteredIndex = null
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MoonColors.CrescentGold.copy(alpha = 0.22f) else MoonColors.CardGlass,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MoonColors.CrescentGold else MoonColors.CardGlassBorder,
                    ),
                ) {
                    Text(
                        text = "${filter.label} ($count)",
                        fontSize = 12.sp,
                        color = if (selected) MoonColors.CrescentGold else MoonColors.MoonSilver,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredCards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "일치하는 카드가 없습니다",
                        fontFamily = DisplaySerif,
                        fontSize = 16.sp,
                        color = MoonColors.MoonCream,
                    )
                    Text(
                        text = "다른 이름이나 키워드로 다시 찾아보세요",
                        fontSize = 12.5.sp,
                        color = MoonColors.MoonSilver,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(filteredCards, key = { _, c -> c.id }) { idx, card ->
                    CompendiumGridTile(
                        card = card,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            moonAudio.playSoftTouch()
                            selectedFilteredIndex = idx
                        },
                    )
                }
            }
        }
    }

    val detailIdx = selectedFilteredIndex
    if (detailIdx != null && detailIdx in filteredCards.indices) {
        CardCompendiumDetailDialog(
            cards = filteredCards,
            initialIndex = detailIdx,
            onDismiss = { selectedFilteredIndex = null },
        )
    }
}

@Composable
private fun CompendiumGridTile(
    card: TarotCard,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MoonColors.CardGlass.copy(alpha = 0.72f),
        border = BorderStroke(0.8.dp, MoonColors.CardGlassBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MoonCardFace(
                card = card,
                reversed = false,
                compact = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = card.name,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MoonColors.MoonCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = card.roman ?: card.rankLabel,
                fontSize = 10.sp,
                color = MoonColors.MoonSilver.copy(alpha = 0.75f),
                maxLines = 1,
            )
        }
    }
}
