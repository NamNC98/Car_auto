package com.drivenova.auto.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class GpsSpeedTracker(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val _speedKmh = MutableStateFlow(0)
    val speedKmh: StateFlow<Int> = _speedKmh.asStateFlow()

    private val _isGpsActive = MutableStateFlow(false)
    val isGpsActive: StateFlow<Boolean> = _isGpsActive.asStateFlow()

    private val listener = LocationListener { location: Location ->
        val kmh = (location.speed * 3.6f).roundToInt().coerceAtLeast(0)
        _speedKmh.value = kmh
    }

    @SuppressLint("MissingPermission")
    fun start() {
        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000L,
                    1f,
                    listener
                )
                _isGpsActive.value = true
            }
        }
    }

    fun stop() {
        runCatching {
            locationManager.removeUpdates(listener)
        }
        _isGpsActive.value = false
    }
}
