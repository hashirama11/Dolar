package com.example.dolar.domain.usdtcom

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatesData(
    val binance: ExchangeRate,
    val bybit: ExchangeRate,
    val bcv: BcvRate,
    @SerialName("captured_at") val capturedAt: String
)
