package com.tarot.of.moon.feature.draw

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.animation.LocalMoonAnimatedVisibilityScope
import com.tarot.of.moon.core.designsystem.animation.LocalMoonSharedTransitionScope
import com.tarot.of.moon.core.designsystem.card.FlippableMoonCard
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.ReadingIntention

@Composable
fun CardRevealScreen(
    intention: ReadingIntention,
    cards: List<DrawnCard>,
    revealedIndices: Set<Int>,
    onRevealCard: (Int) -> Unit,
    onRevealAll: () -> Unit,
    onProceedToResult: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    @OptIn(ExperimentalSharedTransitionApi::class)
    val sharedScope = LocalMoonSharedTransitionScope.current
    val animScope = LocalMoonAnimatedVisibilityScope.current
    val allRevealed = revealedIndices.size == 3

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val moonTapSize = 132.dp
        val moonHotspotX = (maxWidth - moonTapSize) * 0.5f
        val moonHotspotY = (maxHeight * 0.145f - moonTapSize * 0.5f).coerceAtLeast(0.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            MoonBackCircleButton(onClick = onBack)
        }

        Spacer(modifier = Modifier.weight(0.38f))

        Text(
            text = if (allRevealed) "달빛이 세 장을 비추었습니다" else "카드를 터치해 빛을 여세요",
            fontFamily = DisplaySerif,
            fontSize = 18.sp,
            letterSpacing = 1.5.sp,
            color = theme.uiTextCream,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(44.dp))

        // Three levitating flippable cards (center slightly higher like a Monument Valley altar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            cards.forEachIndexed { idx, drawn ->
                val isOpen = idx in revealedIndices
                val yOffset = if (idx == 1) (-14).dp else 8.dp
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .offset(y = yOffset),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = intention.positionLabel(drawn.position),
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = if (isOpen) theme.uiAccentPrimary else theme.uiTextSilver.copy(alpha = 0.72f),
                    )
                    @OptIn(ExperimentalSharedTransitionApi::class)
                    val sharedModifier = if (sharedScope != null && animScope != null) {
                        with(sharedScope) {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "ritual-card-$idx"),
                                animatedVisibilityScope = animScope,
                                boundsTransform = { _, _ ->
                                    tween(
                                        durationMillis = 560,
                                        delayMillis = idx * 45,
                                        easing = FastOutSlowInEasing,
                                    )
                                },
                            )
                        }
                    } else {
                        Modifier
                    }
                    FlippableMoonCard(
                        card = drawn.card,
                        isReversed = drawn.isReversed,
                        isRevealed = isOpen,
                        onClick = {
                            if (!isOpen) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                moonAudio.playCardFlip()
                                onRevealCard(idx)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(sharedModifier),
                    )
                    Box(
                        modifier = Modifier.height(22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isOpen,
                            enter = fadeIn(tween(420)),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = drawn.activeKeywords.firstOrNull().orEmpty(),
                                fontSize = 11.sp,
                                letterSpacing = 0.6.sp,
                                color = theme.uiTextSilver,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))
        Spacer(modifier = Modifier.weight(0.24f))

        Box(
            modifier = Modifier.height(54.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = allRevealed,
                transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(240)) },
                contentAlignment = Alignment.Center,
                label = "revealAction",
            ) { ready ->
                if (ready) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        theme.uiAccentPrimary.copy(alpha = 0.28f),
                                        theme.uiAccentSecondary.copy(alpha = 0.28f),
                                        theme.uiAccentPrimary.copy(alpha = 0.28f),
                                    ),
                                ),
                            )
                            .border(1.2.dp, theme.uiAccentPrimary.copy(alpha = 0.9f), CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                moonAudio.playReadingSeal()
                                onProceedToResult()
                            }
                            .padding(horizontal = 36.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "달의 해석 보기",
                            fontFamily = DisplaySerif,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.5.sp,
                            color = theme.uiTextCream,
                        )
                    }
                } else {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val remaining = (cards.size - revealedIndices.size).coerceAtLeast(1)
                            moonAudio.playCardFlipAll(remaining)
                            onRevealAll()
                        },
                        shape = CircleShape,
                        color = theme.uiAccentPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.2.dp, theme.uiAccentPrimary.copy(alpha = 0.72f)),
                    ) {
                        Text(
                            text = "모두 열기",
                            fontFamily = DisplaySerif,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp,
                            color = theme.uiAccentPrimary,
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 13.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.38f))
        }

        if (allRevealed) {
            Box(
                modifier = Modifier
                    .offset(x = moonHotspotX, y = moonHotspotY)
                    .size(moonTapSize)
                    .clip(CircleShape)
                    .semantics {
                        contentDescription = "초승달로 달의 해석 보기"
                        role = Role.Button
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        moonAudio.playReadingSeal()
                        onProceedToResult()
                    },
            )
        }
    }
}
