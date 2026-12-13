package com.example.dolar.domain.usdtcom

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExchangeRate(
    @SerialName("buy_rate") val buyRate: Double,
    @SerialName("sell_rate") val sellRate: Double,
    val spread: Double
)
