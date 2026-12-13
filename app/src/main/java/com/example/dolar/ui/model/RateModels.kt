package com.example.dolar.ui.model

import com.example.dolar.domain.AmountConverter
import com.example.dolar.domain.Conversion
import com.example.dolar.domain.ConversionRates
import com.example.dolar.domain.Currency
import com.example.dolar.domain.RateSource
import kotlin.math.abs
import kotlin.math.round

enum class CurrencyType(val symbol: String, val label: String) {
    USD("$", "USD"),
    VES("Bs.", "Bs."),
    EUR("€", "EUR")
}

fun CurrencyType.toDomain(): Currency = when (this) {
    CurrencyType.USD -> Currency.USD
    CurrencyType.VES -> Currency.VES
    CurrencyType.EUR -> Currency.EUR
}

fun Currency.toUi(): CurrencyType = when (this) {
    Currency.USD -> CurrencyType.USD
    Currency.VES -> CurrencyType.VES
    Currency.EUR -> CurrencyType.EUR
}

enum class RateKind { OFICIAL, PARALELO, P2P }

data class RateSnapshot(
    val averageVes: Double,
    val updatedAtLabel: String,
    val gapPercent: Double? = null
)

data class P2pVenueRate(
    val venueName: String,
    val buyVes: Double,
    val sellVes: Double
)

data class P2pMarketSnapshot(
    val binance: P2pVenueRate,
    val bybit: P2pVenueRate,
    val gapPercent: Double,
    val updatedAtLabel: String
)

data class OfflineRatesState(
    val lastLocalSyncLabel: String = "Datos locales",
    val isStaleWarning: Boolean = false,
    val dollarOfficial: RateSnapshot? = null,
    val dollarParallel: RateSnapshot? = null,
    val euroOfficial: RateSnapshot? = null,
    val euroParallel: RateSnapshot? = null,
    val p2pMarket: P2pMarketSnapshot? = null
) {
    fun hasData(): Boolean =
        dollarOfficial != null || dollarParallel != null ||
            euroOfficial != null || euroParallel != null || p2pMarket != null
}

data class ConversionItem(
    val kind: RateKind,
    val title: String,
    val subtitleRateLabel: String,
    val convertedAmountFormatted: String,
    val gapBadgeText: String? = null
)

// ---------- Formateadores ----------

private fun formatNumber(value: Double): String {
    val negative = value < 0
    val absVal = abs(value)
    val cents = round(absVal * 100).toLong()
    val intPart = cents / 100
    val decPart = cents % 100
    val groupedInt = intPart.toString().reversed().chunked(3).joinToString(".").reversed()
    val sign = if (negative) "-" else ""
    return "$sign$groupedInt,${decPart.toString().padStart(2, '0')}"
}

fun formatVes(value: Double): String = "${formatNumber(value)} Bs."
fun formatUsd(value: Double): String = "$${formatNumber(value)}"
fun formatEur(value: Double): String = "€${formatNumber(value)}"

fun formatSignedPercent(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    val absVal = abs(value)
    val tenths = round(absVal * 100).toLong()
    val intPart = tenths / 100
    val decPart = tenths % 100
    return "$sign$intPart,${decPart.toString().padStart(2, '0')}%"
}

fun formatAmount(value: Double, currency: CurrencyType): String = when (currency) {
    CurrencyType.USD -> formatUsd(value)
    CurrencyType.VES -> formatVes(value)
    CurrencyType.EUR -> formatEur(value)
}

fun formatTimestampLabel(iso: String): String {
    val date = iso.substringBefore('T')
    val time = iso.substringAfter('T').substringBefore('.').take(5)
    val parts = date.split('-')
    return if (parts.size == 3) "${parts[2]}/${parts[1]} · $time" else iso
}

// ---------- Mapeo de conversión (usa el backend AmountConverter) ----------

fun RateSource.toRateKind(): RateKind = when (this) {
    RateSource.OFICIAL -> RateKind.OFICIAL
    RateSource.PARALELO -> RateKind.PARALELO
    RateSource.P2P -> RateKind.P2P
}

fun rateKindTitle(kind: RateKind): String = when (kind) {
    RateKind.OFICIAL -> "Oficial (BCV)"
    RateKind.PARALELO -> "Paralelo"
    RateKind.P2P -> "P2P USDT"
}

fun OfflineRatesState.toConversionRates(): ConversionRates {
    val p2p = this.p2pMarket
    return ConversionRates(
        usdOficial = dollarOfficial?.averageVes,
        usdParalelo = dollarParallel?.averageVes,
        usdP2pBuy = p2p?.let { maxOf(it.binance.buyVes, it.bybit.buyVes) },
        usdP2pSell = p2p?.let { minOf(it.binance.sellVes, it.bybit.sellVes) },
        eurOficial = euroOfficial?.averageVes,
        eurParalelo = euroParallel?.averageVes
    )
}

fun computeConversions(
    amount: Double,
    from: Currency,
    to: Currency,
    rates: OfflineRatesState
): List<ConversionItem> =
    AmountConverter.convert(amount, from, to, rates.toConversionRates())
        .map { it.toConversionItem(to) }

fun Conversion.toConversionItem(to: Currency): ConversionItem {
    val kind = source.toRateKind()
    return ConversionItem(
        kind = kind,
        title = rateKindTitle(kind),
        subtitleRateLabel = "Tasa: ${formatVes(rate)}",
        convertedAmountFormatted = formatAmount(result, to.toUi())
    )
}
