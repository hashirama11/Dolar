package com.example.dolar.domain

import kotlinx.serialization.Serializable

/**
 * Registro persistido de un producto capturado en el escáner.
 *
 * @property originalCurrency código de moneda ("USD", "EUR", "USDT", "VES") tal como lo eligió el usuario.
 * @property convertedAmountUsd equivalencia en USD congelada al momento de guardar (tasa de ese día).
 * @property appliedRateValue tasa usada para la conversión a USD (null si la moneda es USD/USDT, que son 1:1).
 * @property photoRelativePath ruta relativa a la foto dentro de filesDir (null si no hay foto).
 */
@Serializable
data class ScannedProductRecord(
    val id: String,
    val title: String,
    val photoRelativePath: String?,
    val originalAmount: Double,
    val originalCurrency: String,
    val convertedAmountUsd: Double = 0.0,
    val appliedRateValue: Double?,
    val appliedRateSource: String,
    val capturedAtEpochMillis: Long,
    val locationLabel: String,
    val latitude: Double?,
    val longitude: Double?
)
