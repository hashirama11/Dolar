package com.example.dolar.data

import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.domain.UsdtComUnavailableException
import com.example.dolar.domain.usdtcom.UsdtApiService
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import javax.inject.Inject

class UsdtComRepositoryImpl @Inject constructor(
    private val service: UsdtApiService,
    private val store: LocalRatesStore
) : UsdtComRepository {

    override suspend fun getCurrentRates(): UsdtRatesResponse =
        try {
            service.getCurrentRates().also { store.saveP2P(it) }
        } catch (e: Exception) {
            store.readP2P()
                ?: throw UsdtComUnavailableException().also { it.initCause(e) }
        }
}
