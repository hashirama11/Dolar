package com.example.dolar.data

import com.example.dolar.domain.RateRepository
import com.example.dolar.domain.UsdtApiService
import com.example.dolar.domain.UsdtRatesResponse
import javax.inject.Inject

class RateRepositoryImpl @Inject constructor(
    private val apiService: UsdtApiService
) : RateRepository {

    override suspend fun getCurrentRates(): UsdtRatesResponse {
        return apiService.getCurrentRates()
    }
}