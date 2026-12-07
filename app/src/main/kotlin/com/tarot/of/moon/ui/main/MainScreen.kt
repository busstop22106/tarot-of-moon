package com.tarot.of.moon.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tarot.of.moon.audio.AndroidMoonAudioEngine
import com.tarot.of.moon.audio.LocalMoonAudio
import com.tarot.of.moon.data.TarotDeck
import com.tarot.of.moon.domain.LocalMoonTheme
import com.tarot.of.moon.domain.MoonArchivePolicy
import com.tarot.of.moon.domain.MoonThemes
import com.tarot.of.moon.ui.components.MonumentValleyWorld
import com.tarot.of.moon.ui.components.MoonConfirmDialog
import com.tarot.of.moon.ui.components.WorldPhase
import com.tarot.of.moon.ui.theme.MoonColors
import com.tarot.of.moon.ui.screens.ArchiveScreen
import com.tarot.of.moon.ui.screens.CardCompendiumScreen
import com.tarot.of.moon.ui.screens.CardDrawScreen
import com.tarot.of.moon.ui.screens.CardRevealScreen
import com.tarot.of.moon.ui.screens.MoonSettingsScreen
import com.tarot.of.moon.ui.screens.MoonThemeGalleryScreen
import com.tarot.of.moon.ui.screens.ReadingResultScreen
import com.tarot.of.moon.ui.screens.SanctuaryScreen

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@Composable
fun MoonTarotRoot(
    viewModel: MoonTarotViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedReadings by viewModel.savedReadings.collectAsStateWithLifecycle()
    val dailyDraw by viewModel.dailyDraw.collectAsStateWithLifecycle()
    val archiveInsights by viewModel.archiveInsights.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()
    val activeTheme = MoonThemes.of(themeState.selectedThemeId)
    val worldDisplayTheme = if (uiState.route == MoonRoute.THEMES) {
        MoonThemes.of(uiState.previewThemeId)
    } else {
        activeTheme
    }
    val effectiveHaptic = NoOpHapticFeedback

    val appContext = LocalContext.current.applicationContext
    val audioEngine = remember(appContext) { AndroidMoonAudioEngine(appContext) }
    audioEngine.isEnabled = appSettings.soundEnabled
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.release() }
    }

    BackHandler(enabled = uiState.route != MoonRoute.SANCTUARY) {
        viewModel.navigateBack()
    }

    var rawParallax by remember { mutableStateOf(Offset.Zero) }
    val smoothParallax by animateOffsetAsState(
        targetValue = rawParallax,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessVeryLow),
        label = "skyParallax",
    )

    val worldPhase = when (uiState.route) {
        MoonRoute.SANCTUARY -> WorldPhase.SANCTUARY
        MoonRoute.DRAW -> WorldPhase.SHUFFLE_DRAW
        MoonRoute.REVEAL -> WorldPhase.REVEAL
        MoonRoute.THEMES -> WorldPhase.REVEAL
        MoonRoute.RESULT -> WorldPhase.RESULT
        MoonRoute.ARCHIVE,
        MoonRoute.COMPENDIUM, -> WorldPhase.ARCHIVE
        MoonRoute.SETTINGS -> WorldPhase.SETTINGS
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides effectiveHaptic,
        LocalMoonAudio provides audioEngine,
        LocalMoonTheme provides activeTheme,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
            .then(
                if (uiState.route != MoonRoute.SANCTUARY) {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { rawParallax = Offset.Zero },
                            onDragCancel = { rawParallax = Offset.Zero },
                        ) { _, dragAmount ->
                            rawParallax = Offset(
                                x = (rawParallax.x + dragAmount.x * 0.015f).coerceIn(-1.2f, 1.2f),
                                y = (rawParallax.y + dragAmount.y * 0.015f).coerceIn(-1.0f, 1.0f),
                            )
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        // Persistent living Monument Valley world beneath all stages
        MonumentValleyWorld(
            phase = worldPhase,
            parallaxOffset = smoothParallax,
            highlightCrescent = uiState.route == MoonRoute.REVEAL && uiState.revealedIndices.size == 3,
            theme = worldDisplayTheme,
            modifier = Modifier.fillMaxSize(),
        )

        AnimatedContent(
            targetState = uiState.route,
            transitionSpec = {
                if (initialState == MoonRoute.SANCTUARY && targetState == MoonRoute.DRAW) {
                    (fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.94f, animationSpec = tween(520, easing = FastOutSlowInEasing))) togetherWith
                        fadeOut(tween(420, easing = FastOutSlowInEasing))
                } else {
                    (fadeIn(tween(460, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(460, easing = FastOutSlowInEasing))) togetherWith
                        (fadeOut(tween(260, easing = FastOutSlowInEasing)) +
                            scaleOut(targetScale = 1.02f, animationSpec = tween(260, easing = FastOutSlowInEasing)))
                }
            },
            label = "moonStageTransition",
        ) { route ->
            when (route) {
                MoonRoute.SANCTUARY -> SanctuaryScreen(
                    selectedIntention = uiState.intention,
                    dailyDraw = dailyDraw,
                    footerMode = uiState.sanctuaryFooterMode,
                    onSelectIntention = viewModel::selectIntention,
                    onBeginRitual = viewModel::startNewRitual,
                    onOpenArchive = viewModel::openArchive,
                    onOpenCompendium = viewModel::openCompendium,
                    onOpenSettings = viewModel::openSettings,
                    onRevealDailyCard = viewModel::revealDailyCard,
                    onToggleFooterMode = viewModel::toggleSanctuaryFooterMode,
                )

                MoonRoute.DRAW -> CardDrawScreen(
                    intention = uiState.intention,
                    deck = uiState.deck,
                    isShuffling = uiState.isShuffling,
                    shuffleId = uiState.shuffleId,
                    selectedCards = uiState.selectedEntries,
                    onPickCard = viewModel::pickDeckCard,
                    onReshuffle = viewModel::reshuffleDeck,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.REVEAL -> CardRevealScreen(
                    intention = uiState.intention,
                    cards = uiState.selectedEntries,
                    revealedIndices = uiState.revealedIndices,
                    onRevealCard = viewModel::revealCard,
                    onRevealAll = viewModel::revealAllCards,
                    onProceedToResult = viewModel::openResult,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.RESULT -> {
                    val result = uiState.currentResult
                    if (result != null) {
                        ReadingResultScreen(
                            result = result,
                            focusedCardIndex = uiState.focusedCardIndex,
                            noteDraft = uiState.noteDraft,
                            isSaved = uiState.isSavedToArchive,
                            openedFromArchive = uiState.openedFromArchive,
                            onFocusCard = viewModel::focusResultCard,
                            onNoteChange = viewModel::updateNoteDraft,
                            onSaveReading = viewModel::saveCurrentReading,
                            onNewRitual = viewModel::startNewRitual,
                            onBack = { viewModel.navigateBack() },
                        )
                    }
                }

                MoonRoute.ARCHIVE -> ArchiveScreen(
                    readings = savedReadings,
                    insights = archiveInsights,
                    onOpenReading = viewModel::openSavedReading,
                    onDeleteReading = viewModel::deleteSavedReading,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.COMPENDIUM -> CardCompendiumScreen(
                    cards = TarotDeck.allCards,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.SETTINGS -> MoonSettingsScreen(
                    settings = appSettings,
                    savedCount = savedReadings.size,
                    onToggleSound = viewModel::setSoundEnabled,
                    onOpenThemes = { viewModel.openThemes(MoonRoute.SETTINGS) },
                    onClearAllReadings = viewModel::clearAllArchiveReadings,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.THEMES -> MoonThemeGalleryScreen(
                    themeState = themeState,
                    previewThemeId = uiState.previewThemeId,
                    onSelectPreview = viewModel::previewTheme,
                    onApplyTheme = viewModel::applyTheme,
                    onPurchaseTheme = viewModel::purchaseTheme,
                    onPurchaseAllBundle = viewModel::purchaseAllThemesBundle,
                    onBack = { viewModel.navigateBack() },
                )
            }
        }

        if (uiState.showArchiveFullDialog) {
            MoonConfirmDialog(
                title = "달빛 기록함이 가득 찼습니다",
                body = "기록은 최대 ${MoonArchivePolicy.MAX_ARCHIVE_COUNT}개까지 저장할 수 있습니다.\n새 기록을 남기려면 기록함에서 오래된 기록을 정리해 주세요.",
                confirmLabel = "기록함 보기",
                confirmAccent = MoonColors.CrescentGold,
                dismissLabel = "닫기",
                onConfirm = viewModel::openArchiveFromFullDialog,
                onDismiss = viewModel::dismissArchiveFullDialog,
            )
        }
    }
    }
}
