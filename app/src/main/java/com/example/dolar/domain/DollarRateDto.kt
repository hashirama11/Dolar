package com.example.dolar.domain

import kotlinx.serialization.Serializable

@Serializable
data class DollarRateDto(
    val moneda: String,
    val fuente: String,
    val nombre: String,
    val compra: Double?,
    val venta: Double?,
    val promedio: Double,
    val fechaActualizacion: String
)
