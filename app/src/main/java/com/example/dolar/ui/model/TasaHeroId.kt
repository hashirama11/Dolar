package com.example.dolar.ui.model

import com.example.dolar.domain.ConversionRates
import com.example.dolar.domain.RateSource

/**
 * Catálogo de tasas-fuente elegibles como favoritas (TasaHero) y presentes en el selector de ModalAa.
 *
 * Cada entrada declara su moneda, fuente, metadatos de presentación y cómo leer su valor desde el
 * snapshot [ConversionRates]. Es el punto único de extensión para añadir tasas.
 *
 * @property valor lee el valor "compacto" a mostrar: para P2P usa `sell` (comprar USD); el resto,
 *   su promedio.
 */
enum class TasaHeroId(
    val moneda: Moneda,
    val fuente: RateSource,
    val symbol: String,
    val title: String,
    val valor: (ConversionRates) -> Double?
) {
    USD_OFICIAL(Moneda.USD, RateSource.OFICIAL, "$", "Dólar Oficial", { it.usdOficial }),
    USD_PARALELO(Moneda.USD, RateSource.PARALELO, "$", "Dólar Paralelo", { it.usdParalelo }),
    EUR_OFICIAL(Moneda.EUR, RateSource.OFICIAL, "€", "Euro Oficial", { it.eurOficial }),
    EUR_PARALELO(Moneda.EUR, RateSource.PARALELO, "€", "Euro Paralelo", { it.eurParalelo }),
    USDT_P2P(Moneda.USDT, RateSource.P2P, "₮", "USDT P2P", { it.usdP2pSell });

    companion object {
        val DEFAULT = USD_PARALELO

        /** Devuelve la tasa con ese nombre o [DEFAULT] si el valor persistido es inválido. */
        fun fromName(name: String?): TasaHeroId =
            name?.let { n -> entries.firstOrNull { it.name == n } } ?: DEFAULT
    }
}
