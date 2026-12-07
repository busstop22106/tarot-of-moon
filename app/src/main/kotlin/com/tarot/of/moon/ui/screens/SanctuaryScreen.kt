package com.tarot.of.moon.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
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
import com.tarot.of.moon.audio.LocalMoonAudio
import com.tarot.of.moon.domain.DailyMoonDraw
import com.tarot.of.moon.domain.LocalMoonTheme
import com.tarot.of.moon.domain.MoonThemeSpec
import com.tarot.of.moon.domain.ReadingIntention
import androidx.compose.ui.graphics.lerp
import com.tarot.of.moon.ui.components.ArchiveMonolithIcon
import com.tarot.of.moon.ui.components.CompendiumDeckIcon
import com.tarot.of.moon.ui.components.DailyMoonCardBar
import com.tarot.of.moon.ui.components.DailyMoonDetailDialog
import com.tarot.of.moon.ui.components.LunarAstrolabeOrbitWidget
import com.tarot.of.moon.ui.components.SettingsAstrolabeIcon
import com.tarot.of.moon.ui.main.SanctuaryFooterMode
import com.tarot.of.moon.ui.theme.DisplaySerif
import com.tarot.of.moon.ui.theme.MoonColors
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val PortalHexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.50f, 0f)
    lineTo(w, h * 0.22f)
    lineTo(w, h * 0.78f)
    lineTo(w * 0.50f, h)
    lineTo(0f, h * 0.78f)
    lineTo(0f, h * 0.22f)
    close()
}

private data class ChapterVistaTheme(
    val numeral: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val moonColor: Color,
    val accentGlow: Color,
    val stoneTop: Color,
    val stoneLeft: Color,
    val stoneRight: Color,
)

private val chapterThemes = listOf(
    // I · 흐름
    ChapterVistaTheme(
        numeral = "I",
        skyTop = Color(0xFF0A102B),
        skyMid = Color(0xFF1B2352),
        skyHorizon = Color(0xFF4D3B6E),
        moonColor = Color(0xFFF6DCA0),
        accentGlow = Color(0xFF8B7EE8),
        stoneTop = Color(0xFFEDE0D4),
        stoneLeft = Color(0xFF887CAE),
        stoneRight = Color(0xFF3E3D6B),
    ),
    // II · 애정
    ChapterVistaTheme(
        numeral = "II",
        skyTop = Color(0xFF130B29),
        skyMid = Color(0xFF2B1C4B),
        skyHorizon = Color(0xFF723F64),
        moonColor = Color(0xFFF5CBE0),
        accentGlow = Color(0xFFD68B9C),
        stoneTop = Color(0xFFF5DFD8),
        stoneLeft = Color(0xFFC2798F),
        stoneRight = Color(0xFF532F4D),
    ),
    // III · 성취
    ChapterVistaTheme(
        numeral = "III",
        skyTop = Color(0xFF071124),
        skyMid = Color(0xFF142748),
        skyHorizon = Color(0xFF314D69),
        moonColor = Color(0xFFF8E19E),
        accentGlow = Color(0xFF7EAEE8),
        stoneTop = Color(0xFFF2E6CD),
        stoneLeft = Color(0xFF7893B0),
        stoneRight = Color(0xFF283C5C),
    ),
    // IV · 금전
    ChapterVistaTheme(
        numeral = "IV",
        skyTop = Color(0xFF061317),
        skyMid = Color(0xFF0E2A2D),
        skyHorizon = Color(0xFF285549),
        moonColor = Color(0xFFF6E3A1),
        accentGlow = Color(0xFFE5C16C),
        stoneTop = Color(0xFFF0E5C8),
        stoneLeft = Color(0xFF5D8F7F),
        stoneRight = Color(0xFF1E3E3B),
    ),
)

@Composable
fun SanctuaryScreen(
    selectedIntention: ReadingIntention,
    dailyDraw: DailyMoonDraw,
    footerMode: SanctuaryFooterMode,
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

    val infinite = rememberInfiniteTransition(label = "sanctuaryMotion")
    val starClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "starClock",
    )
    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathe",
    )

    fun triggerPortalDive() {
        if (isDiving) return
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
        val clamped = targetIdx.coerceIn(0, intentions.lastIndex)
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
            .background(lerp(Color(0xFF070A18), moonTheme.skyStops[0], 0.76f))
            .pointerInput(isDiving) {
                if (isDiving) return@pointerInput
                val velocityTracker = VelocityTracker()
                var dragStartPos = chamberPos.value
                var accumulatedDx = 0f
                val dragSpanPx = size.width * 0.66f

                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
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
        val topHeaderReserve = statusTop + 72.dp
        val usableHeight = (screenH - topHeaderReserve - navBottom).coerceAtLeast(420.dp)

        val panelWidth = screenW * 0.80f
        val portalHeight = minOf(screenW * 0.45f * 1.72f, usableHeight * 0.40f).coerceIn(204.dp, 304.dp)
        val portalWidth = portalHeight / 1.72f
        val outerHeight = portalHeight * 1.20f
        val portalCenterY = topHeaderReserve + outerHeight * 0.5f + 22.dp
        val portalCenterYFraction = (portalCenterY / screenH).coerceIn(0.28f, 0.45f)
        val outerBottomDp = portalCenterY + outerHeight * 0.5f

        // 1. Rotating 3D Monument Valley Chamber Panels with Glowing Hexagonal Night-Sky Portals
        // Flanking architectural wing walls at virtual indices -1 and intentions.size
        // ensure the leftmost (흐름) and rightmost (금전) chapters never expose an empty dark strip.
        for (virtualIdx in -1..intentions.size) {
            val rel = virtualIdx - chamberPos.value
            if (abs(rel) <= 1.90f) {
                val isEdgeWing = virtualIdx < 0 || virtualIdx >= intentions.size
                val clampedIdx = virtualIdx.coerceIn(0, intentions.lastIndex)
                val intention = intentions[clampedIdx]
                val focus = if (isEdgeWing) 0f else (1f - abs(rel)).coerceIn(0f, 1f)
                val theme = chapterThemes[clampedIdx]
                val isCenterChapter = !isEdgeWing && abs(rel) < 0.38f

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
                    if (isEdgeWing) {
                        ChamberOuterWingWall(
                            rel = rel,
                            isLeftWing = virtualIdx < 0,
                            theme = theme,
                            moonTheme = moonTheme,
                            portalCenterYFraction = portalCenterYFraction,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        // Polygonal chamber wall surface & vertical prism corner seams
                        ChamberWallBackdrop(
                            rel = rel,
                            focus = focus,
                            theme = theme,
                            moonTheme = moonTheme,
                            breathe = breathe,
                            portalWidthDp = portalWidth.value,
                            portalHeightDp = portalHeight.value,
                            portalCenterYFraction = portalCenterYFraction,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Pointed Hexagonal Portal Window looking out into a distinct starry night sky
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
                                parallaxShift = -rel,
                                starClock = starClock,
                                breathe = breathe,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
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
                        color = MoonColors.MoonCream.copy(alpha = 0.85f),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                    drawCircle(
                        color = MoonColors.CrescentGold,
                        radius = size.minDimension * 0.13f,
                    )
                }
                Text(
                    text = "달의 타로",
                    fontFamily = DisplaySerif,
                    fontSize = 13.5.sp,
                    letterSpacing = 1.8.sp,
                    color = MoonColors.MoonCream.copy(alpha = 0.88f),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moonAudio.playSoftTouch()
                        onOpenArchive()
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
                        ArchiveMonolithIcon(size = 15.dp)
                        Text(
                            text = "기록",
                            fontSize = 11.5.sp,
                            letterSpacing = 0.4.sp,
                            color = moonTheme.uiTextCream,
                        )
                    }
                }

                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moonAudio.playSoftTouch()
                        onOpenCompendium()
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
                        CompendiumDeckIcon(size = 14.dp)
                        Text(
                            text = "도감",
                            fontSize = 11.5.sp,
                            letterSpacing = 0.4.sp,
                            color = moonTheme.uiTextCream,
                        )
                    }
                }

                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        moonAudio.playSoftTouch()
                        onOpenSettings()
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
                        SettingsAstrolabeIcon(size = 14.dp)
                        Text(
                            text = "설정",
                            fontSize = 11.5.sp,
                            letterSpacing = 0.4.sp,
                            color = moonTheme.uiTextCream,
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
                .padding(top = outerBottomDp, bottom = navBottom + 8.dp)
                .padding(horizontal = 22.dp)
                .graphicsLayer { alpha = (1f - dive * 2.5f).coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.32f))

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
                        color = MoonColors.MoonCream,
                    )
                    Text(
                        text = intention.minimalHint,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        letterSpacing = 0.6.sp,
                        color = MoonColors.MoonSilver.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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

            AnimatedContent(
                targetState = footerMode,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "sanctuaryFooterMode",
            ) { mode ->
                when (mode) {
                    SanctuaryFooterMode.LUNAR_ORBIT -> LunarAstrolabeOrbitWidget(
                        chamberPosition = chamberPos.value,
                        swayDeg = travelerSway,
                        starClock = starClock,
                        breathe = breathe,
                        moonPhase = dailyDraw.moonPhase,
                        displayDate = dailyDraw.displayDate,
                        activeAccent = chapterThemes[activeNearestIdx].accentGlow,
                        onCenterClick = { showDailyDialog = true },
                    )
                    SanctuaryFooterMode.DAILY_CARD -> DailyMoonCardBar(
                        dailyDraw = dailyDraw,
                        activeAccent = chapterThemes[activeNearestIdx].accentGlow,
                        breathe = breathe,
                        onClick = { showDailyDialog = true },
                    )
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
private fun ChamberWallBackdrop(
    rel: Float,
    focus: Float,
    theme: ChapterVistaTheme,
    moonTheme: MoonThemeSpec,
    breathe: Float,
    portalWidthDp: Float,
    portalHeightDp: Float,
    portalCenterYFraction: Float,
    modifier: Modifier = Modifier,
) {
    val linePath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * portalCenterYFraction
        val pw = portalWidthDp.dp.toPx()
        val ph = portalHeightDp.dp.toPx()

        // Shaded polygonal wall face with continuous tilt interpolation (no snap across rel == 0)
        drawChamberWallSurface(
            rel = rel,
            moonTheme = moonTheme,
        )

        // Vertical polygonal wall corner seam lines (Monument Valley 3D room fold)
        val seamColor = moonTheme.astrolabeRingSecondary.copy(alpha = 0.16f)
        drawLine(
            color = seamColor,
            start = Offset(0f, 0f),
            end = Offset(0f, h),
            strokeWidth = 1.2.dp.toPx(),
        )
        drawLine(
            color = seamColor,
            start = Offset(w - 1.dp.toPx(), 0f),
            end = Offset(w - 1.dp.toPx(), h),
            strokeWidth = 1.2.dp.toPx(),
        )

        // Ambient glow radiating out of the hexagonal portal onto the surrounding dark stone wall
        val glowAlpha = (0.12f + focus * 0.24f + breathe * 0.05f * focus)
        val glowRadius = pw * 1.04f
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to theme.accentGlow.copy(alpha = glowAlpha),
                0.55f to theme.accentGlow.copy(alpha = glowAlpha * 0.36f),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = Offset(cx, cy),
        )

        // Concentric Monument Valley sacred geometry linework around the portal
        val frameColor = moonTheme.uiTextSilver.copy(alpha = 0.14f + focus * 0.42f)
        val goldAccent = moonTheme.uiAccentPrimary.copy(alpha = focus * 0.62f)

        for ((scale, strokeDp) in listOf(1.08f to 1.3f, 1.20f to 0.9f)) {
            val fw = pw * scale
            val fh = ph * scale
            linePath.reset()
            linePath.moveTo(cx, cy - fh * 0.5f)
            linePath.lineTo(cx + fw * 0.5f, cy - fh * 0.28f)
            linePath.lineTo(cx + fw * 0.5f, cy + fh * 0.28f)
            linePath.lineTo(cx, cy + fh * 0.5f)
            linePath.lineTo(cx - fw * 0.5f, cy + fh * 0.28f)
            linePath.lineTo(cx - fw * 0.5f, cy - fh * 0.28f)
            linePath.close()
            drawPath(
                path = linePath,
                color = if (scale < 1.12f) goldAccent.copy(alpha = 0.2f + focus * 0.45f) else frameColor,
                style = Stroke(width = strokeDp.dp.toPx()),
            )
        }

        // Symmetrical vertical ornament lines & tiny celestial dots beside portal (like video 00:02)
        val sideOffset = pw * 0.66f
        for (dir in listOf(-1f, 1f)) {
            val sx = cx + dir * sideOffset
            drawLine(
                color = frameColor,
                start = Offset(sx, cy - ph * 0.34f),
                end = Offset(sx, cy + ph * 0.34f),
                strokeWidth = 0.9.dp.toPx(),
            )
            drawCircle(
                color = goldAccent.copy(alpha = 0.25f + focus * 0.65f),
                radius = 2.2.dp.toPx(),
                center = Offset(sx, cy - ph * 0.34f),
            )
            drawCircle(
                color = goldAccent.copy(alpha = 0.25f + focus * 0.65f),
                radius = 2.2.dp.toPx(),
                center = Offset(sx, cy + ph * 0.34f),
            )
        }
    }
}

private fun DrawScope.drawChamberWallSurface(
    rel: Float,
    moonTheme: MoonThemeSpec,
) {
    val wallEdgeDark = lerp(Color(0xFF080C1C), moonTheme.skyStops[0], 0.72f)
    val wallEdgeMid = lerp(Color(0xFF0E142C), moonTheme.skyStops[1], 0.66f)
    val wallCenter = lerp(Color(0xFF131936), moonTheme.skyStops[2], 0.56f)

    // Symmetric at rel == 0 and varies smoothly across [-1, 1] so side shading never snaps mid-swipe
    val tilt = rel.coerceIn(-1f, 1f)
    val leftEdgeColor = lerp(wallEdgeDark, wallEdgeMid, (0.5f + tilt * 0.42f).coerceIn(0f, 1f))
    val rightEdgeColor = lerp(wallEdgeDark, wallEdgeMid, (0.5f - tilt * 0.42f).coerceIn(0f, 1f))
    val leftQuarterColor = lerp(leftEdgeColor, wallCenter, 0.58f)
    val rightQuarterColor = lerp(rightEdgeColor, wallCenter, 0.58f)

    drawRect(
        brush = Brush.horizontalGradient(
            0.00f to leftEdgeColor,
            0.24f to leftQuarterColor,
            0.50f to wallCenter,
            0.76f to rightQuarterColor,
            1.00f to rightEdgeColor,
        ),
    )
}

@Composable
private fun ChamberOuterWingWall(
    rel: Float,
    isLeftWing: Boolean,
    theme: ChapterVistaTheme,
    moonTheme: MoonThemeSpec,
    portalCenterYFraction: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * portalCenterYFraction

        // Share exact continuous wall surface so outer wings (흐름 좌측 / 금전 우측) blend smoothly
        drawChamberWallSurface(
            rel = rel,
            moonTheme = moonTheme,
        )

        // Matching inner seam line so 흐름's left edge and 금전's right edge keep the symmetrical double fold
        val seamColor = moonTheme.astrolabeRingSecondary.copy(alpha = 0.16f)
        val seamX = if (isLeftWing) w - 1.dp.toPx() else 0f
        drawLine(
            color = seamColor,
            start = Offset(seamX, 0f),
            end = Offset(seamX, h),
            strokeWidth = 1.2.dp.toPx(),
        )

        // Gentle centered ambient chapter wash without bright hotspots along the seam
        val glowCenter = Offset(w * 0.5f, cy)
        val glowRadius = w * 0.62f
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to theme.accentGlow.copy(alpha = 0.08f),
                0.6f to theme.accentGlow.copy(alpha = 0.03f),
                1.0f to Color.Transparent,
                center = glowCenter,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = glowCenter,
        )
    }
}

@Composable
private fun PortalNightSkyVista(
    chapterIndex: Int,
    theme: ChapterVistaTheme,
    parallaxShift: Float,
    starClock: Float,
    breathe: Float,
    modifier: Modifier = Modifier,
) {
    val stars = remember(chapterIndex) {
        val rng = Random(4200 + chapterIndex * 137)
        List(28) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat() * 0.62f,
                0.8f + rng.nextFloat() * 1.4f,
            )
        }
    }
    val polyPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shiftX = parallaxShift * 28.dp.toPx()

        // 1. Chapter Night Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                0f to theme.skyTop,
                0.55f to theme.skyMid,
                1f to theme.skyHorizon,
            ),
        )

        // 2. Twinkling Stars with Window Parallax
        stars.forEachIndexed { i, (nx, ny, rDp) ->
            val sx = ((nx * w + shiftX * 0.35f) % w + w) % w
            val sy = ny * h
            val twinkle = 0.35f + 0.65f * ((sin(starClock * (0.8f + (i % 4) * 0.3f) + i) + 1f) * 0.5f)
            drawCircle(
                color = MoonColors.MoonCream.copy(alpha = twinkle * 0.85f),
                radius = rDp.dp.toPx(),
                center = Offset(sx, sy),
            )
        }

        // 3. Chapter-Specific Crescent Moon inside the portal (clean, no Roman numerals)
        val moonCenter = Offset(w * 0.5f + shiftX * 0.55f, h * 0.28f)
        val moonR = w * 0.135f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.moonColor.copy(alpha = 0.32f + breathe * 0.08f),
                    Color.Transparent,
                ),
                center = moonCenter,
                radius = moonR * 3.0f,
            ),
            radius = moonR * 3.0f,
            center = moonCenter,
        )
        val bounds = Rect(moonCenter.x - moonR * 1.2f, moonCenter.y - moonR * 1.2f, moonCenter.x + moonR * 1.2f, moonCenter.y + moonR * 1.2f)
        with(drawContext.canvas.nativeCanvas) {
            val checkpoint = saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, null)
            rotate(degrees = -26f, pivot = moonCenter) {
                drawCircle(color = theme.moonColor, radius = moonR, center = moonCenter)
                drawCircle(
                    color = Color.Black,
                    radius = moonR * 0.84f,
                    center = Offset(moonCenter.x + moonR * 0.36f, moonCenter.y - moonR * 0.14f),
                    blendMode = BlendMode.DstOut,
                )
            }
            restoreToCount(checkpoint)
        }

        // 4. Chapter-Specific Intuitive Monument Valley Illustration inside the portal
        val archBaseX = w * 0.5f + shiftX * 0.9f
        val unit = w * 0.15f
        when (chapterIndex) {
            0 -> { // 흐름: Winding luminous river of life & destiny stones toward the moon
                // Distant mist horizon
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, theme.accentGlow.copy(alpha = 0.22f)),
                    ),
                    topLeft = Offset(0f, h * 0.55f),
                    size = Size(w, h * 0.45f),
                )
                // Winding glowing river path from bottom foreground to distant horizon
                val riverPath = Path().apply {
                    moveTo(archBaseX - w * 0.16f, h * 1.02f)
                    cubicTo(
                        archBaseX - w * 0.34f, h * 0.80f,
                        archBaseX + w * 0.26f, h * 0.68f,
                        archBaseX + w * 0.02f, h * 0.50f,
                    )
                    lineTo(archBaseX + w * 0.07f, h * 0.50f)
                    cubicTo(
                        archBaseX + w * 0.38f, h * 0.68f,
                        archBaseX - w * 0.12f, h * 0.80f,
                        archBaseX + w * 0.16f, h * 1.02f,
                    )
                    close()
                }
                drawPath(
                    path = riverPath,
                    brush = Brush.verticalGradient(
                        0.0f to theme.moonColor.copy(alpha = 0.20f),
                        0.5f to theme.accentGlow.copy(alpha = 0.65f),
                        1.0f to theme.moonColor.copy(alpha = 0.88f),
                    ),
                )
                // Subtle luminous flow ribbons along the stream
                val flowLine = Path().apply {
                    moveTo(archBaseX - w * 0.01f, h * 0.98f)
                    cubicTo(
                        archBaseX - w * 0.20f, h * 0.80f,
                        archBaseX + w * 0.30f, h * 0.68f,
                        archBaseX + w * 0.04f, h * 0.51f,
                    )
                }
                drawPath(
                    path = flowLine,
                    color = Color.White.copy(alpha = 0.55f + breathe * 0.2f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
                // Stepping stones / drifting life-moment diamonds along the flow
                drawVistaDiamond(polyPath, Offset(archBaseX - w * 0.16f, h * 0.78f), 4.5.dp.toPx(), theme.moonColor)
                drawVistaDiamond(polyPath, Offset(archBaseX + w * 0.15f, h * 0.65f), 4.dp.toPx(), Color.White.copy(alpha = 0.9f))
                drawVistaDiamond(polyPath, Offset(archBaseX - w * 0.02f, h * 0.54f), 3.2.dp.toPx(), theme.moonColor.copy(alpha = 0.8f))
            }

            1 -> { // 애정: Luminous sculpted hero heart floating inside golden celestial orbit above rose-plum dais
                val loveStageTheme = theme.copy(
                    stoneTop = Color(0xFF5D3466),
                    stoneLeft = Color(0xFF93537B),
                    stoneRight = Color(0xFF391E45),
                )
                drawVistaIsoBox(polyPath, archBaseX, h * 0.88f, unit * 2.4f, unit * 1.5f, unit * 0.55f, loveStageTheme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.80f, unit * 1.55f, unit * 1.0f, unit * 0.45f, loveStageTheme)

                val heartCenter = Offset(archBaseX, h * 0.59f)
                val hs = unit * 1.04f

                // Warm rose-gold radial sanctuary glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFB2CA).copy(alpha = 0.42f + breathe * 0.16f),
                            MoonColors.CrescentGold.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = heartCenter,
                        radius = hs * 2.15f,
                    ),
                    radius = hs * 2.15f,
                    center = heartCenter,
                )

                // Delicate golden celestial rings behind the heart
                drawCircle(
                    color = MoonColors.CrescentGold.copy(alpha = 0.34f),
                    radius = hs * 1.48f,
                    center = heartCenter,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = Color(0xFFFFD8E6).copy(alpha = 0.22f),
                    radius = hs * 1.26f,
                    center = heartCenter,
                    style = Stroke(width = 0.8.dp.toPx()),
                )

                // Soft shadow copy subtly offset downward for sculptural depth
                polyPath.reset()
                val sy = heartCenter.y + 3.dp.toPx()
                polyPath.moveTo(heartCenter.x, sy + hs * 0.86f)
                polyPath.cubicTo(
                    heartCenter.x - hs * 1.55f, sy - hs * 0.12f,
                    heartCenter.x - hs * 0.86f, sy - hs * 1.32f,
                    heartCenter.x, sy - hs * 0.44f,
                )
                polyPath.cubicTo(
                    heartCenter.x + hs * 0.86f, sy - hs * 1.32f,
                    heartCenter.x + hs * 1.55f, sy - hs * 0.12f,
                    heartCenter.x, sy + hs * 0.86f,
                )
                polyPath.close()
                drawPath(polyPath, Color(0xFF7B2F55))

                // Main luminous sculpted gemstone heart
                polyPath.reset()
                polyPath.moveTo(heartCenter.x, heartCenter.y + hs * 0.84f)
                polyPath.cubicTo(
                    heartCenter.x - hs * 1.55f, heartCenter.y - hs * 0.14f,
                    heartCenter.x - hs * 0.86f, heartCenter.y - hs * 1.34f,
                    heartCenter.x, heartCenter.y - hs * 0.46f,
                )
                polyPath.cubicTo(
                    heartCenter.x + hs * 0.86f, heartCenter.y - hs * 1.34f,
                    heartCenter.x + hs * 1.55f, heartCenter.y - hs * 0.14f,
                    heartCenter.x, heartCenter.y + hs * 0.84f,
                )
                polyPath.close()
                drawPath(
                    path = polyPath,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFEFF5),
                            Color(0xFFF6A7C1),
                            Color(0xFFC85D88),
                        ),
                        center = Offset(heartCenter.x - hs * 0.28f, heartCenter.y - hs * 0.34f),
                        radius = hs * 1.7f,
                    ),
                )
                drawPath(
                    path = polyPath,
                    color = MoonColors.CrescentGold.copy(alpha = 0.78f),
                    style = Stroke(width = 1.4.dp.toPx()),
                )

                // Soft specular heart gleam & rising rose-gold motes
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = hs * 0.12f,
                    center = Offset(heartCenter.x - hs * 0.42f, heartCenter.y - hs * 0.44f),
                )
                drawVistaDiamond(polyPath, Offset(heartCenter.x - hs * 1.28f, heartCenter.y - hs * 0.95f), 3.4.dp.toPx(), Color(0xFFFFDDE8).copy(alpha = 0.7f + breathe * 0.25f))
                drawVistaDiamond(polyPath, Offset(heartCenter.x + hs * 1.25f, heartCenter.y - hs * 1.05f), 3.0.dp.toPx(), MoonColors.CrescentGold.copy(alpha = 0.7f + breathe * 0.25f))
            }

            2 -> { // 성취: Monument Valley ascending stepped summit & golden star crown
                // 3-tier isometric stepped triumph podium rising toward summit
                drawVistaIsoBox(polyPath, archBaseX, h * 0.90f, unit * 2.5f, unit * 1.6f, unit * 0.55f, theme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.80f, unit * 1.8f, unit * 1.15f, unit * 0.55f, theme)
                drawVistaIsoBox(polyPath, archBaseX, h * 0.71f, unit * 1.15f, unit * 0.75f, unit * 0.55f, theme)

                // Slender achievement obelisk spire rising from top tier
                val spireBaseY = h * 0.68f
                val spireTipY = h * 0.50f
                val spireW = unit * 0.44f
                polyPath.reset()
                polyPath.moveTo(archBaseX, spireTipY)
                polyPath.lineTo(archBaseX - spireW, spireBaseY)
                polyPath.lineTo(archBaseX, spireBaseY + unit * 0.14f)
                polyPath.close()
                drawPath(polyPath, theme.stoneLeft)

                polyPath.reset()
                polyPath.moveTo(archBaseX, spireTipY)
                polyPath.lineTo(archBaseX + spireW, spireBaseY)
                polyPath.lineTo(archBaseX, spireBaseY + unit * 0.14f)
                polyPath.close()
                drawPath(polyPath, theme.stoneRight)

                // Radiant 4-point Golden Achievement Star floating above the peak
                val starCenter = Offset(archBaseX, h * 0.43f)
                val starR = unit * 0.46f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MoonColors.CrescentGold.copy(alpha = 0.45f + breathe * 0.18f), Color.Transparent),
                        center = starCenter,
                        radius = starR * 2.4f,
                    ),
                    radius = starR * 2.4f,
                    center = starCenter,
                )
                polyPath.reset()
                polyPath.moveTo(starCenter.x, starCenter.y - starR)
                polyPath.quadraticTo(starCenter.x + starR * 0.16f, starCenter.y - starR * 0.16f, starCenter.x + starR, starCenter.y)
                polyPath.quadraticTo(starCenter.x + starR * 0.16f, starCenter.y + starR * 0.16f, starCenter.x, starCenter.y + starR)
                polyPath.quadraticTo(starCenter.x - starR * 0.16f, starCenter.y + starR * 0.16f, starCenter.x - starR, starCenter.y)
                polyPath.quadraticTo(starCenter.x - starR * 0.16f, starCenter.y - starR * 0.16f, starCenter.x, starCenter.y - starR)
                polyPath.close()
                drawPath(polyPath, Color(0xFFFFF2C6))

                // Ascending milestone sparks
                drawVistaDiamond(polyPath, Offset(archBaseX - unit * 1.1f, h * 0.72f), 3.dp.toPx(), theme.moonColor.copy(alpha = 0.75f))
                drawVistaDiamond(polyPath, Offset(archBaseX + unit * 1.05f, h * 0.62f), 3.4.dp.toPx(), Color.White.copy(alpha = 0.85f))
            }

            else -> { // 금전: Emerald-gold prosperity vault terrace with coin stacks & golden ₩ medallion
                val baseStageY = h * 0.86f
                drawVistaIsoBox(polyPath, archBaseX, baseStageY, unit * 2.3f, unit * 1.6f, unit * 0.62f, theme)

                val coinGold = Color(0xFFF4D078)
                val coinEdge = Color(0xFFB5893C)
                fun drawCoinStack(sx: Float, sy: Float, count: Int, coinW: Float) {
                    for (c in 0 until count) {
                        val cy = sy - c * 4.5.dp.toPx()
                        drawOval(
                            color = coinEdge,
                            topLeft = Offset(sx - coinW * 0.5f, cy - 3.dp.toPx()),
                            size = Size(coinW, 7.dp.toPx()),
                        )
                        drawOval(
                            color = coinGold,
                            topLeft = Offset(sx - coinW * 0.5f, cy - 5.dp.toPx()),
                            size = Size(coinW, 6.5.dp.toPx()),
                        )
                    }
                }
                drawCoinStack(archBaseX - unit * 1.15f, h * 0.79f, 4, unit * 0.95f)
                drawCoinStack(archBaseX + unit * 1.15f, h * 0.79f, 6, unit * 0.95f)

                val mainCoinC = Offset(archBaseX, h * 0.61f)
                val coinR = unit * 0.92f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(coinGold.copy(alpha = 0.45f + breathe * 0.15f), Color.Transparent),
                        center = mainCoinC,
                        radius = coinR * 2.1f,
                    ),
                    radius = coinR * 2.1f,
                    center = mainCoinC,
                )
                drawCircle(color = coinEdge, radius = coinR, center = Offset(mainCoinC.x, mainCoinC.y + 2.5.dp.toPx()))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF4C8), coinGold, Color(0xFFD5A64E)),
                        center = Offset(mainCoinC.x - coinR * 0.25f, mainCoinC.y - coinR * 0.25f),
                        radius = coinR * 1.4f,
                    ),
                    radius = coinR,
                    center = mainCoinC,
                )
                drawCircle(
                    color = Color(0xFF9F7128),
                    radius = coinR * 0.78f,
                    center = mainCoinC,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                drawContext.canvas.nativeCanvas.apply {
                    val p = android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(122, 82, 22)
                        textSize = coinR * 1.05f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
                    }
                    drawText("₩", mainCoinC.x, mainCoinC.y + coinR * 0.36f, p)
                }
            }
        }

        // 6. Inner Hexagonal Bevel Shadow (gives thick architectural window depth)
        polyPath.reset()
        polyPath.moveTo(w * 0.50f, 0f)
        polyPath.lineTo(w, h * 0.22f)
        polyPath.lineTo(w, h * 0.78f)
        polyPath.lineTo(w * 0.50f, h)
        polyPath.lineTo(0f, h * 0.78f)
        polyPath.lineTo(0f, h * 0.22f)
        polyPath.close()
        drawPath(
            path = polyPath,
            color = MoonColors.CrescentGold.copy(alpha = 0.55f),
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

private fun DrawScope.drawVistaIsoBox(
    path: Path,
    cx: Float,
    bottomY: Float,
    isoW: Float,
    isoD: Float,
    height: Float,
    theme: ChapterVistaTheme,
) {
    val dx = isoW * 0.866f
    val dy = isoW * 0.5f
    val dzx = isoD * 0.866f
    val dzy = isoD * 0.5f

    val bF = Offset(cx, bottomY)
    val bR = Offset(cx + dx, bottomY - dy)
    val bL = Offset(cx - dzx, bottomY - dzy)
    val tF = Offset(bF.x, bF.y - height)
    val tR = Offset(bR.x, bR.y - height)
    val tL = Offset(bL.x, bL.y - height)
    val tB = Offset(cx + dx - dzx, bottomY - dy - dzy - height)

    path.reset()
    path.moveTo(tL.x, tL.y); path.lineTo(tF.x, tF.y); path.lineTo(bF.x, bF.y); path.lineTo(bL.x, bL.y); path.close()
    drawPath(path, theme.stoneLeft)

    path.reset()
    path.moveTo(tF.x, tF.y); path.lineTo(tR.x, tR.y); path.lineTo(bR.x, bR.y); path.lineTo(bF.x, bF.y); path.close()
    drawPath(path, theme.stoneRight)

    path.reset()
    path.moveTo(tB.x, tB.y); path.lineTo(tR.x, tR.y); path.lineTo(tF.x, tF.y); path.lineTo(tL.x, tL.y); path.close()
    drawPath(path, theme.stoneTop)
}

private fun DrawScope.drawVistaDiamond(path: Path, c: Offset, r: Float, color: Color) {
    path.reset()
    path.moveTo(c.x, c.y - r)
    path.lineTo(c.x + r, c.y)
    path.lineTo(c.x, c.y + r)
    path.lineTo(c.x - r, c.y)
    path.close()
    drawPath(path, color)
}
