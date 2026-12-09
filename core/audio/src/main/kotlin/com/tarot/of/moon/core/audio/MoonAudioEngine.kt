package com.tarot.of.moon.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap

interface MoonAudioController {
    fun playChapterStep(chapterIndex: Int)
    fun playPortalZoom()
    fun playShuffleWeave()
    fun playCardPick(slotIndex: Int)
    fun playCardFlip()
    fun playReadingSeal()
    fun playSoftTouch()
}

object NoOpMoonAudioController : MoonAudioController {
    override fun playChapterStep(chapterIndex: Int) = Unit
    override fun playPortalZoom() = Unit
    override fun playShuffleWeave() = Unit
    override fun playCardPick(slotIndex: Int) = Unit
    override fun playCardFlip() = Unit
    override fun playReadingSeal() = Unit
    override fun playSoftTouch() = Unit
}

val LocalMoonAudio = staticCompositionLocalOf<MoonAudioController> { NoOpMoonAudioController }

class AndroidMoonAudioEngine(context: Context) : MoonAudioController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleIds = ConcurrentHashMap<MoonSoundId, Int>()
    private val readyIds = ConcurrentHashMap<Int, Boolean>()

    @Volatile
    var isEnabled: Boolean = true

    private val soundPool: SoundPool? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(6)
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
            for (staleName in listOf("moon_sfx_v1", "moon_sfx_v2", "moon_sfx_v3", "moon_sfx_v4", "moon_sfx_v5")) {
                val staleDir = File(appContext.cacheDir, staleName)
                if (staleDir.exists()) {
                    staleDir.deleteRecursively()
                }
            }
            val sfxDir = File(appContext.cacheDir, "moon_sfx_v6")
            sfxDir.mkdirs()
            MoonSoundId.entries.forEach { sound ->
                runCatching {
                    val file = File(sfxDir, sound.fileName)
                    if (!file.exists() || file.length() <= 44L) {
                        val pcm = MoonSoundSynth.synthesize(sound)
                        MoonSoundSynth.writeWavFile(pcm, file)
                    }
                    val id = pool.load(file.absolutePath, 1)
                    if (id > 0) {
                        sampleIds[sound] = id
                    }
                }
            }
        }
    }

    override fun playChapterStep(chapterIndex: Int) {
        // Gentle pentatonic step across the 4 sanctuaries: D5, E5, F#5, A5
        val rate = when (chapterIndex.coerceIn(0, 3)) {
            0 -> 1.000f
            1 -> 1.122f
            2 -> 1.260f
            else -> 1.498f
        }
        playInternal(MoonSoundId.CHAPTER_ROTATE, volume = 0.68f, rate = rate)
    }

    override fun playPortalZoom() {
        playInternal(MoonSoundId.PORTAL_ZOOM, volume = 0.78f, rate = 1.0f)
    }

    override fun playShuffleWeave() {
        playInternal(MoonSoundId.SHUFFLE_WEAVE, volume = 0.56f, rate = 1.0f)
    }

    override fun playCardPick(slotIndex: Int) {
        val rate = when (slotIndex.coerceIn(0, 2)) {
            0 -> 0.94f
            1 -> 1.06f
            else -> 1.20f
        }
        playInternal(MoonSoundId.CARD_PICK, volume = 0.76f, rate = rate)
    }

    override fun playCardFlip() {
        playInternal(MoonSoundId.CARD_FLIP, volume = 0.78f, rate = 1.0f)
    }

    override fun playReadingSeal() {
        playInternal(MoonSoundId.READING_SEAL, volume = 0.80f, rate = 1.0f)
    }

    override fun playSoftTouch() {
        playInternal(MoonSoundId.SOFT_TOUCH, volume = 0.55f, rate = 1.0f)
    }

    private fun playInternal(sound: MoonSoundId, volume: Float, rate: Float) {
        if (!isEnabled) return
        val pool = soundPool ?: return
        val id = sampleIds[sound] ?: return
        if (readyIds[id] != true) return
        runCatching {
            val vol = volume.coerceIn(0.05f, 1.0f)
            pool.play(id, vol, vol, 1, 0, rate.coerceIn(0.5f, 2.0f))
        }
    }

    fun release() {
        runCatching { soundPool?.release() }
    }
}
