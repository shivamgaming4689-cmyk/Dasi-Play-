package com.example.games.baghbakri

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

/**
 * Zero-asset procedural sound synthesizer using Android AudioTrack (16-bit PCM).
 * Produces wooden tap on move, dramatic capture thud, and festive win chime.
 */
class BaghBakriSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playMoveTap() {
        scope.launch {
            val samples = synthesizeWoodenTap(sampleRate = SAMPLE_RATE)
            playPcm(samples)
        }
    }

    fun playCaptureSound() {
        scope.launch {
            val samples = synthesizeCapture(sampleRate = SAMPLE_RATE)
            playPcm(samples)
        }
    }

    fun playWinChime() {
        scope.launch {
            val samples = synthesizeWinChime(sampleRate = SAMPLE_RATE)
            playPcm(samples)
        }
    }

    private fun synthesizeWoodenTap(sampleRate: Int): ShortArray {
        val durationSec = 0.075
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 58.0)
            // Warm wooden percussion harmonic blend (340Hz fundamental + 680Hz knock overtone)
            val wave = 0.72 * sin(2.0 * PI * 340.0 * t) +
                0.28 * sin(2.0 * PI * 710.0 * t)
            buffer[i] = (wave * envelope * 22000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCapture(sampleRate: Int): ShortArray {
        val durationSec = 0.21
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val freq = 280.0 - 150.0 * progress
            phase += 2.0 * PI * freq / sampleRate
            val envelope = exp(-t * 14.0)
            val wave = 0.75 * sin(phase) + 0.25 * sin(phase * 1.98)
            buffer[i] = (wave * envelope * 25000.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeWinChime(sampleRate: Int): ShortArray {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5, E5, G5, C6
        val noteDuration = 0.13
        val tailDuration = 0.22
        val totalSamples = (sampleRate * (notes.size * noteDuration + tailDuration)).toInt()
        val buffer = ShortArray(totalSamples)

        notes.forEachIndexed { idx, freq ->
            val startSample = (idx * noteDuration * sampleRate).toInt()
            val lenSamples = ((noteDuration + tailDuration) * sampleRate).toInt()
            for (j in 0 until lenSamples) {
                val pos = startSample + j
                if (pos >= totalSamples) break
                val t = j.toDouble() / sampleRate
                val env = exp(-t * 8.5)
                val tone = (0.7 * sin(2.0 * PI * freq * t) + 0.3 * sin(2.0 * PI * freq * 2.0 * t)) * env * 14000.0
                val mixed = buffer[pos].toInt() + tone.toInt()
                buffer[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            val sleepMs = (samples.size * 1000L / SAMPLE_RATE) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
