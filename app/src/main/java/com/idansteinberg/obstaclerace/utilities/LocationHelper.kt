package com.idansteinberg.obstaclerace.utilities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

object LocationHelper {

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    /**
     * Gives the last known location right away (if there is one),
     * then asks the system for a fresh location and gives it too when it arrives.
     */
    @SuppressLint("MissingPermission") // checked in hasPermission()
    fun requestLocation(context: Context, onLocation: (Location) -> Unit) {
        if (!hasPermission(context))
            return

        val locationManager = context.getSystemService(LocationManager::class.java) ?: return

        locationManager
            .getProviders(true)
            .mapNotNull { provider -> locationManager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
            ?.let(onLocation)

        val provider = when {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return
        }

        LocationManagerCompat.getCurrentLocation(
            locationManager,
            provider,
            null as CancellationSignal?,
            ContextCompat.getMainExecutor(context)
        ) { location ->
            if (location != null)
                onLocation(location)
        }
    }
}
