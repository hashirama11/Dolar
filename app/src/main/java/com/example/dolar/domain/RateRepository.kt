package com.example.dolar.domain

interface RateRepository {

    suspend fun getCurrentRates(): UsdtRatesResponse

}