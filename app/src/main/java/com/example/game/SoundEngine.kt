package com.example.game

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
 * Lightweight zero-asset procedural sound synthesizer using AudioTrack.
 * Generates tactile wooden clacks, chimes, ticks, fanfare, and thuds cleanly off the main thread.
 */
class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var enabled: Boolean = true

    fun playRotate() {
        if (!enabled) return
        playTone(freqStart = 520f, freqEnd = 680f, durationMs = 45, volume = 0.14f, wave = WaveType.SINE)
    }

    fun playDrop() {
        if (!enabled) return
        playTone(freqStart = 390f, freqEnd = 190f, durationMs = 85, volume = 0.22f, wave = WaveType.TRIANGLE)
    }

    fun playImpact(speed: Float, isHeavy: Boolean = false, isBouncy: Boolean = false) {
        if (!enabled) return
        val vol = (speed / 10f).coerceIn(0.08f, 0.34f)
        when {
            isBouncy -> playTone(freqStart = 210f, freqEnd = 470f, durationMs = 110, volume = vol, wave = WaveType.SINE)
            isHeavy -> playTone(freqStart = 120f, freqEnd = 65f, durationMs = 135, volume = vol * 1.1f, wave = WaveType.TRIANGLE)
            else -> playWoodClack(volume = vol)
        }
    }

    fun playCombo(combo: Int) {
        if (!enabled) return
        val semitones = (combo - 1).coerceIn(0, 10)
        val base = 440f * Math.pow(2.0, semitones / 12.0).toFloat()
        playTone(freqStart = base, freqEnd = base * 1.25f, durationMs = 130, volume = 0.20f, wave = WaveType.SINE)
    }

    fun playCountdownTick(finalTick: Boolean = false) {
        if (!enabled) return
        val freq = if (finalTick) 960f else 660f
        playTone(freqStart = freq, freqEnd = freq, durationMs = 65, volume = 0.18f, wave = WaveType.SINE)
    }

    fun playWinFanfare() {
        if (!enabled) return
        scope.launch {
            val notes = listOf(523.25f, 659.25f, 783.99f, 1046.5f)
            notes.forEachIndexed { idx, freq ->
                playBuffer(synthesizeTone(freq, freq * 1.01f, if (idx == 3) 260 else 110, 0.24f, WaveType.SINE))
            }
        }
    }

    fun playFail() {
        if (!enabled) return
        scope.launch {
            playBuffer(synthesizeTone(290f, 130f, 220, 0.26f, WaveType.TRIANGLE))
            playBuffer(synthesizeTone(170f, 80f, 280, 0.22f, WaveType.TRIANGLE))
        }
    }

    private fun playWoodClack(volume: Float) {
        scope.launch {
            val samples = (sampleRate * 0.065f).toInt()
            val pcm = ShortArray(samples)
            for (i in 0 until samples) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 58f)
                val body = sin(2.0 * PI * (240.0 - t * 600.0) * t).toFloat()
                val click = (Random.nextFloat() * 2f - 1f) * exp(-t * 140f) * 0.45f
                val v = ((body * 0.7f + click) * env * volume).coerceIn(-1f, 1f)
                pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            playBuffer(pcm)
        }
    }

    private fun playTone(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        wave: WaveType
    ) {
        scope.launch {
            playBuffer(synthesizeTone(freqStart, freqEnd, durationMs, volume, wave))
        }
    }

    private fun synthesizeTone(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        wave: WaveType
    ): ShortArray {
        val samples = (sampleRate * durationMs / 1000f).toInt().coerceAtLeast(1)
        val pcm = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val p = i.toFloat() / samples
            val freq = freqStart + (freqEnd - freqStart) * p
            phase += 2.0 * PI * freq / sampleRate
            val raw = when (wave) {
                WaveType.SINE -> sin(phase).toFloat()
                WaveType.TRIANGLE -> {
                    val norm = ((phase / (2.0 * PI)) % 1.0).toFloat()
                    4f * kotlin.math.abs(norm - 0.5f) - 1f
                }
            }
            val attack = (p / 0.06f).coerceIn(0f, 1f)
            val decay = exp(-p * 3.8f)
            val v = (raw * attack * decay * volume).coerceIn(-1f, 1f)
            pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun playBuffer(pcm: ShortArray) {
        try {
            val byteSize = pcm.size * 2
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
                .setBufferSizeInBytes(byteSize.coerceAtLeast(AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                )))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may fail quietly on restricted devices; never crash gameplay.
        }
    }

    private enum class WaveType {
        SINE,
        TRIANGLE
    }
}
