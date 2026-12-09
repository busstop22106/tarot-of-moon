package com.tarot.of.moon.core.data

import android.content.Context
import com.tarot.of.moon.core.domain.LocalTarotEngine
import com.tarot.of.moon.core.domain.MoonAppSettings
import com.tarot.of.moon.core.domain.MoonArchivePolicy
import com.tarot.of.moon.core.domain.MoonThemeId
import com.tarot.of.moon.core.domain.SavedCardRef
import com.tarot.of.moon.core.domain.SavedReadingRecord
import com.tarot.of.moon.core.domain.SavedThemeState
import com.tarot.of.moon.core.domain.TarotReadingResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class ReadingArchiveRepository(context: Context) {

    private val appContext = context.applicationContext
    private val file = File(appContext.filesDir, "moon_tarot_archive.json")
    private val dailyStateFile = File(appContext.filesDir, "moon_daily_state.txt")
    private val settingsFile = File(appContext.filesDir, "moon_settings.json")
    private val themeStateFile = File(appContext.filesDir, "moon_theme_state.json")
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }
    private val mutex = Mutex()

    private val _readings = MutableStateFlow<List<TarotReadingResult>>(emptyList())
    val readings: StateFlow<List<TarotReadingResult>> = _readings.asStateFlow()

    private val _revealedDailyDate = MutableStateFlow<String?>(null)
    val revealedDailyDate: StateFlow<String?> = _revealedDailyDate.asStateFlow()

    private val _settings = MutableStateFlow(MoonAppSettings())
    val settings: StateFlow<MoonAppSettings> = _settings.asStateFlow()

    private val _themeState = MutableStateFlow(SavedThemeState())
    val themeState: StateFlow<SavedThemeState> = _themeState.asStateFlow()

    suspend fun loadAll() {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                _revealedDailyDate.value = if (dailyStateFile.exists()) {
                    dailyStateFile.readText().trim().ifEmpty { null }
                } else {
                    null
                }
                _settings.value = if (settingsFile.exists()) {
                    runCatching {
                        json.decodeFromString<MoonAppSettings>(settingsFile.readText())
                    }.getOrDefault(MoonAppSettings())
                } else {
                    MoonAppSettings()
                }
                _themeState.value = if (themeStateFile.exists()) {
                    runCatching {
                        json.decodeFromString<SavedThemeState>(themeStateFile.readText())
                    }.getOrDefault(SavedThemeState())
                } else {
                    SavedThemeState()
                }.let { loaded ->
                    val ensuredUnlocked = loaded.unlockedThemeIds + MoonThemeId.MIDNIGHT_MOON
                    val validSelected = if (loaded.selectedThemeId in ensuredUnlocked) {
                        loaded.selectedThemeId
                    } else {
                        MoonThemeId.MIDNIGHT_MOON
                    }
                    SavedThemeState(
                        selectedThemeId = validSelected,
                        unlockedThemeIds = ensuredUnlocked,
                    )
                }
                if (!file.exists()) {
                    _readings.value = emptyList()
                    return@withLock
                }
                val records = runCatching {
                    json.decodeFromString<List<SavedReadingRecord>>(file.readText())
                }.getOrDefault(emptyList())
                _readings.value = records
                    .sortedByDescending { it.timestampMillis }
                    .take(MoonArchivePolicy.MAX_ARCHIVE_COUNT)
                    .mapNotNull { LocalTarotEngine.reconstruct(it) }
            }
        }
    }

    suspend fun saveReading(result: TarotReadingResult): Boolean {
        return withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = readRecordsLocked().toMutableList()
                val alreadySaved = current.any { it.id == result.id }
                if (!alreadySaved && current.size >= MoonArchivePolicy.MAX_ARCHIVE_COUNT) {
                    return@withLock false
                }
                current.removeAll { it.id == result.id }
                val record = SavedReadingRecord(
                    id = result.id,
                    timestampMillis = result.timestampMillis,
                    intention = result.intention,
                    cards = result.drawnCards.map {
                        SavedCardRef(
                            cardId = it.card.id,
                            isReversed = it.isReversed,
                            position = it.position,
                        )
                    },
                    userNote = result.userNote,
                )
                current.add(0, record)
                val bounded = current
                    .sortedByDescending { it.timestampMillis }
                    .take(MoonArchivePolicy.MAX_ARCHIVE_COUNT)
                writeRecordsLocked(bounded)
                _readings.value = bounded
                    .mapNotNull { LocalTarotEngine.reconstruct(it) }
                true
            }
        }
    }

    suspend fun deleteReading(id: String) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val updated = readRecordsLocked().filterNot { it.id == id }
                writeRecordsLocked(updated)
                _readings.value = updated
                    .sortedByDescending { it.timestampMillis }
                    .mapNotNull { LocalTarotEngine.reconstruct(it) }
            }
        }
    }

    suspend fun markDailyCardRevealed(dateIso: String) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                writeAtomically(dailyStateFile, dateIso)
                _revealedDailyDate.value = dateIso
            }
        }
    }

    suspend fun updateSettings(transform: (MoonAppSettings) -> MoonAppSettings) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val updated = transform(_settings.value)
                writeAtomically(settingsFile, json.encodeToString(updated))
                _settings.value = updated
            }
        }
    }

    suspend fun clearAllReadings() {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (file.exists()) {
                    file.delete()
                }
                _readings.value = emptyList()
            }
        }
    }

    suspend fun selectTheme(themeId: MoonThemeId) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = _themeState.value
                if (!current.isUnlocked(themeId)) return@withLock
                val updated = current.copy(selectedThemeId = themeId)
                writeAtomically(themeStateFile, json.encodeToString(updated))
                _themeState.value = updated
            }
        }
    }

    suspend fun unlockTheme(themeId: MoonThemeId, selectImmediately: Boolean = true) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = _themeState.value
                val nextUnlocked = current.unlockedThemeIds + MoonThemeId.MIDNIGHT_MOON + themeId
                val updated = current.copy(
                    selectedThemeId = if (selectImmediately) themeId else current.selectedThemeId,
                    unlockedThemeIds = nextUnlocked,
                )
                writeAtomically(themeStateFile, json.encodeToString(updated))
                _themeState.value = updated
            }
        }
    }

    suspend fun unlockAllThemes(selectThemeId: MoonThemeId? = null) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val current = _themeState.value
                val allIds = MoonThemeId.entries.toSet()
                val updated = current.copy(
                    selectedThemeId = selectThemeId ?: current.selectedThemeId,
                    unlockedThemeIds = allIds,
                )
                writeAtomically(themeStateFile, json.encodeToString(updated))
                _themeState.value = updated
            }
        }
    }

    private fun readRecordsLocked(): List<SavedReadingRecord> {
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<SavedReadingRecord>>(file.readText())
        }.getOrDefault(emptyList())
    }

    private fun writeRecordsLocked(records: List<SavedReadingRecord>) {
        writeAtomically(file, json.encodeToString(records))
    }

    private fun writeAtomically(target: File, content: String) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content)
        if (!tmp.renameTo(target)) {
            target.writeText(content)
            tmp.delete()
        }
    }
}
