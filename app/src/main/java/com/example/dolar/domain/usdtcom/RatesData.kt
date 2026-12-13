package com.example.dolar.domain.usdtcom

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RatesData(
    val binance: ExchangeRate,
    val bybit: ExchangeRate,
    val bcv: BcvRate,
    val best: BestRate,
    @SerialName("brecha_pct") val brechaPct: Double,
    @SerialName("captured_at") val capturedAt: String
)
