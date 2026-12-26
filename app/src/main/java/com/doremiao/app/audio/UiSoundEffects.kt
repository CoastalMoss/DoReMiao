package com.doremiao.app.audio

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
 * Lightweight programmatic UI sound effects (correct chime, gentle wrong nudge, celebration fanfare).
 * Runs off the main thread with zero external assets.
 */
class UiSoundEffects {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playCorrect() {
        scope.launch {
            playSequence(
                listOf(
                    ToneNote(659.25, 85, 0.22), // E5
                    ToneNote(880.00, 145, 0.25) // A5
                )
            )
        }
    }

    fun playWrong() {
        scope.launch {
            playSequence(
                listOf(
                    ToneNote(260.0, 110, 0.20),
                    ToneNote(215.0, 160, 0.18)
                )
            )
        }
    }

    fun playVictory() {
        scope.launch {
            playSequence(
                listOf(
                    ToneNote(523.25, 95, 0.22), // C5
                    ToneNote(659.25, 95, 0.22), // E5
                    ToneNote(783.99, 95, 0.24), // G5
                    ToneNote(1046.50, 260, 0.28) // C6
                )
            )
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val amplitude: Double
    )

    private fun playSequence(notes: List<ToneNote>) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        if (totalSamples <= 0) return

        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (i.toDouble() / 160.0).coerceAtMost(1.0)
                val decay = exp(-t * 8.5)
                val wave = 0.78 * sin(2.0 * PI * note.freqHz * t) +
                    0.22 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                val sample = (wave * note.amplitude * attack * decay * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[offset + i] = sample.toShort()
            }
            offset += count
        }

        runCatching {
            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(notes.sumOf { it.durationMs }.toLong() + 80L)
            track.stop()
            track.release()
        }
    }
}
