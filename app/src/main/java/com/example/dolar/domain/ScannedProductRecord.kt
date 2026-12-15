package com.example.dolar.domain

import kotlinx.serialization.Serializable

/**
 * Registro persistido de un producto capturado en el escáner.
 *
 * @property originalCurrency código de moneda ("USD", "EUR", "USDT", "VES") tal como lo eligió el usuario.
 * @property convertedAmountBs equivalencia histórica en Bs según la fuente principal aplicada.
 * @property appliedRateValue tasa usada en la conversión (null si la moneda original es Bs).
 * @property photoRelativePath ruta relativa a la foto dentro de filesDir (null si no hay foto).
 */
@Serializable
data class ScannedProductRecord(
    val id: String,
    val title: String,
    val photoRelativePath: String?,
    val originalAmount: Double,
    val originalCurrency: String,
    val convertedAmountBs: Double,
    val appliedRateValue: Double?,
    val appliedRateSource: String,
    val capturedAtEpochMillis: Long,
    val locationLabel: String,
    val latitude: Double?,
    val longitude: Double?
)
