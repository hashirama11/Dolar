package com.example.dolar.domain

import com.example.dolar.domain.usdtcom.UsdtRatesResponse

interface UsdtComRepository {

    suspend fun getCurrentRates(): UsdtRatesResponse
}
