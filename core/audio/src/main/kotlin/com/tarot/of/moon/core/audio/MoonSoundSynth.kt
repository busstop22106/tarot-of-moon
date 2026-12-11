package com.tarot.of.moon.core.audio

import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class MoonSoundId(
    val fileName: String,
    val rawResId: Int,
) {
    CHAPTER_ROTATE("chapter_rotate.wav", R.raw.sfx_chapter_rotate),
    PORTAL_ZOOM("portal_zoom.wav", R.raw.sfx_portal_zoom),
    SHUFFLE_WEAVE("shuffle_weave.wav", R.raw.sfx_shuffle_weave),
    CARD_PICK("card_pick.wav", R.raw.sfx_card_pick),
    CARD_FLIP("card_flip.wav", R.raw.sfx_card_flip),
    READING_SEAL("reading_seal.wav", R.raw.sfx_reading_seal),
    SOFT_TOUCH("soft_touch.wav", R.raw.sfx_soft_touch),
    CARD_SCROLL_TICK("card_tick.wav", R.raw.sfx_card_tick),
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
        MoonSoundId.CARD_SCROLL_TICK -> renderSoftTouch()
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
        val dur = 1.24
        val totalSamples = (SAMPLE_RATE * dur).roundToInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(7803)

        // Two-stage high-pass (~1.85–2.1 kHz) removes all dull "탁탁" low-mid thuds,
        // while two-stage low-pass (~5.8 kHz) keeps it thin, silky paper ("샥-샥-샥") without harsh hiss.
        val hp1 = BiquadFilter.highpass(freq = 1850.0, q = 0.707)
        val hp2 = BiquadFilter.highpass(freq = 2100.0, q = 0.707)
        val lp1 = BiquadFilter.lowpass(freq = 5800.0, q = 0.707)
        val lp2 = BiquadFilter.lowpass(freq = 6400.0, q = 0.707)

        // Brisk, airy thin-paper slide strokes ("샥-샥-샥-샥-사아악")
        // (startSec, attackSec, decaySec, weight, shimmerHz)
        val strokes = arrayOf(
            doubleArrayOf(0.06, 0.012, 0.042, 0.62, 54.0),
            doubleArrayOf(0.21, 0.011, 0.044, 0.80, 58.0),
            doubleArrayOf(0.36, 0.011, 0.046, 0.94, 62.0),
            doubleArrayOf(0.51, 0.012, 0.045, 0.88, 56.0),
            doubleArrayOf(0.67, 0.013, 0.048, 0.74, 50.0),
            doubleArrayOf(0.84, 0.020, 0.095, 0.56, 42.0), // Delicate trailing fan sweep
        )

        var maxAbs = 0.0
        val fadeInSamples = (SAMPLE_RATE * 0.012).roundToInt()
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextDouble(-1.0, 1.0)
            val thinPaper = lp2.process(lp1.process(hp2.process(hp1.process(white))))

            var env = 0.0
            for (s in strokes) {
                val start = s[0]
                val attack = s[1]
                val decay = s[2]
                val weight = s[3]
                val shimmerHz = s[4]
                val dt = t - start
                if (dt > 0.0 && dt < attack + decay * 6.0) {
                    val attEnv = if (dt < attack) sin((PI / 2.0) * (dt / attack)) else 1.0
                    val decEnv = exp(-maxOf(0.0, dt - attack * 0.5) / decay)
                    val shimmer = 0.88 + 0.12 * sin(2.0 * PI * shimmerHz * dt)
                    env += attEnv * decEnv * shimmer * weight
                }
            }

            val startFade = if (i < fadeInSamples) i.toDouble() / fadeInSamples else 1.0
            val sample = thinPaper * env * startFade
            buf[i] = sample
            val a = kotlin.math.abs(sample)
            if (a > maxAbs) maxAbs = a
        }

        // Gentle nocturnal loudness (~0.135 peak) so thin paper rustle stays calm and refined
        if (maxAbs > 1e-6) {
            val gain = 0.135 / maxAbs
            for (i in buf.indices) {
                buf[i] *= gain
            }
        }

        return finalizeSamples(buf)
    }

    private class BiquadFilter(
        private val b0: Double,
        private val b1: Double,
        private val b2: Double,
        private val a0: Double,
        private val a1: Double,
        private val a2: Double,
    ) {
        private var x1 = 0.0
        private var x2 = 0.0
        private var y1 = 0.0
        private var y2 = 0.0

        fun process(x: Double): Double {
            val y = (b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1
            x1 = x
            y2 = y1
            y1 = y
            return y
        }

        companion object {
            fun highpass(freq: Double, q: Double): BiquadFilter {
                val omega = 2.0 * PI * freq / SAMPLE_RATE
                val cosW = cos(omega)
                val alpha = sin(omega) / (2.0 * q)
                return BiquadFilter(
                    b0 = (1.0 + cosW) / 2.0,
                    b1 = -(1.0 + cosW),
                    b2 = (1.0 + cosW) / 2.0,
                    a0 = 1.0 + alpha,
                    a1 = -2.0 * cosW,
                    a2 = 1.0 - alpha,
                )
            }

            fun lowpass(freq: Double, q: Double): BiquadFilter {
                val omega = 2.0 * PI * freq / SAMPLE_RATE
                val cosW = cos(omega)
                val alpha = sin(omega) / (2.0 * q)
                return BiquadFilter(
                    b0 = (1.0 - cosW) / 2.0,
                    b1 = 1.0 - cosW,
                    b2 = (1.0 - cosW) / 2.0,
                    a0 = 1.0 + alpha,
                    a1 = -2.0 * cosW,
                    a2 = 1.0 - alpha,
                )
            }
        }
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
