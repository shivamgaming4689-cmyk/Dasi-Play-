package com.example.games.gillidanda

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural PCM synthesizer for Gilli-Danda sound effects:
 * wooden tip-up tap, mighty wooden whack, wind whoosh, ground bounce, and win chime.
 */
class GilliDandaSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playTipUpTap() {
        scope.launch {
            playPcm(synthesizeWoodTap(baseFreq = 460.0, durationSec = 0.065, amp = 19000.0))
        }
    }

    fun playWoodenWhack(power: Float) {
        val p = power.coerceIn(0.25f, 1.0f)
        scope.launch {
            playPcm(synthesizeWoodenWhackAndWhoosh(p))
        }
    }

    fun playWindWhoosh() {
        scope.launch {
            playPcm(synthesizeWindWhoosh(durationSec = 0.24, amp = 13000.0))
        }
    }

    fun playGroundBounce(intensity: Float) {
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        scope.launch {
            playPcm(synthesizeWoodTap(baseFreq = 240.0 + clamped * 90.0, durationSec = 0.055, amp = 9000.0 + clamped * 9000.0))
        }
    }

    fun playWinChime() {
        scope.launch {
            playPcm(synthesizeWinFanfare())
        }
    }

    private fun synthesizeWoodTap(baseFreq: Double, durationSec: Double, amp: Double): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 62.0)
            val wave = 0.65 * sin(2.0 * PI * baseFreq * t) +
                0.35 * sin(2.0 * PI * baseFreq * 2.15 * t)
            buffer[i] = (wave * env * amp)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeWoodenWhackAndWhoosh(power: Float): ShortArray {
        val durationSec = 0.28
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        val rng = Random(42)
        var filteredNoise = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            // Crisp wooden crack transient (first 70ms)
            val crackEnv = exp(-t * 54.0)
            val crack = (
                0.50 * sin(2.0 * PI * (520.0 + power * 180.0) * t) +
                    0.35 * sin(2.0 * PI * (1280.0 + power * 240.0) * t) +
                    0.15 * (rng.nextDouble() * 2.0 - 1.0)
                ) * crackEnv * (22000.0 + power * 8000.0)

            // Trailing wind whoosh as the Gilli shoots across the village sky
            val rawNoise = rng.nextDouble() * 2.0 - 1.0
            filteredNoise = filteredNoise * 0.86 + rawNoise * 0.14
            val whooshEnv = if (t < 0.04) (t / 0.04) else exp(-(t - 0.04) * 11.0)
            val whoosh = filteredNoise * whooshEnv * (9000.0 * power)

            buffer[i] = (crack + whoosh)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeWindWhoosh(durationSec: Double, amp: Double): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        val rng = Random(77)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val env = sin(PI * progress)
            val raw = rng.nextDouble() * 2.0 - 1.0
            lp = lp * 0.88 + raw * 0.12
            buffer[i] = (lp * env * amp)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeWinFanfare(): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val noteDur = 0.11
        val tail = 0.22
        val total = (SAMPLE_RATE * (notes.size * noteDur + tail)).toInt()
        val buffer = ShortArray(total)
        notes.forEachIndexed { idx, freq ->
            val start = (idx * noteDur * SAMPLE_RATE).toInt()
            val len = ((noteDur + tail) * SAMPLE_RATE).toInt()
            for (j in 0 until len) {
                val p = start + j
                if (p >= total) break
                val t = j.toDouble() / SAMPLE_RATE
                val env = exp(-t * 9.0)
                val v = (0.72 * sin(2.0 * PI * freq * t) + 0.28 * sin(2.0 * PI * freq * 2.0 * t)) * env * 14000.0
                val mix = buffer[p].toInt() + v.toInt()
                buffer[p] = mix.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val byteSize = maxOf(minBuf, samples.size * 2)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / SAMPLE_RATE) + 35L)
            track.stop()
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
