package com.tarot.of.moon.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tarot.of.moon.data.ReadingArchiveRepository
import com.tarot.of.moon.data.TarotCard
import com.tarot.of.moon.data.TarotDeck
import com.tarot.of.moon.domain.ArchiveInsightsSummary
import com.tarot.of.moon.domain.DailyMoonDraw
import com.tarot.of.moon.domain.DailyMoonRitual
import com.tarot.of.moon.domain.DrawnCard
import com.tarot.of.moon.domain.LocalTarotEngine
import com.tarot.of.moon.domain.MoonAppSettings
import com.tarot.of.moon.domain.MoonArchivePolicy
import com.tarot.of.moon.domain.MoonThemeId
import com.tarot.of.moon.domain.ReadingIntention
import com.tarot.of.moon.domain.SavedThemeState
import com.tarot.of.moon.domain.SpreadPosition
import com.tarot.of.moon.domain.TarotReadingResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class MoonRoute {
    SANCTUARY,
    DRAW,
    REVEAL,
    RESULT,
    ARCHIVE,
    COMPENDIUM,
    SETTINGS,
    THEMES,
}

enum class SanctuaryFooterMode {
    LUNAR_ORBIT,
    DAILY_CARD,
}

data class DeckEntry(
    val card: TarotCard,
    val isReversed: Boolean,
)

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
    val previewThemeId: MoonThemeId = MoonThemeId.MIDNIGHT_MOON,
    val themeReturnRoute: MoonRoute = MoonRoute.SANCTUARY,
)

class MoonTarotViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReadingArchiveRepository(application)
    private var shuffleJob: Job? = null

    private val _uiState = MutableStateFlow(MoonTarotUiState())
    val uiState: StateFlow<MoonTarotUiState> = _uiState.asStateFlow()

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
            _uiState.update { state ->
                state.copy(
                    sanctuaryFooterMode = if (repository.settings.value.preferDailyCardFooter) {
                        SanctuaryFooterMode.DAILY_CARD
                    } else {
                        SanctuaryFooterMode.LUNAR_ORBIT
                    },
                )
            }
        }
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
            viewModelScope.launch {
                delay(520)
                val result = LocalTarotEngine.buildReading(
                    drawnCards = nextSelected,
                    intention = _uiState.value.intention,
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
        viewModelScope.launch {
            for (idx in 0..2) {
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

    fun openArchive() {
        _uiState.update { it.copy(route = MoonRoute.ARCHIVE) }
    }

    fun openCompendium() {
        _uiState.update { it.copy(route = MoonRoute.COMPENDIUM) }
    }

    fun openSettings() {
        _uiState.update { it.copy(route = MoonRoute.SETTINGS) }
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

    /**
     * Activates a paid theme locally and equips it immediately.
     * Before Play Store release, wire Google Play Billing (productId = MoonThemes.of(themeId).productId).
     */
    fun purchaseTheme(themeId: MoonThemeId) {
        viewModelScope.launch {
            repository.unlockTheme(themeId, selectImmediately = true)
            _uiState.update { it.copy(previewThemeId = themeId) }
        }
    }

    /**
     * Activates the all-themes collector bundle locally (productId = MoonThemes.BUNDLE_PRODUCT_ID)
     * and equips the currently previewed theme immediately.
     */
    fun purchaseAllThemesBundle() {
        val targetSelect = _uiState.value.previewThemeId
        viewModelScope.launch {
            repository.unlockAllThemes(selectThemeId = targetSelect)
        }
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
        }
    }
}
