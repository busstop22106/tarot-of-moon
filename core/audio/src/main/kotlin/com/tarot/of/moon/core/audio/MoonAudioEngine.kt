package com.tarot.of.moon.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

interface MoonAudioController {
    fun playChapterStep(chapterIndex: Int)
    fun playPortalZoom()
    fun playShuffleWeave()
    fun playCardScrollTick()
    fun playCardPick(slotIndex: Int)
    fun playCardFlip()
    fun playCardFlipAll(cardCount: Int = 3)
    fun playReadingSeal()
    fun playSoftTouch()
}

object NoOpMoonAudioController : MoonAudioController {
    override fun playChapterStep(chapterIndex: Int) = Unit
    override fun playPortalZoom() = Unit
    override fun playShuffleWeave() = Unit
    override fun playCardScrollTick() = Unit
    override fun playCardPick(slotIndex: Int) = Unit
    override fun playCardFlip() = Unit
    override fun playCardFlipAll(cardCount: Int) = Unit
    override fun playReadingSeal() = Unit
    override fun playSoftTouch() = Unit
}

val LocalMoonAudio = staticCompositionLocalOf<MoonAudioController> { NoOpMoonAudioController }

class AndroidMoonAudioEngine(context: Context) : MoonAudioController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleIds = ConcurrentHashMap<MoonSoundId, Int>()
    private val readyIds = ConcurrentHashMap<Int, Boolean>()
    private val lastTickNanos = AtomicLong(0L)
    private val tickStep = AtomicInteger(0)

    @Volatile
    var isEnabled: Boolean = true

    private val soundPool: SoundPool? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build().apply {
                setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        readyIds[sampleId] = true
                    }
                }
            }
    }.getOrNull()

    init {
        prepareAsync()
    }

    private fun prepareAsync() {
        val pool = soundPool ?: return
        scope.launch {
            // Clean up legacy synthesized WAV cache directories from v1..v6
            for (staleName in listOf("moon_sfx_v1", "moon_sfx_v2", "moon_sfx_v3", "moon_sfx_v4", "moon_sfx_v5", "moon_sfx_v6")) {
                val staleDir = File(appContext.cacheDir, staleName)
                if (staleDir.exists()) {
                    staleDir.deleteRecursively()
                }
            }
            // Load studio-mastered CC0 acoustic FLAC resources directly from res/raw
            MoonSoundId.entries.forEach { sound ->
                runCatching {
                    var id = runCatching { pool.load(appContext, sound.rawResId, 1) }.getOrDefault(0)
                    if (id <= 0) {
                        // Defensive fallback if an APK repackager compressed the raw resource
                        val fallbackDir = File(appContext.cacheDir, "moon_sfx_flac_v1").apply { mkdirs() }
                        val outFile = File(fallbackDir, "${sound.name.lowercase()}.flac")
                        if (!outFile.exists() || outFile.length() == 0L) {
                            appContext.resources.openRawResource(sound.rawResId).use { input ->
                                outFile.outputStream().use { output -> input.copyTo(output) }
                            }
                        }
                        id = pool.load(outFile.absolutePath, 1)
                    }
                    if (id > 0) {
                        sampleIds[sound] = id
                    } else {
                        Log.w("MoonAudioEngine", "Failed to load sound ${sound.name}")
                    }
                }.onFailure { err ->
                    Log.w("MoonAudioEngine", "Error loading sound ${sound.name}", err)
                }
            }
        }
    }

    override fun playChapterStep(chapterIndex: Int) {
        // Mysterious nocturnal minor-pentatonic Glass Harp steps: C, D, F, G
        val rate = when (chapterIndex.coerceIn(0, 3)) {
            0 -> 0.891f
            1 -> 1.000f
            2 -> 1.189f
            else -> 1.335f
        }
        playInternal(MoonSoundId.CHAPTER_ROTATE, volume = 0.90f, rate = rate)
    }

    override fun playPortalZoom() {
        playInternal(MoonSoundId.PORTAL_ZOOM, volume = 0.84f, rate = 1.0f)
    }

    override fun playShuffleWeave() {
        playInternal(MoonSoundId.SHUFFLE_WEAVE, volume = 0.84f, rate = 1.0f)
    }

    override fun playCardScrollTick() {
        val now = System.nanoTime()
        val prev = lastTickNanos.get()
        // Smooth 58ms spacing so scrolling feels like a soft silky card brush without pops
        if (now - prev < 58_000_000L) return
        if (!lastTickNanos.compareAndSet(prev, now)) return
        val rates = floatArrayOf(0.95f, 1.00f, 1.04f, 0.98f)
        val rate = rates[tickStep.getAndIncrement() and 3]
        playInternal(MoonSoundId.CARD_SCROLL_TICK, volume = 0.78f, rate = rate)
    }

    override fun playCardPick(slotIndex: Int) {
        // Ascending D Major triad across the 3 card picks: D, E, F#
        val rate = when (slotIndex.coerceIn(0, 2)) {
            0 -> 1.000f
            1 -> 1.122f
            else -> 1.260f
        }
        playInternal(MoonSoundId.CARD_PICK, volume = 0.84f, rate = rate)
    }

    override fun playCardFlip() {
        playInternal(MoonSoundId.CARD_FLIP, volume = 0.84f, rate = 1.0f)
    }

    override fun playCardFlipAll(cardCount: Int) {
        val count = cardCount.coerceIn(1, 3)
        if (count == 1) {
            playCardFlip()
            return
        }
        scope.launch {
            val panProfiles = arrayOf(
                floatArrayOf(0.86f, 0.64f, 0.96f),
                floatArrayOf(0.80f, 0.80f, 1.00f),
                floatArrayOf(0.64f, 0.86f, 1.06f),
            )
            for (i in 0 until count) {
                val profile = panProfiles[i.coerceIn(0, panProfiles.lastIndex)]
                playInternalStereo(
                    sound = MoonSoundId.CARD_FLIP,
                    leftVolume = profile[0],
                    rightVolume = profile[1],
                    rate = profile[2],
                )
                if (i < count - 1) {
                    delay(85L)
                }
            }
        }
    }

    override fun playReadingSeal() {
        playInternal(MoonSoundId.READING_SEAL, volume = 0.84f, rate = 1.0f)
    }

    override fun playSoftTouch() {
        playInternal(MoonSoundId.SOFT_TOUCH, volume = 0.78f, rate = 1.0f)
    }

    private fun playInternal(sound: MoonSoundId, volume: Float, rate: Float) {
        playInternalStereo(sound, leftVolume = volume, rightVolume = volume, rate = rate)
    }

    private fun playInternalStereo(
        sound: MoonSoundId,
        leftVolume: Float,
        rightVolume: Float,
        rate: Float,
    ) {
        if (!isEnabled) return
        val pool = soundPool ?: return
        val id = sampleIds[sound] ?: return
        if (readyIds[id] != true) return
        runCatching {
            val lVol = leftVolume.coerceIn(0.05f, 1.0f)
            val rVol = rightVolume.coerceIn(0.05f, 1.0f)
            pool.play(id, lVol, rVol, 1, 0, rate.coerceIn(0.5f, 2.0f))
        }
    }

    fun release() {
        runCatching { soundPool?.release() }
    }
}
