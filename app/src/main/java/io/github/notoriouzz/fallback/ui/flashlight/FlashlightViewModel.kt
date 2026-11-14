package io.github.notoriouzz.fallback.ui.flashlight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import io.github.notoriouzz.fallback.tools.Morse
import io.github.notoriouzz.fallback.tools.TorchController

class FlashlightViewModel(private val torch: TorchController) : ViewModel() {

    val hasTorch: Boolean = torch.hasTorch

    private val _torchOn = MutableStateFlow(false)
    val torchOn: StateFlow<Boolean> = _torchOn

    private val _sosRunning = MutableStateFlow(false)
    val sosRunning: StateFlow<Boolean> = _sosRunning

    private val _screenLightOn = MutableStateFlow(false)
    val screenLightOn: StateFlow<Boolean> = _screenLightOn

    private val _screenSosRunning = MutableStateFlow(false)
    val screenSosRunning: StateFlow<Boolean> = _screenSosRunning

    private val _screenSosPhase = MutableStateFlow(false)
    val screenSosPhase: StateFlow<Boolean> = _screenSosPhase

    private var torchSosJob: Job? = null
    private var screenSosJob: Job? = null

    fun toggleTorch() {
        val next = !_torchOn.value
        torch.setTorch(next)
        _torchOn.value = next
    }

    fun startSos() {
        if (_sosRunning.value) return
        _sosRunning.value = true
        torchSosJob = viewModelScope.launch {
            while (isActive) {
                for (event in Morse.sosSequence()) {
                    torch.setTorch(event.on)
                    delay(event.durationMillis)
                }
            }
        }
    }

    fun stopSos() {
        _sosRunning.value = false
        torchSosJob?.cancel()
        torchSosJob = null
        torch.setTorch(false)
    }

    fun toggleScreenLight() {
        _screenLightOn.value = !_screenLightOn.value
    }

    fun startScreenSos() {
        if (_screenSosRunning.value) return
        _screenSosRunning.value = true
        screenSosJob = viewModelScope.launch {
            while (isActive) {
                for (event in Morse.sosSequence()) {
                    _screenSosPhase.value = event.on
                    delay(event.durationMillis)
                }
            }
        }
    }

    fun stopScreenSos() {
        _screenSosRunning.value = false
        screenSosJob?.cancel()
        screenSosJob = null
        _screenSosPhase.value = false
    }

    fun turnOffTorch() {
        torch.turnOff()
    }

    fun stopAll() {
        stopSos()
        stopScreenSos()
        turnOffTorch()
    }

    override fun onCleared() {
        stopAll()
    }
}
