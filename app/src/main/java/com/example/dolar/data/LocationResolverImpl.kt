package com.example.dolar.data

import android.content.Context
import android.location.Geocoder
import com.example.dolar.domain.LocationResolver
import com.example.dolar.domain.LocationResult
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resuelve la última ubicación conocida con timeout corto (~3 s) y una etiqueta legible vía
 * Geocoder. Devuelve null si no hay permiso, no hay señal o expiró el tiempo.
 */
@Singleton
class LocationResolverImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationResolver {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    override suspend fun resolve(): LocationResult? {
        val location = withTimeoutOrNull(3_000L) {
            try {
                fusedClient.lastLocation.await()
            } catch (_: SecurityException) {
                null
            } catch (_: Exception) {
                null
            }
        } ?: return null

        val label = withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.getDefault())
                    .getFromLocation(location.latitude, location.longitude, 1)
                val addr = addresses?.firstOrNull()
                val zona = addr?.subLocality ?: addr?.locality ?: addr?.subAdminArea
                val ciudad = addr?.adminArea ?: addr?.countryName
                listOfNotNull(zona, ciudad).joinToString(", ").ifBlank { "Ubicación no disponible" }
            } catch (_: Exception) {
                "Ubicación no disponible"
            }
        }

        return LocationResult(label, location.latitude, location.longitude)
    }
}
