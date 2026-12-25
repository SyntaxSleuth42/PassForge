package com.passforge.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val sampleRate = 22050

    var soundEnabled: Boolean = true
    var hapticsEnabled: Boolean = true

    fun playRulePass() {
        if (soundEnabled) playToneSequence(listOf(523.25 to 60, 659.25 to 90), volume = 0.22f)
        if (hapticsEnabled) vibrate(18)
    }

    fun playRuleFail() {
        if (soundEnabled) playToneSequence(listOf(220.0 to 70, 174.61 to 90), volume = 0.16f)
        if (hapticsEnabled) vibrate(12)
    }

    fun playUnlock() {
        if (soundEnabled) playToneSequence(listOf(440.0 to 50, 587.33 to 60, 783.99 to 110), volume = 0.24f)
        if (hapticsEnabled) vibrate(28)
    }

    fun playHint() {
        if (soundEnabled) playToneSequence(listOf(698.46 to 60), volume = 0.15f)
        if (hapticsEnabled) vibrate(10)
    }

    fun playTap() {
        if (soundEnabled) playToneSequence(listOf(880.0 to 30), volume = 0.08f)
        if (hapticsEnabled) vibrate(8)
    }

    fun playWin() {
        if (soundEnabled) {
            playToneSequence(
                listOf(
                    523.25 to 90,
                    659.25 to 90,
                    783.99 to 90,
                    1046.5 to 260
                ),
                volume = 0.28f
            )
        }
        if (hapticsEnabled) vibratePattern(longArrayOf(0, 40, 50, 60, 50, 120))
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>, volume: Float) {
        thread(isDaemon = true) {
            try {
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0

                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / (sampleRate * 0.006)).coerceAtMost(1.0)
                        val decay = exp(-5.0 * i / count.coerceAtLeast(1))
                        val wave = sin(2.0 * PI * freq * t)
                        val sample = (wave * attack * decay * volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val bufferSize = pcm.size * 2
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong()
                Thread.sleep(totalMs + 40L)
                track.release()
            } catch (_: Exception) {
                // Safely ignore audio device interruptions.
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        val v = getVibrator() ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                v.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore missing permission or OEM quirks.
        }
    }

    @Suppress("DEPRECATION")
    private fun vibratePattern(pattern: LongArray) {
        val v = getVibrator() ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                v.vibrate(pattern, -1)
            }
        } catch (_: Exception) {
            // Ignore missing permission or OEM quirks.
        }
    }
}
