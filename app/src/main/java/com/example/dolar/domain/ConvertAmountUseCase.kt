package com.example.dolar.domain

import javax.inject.Inject

/**
 * Convierte un monto escaneado usando las tasas persistidas (offline, sin red).
 * Devuelve una conversión por cada fuente disponible (oficial, paralelo y P2P);
 * si una tasa no está persistida, se omite en lugar de colapsar.
 */
class ConvertAmountUseCase @Inject constructor(
    private val provider: RatesSnapshotProvider
) {
    suspend fun convert(amount: Double, from: Currency): List<Conversion> {
        val rates = provider.snapshot()
        val to = if (from == Currency.USD) Currency.VES else Currency.USD

        return buildList {
            rates.oficial?.let {
                add(Conversion(RateSource.OFICIAL, it, AmountConverter.convert(amount, from, to, it)))
            }
            rates.paralelo?.let {
                add(Conversion(RateSource.PARALELO, it, AmountConverter.convert(amount, from, to, it)))
            }
            val p2p = if (from == Currency.USD) rates.p2pBuy else rates.p2pSell
            p2p?.let {
                add(Conversion(RateSource.P2P, it, AmountConverter.convert(amount, from, to, it)))
            }
        }
    }
}
