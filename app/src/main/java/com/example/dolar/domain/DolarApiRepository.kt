package com.example.dolar.domain

import com.example.dolar.domain.dolarapi.DolarApiRate

interface DolarApiRepository {

    suspend fun isAvailable(): Boolean

    suspend fun getDolares(): List<DolarApiRate>

    suspend fun getEuros(): List<DolarApiRate>
}
