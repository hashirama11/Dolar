package com.example.dolar.di

import com.example.dolar.data.DolarApiRepositoryImpl
import com.example.dolar.data.FavoriteRateRepositoryImpl
import com.example.dolar.data.PersistedRatesSnapshotProvider
import com.example.dolar.data.RateRepositoryImpl
import com.example.dolar.data.UsdtComRepositoryImpl
import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.FavoriteRateRepository
import com.example.dolar.domain.RateRepository
import com.example.dolar.domain.RatesSnapshotProvider
import com.example.dolar.domain.UsdtComRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRateRepository(impl: RateRepositoryImpl): RateRepository

    @Binds
    @Singleton
    abstract fun bindDolarApiRepository(impl: DolarApiRepositoryImpl): DolarApiRepository

    @Binds
    @Singleton
    abstract fun bindUsdtComRepository(impl: UsdtComRepositoryImpl): UsdtComRepository

    @Binds
    @Singleton
    abstract fun bindRatesSnapshotProvider(impl: PersistedRatesSnapshotProvider): RatesSnapshotProvider

    @Binds
    @Singleton
    abstract fun bindFavoriteRateRepository(impl: FavoriteRateRepositoryImpl): FavoriteRateRepository
}
