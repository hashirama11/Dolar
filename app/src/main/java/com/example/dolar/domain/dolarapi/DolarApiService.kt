package com.example.dolar.domain.dolarapi

import retrofit2.http.GET

interface DolarApiService {

    @GET("v1/estado")
    suspend fun getEstado(): DolarApiStatus

    @GET("v1/dolares/oficial")
    suspend fun getDolarOficial(): DolarApiRate

    @GET("v1/dolares/paralelo")
    suspend fun getDolarParalelo(): DolarApiRate

    @GET("v1/euros/oficial")
    suspend fun getEuroOficial(): DolarApiRate

    @GET("v1/euros/paralelo")
    suspend fun getEuroParalelo(): DolarApiRate
}
