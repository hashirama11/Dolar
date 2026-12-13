package com.example.dolar.domain

import javax.inject.Inject

/**
 * Convierte un monto entre VES, USD y EUR usando las tasas persistidas (offline, sin red).
 * Devuelve una conversión por cada fuente aplicable; si una tasa no está persistida,
 * esa fuente se omite en lugar de colapsar.
 */
class ConvertAmountUseCase @Inject constructor(
    private val provider: RatesSnapshotProvider
) {
    suspend fun convert(amount: Double, from: Currency, to: Currency): List<Conversion> =
        AmountConverter.convert(amount, from, to, provider.snapshot())
}
