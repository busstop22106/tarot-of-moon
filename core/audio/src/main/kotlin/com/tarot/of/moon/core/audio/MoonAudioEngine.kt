package com.tarot.of.moon.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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

    companion object {
        private const val TAG = "MoonAudioEngine"
        private const val BGM_BASE_VOLUME = 0.38f
        private const val BGM_DUCKED_VOLUME = 0.14f
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleIds = ConcurrentHashMap<MoonSoundId, Int>()
    private val readyIds = ConcurrentHashMap<Int, Boolean>()
    private val lastTickNanos = AtomicLong(0L)
    private val tickStep = AtomicInteger(0)

    private val audioManager: AudioManager? =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Volatile
    var isBgmEnabled: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            syncBgmState()
        }

    @Volatile
    var isSfxEnabled: Boolean = true

    @Volatile
    private var isAppInForeground: Boolean = false

    @Volatile
    private var isDucked: Boolean = false

    @Volatile
    private var isReleased: Boolean = false

    private val bgmLock = Any()
    private var bgmPlayer: MediaPlayer? = null
    private var bgmCurrentVolume: Float = 0f
    private var bgmFadeJob: Job? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                isDucked = false
                if (isBgmEnabled && isAppInForeground && !isReleased) {
                    startOrResumeBgm(fadeDurationMs = 700L)
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                isDucked = true
                fadeBgmTo(BGM_DUCKED_VOLUME, durationMs = 260L, pauseAtEnd = false)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS -> {
                isDucked = false
                fadeBgmTo(0f, durationMs = 220L, pauseAtEnd = true)
            }
        }
    }

    private val bgmAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val audioFocusRequest: AudioFocusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(bgmAudioAttributes)
            .setWillPauseWhenDucked(false)
            .setOnAudioFocusChangeListener(focusChangeListener)
            .build()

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

    fun setAppInForeground(inForeground: Boolean) {
        if (isAppInForeground == inForeground) return
        isAppInForeground = inForeground
        syncBgmState()
    }

    private fun syncBgmState() {
        if (isReleased) return
        if (isBgmEnabled && isAppInForeground) {
            startOrResumeBgm(fadeDurationMs = 1200L)
        } else {
            fadeBgmTo(0f, durationMs = 280L, pauseAtEnd = true)
            abandonFocusQuietly()
        }
    }

    private fun ensureBgmPlayerLocked(): MediaPlayer? {
        bgmPlayer?.let { return it }
        return runCatching {
            val mp = MediaPlayer()
            mp.setAudioAttributes(bgmAudioAttributes)
            appContext.resources.openRawResourceFd(R.raw.bgm_moon_sanctuary).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.isLooping = true
            mp.prepare()
            mp.setVolume(0f, 0f)
            bgmCurrentVolume = 0f
            mp.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "BGM MediaPlayer error what=$what extra=$extra")
                synchronized(bgmLock) {
                    runCatching { bgmPlayer?.release() }
                    bgmPlayer = null
                    bgmCurrentVolume = 0f
                }
                true
            }
            bgmPlayer = mp
            mp
        }.onFailure { err ->
            Log.w(TAG, "Failed to initialize BGM MediaPlayer", err)
        }.getOrNull()
    }

    private fun startOrResumeBgm(fadeDurationMs: Long) {
        scope.launch {
            if (isReleased || !isBgmEnabled || !isAppInForeground) return@launch
            val focusResult = runCatching {
                audioManager?.requestAudioFocus(audioFocusRequest)
            }.getOrDefault(AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            if (focusResult == AudioManager.AUDIOFOCUS_REQUEST_FAILED) return@launch

            val started = synchronized(bgmLock) {
                if (isReleased || !isBgmEnabled || !isAppInForeground) return@synchronized false
                val mp = ensureBgmPlayerLocked() ?: return@synchronized false
                runCatching {
                    if (!mp.isPlaying) {
                        mp.setVolume(bgmCurrentVolume, bgmCurrentVolume)
                        mp.start()
                    }
                    true
                }.getOrDefault(false)
            }
            if (started) {
                val target = if (isDucked) BGM_DUCKED_VOLUME else BGM_BASE_VOLUME
                fadeBgmTo(target, durationMs = fadeDurationMs, pauseAtEnd = false)
            }
        }
    }

    private fun fadeBgmTo(targetVolume: Float, durationMs: Long, pauseAtEnd: Boolean) {
        bgmFadeJob?.cancel()
        bgmFadeJob = scope.launch {
            val steps = (durationMs / 30L).coerceAtLeast(1L).toInt()
            val startVol = synchronized(bgmLock) { bgmCurrentVolume }
            for (step in 1..steps) {
                if (isReleased) return@launch
                val fraction = step.toFloat() / steps.toFloat()
                // Smooth ease-in-out curve for gentle volume bloom/recede
                val eased = fraction * fraction * (3f - 2f * fraction)
                val vol = (startVol + (targetVolume - startVol) * eased).coerceIn(0f, 1f)
                synchronized(bgmLock) {
                    bgmCurrentVolume = vol
                    runCatching { bgmPlayer?.setVolume(vol, vol) }
                }
                if (step < steps) delay(30L)
            }
            if (pauseAtEnd) {
                synchronized(bgmLock) {
                    bgmCurrentVolume = 0f
                    runCatching {
                        val mp = bgmPlayer
                        if (mp != null && mp.isPlaying) {
                            mp.setVolume(0f, 0f)
                            mp.pause()
                        }
                    }
                }
            }
        }
    }

    private fun abandonFocusQuietly() {
        runCatching { audioManager?.abandonAudioFocusRequest(audioFocusRequest) }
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
                        Log.w(TAG, "Failed to load sound ${sound.name}")
                    }
                }.onFailure { err ->
                    Log.w(TAG, "Error loading sound ${sound.name}", err)
                }
            }
        }
    }

    override fun playChapterStep(chapterIndex: Int) {
        // Monument Valley-inspired hollow-wood & moonlight bloom locked to the BGM's Bm9/Dmaj9 key.
        // Constant nocturnal pitch (no ascending staircase) with subtle stereo spatial warmth.
        val (lVol, rVol) = when (chapterIndex.coerceIn(0, 3)) {
            0 -> 0.86f to 0.80f
            1 -> 0.84f to 0.84f
            2 -> 0.80f to 0.86f
            else -> 0.84f to 0.84f
        }
        playInternalStereo(
            sound = MoonSoundId.CHAPTER_ROTATE,
            leftVolume = lVol,
            rightVolume = rVol,
            rate = 1.0f,
        )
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
        // Pure silk card-dealing slide onto velvet slots 1 -> 2 -> 3 (no ascending melodic pitch)
        val (lVol, rVol, rate) = when (slotIndex.coerceIn(0, 2)) {
            0 -> Triple(0.88f, 0.76f, 0.98f)
            1 -> Triple(0.84f, 0.84f, 1.00f)
            else -> Triple(0.76f, 0.88f, 1.02f)
        }
        playInternalStereo(
            sound = MoonSoundId.CARD_PICK,
            leftVolume = lVol,
            rightVolume = rVol,
            rate = rate,
        )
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
        if (!isSfxEnabled) return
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
        isReleased = true
        bgmFadeJob?.cancel()
        synchronized(bgmLock) {
            runCatching {
                bgmPlayer?.stop()
            }
            runCatching {
                bgmPlayer?.release()
            }
            bgmPlayer = null
        }
        abandonFocusQuietly()
        runCatching { soundPool?.release() }
        scope.cancel()
    }
}
