package com.example.dolar.ui.model

import com.example.dolar.domain.Currency
import com.example.dolar.domain.RateSource

/**
 * Catálogo declarativo de monedas que la UI expone (teclado de calculadora y filas de ComposeB).
 *
 * Es el punto único de extensión: para añadir una moneda basta agregar una entrada aquí y las
 * correspondientes entradas en [TasaHeroId]; el resto de la capa UI se deriva de este catálogo.
 *
 * @property symbol símbolo mostrado (compacto).
 * @property label  etiqueta legible.
 * @property currency  moneda real del motor de conversión ([com.example.dolar.domain.Currency]).
 * @property fuentes  fuentes de tasa aplicables al convertir DESDE esta moneda hacia VES.
 */
enum class Moneda(
    val symbol: String,
    val label: String,
    val currency: Currency,
    val fuentes: Set<RateSource>
) {
    VES(
        symbol = "Bs",
        label = "BOLÍVAR",
        currency = Currency.VES,
        // Moneda base: sin fuentes propias (no aparece en ComposeB; sí como origen en la calculadora).
        fuentes = emptySet()
    ),
    USD(
        symbol = "$",
        label = "DÓLAR",
        currency = Currency.USD,
        fuentes = setOf(RateSource.OFICIAL, RateSource.PARALELO, RateSource.P2P)
    ),
    EUR(
        symbol = "€",
        label = "EURO",
        currency = Currency.EUR,
        fuentes = setOf(RateSource.OFICIAL, RateSource.PARALELO)
    ),
    USDT(
        symbol = "₮",
        label = "USDT",
        // USDT se modela como USD restringido a la fuente P2P (decisión de contrato).
        currency = Currency.USD,
        fuentes = setOf(RateSource.P2P)
    );
}
