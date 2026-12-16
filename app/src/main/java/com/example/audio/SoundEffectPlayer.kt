package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundEffectPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(523.25 to 90, 659.25 to 120, 783.99 to 160), volume = 0.25)
        }
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(311.13 to 130, 246.94 to 200), volume = 0.22)
        }
    }

    fun playCelebration(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playNotes(
                listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.50 to 260),
                volume = 0.28
            )
        }
    }

    private fun playNotes(notes: List<Pair<Double, Int>>, volume: Double) {
        runCatching {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (it.second * sampleRate) / 1000 }
            val buffer = ShortArray(totalSamples)
            var offset = 0

            for ((freq, durationMs) in notes) {
                val count = (durationMs * sampleRate) / 1000
                val fadeSamples = (count * 0.15).toInt().coerceAtLeast(1)
                for (i in 0 until count) {
                    val envelope = when {
                        i < fadeSamples -> i.toDouble() / fadeSamples
                        i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
                        else -> 1.0
                    }
                    val angle = 2.0 * PI * i * freq / sampleRate
                    val sample = (sin(angle) * envelope * volume * Short.MAX_VALUE).toInt()
                    buffer[offset + i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }

            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBufferSize, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            val totalDurationMs = notes.sumOf { it.second }.toLong() + 80L
            Thread.sleep(totalDurationMs)
            audioTrack.stop()
            audioTrack.release()
        }
    }
}
