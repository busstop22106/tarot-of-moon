package com.tarot.of.moon.ui.main

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tarot.of.moon.core.audio.AndroidMoonAudioEngine
import com.tarot.of.moon.core.audio.LocalMoonAudio
import com.tarot.of.moon.core.designsystem.animation.LocalMoonAnimatedVisibilityScope
import com.tarot.of.moon.core.designsystem.animation.LocalMoonSharedTransitionScope
import com.tarot.of.moon.core.designsystem.components.MonumentValleyWorld
import com.tarot.of.moon.core.designsystem.components.MoonConfirmDialog
import com.tarot.of.moon.core.designsystem.performance.LocalMoonPerformance
import com.tarot.of.moon.core.designsystem.performance.MoonPerformanceProfile
import com.tarot.of.moon.core.designsystem.theme.LocalMoonTheme
import com.tarot.of.moon.core.designsystem.theme.MoonColors
import com.tarot.of.moon.core.designsystem.theme.MoonThemes
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.TarotDeck
import com.tarot.of.moon.feature.archive.ArchiveScreen
import com.tarot.of.moon.feature.compendium.CardCompendiumScreen
import com.tarot.of.moon.feature.draw.CardDrawScreen
import com.tarot.of.moon.feature.draw.CardRevealScreen
import com.tarot.of.moon.feature.result.ReadingResultScreen
import com.tarot.of.moon.feature.sanctuary.SanctuaryScreen
import com.tarot.of.moon.feature.settings.MoonPrivacyPolicyScreen
import com.tarot.of.moon.feature.settings.MoonSettingsScreen
import com.tarot.of.moon.feature.settings.MoonThemeGalleryScreen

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
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val activeTheme = MoonThemes.of(themeState.selectedThemeId)
    val worldDisplayTheme = if (uiState.route == MoonRoute.THEMES) {
        MoonThemes.of(uiState.previewThemeId)
    } else {
        activeTheme
    }
    val effectiveHaptic = NoOpHapticFeedback

    val hostContext = LocalContext.current
    val appContext = hostContext.applicationContext
    var performanceProfile by remember(appContext) {
        mutableStateOf(MoonPerformanceProfile.detect(appContext))
    }
    val audioEngine = remember(appContext) { AndroidMoonAudioEngine(appContext) }
    audioEngine.isBgmEnabled = appSettings.bgmEnabled
    audioEngine.isSfxEnabled = appSettings.soundEnabled
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel, appContext, audioEngine) {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            audioEngine.setAppInForeground(true)
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.refreshPurchasesSilently()
                    performanceProfile = MoonPerformanceProfile.detect(appContext)
                    audioEngine.setAppInForeground(true)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    audioEngine.setAppInForeground(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioEngine.setAppInForeground(false)
        }
    }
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

    val worldPhase = uiState.route.toWorldPhase()

    CompositionLocalProvider(
        LocalHapticFeedback provides effectiveHaptic,
        LocalMoonAudio provides audioEngine,
        LocalMoonTheme provides activeTheme,
        LocalMoonPerformance provides performanceProfile,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
            .then(
                if (uiState.route != MoonRoute.SANCTUARY && uiState.route != MoonRoute.PRIVACY_POLICY) {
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

        @OptIn(ExperimentalSharedTransitionApi::class)
        SharedTransitionLayout {
            AnimatedContent(
                targetState = uiState.route,
                transitionSpec = {
                    if (initialState == MoonRoute.SANCTUARY && targetState == MoonRoute.DRAW) {
                        (fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.94f, animationSpec = tween(520, easing = FastOutSlowInEasing))) togetherWith
                            fadeOut(tween(420, easing = FastOutSlowInEasing))
                    } else if (initialState == MoonRoute.DRAW && targetState == MoonRoute.REVEAL) {
                        fadeIn(tween(440, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(260, easing = FastOutSlowInEasing))
                    } else {
                        (fadeIn(tween(460, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(460, easing = FastOutSlowInEasing))) togetherWith
                            (fadeOut(tween(260, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 1.02f, animationSpec = tween(260, easing = FastOutSlowInEasing)))
                    }
                },
                label = "moonStageTransition",
            ) { route ->
                CompositionLocalProvider(
                    LocalMoonSharedTransitionScope provides this@SharedTransitionLayout,
                    LocalMoonAnimatedVisibilityScope provides this@AnimatedContent,
                ) {
                    when (route) {
                MoonRoute.SANCTUARY -> SanctuaryScreen(
                    selectedIntention = uiState.intention,
                    dailyDraw = dailyDraw,
                    footerMode = uiState.sanctuaryFooterMode,
                    showSwipeHint = uiState.showSanctuarySwipeHint,
                    onDismissSwipeHint = viewModel::dismissSanctuarySwipeHint,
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
                            onOpenArchive = viewModel::openArchiveFromSavedResult,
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
                    onToggleBgm = { enabled ->
                        audioEngine.isBgmEnabled = enabled
                        viewModel.setBgmEnabled(enabled)
                    },
                    onToggleSound = { enabled ->
                        audioEngine.isSfxEnabled = enabled
                        viewModel.setSoundEnabled(enabled)
                    },
                    onOpenThemes = { viewModel.openThemes(MoonRoute.SETTINGS) },
                    onOpenPrivacyPolicy = viewModel::openPrivacyPolicy,
                    onClearAllReadings = viewModel::clearAllArchiveReadings,
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.PRIVACY_POLICY -> MoonPrivacyPolicyScreen(
                    onBack = { viewModel.navigateBack() },
                )

                MoonRoute.THEMES -> MoonThemeGalleryScreen(
                    themeState = themeState,
                    previewThemeId = uiState.previewThemeId,
                    billingState = billingState,
                    onSelectPreview = viewModel::previewTheme,
                    onApplyTheme = viewModel::applyTheme,
                    onPurchaseTheme = { themeId ->
                        hostContext.findActivity()?.let { viewModel.purchaseTheme(it, themeId) }
                    },
                    onPurchaseAllBundle = {
                        hostContext.findActivity()?.let { viewModel.purchaseAllThemesBundle(it) }
                    },
                    onRestorePurchases = viewModel::restoreThemePurchases,
                    onDismissBillingMessage = viewModel::dismissBillingMessage,
                    onBack = { viewModel.navigateBack() },
                )
            }
                }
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
