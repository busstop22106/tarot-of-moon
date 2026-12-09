package com.tarot.of.moon.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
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
}
