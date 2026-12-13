package com.example.dolar.domain.dolarapi

import kotlinx.serialization.Serializable

@Serializable
data class DolarApiRate(
    val nombre: String,
    val promedio: Double,
    val fechaActualizacion: String
)
