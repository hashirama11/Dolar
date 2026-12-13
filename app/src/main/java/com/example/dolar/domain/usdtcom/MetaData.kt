package com.example.dolar.domain.usdtcom

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MetaData(
    val source: String,
    val attribution: String,
    val license: String,
    @SerialName("cache_seconds") val cacheSeconds: Int
)
