package com.example.dolar.data

import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.DolarApiUnavailableException
import com.example.dolar.domain.dolarapi.DolarApiRate
import com.example.dolar.domain.dolarapi.DolarApiService
import javax.inject.Inject

class DolarApiRepositoryImpl @Inject constructor(
    private val service: DolarApiService,
    private val store: LocalRatesStore
) : DolarApiRepository {

    override suspend fun isAvailable(): Boolean =
        runCatching { service.getEstado().estado == "Disponible" }.getOrDefault(false)

    // Oficial: se consulta una vez al día; si ya se consultó hoy, se sirve el cache.
    override suspend fun getDolarOficial(): DolarApiRate {
        if (store.dolarOficialFetchedToday()) {
            store.readDolarOficial()?.let { return it }
        }
        return try {
            service.getDolarOficial().also { store.saveDolarOficial(it) }
        } catch (e: Exception) {
            store.readDolarOficial()
                ?: throw DolarApiUnavailableException().also { it.initCause(e) }
        }
    }

    override suspend fun getDolarParalelo(): DolarApiRate =
        try {
            service.getDolarParalelo().also { store.saveDolarParalelo(it) }
        } catch (e: Exception) {
            store.readDolarParalelo()
                ?: throw DolarApiUnavailableException().also { it.initCause(e) }
        }

    override suspend fun getEuroOficial(): DolarApiRate {
        if (store.euroOficialFetchedToday()) {
            store.readEuroOficial()?.let { return it }
        }
        return try {
            service.getEuroOficial().also { store.saveEuroOficial(it) }
        } catch (e: Exception) {
            store.readEuroOficial()
                ?: throw DolarApiUnavailableException().also { it.initCause(e) }
        }
    }

    override suspend fun getEuroParalelo(): DolarApiRate =
        try {
            service.getEuroParalelo().also { store.saveEuroParalelo(it) }
        } catch (e: Exception) {
            store.readEuroParalelo()
                ?: throw DolarApiUnavailableException().also { it.initCause(e) }
        }
}
