package com.example.audio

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

class LudoSoundEffects {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun playDiceRoll(enabled: Boolean) {
    if (!enabled) return
    playTone(frequencyHz = 420.0, durationMs = 45, amplitude = 0.25)
  }

  fun playPawnStep(enabled: Boolean) {
    if (!enabled) return
    playTone(frequencyHz = 620.0, durationMs = 38, amplitude = 0.22)
  }

  fun playCapture(enabled: Boolean) {
    if (!enabled) return
    scope.launch {
      playToneSync(frequencyHz = 540.0, durationMs = 70, amplitude = 0.32)
      playToneSync(frequencyHz = 360.0, durationMs = 110, amplitude = 0.34)
    }
  }

  fun playHomeReach(enabled: Boolean) {
    if (!enabled) return
    scope.launch {
      playToneSync(frequencyHz = 523.25, durationMs = 75, amplitude = 0.30)
      playToneSync(frequencyHz = 659.25, durationMs = 75, amplitude = 0.30)
      playToneSync(frequencyHz = 783.99, durationMs = 120, amplitude = 0.32)
    }
  }

  fun playVictory(enabled: Boolean) {
    if (!enabled) return
    scope.launch {
      listOf(523.25, 659.25, 783.99, 1046.50).forEachIndexed { idx, freq ->
        playToneSync(
          frequencyHz = freq,
          durationMs = if (idx == 3) 220 else 90,
          amplitude = 0.32,
        )
      }
    }
  }

  private fun playTone(frequencyHz: Double, durationMs: Int, amplitude: Double) {
    scope.launch { playToneSync(frequencyHz, durationMs, amplitude) }
  }

  private fun playToneSync(frequencyHz: Double, durationMs: Int, amplitude: Double) {
    runCatching {
      val sampleRate = 22050
      val count = (sampleRate * durationMs) / 1000
      val samples = ShortArray(count)
      for (i in 0 until count) {
        val t = i.toDouble() / sampleRate
        val envelope = exp(-6.0 * i / count)
        val wave = sin(2.0 * PI * frequencyHz * t) * envelope * amplitude
        samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(
          Short.MIN_VALUE.toInt(),
          Short.MAX_VALUE.toInt(),
        ).toShort()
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
        .setBufferSizeInBytes(samples.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(samples, 0, samples.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 20L)
      track.release()
    }
  }
}
