package com.tarot.of.moon.audio

import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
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
        val dur = 1.18
        val totalSamples = (SAMPLE_RATE * dur).roundToInt()
        val buf = DoubleArray(totalSamples)
        val rng = Random(9421)

        // Small, thin paper page-flip cadence ("사락사락-사락"):
        // gentle opening brush -> quick cascade of thin pages -> soft settling flips
        val leafTimes = doubleArrayOf(
            0.055, 0.118, 0.172, 0.218, 0.258, 0.295, 0.333, 0.373,
            0.418, 0.468, 0.525,
            0.665, 0.742, 0.832, 0.935,
        )

        for ((idx, startSec) in leafTimes.withIndex()) {
            // Dynamic curve: soft start, brisk middle riffle, delicate tapering tail
            val progress = idx.toDouble() / (leafTimes.size - 1)
            val contour = when {
                idx == 0 -> 0.52
                idx <= 10 -> 0.72 + 0.28 * sin(PI * (idx / 10.0))
                else -> 0.78 - 0.12 * (idx - 11)
            }
            val jitterSec = (rng.nextDouble() - 0.5) * 0.004
            val leafStart = ((startSec + jitterSec) * SAMPLE_RATE).roundToInt().coerceAtLeast(0)

            // Per-leaf thin-paper resonances (each thin sheet has slightly distinct pitch)
            val snapFreq = 3200.0 + rng.nextDouble() * 1400.0 - progress * 250.0
            val airFreq = 1950.0 + rng.nextDouble() * 850.0

            // Dedicated biquad bandpass state per leaf so frequency stays ultra crisp & natural
            val omegaSnap = 2.0 * PI * snapFreq / SAMPLE_RATE
            val alphaSnap = sin(omegaSnap) / (2.0 * 2.3)
            val b0S = alphaSnap
            val b2S = -alphaSnap
            val a0S = 1.0 + alphaSnap
            val a1S = -2.0 * cos(omegaSnap)
            val a2S = 1.0 - alphaSnap

            val omegaAir = 2.0 * PI * airFreq / SAMPLE_RATE
            val alphaAir = sin(omegaAir) / (2.0 * 1.15)
            val b0A = alphaAir
            val b2A = -alphaAir
            val a0A = 1.0 + alphaAir
            val a1A = -2.0 * cos(omegaAir)
            val a2A = 1.0 - alphaAir

            var x1S = 0.0; var x2S = 0.0; var y1S = 0.0; var y2S = 0.0
            var x1A = 0.0; var x2A = 0.0; var y1A = 0.0; var y2A = 0.0

            val leafSamples = (SAMPLE_RATE * 0.088).roundToInt()
            val snapAttack = 0.0018
            val snapDecay = 0.0068 + rng.nextDouble() * 0.0018
            val airAttack = 0.0060
            val airDecay = 0.022 + rng.nextDouble() * 0.006
            val microClickOffset = (SAMPLE_RATE * (0.0020 + rng.nextDouble() * 0.0025)).roundToInt()

            for (j in 0 until leafSamples) {
                val outIdx = leafStart + j
                if (outIdx >= totalSamples) break
                val dt = j.toDouble() / SAMPLE_RATE

                // White excitation + gentle thin-paper fiber impulse near edge release
                var exc = rng.nextDouble(-1.0, 1.0)
                if (j == 2 || j == microClickOffset) {
                    exc += if (j == 2) 0.55 else -0.35
                }

                val outS = (b0S * exc + b2S * x2S - a1S * y1S - a2S * y2S) / a0S
                x2S = x1S; x1S = exc; y2S = y1S; y1S = outS

                val outA = (b0A * exc + b2A * x2A - a1A * y1A - a2A * y2A) / a0A
                x2A = x1A; x1A = exc; y2A = y1A; y1A = outA

                val snapEnv = (if (dt < snapAttack) sin((PI / 2.0) * (dt / snapAttack)) else 1.0) *
                    exp(-dt / snapDecay)
                val airEnv = (if (dt < airAttack) sin((PI / 2.0) * (dt / airAttack)) else 1.0) *
                    exp(-dt / airDecay)

                // Balanced blend: light thin-paper flick (0.20) + silky page-sweep body (0.28)
                val sample = (outS * snapEnv * 0.20 + outA * airEnv * 0.28) * contour
                buf[outIdx] += sample
            }
        }

        // Clean high-pass (>~950 Hz) + gentle upper air roll-off (<~8.5 kHz) for thin delicate paper
        var prevIn = 0.0
        var hpOut = 0.0
        var lpOut = 0.0
        var maxAbs = 0.0
        val fadeInSamples = (SAMPLE_RATE * 0.008).roundToInt()
        for (i in buf.indices) {
            val raw = buf[i]
            hpOut = 0.87 * (hpOut + raw - prevIn)
            prevIn = raw
            lpOut = lpOut * 0.34 + hpOut * 0.66
            val startFade = if (i < fadeInSamples) i.toDouble() / fadeInSamples else 1.0
            val filtered = lpOut * startFade
            buf[i] = filtered
            val a = kotlin.math.abs(filtered)
            if (a > maxAbs) maxAbs = a
        }

        // Normalize gently to nocturnal card-flip loudness (~0.30 peak)
        if (maxAbs > 1e-6) {
            val gain = 0.30 / maxAbs
            for (i in buf.indices) {
                buf[i] *= gain
            }
        }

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
