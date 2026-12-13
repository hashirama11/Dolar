package com.example.dolar.domain

/**
 * Conversión pura entre VES, USD y EUR usando tasas "VES por 1 unidad".
 *
 * Fuentes aplicables por par:
 * - VES ↔ USD: OFICIAL, PARALELO, P2P (buy/sell según dirección).
 * - VES ↔ EUR: OFICIAL, PARALELO (sin P2P).
 * - USD ↔ EUR: OFICIAL, PARALELO (cruce vía VES).
 */
object AmountConverter {

    fun convert(amount: Double, from: Currency, to: Currency, rates: ConversionRates): List<Conversion> {
        if (from == to) return emptyList()

        return buildList {
            convertForSource(amount, from, to, rates.usdOficial, rates.eurOficial, RateSource.OFICIAL)?.let { add(it) }
            convertForSource(amount, from, to, rates.usdParalelo, rates.eurParalelo, RateSource.PARALELO)?.let { add(it) }

            // P2P: solo aplica a USD ↔ VES.
            if (from == Currency.USD && to == Currency.VES) {
                rates.usdP2pBuy?.let { add(Conversion(RateSource.P2P, it, amount * it)) }
            } else if (from == Currency.VES && to == Currency.USD) {
                rates.usdP2pSell?.let { add(Conversion(RateSource.P2P, it, amount / it)) }
            }
        }
    }

    private fun convertForSource(
        amount: Double,
        from: Currency,
        to: Currency,
        usdRate: Double?,
        eurRate: Double?,
        source: RateSource
    ): Conversion? {
        // Si una moneda extranjera involucrada no tiene tasa, esta fuente no aplica.
        if (from != Currency.VES && rateOf(from, usdRate, eurRate) == null) return null
        if (to != Currency.VES && rateOf(to, usdRate, eurRate) == null) return null

        val inVes = toVes(amount, from, usdRate, eurRate)
        val result = fromVes(inVes, to, usdRate, eurRate)

        // Tasa de referencia a mostrar: VES por 1 unidad de la moneda extranjera
        // (la de origen si es extranjera; si no, la de destino).
        val refRate = if (from != Currency.VES) rateOf(from, usdRate, eurRate)!!
        else rateOf(to, usdRate, eurRate)!!

        return Conversion(source, refRate, result)
    }

    private fun rateOf(currency: Currency, usdRate: Double?, eurRate: Double?): Double? = when (currency) {
        Currency.USD -> usdRate
        Currency.EUR -> eurRate
        Currency.VES -> null
    }

    private fun toVes(amount: Double, from: Currency, usdRate: Double?, eurRate: Double?): Double = when (from) {
        Currency.VES -> amount
        Currency.USD -> amount * usdRate!!
        Currency.EUR -> amount * eurRate!!
    }

    private fun fromVes(amountVes: Double, to: Currency, usdRate: Double?, eurRate: Double?): Double = when (to) {
        Currency.VES -> amountVes
        Currency.USD -> amountVes / usdRate!!
        Currency.EUR -> amountVes / eurRate!!
    }
}
