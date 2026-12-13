package com.example.dolar.data

import com.example.dolar.domain.ConversionRates
import com.example.dolar.domain.RatesSnapshotProvider
import javax.inject.Inject

/** Lee las tasas persistidas en DataStore (última consulta), sin tocar la red. */
class PersistedRatesSnapshotProvider @Inject constructor(
    private val store: LocalRatesStore
) : RatesSnapshotProvider {

    override suspend fun snapshot(): ConversionRates {
        val p2p = store.readP2P()?.data
        return ConversionRates(
            usdOficial = store.readDolarOficial()?.promedio,
            usdParalelo = store.readDolarParalelo()?.promedio,
            usdP2pBuy = p2p?.let { maxOf(it.binance.buyRate, it.bybit.buyRate) },
            usdP2pSell = p2p?.let { minOf(it.binance.sellRate, it.bybit.sellRate) },
            eurOficial = store.readEuroOficial()?.promedio,
            eurParalelo = store.readEuroParalelo()?.promedio
        )
    }
}
