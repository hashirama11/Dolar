package com.example.dolar.data

import com.example.dolar.domain.RateRepository
import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import javax.inject.Inject

class RateRepositoryImpl @Inject constructor(
    private val usdtComRepository: UsdtComRepository
) : RateRepository {

    override suspend fun getCurrentRates(): UsdtRatesResponse =
        usdtComRepository.getCurrentRates()

    // TODO(fase coordinador): combinar oficial (diario) + paralelo (5 min) + P2P (60 s)
    //  y calcular la brecha local (BrechaCalculator) contra la tasa oficial.
}
