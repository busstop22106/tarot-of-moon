package com.tarot.of.moon.audio

import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class MoonSoundId(val fileName: String) {
    CHAPTER_ROTATE("chapter_rotate.wav"),
    PORTAL_ZOOM("portal_zoom.wav"),
    SHUFFLE_WEAVE("shuffle_weave.wav"),
    CARD_PICK("card_pick.wav"),
    CARD_FLIP("card_flip.wav"),
    READING_SEAL("reading_seal.wav"),
    SOFT_TOUCH("soft_touch.wav"),
}

/**
 * Pure-Kotlin nocturnal sound synthesizer for 달의 타로.
 * Generates soft pentatonic crystal chimes, singing-bowl harmonics,
 * and velvet card whispers with zero external binary assets.
 */
object MoonSoundSynth {

    const val SAMPLE_RATE: Int = 44100

    fun synthesize(sound: MoonSoundId): ShortArray = when (sound) {
        MoonSoundId.CHAPTER_ROTATE -> renderChapterRotate()
        MoonSoundId.PORTAL_ZOOM -> renderPortalZoom()
        MoonSoundId.SHUFFLE_WEAVE -> renderShuffleWeave()
        MoonSoundId.CARD_PICK -> renderCardPick()
        MoonSoundId.CARD_FLIP -> renderCardFlip()
        MoonSoundId.READING_SEAL -> renderReadingSeal()
        MoonSoundId.SOFT_TOUCH -> renderSoftTouch()
    }

    fun writeWavFile(samples: ShortArray, target: File) {
        target.parentFile?.mkdirs()
        target.writeBytes(encodeWavBytes(samples))
    }

    fun encodeWavBytes(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val byteStream = ByteArrayOutputStream(44 + dataSize)

        fun writeAscii(s: String) {
            s.forEach { byteStream.write(it.code) }
        }

        fun writeIntLE(v: Int) {
            byteStream.write(v and 0xFF)
            byteStream.write((v ushr 8) and 0xFF)
            byteStream.write((v ushr 16) and 0xFF)
            byteStream.write((v ushr 24) and 0xFF)
        }

        fun writeShortLE(v: Int) {
            byteStream.write(v and 0xFF)
            byteStream.write((v ushr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(36 + dataSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16) // PCM chunk size
        writeShortLE(1) // PCM format
        writeShortLE(1) // Mono
        writeIntLE(SAMPLE_RATE)
        writeIntLE(SAMPLE_RATE * 2)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeAscii("data")
        writeIntLE(dataSize)

        for (sample in samples) {
            val s = sample.toInt()
            byteStream.write(s and 0xFF)
            byteStream.write((s ushr 8) and 0xFF)
        }
        return byteStream.toByteArray()
    }

    private fun renderChapterRotate(): ShortArray {
        val dur = 0.22
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        addGlassChime(buf, startSec = 0.0, freq = 587.33, decaySec = 0.07, amp = 0.20)
        return finalizeSamples(buf)
    }

    private fun renderPortalZoom(): ShortArray {
        val dur = 0.96
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        // Dreamy ascending D major pentatonic swell: D5 -> A5 -> F#6
        addGlassChime(buf, startSec = 0.00, freq = 587.33, decaySec = 0.24, amp = 0.14)
        addGlassChime(buf, startSec = 0.11, freq = 880.00, decaySec = 0.26, amp = 0.13)
        addGlassChime(buf, startSec = 0.23, freq = 1479.98, decaySec = 0.30, amp = 0.11)
        return finalizeSamples(buf)
    }

    private fun renderShuffleWeave(): ShortArray {
        val dur = 1.16
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        val rng = Random(7803)

        // Two-stage high-pass (~1.8 kHz) + gentle low-pass (~5.8 kHz) isolates crisp papery card friction
        // ("샥-샥-샥") while removing heavy low-frequency mud ("슉").
        var prevWhite = 0.0
        var hp1 = 0.0
        var prevHp1 = 0.0
        var hp2 = 0.0
        var lp = 0.0

        // 5 brisk card slides + 1 slightly longer gather brush as cards converge
        val bursts = arrayOf(
            doubleArrayOf(0.08, 0.024, 0.78),
            doubleArrayOf(0.21, 0.024, 0.92),
            doubleArrayOf(0.34, 0.024, 1.00),
            doubleArrayOf(0.48, 0.025, 0.94),
            doubleArrayOf(0.62, 0.025, 0.84),
            doubleArrayOf(0.76, 0.048, 0.68),
        )
        val attackSec = 0.0055

        for (i in buf.indices) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble(-1.0, 1.0)
            hp1 = 0.78 * (hp1 + white - prevWhite)
            prevWhite = white
            hp2 = 0.80 * (hp2 + hp1 - prevHp1)
            prevHp1 = hp1
            lp = lp * 0.44 + hp2 * 0.56

            var env = 0.0
            for (b in bursts) {
                val start = b[0]
                val decay = b[1]
                val weight = b[2]
                val dt = t - start
                if (dt > 0.0 && dt < decay * 7.0) {
                    val attack = if (dt < attackSec) sin((PI / 2.0) * (dt / attackSec)) else 1.0
                    val flutter = 0.82 + 0.18 * sin(2.0 * PI * 72.0 * dt)
                    env += attack * exp(-dt / decay) * flutter * weight
                }
            }
            buf[i] += lp * env * 0.24
        }

        // Trailing delicate moonbeam settle note as cards fan out
        addGlassChime(buf, startSec = 0.86, freq = 1174.66, decaySec = 0.14, amp = 0.07)
        return finalizeSamples(buf)
    }

    private fun renderCardPick(): ShortArray {
        val dur = 0.28
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        // Tiny muted felt contact + gentle crystal ping
        for (i in 0 until minOf(buf.size, (SAMPLE_RATE * 0.045).roundToInt())) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (t / 0.045)) * exp(-t / 0.014)
            val f = 145.0 - 55.0 * (t / 0.045)
            buf[i] += sin(2.0 * PI * f * t) * env * 0.11
        }
        addGlassChime(buf, startSec = 0.004, freq = 880.00, decaySec = 0.095, amp = 0.16)
        return finalizeSamples(buf)
    }

    private fun renderCardFlip(): ShortArray {
        val dur = 0.72
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        val rng = Random(2026)
        var lp = 0.0

        // Short silk flutter preceding bloom chime
        for (i in 0 until minOf(buf.size, (SAMPLE_RATE * 0.14).roundToInt())) {
            val t = i.toDouble() / SAMPLE_RATE
            lp = lp * 0.91 + rng.nextDouble(-1.0, 1.0) * 0.09
            val env = sin(PI * (t / 0.14)).pow(1.4)
            buf[i] += lp * env * 0.14
        }

        // Tranquil mystical F#5 + A5 + C#6 bloom
        addGlassChime(buf, startSec = 0.03, freq = 739.99, decaySec = 0.22, amp = 0.13)
        addGlassChime(buf, startSec = 0.08, freq = 880.00, decaySec = 0.24, amp = 0.12)
        addGlassChime(buf, startSec = 0.14, freq = 1108.73, decaySec = 0.25, amp = 0.10)
        return finalizeSamples(buf)
    }

    private fun renderReadingSeal(): ShortArray {
        val dur = 0.88
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        // Serene D5 + A5 + E6 open nocturnal cadence
        addGlassChime(buf, startSec = 0.00, freq = 587.33, decaySec = 0.26, amp = 0.14)
        addGlassChime(buf, startSec = 0.06, freq = 880.00, decaySec = 0.26, amp = 0.12)
        addGlassChime(buf, startSec = 0.13, freq = 1318.51, decaySec = 0.28, amp = 0.10)
        return finalizeSamples(buf)
    }

    private fun renderSoftTouch(): ShortArray {
        val dur = 0.09
        val buf = DoubleArray((SAMPLE_RATE * dur).roundToInt())
        addGlassChime(buf, startSec = 0.0, freq = 493.88, decaySec = 0.026, amp = 0.13)
        return finalizeSamples(buf)
    }

    private fun addGlassChime(
        buf: DoubleArray,
        startSec: Double,
        freq: Double,
        decaySec: Double,
        amp: Double,
    ) {
        val startIdx = (startSec * SAMPLE_RATE).roundToInt().coerceAtLeast(0)
        val attackSec = 0.008
        for (i in startIdx until buf.size) {
            val t = (i - startIdx).toDouble() / SAMPLE_RATE
            val attack = if (t < attackSec) sin((PI / 2.0) * (t / attackSec)) else 1.0
            val decay = exp(-t / decaySec)
            val env = attack * decay
            if (env < 0.0005 && t > attackSec) break

            val fundamental = sin(2.0 * PI * freq * t)
            val shimmer = sin(2.0 * PI * (freq + 0.7) * t) * 0.20
            val overtone = sin(2.0 * PI * (freq * 2.0) * t) * exp(-t / (decaySec * 0.45)) * 0.16
            buf[i] += (fundamental + shimmer + overtone) * env * amp
        }
    }

    private fun finalizeSamples(buf: DoubleArray): ShortArray {
        val fadeSamples = (SAMPLE_RATE * 0.015).roundToInt().coerceAtMost(buf.size)
        val fadeStart = (buf.size - fadeSamples).coerceAtLeast(0)
        val out = ShortArray(buf.size)
        for (i in buf.indices) {
            var v = buf[i]
            if (i >= fadeStart && fadeSamples > 0) {
                val rem = (buf.size - 1 - i).toDouble() / fadeSamples
                v *= rem.coerceIn(0.0, 1.0)
            }
            val scaled = (v * 32767.0).roundToInt().coerceIn(-32767, 32767)
            out[i] = scaled.toShort()
        }
        return out
    }
}
