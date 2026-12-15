package com.example.dolar.data

import com.example.dolar.domain.FavoriteRateRepository
import javax.inject.Inject

class FavoriteRateRepositoryImpl @Inject constructor(
    private val store: LocalRatesStore
) : FavoriteRateRepository {

    override suspend fun current(): String? = store.readTasaHeroId()

    override suspend fun save(id: String) {
        store.saveTasaHeroId(id)
    }
}
