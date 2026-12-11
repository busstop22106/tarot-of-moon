package com.tarot.of.moon.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class MoonSoundSynthTest {

    @Test
    fun allSynthesizedSoundsHaveClickFreeBoundariesAndValidWavHeader() {
        MoonSoundId.entries.forEach { soundId ->
            val pcm = MoonSoundSynth.synthesize(soundId)
            assertTrue("${soundId.name} should have frames", pcm.size > 2000)
            assertTrue("${soundId.name} start click check", abs(pcm.first().toInt()) <= 10)
            assertEquals("${soundId.name} end zero check", 0, pcm.last().toInt())
            assertTrue("${soundId.name} audibility check", pcm.any { abs(it.toInt()) > 500 })

            val wav = MoonSoundSynth.encodeWavBytes(pcm)
            assertEquals(44 + pcm.size * 2, wav.size)
            assertEquals("RIFF", String(wav.copyOfRange(0, 4)))
            assertEquals("WAVE", String(wav.copyOfRange(8, 12)))
        }
    }

    @Test
    fun allStudioFlacResourcesExistAndHaveValidFlacHeaders() {
        val rawDir = File("src/main/res/raw")
        val expectedFiles = listOf(
            "sfx_chapter_rotate.flac",
            "sfx_portal_zoom.flac",
            "sfx_shuffle_weave.flac",
            "sfx_card_pick.flac",
            "sfx_card_flip.flac",
            "sfx_reading_seal.flac",
            "sfx_soft_touch.flac",
            "sfx_card_tick.flac",
        )
        assertEquals(MoonSoundId.entries.size, expectedFiles.size)
        val resIds = MoonSoundId.entries.map { it.rawResId }.toSet()
        assertEquals("Each MoonSoundId must map to a distinct raw resource", MoonSoundId.entries.size, resIds.size)

        expectedFiles.forEach { name ->
            val file = File(rawDir, name)
            assertTrue("Missing raw audio resource: ${file.absolutePath}", file.exists())
            assertTrue("Audio resource too small: $name", file.length() > 10_000L)
            val header = file.inputStream().use { stream -> ByteArray(4).also { stream.read(it) } }
            assertEquals("Expected FLAC header for $name", "fLaC", String(header))
        }
    }

    @Test
    fun sanctuaryBgmResourceExistsAndHasValidM4aHeader() {
        val bgmFile = File("src/main/res/raw/bgm_moon_sanctuary.m4a")
        assertTrue("Missing sanctuary BGM resource: ${bgmFile.absolutePath}", bgmFile.exists())
        assertTrue("BGM file too small", bgmFile.length() > 100_000L)
        assertTrue("BGM file unexpectedly huge", bgmFile.length() < 2_000_000L)
        val header = bgmFile.inputStream().use { stream -> ByteArray(8).also { stream.read(it) } }
        assertEquals("Expected MP4/M4A ftyp box header", "ftyp", String(header.copyOfRange(4, 8)))
    }
}
