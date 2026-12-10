package com.example.games.kanche

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural PCM synthesizer for realistic glass-clinking marble collisions,
 * scaled dynamically in pitch and volume by impact speed.
 */
class KancheSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lastClinkMs = AtomicLong(0L)

    fun playGlassClink(intensity: Float, isWall: Boolean = false) {
        val now = System.currentTimeMillis()
        val prev = lastClinkMs.get()
        if (now - prev < 26L) return
        if (!lastClinkMs.compareAndSet(prev, now)) return

        val clamped = intensity.coerceIn(0.10f, 1.0f)
        scope.launch {
            val samples = if (isWall) {
                synthesizeSandWallBump(clamped)
            } else {
                synthesizeGlassMarbleClink(clamped)
            }
            playPcm(samples)
        }
    }

    fun playShootFlick(powerFraction: Float) {
        scope.launch {
            val clamped = powerFraction.coerceIn(0.15f, 1.0f)
            val samples = synthesizeFlickRelease(clamped)
            playPcm(samples)
        }
    }

    fun playKnockoutChime() {
        scope.launch {
            val samples = synthesizeKnockoutDing()
            playPcm(samples)
        }
    }

    fun playFoulBuzz() {
        scope.launch {
            val samples = synthesizeFoulThump()
            playPcm(samples)
        }
    }

    fun playWinChime() {
        scope.launch {
            val samples = synthesizeWinFanfare()
            playPcm(samples)
        }
    }

    private fun synthesizeGlassMarbleClink(intensity: Float): ShortArray {
        val durationSec = 0.055
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        // Bright high-Q inharmonic glass harmonics shifted up slightly by hit velocity
        val pitchScale = 0.92 + intensity * 0.28
        val f1 = 2650.0 * pitchScale
        val f2 = 4320.0 * pitchScale
        val f3 = 6480.0 * pitchScale
        val volume = (8500.0 + intensity * 19500.0)

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val fastTransient = exp(-t * 155.0)
            val ringDecay = exp(-t * 68.0)
            val wave = (0.50 * sin(2.0 * PI * f1 * t) * ringDecay) +
                (0.32 * sin(2.0 * PI * f2 * t) * fastTransient) +
                (0.18 * sin(2.0 * PI * f3 * t) * fastTransient)
            buffer[i] = (wave * volume)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeSandWallBump(intensity: Float): ShortArray {
        val durationSec = 0.05
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        val volume = 6000.0 + intensity * 10000.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 75.0)
            val wave = sin(2.0 * PI * 190.0 * t) * env
            buffer[i] = (wave * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeFlickRelease(power: Float): ShortArray {
        val durationSec = 0.055
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 320.0 + power * 240.0 * (1.0 - t / durationSec)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 52.0)
            buffer[i] = (sin(phase) * env * (11000.0 + power * 8000.0))
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeKnockoutDing(): ShortArray {
        val notes = doubleArrayOf(880.0, 1318.51)
        val noteDur = 0.08
        val tail = 0.14
        val total = (SAMPLE_RATE * (notes.size * noteDur + tail)).toInt()
        val buffer = ShortArray(total)
        notes.forEachIndexed { idx, freq ->
            val start = (idx * noteDur * SAMPLE_RATE).toInt()
            val len = ((noteDur + tail) * SAMPLE_RATE).toInt()
            for (j in 0 until len) {
                val p = start + j
                if (p >= total) break
                val t = j.toDouble() / SAMPLE_RATE
                val env = exp(-t * 16.0)
                val v = sin(2.0 * PI * freq * t) * env * 13000.0
                val mix = buffer[p].toInt() + v.toInt()
                buffer[p] = mix.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return buffer
    }

    private fun synthesizeFoulThump(): ShortArray {
        val durationSec = 0.22
        val count = (SAMPLE_RATE * durationSec).toInt()
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 190.0 - 75.0 * (i.toDouble() / count)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-t * 12.0)
            buffer[i] = (sin(phase) * env * 19000.0)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return buffer
    }

    private fun synthesizeWinFanfare(): ShortArray {
        val notes = doubleArrayOf(587.33, 739.99, 880.0, 1174.66)
        val noteDur = 0.12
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
