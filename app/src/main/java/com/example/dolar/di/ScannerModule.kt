package com.example.dolar.di

import com.example.dolar.data.LocationResolverImpl
import com.example.dolar.data.ScannedProductsRepositoryImpl
import com.example.dolar.domain.LocationResolver
import com.example.dolar.domain.ScannedProductsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ScannerModule {

    @Binds
    @Singleton
    abstract fun bindScannedProductsRepository(impl: ScannedProductsRepositoryImpl): ScannedProductsRepository

    @Binds
    @Singleton
    abstract fun bindLocationResolver(impl: LocationResolverImpl): LocationResolver
}
