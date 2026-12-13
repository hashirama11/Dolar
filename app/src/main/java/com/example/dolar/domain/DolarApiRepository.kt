package com.example.dolar.domain

import com.example.dolar.domain.dolarapi.DolarApiRate

interface DolarApiRepository {

    suspend fun isAvailable(): Boolean

    /** [force] = true ignora el cache diario y consulta fresco (usado al iniciar/volver a primer plano). */
    suspend fun getDolarOficial(force: Boolean = false): DolarApiRate

    suspend fun getDolarParalelo(): DolarApiRate

    suspend fun getEuroOficial(force: Boolean = false): DolarApiRate

    suspend fun getEuroParalelo(): DolarApiRate
}
