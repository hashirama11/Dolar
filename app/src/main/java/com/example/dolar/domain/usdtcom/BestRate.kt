package com.example.dolar.domain.usdtcom

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BestRate(
    val source: String,
    @SerialName("buy_rate") val buyRate: Double
)
