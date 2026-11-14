package io.github.notoriouzz.fallback.tools

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LocationState(
    val hasPermission: Boolean = false,
    val gpsEnabled: Boolean = false,
    val location: Location? = null,
    val lastKnown: Location? = null,
    val lastFixElapsedMs: Long? = null
)

/**
 * GPS-only location via LocationManager (no Fused Location Provider, no Play
 * Services). Works without mobile data. Stop [stop] when the screen closes.
 */
@SuppressLint("MissingPermission")
class LocationTracker(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _state = MutableStateFlow(LocationState())
    val state: StateFlow<LocationState> = _state

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            _state.value = _state.value.copy(
                location = location,
                lastFixElapsedMs = SystemClock.elapsedRealtime()
            )
        }

        @Deprecated("Deprecated in the Android SDK")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

        override fun onProviderEnabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) refresh()
        }

        override fun onProviderDisabled(provider: String) {
            if (provider == LocationManager.GPS_PROVIDER) refresh()
        }
    }

    fun setPermission(hasPermission: Boolean) {
        _state.value = _state.value.copy(hasPermission = hasPermission)
    }

    fun isGpsEnabled(): Boolean =
        runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)

    fun refresh() {
        val lastKnown = runCatching {
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        }.getOrNull() ?: runCatching {
            locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        }.getOrNull()
        _state.value = _state.value.copy(gpsEnabled = isGpsEnabled(), lastKnown = lastKnown)
    }

    @Suppress("DEPRECATION")
    fun start() {
        refresh()
        if (isGpsEnabled()) {
            runCatching {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1_000L,
                    1f,
                    listener
                )
            }
        }
    }

    fun stop() {
        runCatching { locationManager.removeUpdates(listener) }
    }
}
