package com.example.dolar.domain.usdtcom

import kotlinx.serialization.Serializable

@Serializable
data class UsdtRatesResponse(
    val success: Boolean,
    val data: RatesData,
    val meta: MetaData
)
