package com.tarot.of.moon.feature.sanctuary

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.audio.MoonAudioController
import com.tarot.of.moon.core.designsystem.components.ArchiveMonolithIcon
import com.tarot.of.moon.core.designsystem.components.CompendiumDeckIcon
import com.tarot.of.moon.core.designsystem.components.SettingsAstrolabeIcon
import com.tarot.of.moon.core.designsystem.performance.LocalMoonPerformance
import com.tarot.of.moon.core.designsystem.theme.DisplaySerif
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemeSpec
import com.tarot.of.moon.core.domain.DailyMoonDraw
import com.tarot.of.moon.core.domain.ReadingIntention
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SanctuaryScreen(
    selectedIntention: ReadingIntention,
    dailyDraw: DailyMoonDraw,
    footerMode: SanctuaryFooterMode,
    showSwipeHint: Boolean = false,
    onDismissSwipeHint: () -> Unit = {},
    onSelectIntention: (ReadingIntention) -> Unit,
    onBeginRitual: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenCompendium: () -> Unit,
    onOpenSettings: () -> Unit,
    onRevealDailyCard: () -> Unit,
    onToggleFooterMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val moonAudio = LocalMoonAudio.current
    val moonTheme = LocalMoonTheme.current
    val perf = LocalMoonPerformance.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val intentions = ReadingIntention.entries
    val initialIndex = remember { intentions.indexOf(selectedIntention).coerceIn(0, intentions.lastIndex) }
    val chamberPos = remember { Animatable(initialIndex.toFloat()) }
    var lastHapticChapter by remember { mutableIntStateOf(initialIndex) }
    var travelerSway by remember { mutableFloatStateOf(0f) }

    val portalDive = remember { Animatable(0f) }
    var isDiving by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }

    // Keep chapterPos synced if intention changed externally
    LaunchedEffect(selectedIntention) {
        val targetIdx = intentions.indexOf(selectedIntention).coerceIn(0, intentions.lastIndex)
        if (!isDragging && !chamberPos.isRunning && abs(chamberPos.value - targetIdx.toFloat()) > 0.05f) {
            chamberPos.animateTo(
                targetValue = targetIdx.toFloat(),
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
            )
        }
    }

    // Deferred animation states: read inside Canvas/graphicsLayer draw phase to avoid 60fps recomposition
    val infinite = if (perf.enablePortalAmbientMotion) {
        rememberInfiniteTransition(label = "sanctuaryMotion")
    } else {
        null
    }
    val starClockState = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "starClock",
    ) ?: remember { mutableFloatStateOf(0f) }
    val breatheState = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathe",
    ) ?: remember { mutableFloatStateOf(0.5f) }
    val slowSpinDegState = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(42000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slowSpinDeg",
    ) ?: remember { mutableFloatStateOf(0f) }

    fun triggerPortalDive() {
        if (isDiving) return
        onDismissSwipeHint()
        val snappedIdx = chamberPos.value.roundToInt().coerceIn(0, intentions.lastIndex)
        onSelectIntention(intentions[snappedIdx])
        isDiving = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        moonAudio.playPortalZoom()
        scope.launch {
            chamberPos.animateTo(snappedIdx.toFloat(), tween(100))
            portalDive.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing),
            )
            onBeginRitual()
        }
    }

    fun snapToChapter(targetIdx: Int) {
        onDismissSwipeHint()
        val clamped = targetIdx.coerceIn(0, intentions.lastIndex)
        lastHapticChapter = clamped
        onSelectIntention(intentions[clamped])
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        moonAudio.playChapterStep(clamped)
        scope.launch {
            chamberPos.animateTo(
                targetValue = clamped.toFloat(),
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 240f),
            )
        }
    }

    val dive = portalDive.value
    val activeNearestIdx = chamberPos.value.roundToInt().coerceIn(0, intentions.lastIndex)
    val activeIntention = intentions[activeNearestIdx]

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isDiving) {
                if (isDiving) return@pointerInput
                val velocityTracker = VelocityTracker()
                var dragStartPos = chamberPos.value
                var accumulatedDx = 0f
                val dragSpanPx = size.width * 0.66f

                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
                        onDismissSwipeHint()
                        velocityTracker.resetTracking()
                        dragStartPos = chamberPos.value
                        accumulatedDx = 0f
                    },
                    onDragEnd = {
                        isDragging = false
                        travelerSway = 0f
                        val vx = velocityTracker.calculateVelocity().x
                        val baseIdx = dragStartPos.roundToInt().coerceIn(0, intentions.lastIndex)
                        val currentPos = chamberPos.value
                        val targetIdx = when {
                            vx < -460f -> (baseIdx + 1).coerceAtMost(intentions.lastIndex)
                            vx > 460f -> (baseIdx - 1).coerceAtLeast(0)
                            else -> currentPos.roundToInt().coerceIn(0, intentions.lastIndex)
                        }
                        if (targetIdx != lastHapticChapter) {
                            lastHapticChapter = targetIdx
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            moonAudio.playChapterStep(targetIdx)
                        }
                        onSelectIntention(intentions[targetIdx])
                        scope.launch {
                            chamberPos.animateTo(
                                targetValue = targetIdx.toFloat(),
                                animationSpec = spring(
                                    dampingRatio = 0.80f,
                                    stiffness = 210f,
                                ),
                            )
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        travelerSway = 0f
                        val targetIdx = chamberPos.value.roundToInt().coerceIn(0, intentions.lastIndex)
                        onSelectIntention(intentions[targetIdx])
                        scope.launch {
                            chamberPos.animateTo(
                                targetValue = targetIdx.toFloat(),
                                animationSpec = spring(dampingRatio = 0.82f, stiffness = 210f),
                            )
                        }
                    },
                ) { change, dragAmount ->
                    change.consume()
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    accumulatedDx += dragAmount
                    travelerSway = (-dragAmount * 0.12f).coerceIn(-6f, 6f)

                    val raw = dragStartPos - (accumulatedDx / dragSpanPx)
                    // Gentle rubber-band overscroll outside [0, 3]
                    val bounded = when {
                        raw < 0f -> raw * 0.28f
                        raw > intentions.lastIndex.toFloat() ->
                            intentions.lastIndex + (raw - intentions.lastIndex) * 0.28f
                        else -> raw
                    }
                    scope.launch {
                        chamberPos.snapTo(bounded)
                    }
                    val nearest = bounded.roundToInt().coerceIn(0, intentions.lastIndex)
                    if (nearest != lastHapticChapter) {
                        lastHapticChapter = nearest
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moonAudio.playChapterStep(nearest)
                    }
                }
            },
    ) {
        val screenW = maxWidth
        val screenH = maxHeight
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val moonZoneTop = statusTop + 62.dp
        val moonZoneHeight = 72.dp
        val topHeaderReserve = moonZoneTop + moonZoneHeight + 4.dp
        val usableHeight = (screenH - topHeaderReserve - navBottom).coerceAtLeast(380.dp)

        val panelWidth = screenW * 0.80f
        val portalWidth = minOf(screenW * 0.54f, usableHeight * 0.37f / PORTAL_HEXAGON_RATIO).coerceIn(148.dp, 214.dp)
        val portalHeight = portalWidth * PORTAL_HEXAGON_RATIO
        val outerHeight = portalHeight * 1.20f
        val portalCenterY = topHeaderReserve + outerHeight * 0.5f + 6.dp
        val portalCenterYFraction = (portalCenterY / screenH).coerceIn(0.28f, 0.48f)
        val outerBottomDp = portalCenterY + outerHeight * 0.5f

        val boundedPos = chamberPos.value.coerceIn(0f, intentions.lastIndex.toFloat())
        val lowerIdx = boundedPos.toInt().coerceIn(0, intentions.lastIndex)
        val upperIdx = (lowerIdx + 1).coerceIn(0, intentions.lastIndex)
        val chapterMoonColor = lerp(
            chapterThemes[lowerIdx].moonColor,
            chapterThemes[upperIdx].moonColor,
            boundedPos - lowerIdx,
        )
        val topMoonColor = lerp(chapterMoonColor, moonTheme.moonCoreHighlight, 0.15f)

        // 1. Floating Regular-Hexagonal Night-Sky Portals over the live MonumentValleyWorld sky
        for (clampedIdx in intentions.indices) {
            val rel = clampedIdx - chamberPos.value
            if (abs(rel) <= 1.90f) {
                val intention = intentions[clampedIdx]
                val focus = (1f - abs(rel)).coerceIn(0f, 1f)
                val theme = chapterThemes[clampedIdx]
                val isCenterChapter = abs(rel) < 0.38f

                // On dive, only the active center portal zooms dramatically into the camera
                val portalZoom = if (isCenterChapter) 1f + dive * 3.8f else 1f
                val wallAlpha = if (isCenterChapter) 1f else (1f - dive * 2.0f).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .width(panelWidth)
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .zIndex(2f - abs(rel))
                        .graphicsLayer {
                            translationX = rel * panelWidth.toPx() * (1f + dive * 0.3f)
                            rotationY = rel * -26f
                            cameraDistance = 16f * density.density
                            transformOrigin = TransformOrigin(0.5f, portalCenterYFraction)
                            scaleX = portalZoom
                            scaleY = portalZoom
                            alpha = wallAlpha
                        },
                ) {
                    ChamberWallBackdrop(
                        rel = rel,
                        focus = focus,
                        theme = theme,
                        moonTheme = moonTheme,
                        breatheProvider = { breatheState.value },
                        portalWidthDp = portalWidth.value,
                        portalHeightDp = portalHeight.value,
                        portalCenterYFraction = portalCenterYFraction,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Regular Hexagonal Portal Window looking out into a distinct starry night sky
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = screenH * portalCenterYFraction - portalHeight * 0.5f)
                            .width(portalWidth)
                            .height(portalHeight)
                            .clip(PortalHexagonShape)
                            .semantics {
                                contentDescription = if (isCenterChapter) {
                                    "${intention.label} 시작"
                                } else {
                                    "${intention.label} 챕터 선택"
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                if (isCenterChapter) {
                                    triggerPortalDive()
                                } else {
                                    snapToChapter(clampedIdx)
                                }
                            },
                    ) {
                        PortalNightSkyVista(
                            chapterIndex = clampedIdx,
                            theme = theme,
                            moonTheme = moonTheme,
                            parallaxShift = -rel,
                            starClockProvider = { starClockState.value },
                            breatheProvider = { breatheState.value },
                            penroseRotationProvider = { slowSpinDegState.value },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        // 2. Top Bar anchored cleanly above the portal clearance
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(4f)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .graphicsLayer { alpha = (1f - dive * 2.5f).coerceIn(0f, 1f) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFooterMode()
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawCircle(
                        color = moonTheme.uiTextCream.copy(alpha = 0.85f),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                    drawCircle(
                        color = moonTheme.uiAccentPrimary,
                        radius = size.minDimension * 0.13f,
                    )
                }
                Text(
                    text = "달의 타로",
                    fontFamily = DisplaySerif,
                    fontSize = 13.5.sp,
                    letterSpacing = 1.8.sp,
                    color = moonTheme.uiTextCream.copy(alpha = 0.88f),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SanctuaryHudPill(
                    label = "기록",
                    moonTheme = moonTheme,
                    haptic = haptic,
                    moonAudio = moonAudio,
                    onClick = onOpenArchive,
                    icon = { ArchiveMonolithIcon(size = 15.dp) },
                )
                SanctuaryHudPill(
                    label = "도감",
                    moonTheme = moonTheme,
                    haptic = haptic,
                    moonAudio = moonAudio,
                    onClick = onOpenCompendium,
                    icon = { CompendiumDeckIcon(size = 14.dp) },
                )
                SanctuaryHudPill(
                    label = "설정",
                    moonTheme = moonTheme,
                    haptic = haptic,
                    moonAudio = moonAudio,
                    onClick = onOpenSettings,
                    icon = { SettingsAstrolabeIcon(size = 14.dp) },
                )
            }
        }

        // 2.5 Standalone Crescent Moon (or Total Eclipse with animated halo for Crimson Eclipse) above the portal
        SanctuaryTopCrescentMoon(
            moonColor = topMoonColor,
            moonTheme = moonTheme,
            breatheProvider = { breatheState.value },
            starClockProvider = { starClockState.value },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = moonZoneTop)
                .width(112.dp)
                .height(moonZoneHeight)
                .zIndex(4f)
                .graphicsLayer { alpha = (1f - dive * 2.5f).coerceIn(0f, 1f) },
        )

        // 2.8 First-install 1-time swipe onboarding tooltip below the portal
        AnimatedVisibility(
            visible = showSwipeHint && !isDiving && dive < 0.05f,
            enter = fadeIn(tween(durationMillis = 480, delayMillis = 320)),
            exit = fadeOut(tween(durationMillis = 240)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = outerBottomDp - 24.dp)
                .zIndex(5f),
        ) {
            val baseTwilight = lerp(
                moonTheme.skyStops.getOrElse(2) { moonTheme.uiGlassSurface },
                moonTheme.mistColor,
                0.38f,
            )
            val pillSurfaceColor = lerp(baseTwilight, moonTheme.uiAccentPrimary, 0.14f).copy(alpha = 0.94f)
            val pillBorderColor = moonTheme.uiAccentPrimary.copy(alpha = 0.68f)
            // Generous inner margin inside AnimatedVisibility prevents horizontal nudge & shadow from clipping
            Box(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    onClick = onDismissSwipeHint,
                    shape = CircleShape,
                    color = pillSurfaceColor,
                    border = BorderStroke(1.dp, pillBorderColor),
                    shadowElevation = 6.dp,
                    modifier = Modifier.graphicsLayer {
                        translationX = (sin(starClockState.value * 4f) * 3.5f).dp.toPx()
                        clip = false
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "‹",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = moonTheme.uiAccentPrimary,
                        )
                        Text(
                            text = "좌우로 밀어 궁금한 운세를 선택하세요",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            color = moonTheme.uiTextCream,
                        )
                        Text(
                            text = "›",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = moonTheme.uiAccentPrimary,
                        )
                    }
                }
            }
        }

        // 3. Lower Sanctuary Zone anchored strictly below outerBottomDp so text never crowds portal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(4f)
                .padding(top = outerBottomDp + 6.dp, bottom = navBottom + 8.dp)
                .padding(horizontal = 22.dp)
                .graphicsLayer { alpha = (1f - dive * 2.5f).coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.30f))

            // Active Chapter Title & Clear Description
            AnimatedContent(
                targetState = activeIntention,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "chapterTitle",
            ) { intention ->
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text = intention.label,
                        fontFamily = DisplaySerif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 4.sp,
                        color = moonTheme.uiTextCream,
                    )
                    Text(
                        text = intention.minimalHint,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        letterSpacing = 0.6.sp,
                        color = moonTheme.uiTextSilver.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Four tappable diamond chapter markers
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                intentions.forEachIndexed { idx, _ ->
                    val isSelected = idx == activeNearestIdx
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 10.dp else 7.dp)
                            .graphicsLayer { rotationZ = 45f }
                            .background(
                                if (isSelected) moonTheme.uiAccentPrimary
                                else moonTheme.uiTextSilver.copy(alpha = 0.30f),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                snapToChapter(idx)
                            },
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.44f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = footerMode,
                    transitionSpec = {
                        (fadeIn(tween(260)) togetherWith fadeOut(tween(180)))
                            .using(SizeTransform(clip = false))
                    },
                    contentAlignment = Alignment.Center,
                    label = "sanctuaryFooterMode",
                ) { mode ->
                    when (mode) {
                        SanctuaryFooterMode.LUNAR_ORBIT -> LunarAstrolabeOrbitWidget(
                            chamberPosition = chamberPos.value,
                            swayDeg = travelerSway,
                            starClockProvider = { starClockState.value },
                            breatheProvider = { breatheState.value },
                            moonPhase = dailyDraw.moonPhase,
                            displayDate = dailyDraw.displayDate,
                            activeAccent = chapterThemes[activeNearestIdx].accentGlow,
                            onCenterClick = { showDailyDialog = true },
                        )
                        SanctuaryFooterMode.DAILY_CARD -> DailyMoonCardBar(
                            dailyDraw = dailyDraw,
                            activeAccent = chapterThemes[activeNearestIdx].accentGlow,
                            breatheProvider = { breatheState.value },
                            onClick = { showDailyDialog = true },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.24f))
        }

        if (showDailyDialog) {
            DailyMoonDetailDialog(
                dailyDraw = dailyDraw,
                onReveal = onRevealDailyCard,
                onDismiss = { showDailyDialog = false },
            )
        }

        // 4. Nocturnal fade veil during portal dive so zoom dissolves seamlessly into CardDrawScreen
        val diveVeilAlpha = ((dive - 0.35f) / 0.65f).coerceIn(0f, 1f)
        if (diveVeilAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(5f)
                    .background(
                        Brush.verticalGradient(
                            0.0f to moonTheme.skyStops[0].copy(alpha = diveVeilAlpha),
                            0.55f to moonTheme.skyStops[1].copy(alpha = diveVeilAlpha),
                            1.0f to moonTheme.skyStops[0].copy(alpha = diveVeilAlpha),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun SanctuaryHudPill(
    label: String,
    moonTheme: MoonThemeSpec,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    moonAudio: MoonAudioController,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            moonAudio.playSoftTouch()
            onClick()
        },
        shape = RoundedCornerShape(18.dp),
        color = moonTheme.uiGlassSurface,
        border = BorderStroke(1.dp, moonTheme.uiGlassBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            icon()
            Text(
                text = label,
                fontSize = 11.5.sp,
                letterSpacing = 0.4.sp,
                color = moonTheme.uiTextCream,
            )
        }
    }
}
