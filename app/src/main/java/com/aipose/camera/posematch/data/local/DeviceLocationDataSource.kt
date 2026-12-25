package com.aipose.camera.posematch.data.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.aipose.camera.posematch.domain.models.CaptureLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

class DeviceLocationDataSource(private val context: Context) {

    suspend fun resolvePlace(): CaptureLocation = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) return@withContext EMPTY_LOCATION
        runCatching {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location = manager.lastKnownLocation()
                ?: manager.currentNetworkLocation()
                ?: return@runCatching EMPTY_LOCATION
            CaptureLocation(
                name = reverseGeocode(location.latitude, location.longitude),
                latitude = location.latitude,
                longitude = location.longitude
            )
        }.getOrDefault(EMPTY_LOCATION)
    }

    private fun LocationManager.lastKnownLocation(): Location? = PROVIDERS.mapNotNull { provider ->
        runCatching { getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time }

    private suspend fun LocationManager.currentNetworkLocation(): Location? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return null
        return withTimeoutOrNull(CURRENT_LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val cancellationSignal = CancellationSignal()
                continuation.invokeOnCancellation { cancellationSignal.cancel() }
                LocationManagerCompat.getCurrentLocation(
                    this@currentNetworkLocation,
                    LocationManager.NETWORK_PROVIDER,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { location -> if (continuation.isActive) continuation.resume(location) }
            }
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun reverseGeocode(latitude: Double, longitude: Double): String? = runCatching {
        @Suppress("DEPRECATION")
        val address = Geocoder(context, Locale.getDefault())
            .getFromLocation(latitude, longitude, 1)
            ?.firstOrNull()
        address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: address?.subLocality
            ?: address?.featureName
    }.getOrNull()

    private companion object {
        val EMPTY_LOCATION = CaptureLocation(null, null, null)
        const val CURRENT_LOCATION_TIMEOUT_MS = 3_000L
        val PROVIDERS = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
    }
}
