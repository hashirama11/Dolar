package com.example.dolar.data

import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.DolarApiUnavailableException
import com.example.dolar.domain.dolarapi.DolarApiRate
import com.example.dolar.domain.dolarapi.DolarApiService
import javax.inject.Inject

class DolarApiRepositoryImpl @Inject constructor(
    private val service: DolarApiService
) : DolarApiRepository {

    override suspend fun isAvailable(): Boolean =
        runCatching { service.getEstado().estado == "Disponible" }.getOrDefault(false)

    override suspend fun getDolares(): List<DolarApiRate> =
        try {
            service.getDolares()
        } catch (e: Exception) {
            throw DolarApiUnavailableException().also { it.initCause(e) }
        }

    override suspend fun getEuros(): List<DolarApiRate> =
        try {
            service.getEuros()
        } catch (e: Exception) {
            throw DolarApiUnavailableException().also { it.initCause(e) }
        }
}
