package com.example.dolar.domain

/** Moneda de un monto. */
enum class Currency { VES, USD, EUR }

/** Fuente de tasa usada para convertir. */
enum class RateSource { OFICIAL, PARALELO, P2P }

/** Resultado de una conversión bajo una fuente concreta. */
data class Conversion(
    val source: RateSource,
    val rate: Double,   // VES por 1 unidad de la moneda extranjera de referencia
    val result: Double  // monto convertido
)

/**
 * Snapshot de tasas persistidas (última consulta). Cada tasa es "VES por 1 unidad".
 * Null si aún no hay dato persistido.
 */
data class ConversionRates(
    val usdOficial: Double? = null,    // VES por 1 USD
    val usdParalelo: Double? = null,
    val usdP2pBuy: Double? = null,     // USD → VES (vender USD)
    val usdP2pSell: Double? = null,    // VES → USD (comprar USD)
    val eurOficial: Double? = null,    // VES por 1 EUR
    val eurParalelo: Double? = null
)
