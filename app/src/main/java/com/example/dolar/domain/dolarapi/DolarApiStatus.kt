package com.example.dolar.domain.dolarapi

import kotlinx.serialization.Serializable

@Serializable
data class DolarApiStatus(
    val estado: String,
    val aleatorio: Int
)
