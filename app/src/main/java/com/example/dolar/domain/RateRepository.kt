package com.example.dolar.domain

import com.example.dolar.domain.usdtcom.UsdtRatesResponse

interface RateRepository {

    suspend fun getCurrentRates(): UsdtRatesResponse

}