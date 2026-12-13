package com.example.dolar.domain

/** Moneda del monto escaneado. */
enum class Currency { USD, VES }

/** Fuente de tasa usada para convertir. */
enum class RateSource { OFICIAL, PARALELO, P2P }

/** Resultado de una conversión bajo una fuente concreta. */
data class Conversion(
    val source: RateSource,
    val rate: Double,   // VES por 1 USD
    val result: Double  // monto convertido
)

/** Snapshot de tasas persistidas (última consulta). Null si aún no hay dato. */
data class ConversionRates(
    val oficial: Double? = null,
    val paralelo: Double? = null,
    val p2pBuy: Double? = null,   // USD → VES
    val p2pSell: Double? = null   // VES → USD
)
