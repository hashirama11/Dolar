package com.example.dolar.domain.dolarapi

import retrofit2.http.GET

interface DolarApiService {

    @GET("v1/estado")
    suspend fun getEstado(): DolarApiStatus

    @GET("v1/dolares")
    suspend fun getDolares(): List<DolarApiRate>

    @GET("v1/euros")
    suspend fun getEuros(): List<DolarApiRate>
}
