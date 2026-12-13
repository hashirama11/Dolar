package com.example.dolar.domain

import retrofit2.http.GET

interface UsdtApiService {
    @GET("api/v1/rates/current")
    suspend fun getCurrentRates(): UsdtRatesResponse
}