package com.tarot.of.moon.ui.main

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tarot.of.moon.core.billing.MoonThemeBillingManager
import com.tarot.of.moon.core.data.ReadingArchiveRepository
import com.tarot.of.moon.core.domain.ArchiveInsightsSummary
import com.tarot.of.moon.core.domain.DailyMoonDraw
import com.tarot.of.moon.core.domain.DailyMoonRitual
import com.tarot.of.moon.core.domain.DeckEntry
import com.tarot.of.moon.core.domain.DrawnCard
import com.tarot.of.moon.core.domain.LocalTarotEngine
import com.tarot.of.moon.core.domain.MoonAppSettings
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.MoonBillingState
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.ReadingIntention
import com.tarot.of.moon.core.domain.SavedThemeState
import com.tarot.of.moon.core.domain.SpreadPosition
import com.tarot.of.moon.core.domain.TarotDeck
import com.tarot.of.moon.core.domain.TarotReadingResult
import com.tarot.of.moon.feature.sanctuary.SanctuaryFooterMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class MoonTarotUiState(
    val route: MoonRoute = MoonRoute.SANCTUARY,
    val intention: ReadingIntention = ReadingIntention.GENERAL,
    val sanctuaryFooterMode: SanctuaryFooterMode = SanctuaryFooterMode.LUNAR_ORBIT,
    val deck: List<DeckEntry> = emptyList(),
    val isShuffling: Boolean = false,
    val shuffleId: Int = 0,
    val selectedEntries: List<DrawnCard> = emptyList(),
    val revealedIndices: Set<Int> = emptySet(),
    val currentResult: TarotReadingResult? = null,
    val focusedCardIndex: Int = 1,
    val isSavedToArchive: Boolean = false,
    val openedFromArchive: Boolean = false,
    val noteDraft: String = "",
    val showArchiveFullDialog: Boolean = false,
    val showSanctuarySwipeHint: Boolean = false,
    val previewThemeId: MoonThemeId = MoonThemeId.MIDNIGHT_MOON,
    val themeReturnRoute: MoonRoute = MoonRoute.SANCTUARY,
)

class MoonTarotViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReadingArchiveRepository(application)
    private val billingManager = MoonThemeBillingManager(
        context = application,
        scope = viewModelScope,
        onGrantTheme = { themeId, selectImmediately ->
            repository.unlockTheme(themeId, selectImmediately = selectImmediately)
            if (selectImmediately) {
                _uiState.update { it.copy(previewThemeId = themeId) }
            }
        },
        onGrantAllThemes = { selectImmediately ->
            repository.unlockAllThemes(
                selectThemeId = if (selectImmediately) _uiState.value.previewThemeId else null,
            )
        },
    )
    private var shuffleJob: Job? = null
    private var transitionToRevealJob: Job? = null
    private var revealAllJob: Job? = null

    private val _uiState = MutableStateFlow(MoonTarotUiState())
    val uiState: StateFlow<MoonTarotUiState> = _uiState.asStateFlow()

    val billingState: StateFlow<MoonBillingState> = billingManager.billingState

    val savedReadings: StateFlow<List<TarotReadingResult>> = repository.readings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appSettings: StateFlow<MoonAppSettings> = repository.settings

    val themeState: StateFlow<SavedThemeState> = repository.themeState

    val archiveInsights: StateFlow<ArchiveInsightsSummary?> = savedReadings
        .map { MoonArchivePolicy.summarizeArchive(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyDraw: StateFlow<DailyMoonDraw> = repository.revealedDailyDate
        .map { revealedDateIso ->
            DailyMoonRitual.dailyDrawFor(
                revealedDateIso = revealedDateIso,
                allowReversed = true,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DailyMoonRitual.dailyDrawFor(),
        )

    init {
        viewModelScope.launch {
            repository.loadAll()
            val shouldShowSwipeHint = !repository.settings.value.hasSeenSwipeHint
            _uiState.update { state ->
                state.copy(
                    sanctuaryFooterMode = if (repository.settings.value.preferDailyCardFooter) {
                        SanctuaryFooterMode.DAILY_CARD
                    } else {
                        SanctuaryFooterMode.LUNAR_ORBIT
                    },
                    showSanctuarySwipeHint = shouldShowSwipeHint,
                )
            }
            if (shouldShowSwipeHint) {
                repository.updateSettings { it.copy(hasSeenSwipeHint = true) }
            }
            billingManager.initialize()
        }
    }

    fun dismissSanctuarySwipeHint() {
        if (!_uiState.value.showSanctuarySwipeHint) return
        _uiState.update { it.copy(showSanctuarySwipeHint = false) }
    }

    fun toggleSanctuaryFooterMode() {
        val next = if (_uiState.value.sanctuaryFooterMode == SanctuaryFooterMode.LUNAR_ORBIT) {
            SanctuaryFooterMode.DAILY_CARD
        } else {
            SanctuaryFooterMode.LUNAR_ORBIT
        }
        _uiState.update { it.copy(sanctuaryFooterMode = next) }
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(preferDailyCardFooter = next == SanctuaryFooterMode.DAILY_CARD)
            }
        }
    }

    fun setSanctuaryFooterMode(mode: SanctuaryFooterMode) {
        _uiState.update { it.copy(sanctuaryFooterMode = mode) }
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(preferDailyCardFooter = mode == SanctuaryFooterMode.DAILY_CARD)
            }
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(hapticEnabled = enabled) }
        }
    }

    fun setBgmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(bgmEnabled = enabled) }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(soundEnabled = enabled) }
        }
    }

    fun clearAllArchiveReadings() {
        viewModelScope.launch {
            repository.clearAllReadings()
            _uiState.update { it.copy(isSavedToArchive = false) }
        }
    }

    fun selectIntention(intention: ReadingIntention) {
        _uiState.update { it.copy(intention = intention) }
    }

    fun startNewRitual() {
        transitionToRevealJob?.cancel()
        revealAllJob?.cancel()
        _uiState.update {
            it.copy(
                route = MoonRoute.DRAW,
                selectedEntries = emptyList(),
                revealedIndices = emptySet(),
                currentResult = null,
                isSavedToArchive = false,
                openedFromArchive = false,
                noteDraft = "",
            )
        }
        reshuffleDeck()
    }

    fun reshuffleDeck() {
        transitionToRevealJob?.cancel()
        revealAllJob?.cancel()
        shuffleJob?.cancel()
        shuffleJob = viewModelScope.launch {
            val shuffled = TarotDeck.shuffledDeck().map { card ->
                DeckEntry(
                    card = card,
                    isReversed = Random.nextFloat() < 0.28f,
                )
            }
            _uiState.update {
                it.copy(
                    deck = shuffled,
                    selectedEntries = emptyList(),
                    isShuffling = true,
                    shuffleId = it.shuffleId + 1,
                )
            }
            delay(1400)
            _uiState.update { it.copy(isShuffling = false) }
        }
    }

    fun pickDeckCard(entry: DeckEntry) {
        val current = _uiState.value
        if (current.isShuffling) return
        if (current.selectedEntries.size >= 3) return
        if (current.selectedEntries.any { it.card.id == entry.card.id }) return

        val slot = SpreadPosition.entries[current.selectedEntries.size]
        val drawn = DrawnCard(
            card = entry.card,
            isReversed = entry.isReversed,
            position = slot,
        )
        val nextSelected = current.selectedEntries + drawn
        _uiState.update { it.copy(selectedEntries = nextSelected) }

        if (nextSelected.size == 3) {
            transitionToRevealJob?.cancel()
            transitionToRevealJob = viewModelScope.launch {
                delay(620)
                val latest = _uiState.value
                if (latest.route != MoonRoute.DRAW || latest.selectedEntries.size != 3) return@launch
                val result = LocalTarotEngine.buildReading(
                    drawnCards = latest.selectedEntries,
                    intention = latest.intention,
                )
                _uiState.update {
                    it.copy(
                        route = MoonRoute.REVEAL,
                        revealedIndices = emptySet(),
                        currentResult = result,
                        focusedCardIndex = 1,
                    )
                }
            }
        }
    }

    fun revealCard(index: Int) {
        _uiState.update { state ->
            if (index in state.revealedIndices) state
            else state.copy(revealedIndices = state.revealedIndices + index)
        }
    }

    fun revealAllCards() {
        revealAllJob?.cancel()
        revealAllJob = viewModelScope.launch {
            for (idx in 0..2) {
                if (_uiState.value.route != MoonRoute.REVEAL) break
                if (idx !in _uiState.value.revealedIndices) {
                    revealCard(idx)
                    delay(240)
                }
            }
        }
    }

    fun openResult() {
        _uiState.update { it.copy(route = MoonRoute.RESULT, focusedCardIndex = 1) }
    }

    fun focusResultCard(index: Int) {
        _uiState.update { it.copy(focusedCardIndex = index.coerceIn(0, 2)) }
    }

    fun updateNoteDraft(note: String) {
        _uiState.update { it.copy(noteDraft = MoonArchivePolicy.clampNote(note)) }
    }

    fun saveCurrentReading() {
        val result = _uiState.value.currentResult ?: return
        if (!MoonArchivePolicy.canSaveReading(savedReadings.value, result.id)) {
            _uiState.update { it.copy(showArchiveFullDialog = true) }
            return
        }
        val updated = result.copy(userNote = MoonArchivePolicy.clampNote(_uiState.value.noteDraft).trim())
        viewModelScope.launch {
            val saved = repository.saveReading(updated)
            _uiState.update {
                if (saved) {
                    it.copy(
                        currentResult = updated,
                        isSavedToArchive = true,
                    )
                } else {
                    it.copy(showArchiveFullDialog = true)
                }
            }
        }
    }

    fun dismissArchiveFullDialog() {
        _uiState.update { it.copy(showArchiveFullDialog = false) }
    }

    fun openArchiveFromFullDialog() {
        _uiState.update {
            it.copy(
                showArchiveFullDialog = false,
                route = MoonRoute.ARCHIVE,
            )
        }
    }

    fun openArchiveFromSavedResult() {
        val result = _uiState.value.currentResult
        val trimmedNote = MoonArchivePolicy.clampNote(_uiState.value.noteDraft).trim()
        if (result != null && result.userNote.trim() != trimmedNote) {
            val updated = result.copy(userNote = trimmedNote)
            viewModelScope.launch {
                repository.saveReading(updated)
            }
            _uiState.update {
                it.copy(
                    currentResult = updated,
                    route = MoonRoute.ARCHIVE,
                )
            }
        } else {
            openArchive()
        }
    }

    fun openArchive() {
        _uiState.update { it.copy(route = MoonRoute.ARCHIVE) }
    }

    fun openCompendium() {
        _uiState.update { it.copy(route = MoonRoute.COMPENDIUM) }
    }

    fun openSettings() {
        _uiState.update { it.copy(route = MoonRoute.SETTINGS) }
    }

    fun openPrivacyPolicy() {
        _uiState.update { it.copy(route = MoonRoute.PRIVACY_POLICY) }
    }

    fun openThemes(fromRoute: MoonRoute = _uiState.value.route) {
        val safeReturn = if (fromRoute == MoonRoute.THEMES) MoonRoute.SANCTUARY else fromRoute
        _uiState.update {
            it.copy(
                route = MoonRoute.THEMES,
                previewThemeId = themeState.value.selectedThemeId,
                themeReturnRoute = safeReturn,
            )
        }
    }

    fun previewTheme(themeId: MoonThemeId) {
        _uiState.update { it.copy(previewThemeId = themeId) }
    }

    fun applyTheme(themeId: MoonThemeId) {
        viewModelScope.launch {
            repository.selectTheme(themeId)
        }
    }

    fun purchaseTheme(activity: Activity, themeId: MoonThemeId) {
        billingManager.launchThemePurchase(activity, themeId)
    }

    fun purchaseAllThemesBundle(activity: Activity) {
        billingManager.launchBundlePurchase(activity)
    }

    fun restoreThemePurchases() {
        billingManager.refreshPurchases(userInitiated = true)
    }

    fun refreshPurchasesSilently() {
        billingManager.refreshPurchases(userInitiated = false)
    }

    fun dismissBillingMessage() {
        billingManager.clearStatusMessage()
    }

    override fun onCleared() {
        billingManager.release()
        super.onCleared()
    }

    fun revealDailyCard() {
        val dateIso = dailyDraw.value.dateIso
        viewModelScope.launch {
            repository.markDailyCardRevealed(dateIso)
        }
    }

    fun openSavedReading(reading: TarotReadingResult) {
        _uiState.update {
            it.copy(
                route = MoonRoute.RESULT,
                selectedEntries = reading.drawnCards,
                revealedIndices = setOf(0, 1, 2),
                currentResult = reading,
                focusedCardIndex = 1,
                isSavedToArchive = true,
                openedFromArchive = true,
                noteDraft = MoonArchivePolicy.clampNote(reading.userNote),
            )
        }
    }

    fun deleteSavedReading(id: String) {
        viewModelScope.launch {
            repository.deleteReading(id)
        }
    }

    fun returnToSanctuary() {
        shuffleJob?.cancel()
        transitionToRevealJob?.cancel()
        revealAllJob?.cancel()
        _uiState.update {
            it.copy(
                route = MoonRoute.SANCTUARY,
                selectedEntries = emptyList(),
                revealedIndices = emptySet(),
                currentResult = null,
                isSavedToArchive = false,
                openedFromArchive = false,
                noteDraft = "",
            )
        }
    }

    fun navigateBack(): Boolean {
        return when (_uiState.value.route) {
            MoonRoute.SANCTUARY -> false
            MoonRoute.DRAW -> {
                returnToSanctuary()
                true
            }
            MoonRoute.REVEAL -> {
                startNewRitual()
                true
            }
            MoonRoute.RESULT -> {
                if (_uiState.value.openedFromArchive) {
                    openArchive()
                } else {
                    returnToSanctuary()
                }
                true
            }
            MoonRoute.ARCHIVE,
            MoonRoute.COMPENDIUM,
            MoonRoute.SETTINGS, -> {
                returnToSanctuary()
                true
            }
            MoonRoute.THEMES -> {
                val target = _uiState.value.themeReturnRoute
                _uiState.update { it.copy(route = target) }
                true
            }
            MoonRoute.PRIVACY_POLICY -> {
                openSettings()
                true
            }
        }
    }
}
