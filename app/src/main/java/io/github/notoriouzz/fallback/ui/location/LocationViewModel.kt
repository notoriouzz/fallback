package io.github.notoriouzz.fallback.ui.location

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import io.github.notoriouzz.fallback.tools.LocationState
import io.github.notoriouzz.fallback.tools.LocationTracker

class LocationViewModel(private val tracker: LocationTracker) : ViewModel() {

    val state: StateFlow<LocationState> = tracker.state

    fun setPermission(granted: Boolean) = tracker.setPermission(granted)
    fun start() = tracker.start()
    fun stop() = tracker.stop()
    fun refresh() = tracker.refresh()

    override fun onCleared() {
        tracker.stop()
    }
}
