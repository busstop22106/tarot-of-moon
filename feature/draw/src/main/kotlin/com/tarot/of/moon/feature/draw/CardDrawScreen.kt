package com.tarot.of.moon.feature.draw

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.animation.LocalMoonAnimatedVisibilityScope
import com.tarot.of.moon.core.designsystem.animation.LocalMoonSharedTransitionScope
import com.tarot.of.moon.core.designsystem.card.CARD_RATIO
import com.tarot.of.moon.core.designsystem.card.CardBackImage
import com.tarot.of.moon.core.designsystem.components.MoonBackCircleButton
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.domain.DeckEntry
import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.SpreadPosition
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

private data class FlyingCardFlight(
    val id: Long,
    val cardId: String,
    val slotIndex: Int,
    val startCenter: Offset,
    val startWidthPx: Float,
    val startHeightPx: Float,
    val startRotationDeg: Float,
    val endCenter: Offset,
    val endWidthPx: Float,
    val endHeightPx: Float,
)

@Composable
fun CardDrawScreen(
    intention: ReadingIntention,
    deck: List<DeckEntry>,
    isShuffling: Boolean,
    shuffleId: Int,
    selectedCards: List<DrawnCard>,
    onPickCard: (DeckEntry) -> Unit,
    onReshuffle: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val theme = LocalMoonTheme.current
    @OptIn(ExperimentalSharedTransitionApi::class)
    val sharedScope = LocalMoonSharedTransitionScope.current
    val animScope = LocalMoonAnimatedVisibilityScope.current
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp

    val shuffleAnim = remember { Animatable(0f) }
    val fanProgress = remember { Animatable(0f) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val slotRects = remember { mutableStateMapOf<Int, Rect>() }
    val activeFlights = remember { mutableStateListOf<FlyingCardFlight>() }
    var nextFlightId by remember { mutableStateOf(1L) }

    // Pre-position the 78-card ribbon at center and drive the continuous orbital-gather animation
    LaunchedEffect(shuffleId, deck.size) {
        activeFlights.clear()
        if (deck.isNotEmpty()) {
            listState.scrollToItem(deck.size / 2)
        }
        if (shuffleId > 0) {
            moonAudio.playShuffleWeave()
        }
        fanProgress.snapTo(0f)
        shuffleAnim.snapTo(0f)
        shuffleAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1360, easing = LinearEasing),
        )
    }

    // Bloom smoothly outward from the converged center stack into the curved lunar arc
    LaunchedEffect(isShuffling) {
        if (!isShuffling) {
            if (shuffleAnim.value < 1f) {
                shuffleAnim.animateTo(1f, animationSpec = tween(durationMillis = 60))
            }
            fanProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.84f,
                    stiffness = 85f,
                ),
            )
        }
    }

    // Tactile luxury cardstock flick sound while scrolling through the 78-card lunar arc
    LaunchedEffect(listState, isShuffling) {
        if (isShuffling) return@LaunchedEffect
        var prevCenteredIndex: Int? = null
        snapshotFlow {
            if (!listState.isScrollInProgress || fanProgress.value <= 0.65f) {
                null
            } else {
                val layout = listState.layoutInfo
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) * 0.5f
                layout.visibleItemsInfo.minByOrNull { item ->
                    abs((item.offset + item.size * 0.5f) - viewportCenter)
                }?.index
            }
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { centeredIdx ->
                if (prevCenteredIndex != null && centeredIdx != prevCenteredIndex) {
                    moonAudio.playCardScrollTick()
                }
                prevCenteredIndex = centeredIdx
            }
    }

    val promptText = intention.drawPrompt(selectedCards.size)
    val inFlightSlots = activeFlights.map { it.slotIndex }.toSet()

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        // Minimal top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoonBackCircleButton(onClick = onBack)

            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReshuffle()
                },
                shape = RoundedCornerShape(20.dp),
                color = theme.uiGlassSurface,
                border = BorderStroke(1.dp, theme.uiGlassBorder),
            ) {
                Text(
                    text = "✦ 다시 섞기",
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = theme.uiAccentPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.74f))

        // Three Floating Isometric Pedestal Slots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpreadPosition.entries.forEachIndexed { idx, pos ->
                val picked = selectedCards.getOrNull(idx)
                val isNext = idx == selectedCards.size
                val slotScale by animateFloatAsState(
                    targetValue = if (picked != null) 1f else if (isNext) 1.03f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                    label = "slotScale",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = slotScale
                            scaleY = slotScale
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(CARD_RATIO)
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                if (bounds.width > 0f && bounds.height > 0f) {
                                    slotRects[idx] = bounds
                                }
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (picked != null && idx !in inFlightSlots) Color.Transparent
                                else theme.cardBackFallbackBg.copy(alpha = if (isNext) 0.70f else 0.42f),
                            )
                            .border(
                                width = if (isNext) 1.4.dp else 1.dp,
                                color = when {
                                    picked != null -> theme.uiAccentPrimary.copy(alpha = 0.88f)
                                    isNext -> theme.uiAccentPrimary.copy(alpha = 0.72f)
                                    else -> theme.uiTextSilver.copy(alpha = 0.24f)
                                },
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        val showSlotCard = picked != null && idx !in inFlightSlots
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showSlotCard,
                            enter = EnterTransition.None,
                            exit = fadeOut(),
                        ) {
                            if (picked != null) {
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
                                CardBackImage(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(sharedModifier),
                                    sampleSize = 2,
                                )
                            }
                        }
                        if (!showSlotCard) {
                            Text(
                                text = when (idx) {
                                    0 -> "I"
                                    1 -> "II"
                                    else -> "III"
                                },
                                fontFamily = DisplaySerif,
                                fontSize = 14.sp,
                                color = if (isNext) theme.uiAccentPrimary else theme.uiTextSilver.copy(alpha = 0.55f),
                            )
                        }
                    }
                    Text(
                        text = intention.positionLabel(pos),
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = if (picked != null || isNext) theme.uiTextCream else theme.uiTextSilver.copy(alpha = 0.65f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = promptText,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label = "promptText",
        ) { text ->
            Text(
                text = text,
                fontFamily = DisplaySerif,
                fontSize = 15.sp,
                letterSpacing = 1.2.sp,
                color = theme.uiTextCream,
            )
        }

        Spacer(modifier = Modifier.weight(0.18f))

        // Continuous Orbital Shuffle -> Center Gather -> 78-Card Curved 3D Lunar Fan
        val fan = fanProgress.value
        val shuffleT = shuffleAnim.value
        val deckHandoffAlpha = if (isShuffling) {
            ((shuffleT - 0.84f) / 0.16f).coerceIn(0f, 1f)
        } else {
            1f
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(364.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val cardWidth = 104.dp
            val overlapSpacing = (-48).dp
            val horizontalPad = (screenWidthDp - cardWidth) / 2f
            val selectedIds = remember(selectedCards) { selectedCards.map { it.card.id }.toSet() }

            LazyRow(
                state = listState,
                userScrollEnabled = !isShuffling && fan > 0.65f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = deckHandoffAlpha
                        clip = false
                    },
                // Generous top headroom inside LazyRow ensures upward-lifted cards never clip at the top edge
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 110.dp, bottom = 44.dp),
                horizontalArrangement = Arrangement.spacedBy(overlapSpacing),
                verticalAlignment = Alignment.Bottom,
            ) {
                itemsIndexed(
                    items = deck,
                    key = { _, item -> item.card.id },
                ) { index, entry ->
                    val isAlreadyPicked = entry.card.id in selectedIds
                    val itemMetrics by remember {
                        derivedStateOf {
                            val layout = listState.layoutInfo
                            val itemInfo = layout.visibleItemsInfo.firstOrNull { it.index == index }
                            if (itemInfo == null) {
                                0f to 4f
                            } else {
                                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) * 0.5f
                                val itemCenter = itemInfo.offset + itemInfo.size * 0.5f
                                val rawDeltaPx = itemCenter - viewportCenter
                                val maxSpan = with(density) { 180.dp.toPx() }
                                rawDeltaPx to (rawDeltaPx / maxSpan).coerceIn(-3f, 3f)
                            }
                        }
                    }

                    val rawDeltaPx = itemMetrics.first
                    val centerDistance = itemMetrics.second
                    val absDist = abs(centerDistance)
                    val liftY by animateFloatAsState(
                        targetValue = if (isAlreadyPicked) -44f else 0f,
                        animationSpec = spring(dampingRatio = 0.72f),
                        label = "pickedLift",
                    )

                    val canPick = !isShuffling && fan > 0.65f && !isAlreadyPicked && selectedCards.size < 3
                    val currentCanPick by rememberUpdatedState(canPick)
                    val currentSelectedCount by rememberUpdatedState(selectedCards.size)
                    val currentOnPickCard by rememberUpdatedState(onPickCard)
                    val currentEntry by rememberUpdatedState(entry)

                    var isLifting by remember(entry.card.id) { mutableStateOf(false) }
                    var rawDragLiftPx by remember(entry.card.id) { mutableFloatStateOf(0f) }
                    var innerCardCoords by remember(entry.card.id) { mutableStateOf<LayoutCoordinates?>(null) }
                    val settledDragLiftPx by animateFloatAsState(
                        targetValue = if (isLifting) rawDragLiftPx else 0f,
                        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium),
                        label = "dragLiftReturn",
                    )
                    val activeDragLiftPx = if (isLifting) rawDragLiftPx else settledDragLiftPx
                    val liftThresholdPx = with(density) { 42.dp.toPx() }
                    val maxLiftPx = with(density) { 108.dp.toPx() }
                    val liftFraction = (-activeDragLiftPx / liftThresholdPx).coerceIn(0f, 1.25f)
                    val targetAlpha = if (isAlreadyPicked) 0.16f else (1f - absDist * 0.12f).coerceIn(0.45f, 1f)
                    val outerFade = if (absDist > 1.5f) (fan * 3.2f).coerceIn(0f, 1f) else 1f
                    val baseCardAlpha = (1f + (targetAlpha - 1f) * fan) * outerFade
                    val liftedCardAlpha = baseCardAlpha + (1f - baseCardAlpha) * liftFraction.coerceIn(0f, 1f)
                    val targetScale = (1.10f - absDist * 0.08f).coerceIn(0.84f, 1.12f)
                    val fanScale = 1.10f + (targetScale - 1.10f) * fan
                    val cardRotationDeg = (centerDistance * 7.5f) * fan * (1f - liftFraction.coerceIn(0f, 1f))
                    val liftScale = 1f + 0.08f * liftFraction.coerceIn(0f, 1f)
                    val currentFanScale by rememberUpdatedState(fanScale)
                    val currentLiftScale by rememberUpdatedState(liftScale)
                    val currentRotationDeg by rememberUpdatedState(cardRotationDeg)
                    val currentRootOrigin by rememberUpdatedState(rootOrigin)

                    Box(
                        modifier = Modifier
                            .width(cardWidth)
                            .aspectRatio(CARD_RATIO)
                            .zIndex(if (isLifting || activeDragLiftPx < -4f) 30f else 10f - absDist)
                            .graphicsLayer {
                                val curveY = (centerDistance * centerDistance) * 16.dp.toPx()
                                translationX = -rawDeltaPx * (1f - fan)
                                translationY = curveY * fan + liftY
                                rotationZ = cardRotationDeg
                                scaleX = fanScale
                                scaleY = fanScale
                                // Keep outer alpha strictly 1f so Android never allocates an offscreen layer that clips lifted children
                                clip = false
                            }
                            .pointerInput(entry.card.id) {
                                awaitEachGesture {
                                    // requireUnconsumed = true lets LazyRow consume the first touch to stop a fling naturally
                                    val down = awaitFirstDown(requireUnconsumed = true)
                                    if (!currentCanPick) return@awaitEachGesture

                                    val slop = viewConfiguration.touchSlop
                                    val downScrollIndex = listState.firstVisibleItemIndex
                                    val downScrollOffset = listState.firstVisibleItemScrollOffset
                                    var prevPos = down.position
                                    var totalDx = 0f
                                    var totalDy = 0f
                                    var maxTravel = 0f
                                    var lastDy = 0f
                                    var lifting = false
                                    var horizontalScroll = false
                                    var crossedThreshold = false

                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                            ?: break

                                        val stepDx = change.position.x - prevPos.x
                                        val stepDy = change.position.y - prevPos.y
                                        prevPos = change.position
                                        totalDx += stepDx
                                        totalDy += stepDy
                                        lastDy = stepDy
                                        val travel = hypot(totalDx.toDouble(), totalDy.toDouble()).toFloat()
                                        if (travel > maxTravel) maxTravel = travel

                                        val scrolledDeltaPx = if (listState.firstVisibleItemIndex == downScrollIndex) {
                                            abs(listState.firstVisibleItemScrollOffset - downScrollOffset).toFloat()
                                        } else {
                                            Float.MAX_VALUE
                                        }
                                        if (!lifting && scrolledDeltaPx > slop * 1.6f) {
                                            horizontalScroll = true
                                        }

                                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                            val liftedEnough = lifting && (
                                                rawDragLiftPx <= -liftThresholdPx ||
                                                    (rawDragLiftPx <= -liftThresholdPx * 0.52f && lastDy < -10f)
                                                )
                                            val cleanTap = !lifting && !horizontalScroll && maxTravel <= slop * 1.15f

                                            if ((liftedEnough || cleanTap) && currentCanPick) {
                                                change.consume()
                                                val targetSlot = currentSelectedCount.coerceIn(0, 2)
                                                val targetRect = slotRects[targetSlot]
                                                val coords = innerCardCoords
                                                if (targetRect != null && coords != null && coords.isAttached) {
                                                    val centerInRoot = coords.localToRoot(
                                                        Offset(coords.size.width * 0.5f, coords.size.height * 0.5f),
                                                    )
                                                    val combinedScale = currentFanScale * currentLiftScale
                                                    activeFlights.add(
                                                        FlyingCardFlight(
                                                            id = nextFlightId++,
                                                            cardId = currentEntry.card.id,
                                                            slotIndex = targetSlot,
                                                            startCenter = centerInRoot - currentRootOrigin,
                                                            startWidthPx = coords.size.width * combinedScale,
                                                            startHeightPx = coords.size.height * combinedScale,
                                                            startRotationDeg = currentRotationDeg,
                                                            endCenter = targetRect.center - currentRootOrigin,
                                                            endWidthPx = targetRect.width,
                                                            endHeightPx = targetRect.height,
                                                        ),
                                                    )
                                                }
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                moonAudio.playCardPick(targetSlot)
                                                currentOnPickCard(currentEntry)
                                            }
                                            isLifting = false
                                            rawDragLiftPx = 0f
                                            break
                                        }

                                        if (!lifting && !horizontalScroll) {
                                            if (totalDy < -slop * 0.65f && abs(totalDy) > abs(totalDx) * 1.1f) {
                                                lifting = true
                                                isLifting = true
                                            } else if (abs(totalDx) > slop * 0.9f && abs(totalDx) >= abs(totalDy)) {
                                                horizontalScroll = true
                                            }
                                        }

                                        if (lifting) {
                                            change.consume()
                                            val clampedLift = totalDy.coerceIn(-maxLiftPx, 10f)
                                            rawDragLiftPx = clampedLift
                                            if (!crossedThreshold && clampedLift <= -liftThresholdPx) {
                                                crossedThreshold = true
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else if (crossedThreshold && clampedLift > -liftThresholdPx * 0.85f) {
                                                crossedThreshold = false
                                            }
                                        }
                                    }
                                }
                            },
                    ) {
                        val highlightAlpha = when {
                            liftFraction >= 1f -> 0.92f
                            liftFraction > 0.12f -> 0.35f + 0.45f * liftFraction
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationY = activeDragLiftPx
                                    scaleX = liftScale
                                    scaleY = liftScale
                                    alpha = liftedCardAlpha
                                    clip = false
                                }
                                .onGloballyPositioned { innerCardCoords = it }
                                .then(
                                    if (highlightAlpha > 0f) {
                                        Modifier.border(
                                            width = if (liftFraction >= 1f) 1.8.dp else 1.2.dp,
                                            color = theme.uiAccentPrimary.copy(alpha = highlightAlpha),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            CardBackImage(
                                modifier = Modifier.fillMaxSize(),
                                sampleSize = 2,
                            )
                        }
                    }
                }
            }

            if (isShuffling || shuffleT < 1f) {
                LunarOrbitalShuffleOverlay(
                    progress = shuffleT,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(254.dp)
                        .align(Alignment.BottomCenter),
                )
            }
        }

        val hintAlpha = if (isShuffling) 0f else ((fan - 0.45f) / 0.55f).coerceIn(0f, 1f)
        Text(
            text = "좌우로 밀어 끌리는 카드를 터치하거나 위로 올려 뽑으세요",
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = theme.uiTextSilver.copy(alpha = 0.68f * hintAlpha),
            modifier = Modifier.padding(bottom = 18.dp),
        )
        }

        // Seamless card-to-slot flight overlay (card #1 -> slot 1, #2 -> slot 2, #3 -> slot 3)
        activeFlights.forEach { flight ->
            androidx.compose.runtime.key(flight.id) {
                FlyingCardToSlotOverlay(
                    flight = flight,
                    onLanded = { activeFlights.remove(flight) },
                )
            }
        }
    }
}

@Composable
private fun FlyingCardToSlotOverlay(
    flight: FlyingCardFlight,
    onLanded: () -> Unit,
) {
    val density = LocalDensity.current
    val theme = LocalMoonTheme.current
    val progress = remember(flight.id) { Animatable(0f) }

    LaunchedEffect(flight.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 380,
                easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f),
            ),
        )
        onLanded()
    }

    val p = progress.value
    val arcLiftPx = with(density) { -24.dp.toPx() } * sin(p * PI.toFloat())
    val midSwell = 1f + 0.05f * sin(p * PI.toFloat())
    val curCenterX = flight.startCenter.x + (flight.endCenter.x - flight.startCenter.x) * p
    val curCenterY = flight.startCenter.y + (flight.endCenter.y - flight.startCenter.y) * p + arcLiftPx
    val curW = (flight.startWidthPx + (flight.endWidthPx - flight.startWidthPx) * p) * midSwell
    val curH = (flight.startHeightPx + (flight.endHeightPx - flight.startHeightPx) * p) * midSwell
    val curRot = flight.startRotationDeg * (1f - p)

    val cardWidthDp = with(density) { flight.endWidthPx.toDp() }
    val cardHeightDp = with(density) { flight.endHeightPx.toDp() }
    val scaleXFactor = if (flight.endWidthPx > 0f) curW / flight.endWidthPx else 1f
    val scaleYFactor = if (flight.endHeightPx > 0f) curH / flight.endHeightPx else 1f

    Box(
        modifier = Modifier
            .width(cardWidthDp)
            .height(cardHeightDp)
            .zIndex(50f)
            .graphicsLayer {
                translationX = curCenterX - flight.endWidthPx * 0.5f
                translationY = curCenterY - flight.endHeightPx * 0.5f
                scaleX = scaleXFactor
                scaleY = scaleYFactor
                rotationZ = curRot
            }
            .border(
                width = 1.4.dp,
                color = theme.uiAccentPrimary.copy(alpha = (1f - p * 0.45f) * 0.85f),
                shape = RoundedCornerShape(14.dp),
            ),
    ) {
        CardBackImage(
            modifier = Modifier.fillMaxSize(),
            sampleSize = 2,
        )
    }
}
