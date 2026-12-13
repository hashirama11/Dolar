package com.example.dolar.data

import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.domain.UsdtComUnavailableException
import com.example.dolar.domain.usdtcom.UsdtApiService
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import javax.inject.Inject

class UsdtComRepositoryImpl @Inject constructor(
    private val service: UsdtApiService
) : UsdtComRepository {

    override suspend fun getCurrentRates(): UsdtRatesResponse =
        try {
            service.getCurrentRates()
        } catch (e: Exception) {
            throw UsdtComUnavailableException().also { it.initCause(e) }
        }
}
