package com.example.dolar.domain

/** Expone la última tasa consultada (persistida), sin tocar la red. */
interface RatesSnapshotProvider {
    suspend fun snapshot(): ConversionRates
}
