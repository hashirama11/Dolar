package com.example.dolar.domain

/** Resultado de resolución de ubicación (etiqueta legible + coordenadas). */
data class LocationResult(
    val label: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Resuelve la ubicación actual con timeout corto y sin bloquear el flujo de guardado.
 * Devuelve null si no hay permiso, no hay señal o expiró el tiempo.
 */
interface LocationResolver {
    suspend fun resolve(): LocationResult?
}
