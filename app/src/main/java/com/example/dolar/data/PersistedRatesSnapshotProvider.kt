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
            oficial = store.readDolarOficial()?.promedio,
            paralelo = store.readDolarParalelo()?.promedio,
            p2pBuy = p2p?.let { maxOf(it.binance.buyRate, it.bybit.buyRate) },
            p2pSell = p2p?.let { minOf(it.binance.sellRate, it.bybit.sellRate) }
        )
    }
}
