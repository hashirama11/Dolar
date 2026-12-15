package com.example.dolar.ui

import com.example.dolar.domain.ConvertAmountUseCase
import com.example.dolar.domain.Currency
import com.example.dolar.domain.RateSource
import com.example.dolar.ui.mappers.formatValor
import com.example.dolar.ui.mappers.mapConversiones
import com.example.dolar.ui.model.AutoConversionItemUi
import com.example.dolar.ui.model.Moneda

/**
 * Convierte un monto + moneda origen a la lista de resultados listos para mostrar.
 * - Divisa → Bs: una tarjeta por fuente aplicable.
 * - Bs → divisas: una tarjeta por divisa con su fuente principal (Paralelo USD/EUR, P2P USDT).
 */
suspend fun convertirMonto(
    convertAmountUseCase: ConvertAmountUseCase,
    cantidad: Double,
    moneda: Moneda
): List<AutoConversionItemUi> =
    if (moneda == Moneda.VES) convertirDesdeBs(convertAmountUseCase, cantidad)
    else convertirADivisa(convertAmountUseCase, cantidad, moneda)

private suspend fun convertirADivisa(
    convertAmountUseCase: ConvertAmountUseCase,
    cantidad: Double,
    moneda: Moneda
): List<AutoConversionItemUi> {
    val todas = convertAmountUseCase.convert(cantidad, moneda.currency, Currency.VES)
    return mapConversiones(todas.filter { it.source in moneda.fuentes })
}

private suspend fun convertirDesdeBs(
    convertAmountUseCase: ConvertAmountUseCase,
    cantidad: Double
): List<AutoConversionItemUi> {
    val usd = convertAmountUseCase.convert(cantidad, Currency.VES, Currency.USD)
        .firstOrNull { it.source == RateSource.PARALELO }
    val eur = convertAmountUseCase.convert(cantidad, Currency.VES, Currency.EUR)
        .firstOrNull { it.source == RateSource.PARALELO }
    val usdt = convertAmountUseCase.convert(cantidad, Currency.VES, Currency.USD)
        .firstOrNull { it.source == RateSource.P2P }
    return listOfNotNull(
        usd?.let { AutoConversionItemUi("USD", "Dólar", "${formatValor(it.result)} \$", "Tasa ${formatValor(it.rate)}") },
        eur?.let { AutoConversionItemUi("EUR", "Euro", "${formatValor(it.result)} €", "Tasa ${formatValor(it.rate)}") },
        usdt?.let { AutoConversionItemUi("USDT", "USDT", "${formatValor(it.result)} ₮", "Tasa ${formatValor(it.rate)}") }
    )
}
