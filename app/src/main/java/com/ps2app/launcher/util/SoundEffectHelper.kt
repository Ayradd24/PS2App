package com.ps2app.launcher.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Penghasil efek suara navigasi konsol (SFX) ringan berbasis AudioTrack PCM,
 * tanpa ketergantungan aset eksternal dan tetap menghormati toggle SFX di Settings.
 */
class SoundEffectHelper {

    @Volatile
    var isEnabled: Boolean = true

    private val moveSamples by lazy {
        synthesizeTone(freqHz = 960.0, durationMs = 22, amplitude = 0.14)
    }
    private val confirmSamples by lazy {
        synthesizeDualTone(freq1Hz = 880.0, freq2Hz = 1320.0, durationMs = 58, amplitude = 0.16)
    }
    private val backSamples by lazy {
        synthesizeTone(freqHz = 520.0, durationMs = 36, amplitude = 0.14)
    }

    fun playMove() {
        if (!isEnabled) return
        playSamples(moveSamples)
    }

    fun playConfirm() {
        if (!isEnabled) return
        playSamples(confirmSamples)
    }

    fun playBack() {
        if (!isEnabled) return
        playSamples(backSamples)
    }

    private fun playSamples(samples: ShortArray) {
        Thread {
            runCatching {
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((samples.size * 1000L / SAMPLE_RATE) + 25L)
                track.stop()
                track.release()
            }
        }.start()
    }

    private fun synthesizeTone(freqHz: Double, durationMs: Int, amplitude: Double): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        return ShortArray(totalSamples) { idx ->
            val t = idx.toDouble() / SAMPLE_RATE
            val progress = idx.toDouble() / totalSamples
            val envelope = exp(-progress * 5.0)
            val sample = sin(2.0 * PI * freqHz * t) * envelope * amplitude
            (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthesizeDualTone(
        freq1Hz: Double,
        freq2Hz: Double,
        durationMs: Int,
        amplitude: Double
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val half = totalSamples / 2
        return ShortArray(totalSamples) { idx ->
            val t = idx.toDouble() / SAMPLE_RATE
            val freq = if (idx < half) freq1Hz else freq2Hz
            val localProg = if (idx < half) idx.toDouble() / half else (idx - half).toDouble() / half
            val envelope = exp(-localProg * 4.2)
            val sample = sin(2.0 * PI * freq * t) * envelope * amplitude
            (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    companion object {
        private const val SAMPLE_RATE = 44_100
    }
}
