package com.justagoodpizza.lumaclock.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.justagoodpizza.lumaclock.model.Coordinate

/**
 * Thin wrapper around the platform LocationManager that reports one location at a time
 * via closures. Mirrors the iOS LocationProvider; uses no Google Play services so the
 * sideloaded APK works on any device.
 */
class LocationProvider(private val context: Context) {
    var onLocation: ((Coordinate) -> Unit)? = null
    var onFailure: ((String) -> Unit)? = null

    private val manager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private var updatesRequested = false

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @Suppress("MissingPermission")
    fun requestLocation() {
        val locationManager = manager
        if (locationManager == null) {
            onFailure?.invoke("Location isn't available right now. Choose a city instead.")
            return
        }
        if (!hasPermission()) {
            onFailure?.invoke("Location access is off. Choose a city to see its weather.")
            return
        }
        if (updatesRequested) return

        val started = try {
            listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            ).firstOrNull { locationManager.isProviderEnabled(it) }?.let { provider ->
                locationManager.requestLocationUpdates(
                    provider, 0L, 0F, listener, Looper.getMainLooper()
                )
                true
            } ?: false
        } catch (error: SecurityException) {
            onFailure?.invoke("Location access is off. Choose a city to see its weather.")
            return
        }

        if (!started) {
            onFailure?.invoke("Location isn't available right now. Choose a city instead.")
        } else {
            updatesRequested = true
        }
    }

    fun stop() {
        if (!updatesRequested) return
        updatesRequested = false
        try {
            manager?.removeUpdates(listener)
        } catch (_: SecurityException) {
            // Already gone; nothing to clean up.
        }
    }

    private val listener = LocationListener { location ->
        stop()
        onLocation?.invoke(Coordinate(location.latitude, location.longitude))
    }
}