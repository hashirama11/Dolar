package com.example.dolar.domain

import com.example.dolar.domain.dolarapi.DolarApiRate

interface DolarApiRepository {

    suspend fun isAvailable(): Boolean

    suspend fun getDolarOficial(): DolarApiRate

    suspend fun getDolarParalelo(): DolarApiRate

    suspend fun getEuroOficial(): DolarApiRate

    suspend fun getEuroParalelo(): DolarApiRate
}
