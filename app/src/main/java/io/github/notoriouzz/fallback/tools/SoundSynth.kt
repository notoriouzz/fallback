package io.github.notoriouzz.fallback.tools

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/** Generates loud tones in code (no audio files, no permission) for the SOS sound tool. */
object SoundSynth {
    const val SAMPLE_RATE = 44_100
    const val SOS_HZ = 2_800.0

    /** A sine tone of [millis] length; silence when [hz] is 0. */
    fun tone(hz: Double, millis: Long): ShortArray {
        val n = (SAMPLE_RATE * millis / 1000).toInt()
        if (hz == 0.0) return ShortArray(n)
        return ShortArray(n) { i -> (sin(2 * PI * hz * i / SAMPLE_RATE) * Short.MAX_VALUE * 0.9).toInt().toShort() }
    }

    /** One siren sweep up and down between [lowHz] and [highHz] over [millis]. Phase-continuous. */
    fun sirenSweep(lowHz: Double = 600.0, highHz: Double = 1_400.0, millis: Long = 2_000): ShortArray {
        val n = (SAMPLE_RATE * millis / 1000).toInt()
        var phase = 0.0
        return ShortArray(n) { i ->
            val t = i.toDouble() / n
            val hz = lowHz + (highHz - lowHz) * (if (t < 0.5) t * 2 else (1 - t) * 2)
            phase += 2 * PI * hz / SAMPLE_RATE
            (sin(phase) * Short.MAX_VALUE * 0.9).toInt().toShort()
        }
    }

    /** One full SOS (··· --- ···) as audio, using the same timing as the torch SOS. */
    fun sos(): ShortArray =
        Morse.sosSequence().map { tone(if (it.on) SOS_HZ else 0.0, it.durationMillis) }
            .fold(ShortArray(0)) { acc, part -> acc + part }

    fun newTrack(): AudioTrack = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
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
        .setTransferMode(AudioTrack.MODE_STREAM)
        .setBufferSizeInBytes(AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT) * 4)
        .build()
}
