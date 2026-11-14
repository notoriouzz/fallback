package io.github.notoriouzz.fallback.ui.metronome

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import io.github.notoriouzz.fallback.tools.Metronome

class MetronomeViewModel(private val context: Context) : ViewModel() {

    private val _bpm = MutableStateFlow(Metronome.DEFAULT_BPM)
    val bpm: StateFlow<Int> = _bpm

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    /** Current compression count, 1..30, 0 when stopped. */
    private val _beat = MutableStateFlow(0)
    val beat: StateFlow<Int> = _beat

    private val _vibrationEnabled = MutableStateFlow(false)
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled

    private val _breathPromptEnabled = MutableStateFlow(false)
    val breathPromptEnabled: StateFlow<Boolean> = _breathPromptEnabled

    private var job: Job? = null
    private var toneGenerator: ToneGenerator? = null
    private val vibrator: Vibrator? = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    fun setBpm(value: Int) {
        _bpm.value = Metronome.clamp(value)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        _vibrationEnabled.value = enabled
    }

    fun setBreathPromptEnabled(enabled: Boolean) {
        _breathPromptEnabled.value = enabled
    }

    fun toggle() {
        if (_running.value) stop() else start()
    }

    fun start() {
        if (_running.value) return
        _running.value = true
        _beat.value = 1
        toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }.getOrNull()
        job = viewModelScope.launch {
            var count = 1
            while (isActive) {
                emitBeat(count)
                count = if (count >= 30) 1 else count + 1
                delay(Metronome.beatIntervalMillis(_bpm.value))
            }
        }
    }

    fun stop() {
        _running.value = false
        _beat.value = 0
        job?.cancel()
        job = null
        toneGenerator?.release()
        toneGenerator = null
    }

    private fun emitBeat(count: Int) {
        _beat.value = count
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40) }
        if (_vibrationEnabled.value) {
            vibrator?.let {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(40)
                    }
                }
            }
        }
    }

    override fun onCleared() {
        stop()
    }
}
