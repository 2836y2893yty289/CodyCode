package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.RevealSoundKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight PCM synthesizer matching Cody Quest's WebAudio cues.
 * Generates short sine/triangle tones without requiring audio files.
 */
object SoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var enabled: Boolean = true

    private data class ToneSpec(
        val freq: Double,
        val startSec: Double,
        val durationSec: Double,
        val triangle: Boolean = true,
        val gain: Double = 0.22
    )

    fun playTap() = play(listOf(ToneSpec(660.0, 0.0, 0.09, triangle = false, gain = 0.14)))

    fun playCorrect() = play(
        listOf(
            ToneSpec(523.25, 0.0, 0.16),
            ToneSpec(659.25, 0.09, 0.16),
            ToneSpec(783.99, 0.18, 0.24)
        )
    )

    fun playWrong() = play(
        listOf(
            ToneSpec(233.08, 0.0, 0.18, triangle = false, gain = 0.16),
            ToneSpec(185.0, 0.12, 0.24, triangle = false, gain = 0.14)
        )
    )

    fun playLevelUp() = play(
        listOf(523.25, 659.25, 783.99, 1046.5).mapIndexed { i, f ->
            ToneSpec(f, i * 0.1, 0.36, triangle = false, gain = 0.2)
        }
    )

    fun playReveal(kind: RevealSoundKind) {
        val freqs = when (kind) {
            RevealSoundKind.SOFT -> listOf(392.0, 523.25)
            RevealSoundKind.BRIGHT -> listOf(523.25, 659.25, 783.99)
            RevealSoundKind.EPIC -> listOf(523.25, 622.25, 783.99, 1046.5)
            RevealSoundKind.LEGENDARY -> listOf(523.25, 659.25, 783.99, 1046.5, 1318.5)
            RevealSoundKind.MYTHIC -> listOf(261.63, 392.0, 523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98)
        }
        play(
            freqs.mapIndexed { i, f ->
                ToneSpec(f, i * 0.11, 0.45, triangle = i <= 2, gain = 0.2)
            }
        )
    }

    private fun play(tones: List<ToneSpec>) {
        if (!enabled || tones.isEmpty()) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSec = tones.maxOf { it.startSec + it.durationSec } + 0.05
                val numSamples = (totalSec * sampleRate).toInt().coerceAtLeast(1)
                val mix = DoubleArray(numSamples)

                for (tone in tones) {
                    val startSample = (tone.startSec * sampleRate).toInt()
                    val lenSamples = (tone.durationSec * sampleRate).toInt().coerceAtLeast(1)
                    val attack = (0.02 * sampleRate).toInt().coerceAtLeast(1)
                    for (i in 0 until lenSamples) {
                        val idx = startSample + i
                        if (idx >= numSamples) break
                        val t = i.toDouble() / sampleRate
                        val phase = t * tone.freq
                        val wave = if (tone.triangle) {
                            val frac = phase - kotlin.math.floor(phase)
                            1.0 - 4.0 * kotlin.math.abs(frac - 0.5)
                        } else {
                            sin(2.0 * PI * phase)
                        }
                        val env = if (i < attack) {
                            i.toDouble() / attack
                        } else {
                            exp(-4.5 * (i - attack).toDouble() / (lenSamples - attack).coerceAtLeast(1))
                        }
                        mix[idx] += wave * tone.gain * env
                    }
                }

                val pcm = ShortArray(numSamples) { i ->
                    (mix[i].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                }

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
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay((totalSec * 1000).toLong() + 100L)
                track.stop()
                track.release()
            }
        }
    }
}
