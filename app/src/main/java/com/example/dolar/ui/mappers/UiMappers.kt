package com.example.dolar.ui.mappers

import com.example.dolar.domain.Conversion
import com.example.dolar.domain.RateSource
import com.example.dolar.ui.model.AutoConversionItemUi
import com.example.dolar.ui.model.DetailRow
import com.example.dolar.ui.model.HeroRateUiModel
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.MonedaResumen
import com.example.dolar.ui.model.OrigenDato
import com.example.dolar.ui.model.RateDetailModalUi
import com.example.dolar.ui.model.RateRowUiModel
import com.example.dolar.ui.model.TasaHeroId
import com.example.dolar.ui.model.TasaUI
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// [FORMATEO]
// Propósito: Normalizar montos con coma decimal y punto de miles (convención local VE).
private val symbols = DecimalFormatSymbols().apply {
    decimalSeparator = ','
    groupingSeparator = '.'
}
private val money = DecimalFormat("#,##0.00", symbols)

private val mesCorto = mapOf(
    1 to "ene", 2 to "feb", 3 to "mar", 4 to "abr", 5 to "may", 6 to "jun",
    7 to "jul", 8 to "ago", 9 to "sep", 10 to "oct", 11 to "nov", 12 to "dic"
)

/**
 * Convierte una fecha ISO de la API (p. ej. `2026-12-14T21:06:45.184Z`) a texto legible
 * (`14 dic 2026 · 21:06`). Devuelve `—` si no hay fecha o no se puede interpretar.
 */
fun formatFechaLegible(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    return try {
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.substringBefore('T'))!!
        val cal = Calendar.getInstance().apply { time = fecha }
        val dia = cal.get(Calendar.DAY_OF_MONTH)
        val mes = mesCorto[cal.get(Calendar.MONTH) + 1] ?: ""
        val anio = cal.get(Calendar.YEAR)
        val hora = iso.substringAfter('T', "").take(5)
        "$dia $mes $anio · $hora"
    } catch (_: Exception) {
        iso.take(10)
    }
}

/** Convierte epoch millis a texto legible (`14 dic 2026 · 21:06`). */
fun formatEpoch(epochMillis: Long): String = try {
    val date = Date(epochMillis)
    val cal = Calendar.getInstance().apply { time = date }
    val dia = cal.get(Calendar.DAY_OF_MONTH)
    val mes = mesCorto[cal.get(Calendar.MONTH) + 1] ?: ""
    val anio = cal.get(Calendar.YEAR)
    val hora = SimpleDateFormat("HH:mm", Locale.US).format(date)
    "$dia $mes $anio · $hora"
} catch (_: Exception) {
    epochMillis.toString()
}

/** Símbolo compacto para un código de moneda persistido. */
fun simboloMoneda(codigo: String): String = when (codigo) {
    "USD" -> "$"
    "EUR" -> "€"
    "USDT" -> "₮"
    "VES" -> "Bs"
    else -> codigo
}

/** Formatea un valor monetario; null se representa como "—" (placeholder de indisponible). */
fun formatValor(value: Double?): String = value?.let { money.format(it) } ?: "—"

/** Formatea una brecha porcentual con signo explícito; null → null (no aplica). */
fun formatBrecha(brecha: Double?): String? =
    brecha?.let {
        val signo = if (it >= 0.0) "+" else "−"
        "$signo${money.format(kotlin.math.abs(it))}%"
    }

private fun RateSource.label(): String = when (this) {
    RateSource.OFICIAL -> "Oficial"
    RateSource.PARALELO -> "Paralelo"
    RateSource.P2P -> "P2P"
}

private fun OrigenDato.badge(): String = when (this) {
    OrigenDato.LIVE -> "En vivo"
    OrigenDato.PERSISTED -> "DataStore"
}

// [HERO]
// Propósito: Convertir la tasa-fuente favorita en el modelo que consume ComposeA y la caída.
fun mapHero(tasaHeroId: TasaHeroId, tasa: TasaUI?): HeroRateUiModel? {
    if (tasa == null) return null
    return HeroRateUiModel(
        id = tasaHeroId.name,
        symbol = tasaHeroId.symbol,
        title = tasaHeroId.title,
        formattedValue = formatValor(tasa.valor),
        updatedAtText = formatFechaLegible(tasa.fecha),
        sourceBadge = tasa.origen.badge()
    )
}

// [FILAS DE COMPOSE B]
// Propósito: Agregar el estado por tasa-fuente en una fila por moneda (3 secciones).
// Punto de extensión: añadir una rama `when` por moneda para soportar nuevas monedas.
fun mapFilas(filas: List<MonedaResumen>): List<RateRowUiModel> =
    filas.map { resumen -> mapFila(resumen) }

private fun mapFila(resumen: MonedaResumen): RateRowUiModel {
    val t = resumen.tasas
    return when (resumen.moneda) {
        Moneda.USD -> {
            val oficial = t[TasaHeroId.USD_OFICIAL]
            val paralelo = t[TasaHeroId.USD_PARALELO]
            RateRowUiModel(
                id = Moneda.USD.name,
                symbol = Moneda.USD.symbol,
                currencyName = Moneda.USD.label,
                officialLabel = "Oficial",
                officialValue = formatValor(oficial?.valor),
                parallelLabel = "Paralelo",
                parallelValue = formatValor(paralelo?.valor),
                deltaText = formatBrecha(paralelo?.brecha)
            )
        }

        Moneda.EUR -> {
            val oficial = t[TasaHeroId.EUR_OFICIAL]
            val paralelo = t[TasaHeroId.EUR_PARALELO]
            RateRowUiModel(
                id = Moneda.EUR.name,
                symbol = Moneda.EUR.symbol,
                currencyName = Moneda.EUR.label,
                officialLabel = "Oficial",
                officialValue = formatValor(oficial?.valor),
                parallelLabel = "Paralelo",
                parallelValue = formatValor(paralelo?.valor),
                deltaText = formatBrecha(paralelo?.brecha)
            )
        }

        Moneda.USDT -> {
            val p2p = t[TasaHeroId.USDT_P2P]
            RateRowUiModel(
                id = Moneda.USDT.name,
                symbol = Moneda.USDT.symbol,
                currencyName = Moneda.USDT.label,
                officialLabel = "Comprar",
                officialValue = formatValor(p2p?.valor),          // sell
                parallelLabel = "Vender",
                parallelValue = formatValor(p2p?.valorAlterno),   // buy
                deltaText = formatBrecha(p2p?.brecha)
            )
        }

        Moneda.VES -> RateRowUiModel(
            id = Moneda.VES.name,
            symbol = Moneda.VES.symbol,
            currencyName = Moneda.VES.label,
            officialLabel = "—",
            officialValue = "—",
            parallelLabel = "—",
            parallelValue = "—"
        )
    }
}

// [DETALLE DE MONEDA (MODAL BB)]
// Propósito: Construir el detalle de una moneda con todas sus fuentes; para P2P incluye compra/venta.
fun mapDetalle(moneda: Moneda, filas: List<MonedaResumen>): RateDetailModalUi {
    val resumen = filas.firstOrNull { it.moneda == moneda }
    val t = resumen?.tasas ?: emptyMap()

    return when (moneda) {
        Moneda.USD -> {
            val oficial = t[TasaHeroId.USD_OFICIAL]
            val paralelo = t[TasaHeroId.USD_PARALELO]
            RateDetailModalUi(
                id = moneda.name,
                symbol = moneda.symbol,
                title = moneda.label,
                primaryValue = formatValor(paralelo?.valor),
                secondaryInfo = buildString {
                    append("Paralelo · ")
                    append(paralelo?.origen?.badge() ?: "—")
                    formatBrecha(paralelo?.brecha)?.let { append(" · $it") }
                },
                updatedAtText = formatFechaLegible(paralelo?.fecha),
                extraRows = listOf(
                    DetailRow("Oficial", formatValor(oficial?.valor)),
                    DetailRow("Paralelo", formatValor(paralelo?.valor))
                )
            )
        }

        Moneda.EUR -> {
            val oficial = t[TasaHeroId.EUR_OFICIAL]
            val paralelo = t[TasaHeroId.EUR_PARALELO]
            RateDetailModalUi(
                id = moneda.name,
                symbol = moneda.symbol,
                title = moneda.label,
                primaryValue = formatValor(paralelo?.valor),
                secondaryInfo = buildString {
                    append("Paralelo · ")
                    append(paralelo?.origen?.badge() ?: "—")
                    formatBrecha(paralelo?.brecha)?.let { append(" · $it") }
                },
                updatedAtText = formatFechaLegible(paralelo?.fecha),
                extraRows = listOf(
                    DetailRow("Oficial", formatValor(oficial?.valor)),
                    DetailRow("Paralelo", formatValor(paralelo?.valor))
                )
            )
        }

        Moneda.USDT -> {
            val p2p = t[TasaHeroId.USDT_P2P]
            RateDetailModalUi(
                id = moneda.name,
                symbol = moneda.symbol,
                title = moneda.label,
                primaryValue = formatValor(p2p?.valor),
                secondaryInfo = buildString {
                    append("P2P · ")
                    append(p2p?.origen?.badge() ?: "—")
                    formatBrecha(p2p?.brecha)?.let { append(" · vs BCV $it") }
                },
                updatedAtText = formatFechaLegible(p2p?.fecha),
                extraRows = listOf(
                    DetailRow("Comprar", formatValor(p2p?.valor)),
                    DetailRow("Vender", formatValor(p2p?.valorAlterno))
                )
            )
        }

        Moneda.VES -> RateDetailModalUi(
            id = moneda.name,
            symbol = moneda.symbol,
            title = moneda.label,
            primaryValue = "—",
            secondaryInfo = "",
            updatedAtText = "—"
        )
    }
}

// [CONVERSIONES DE CALCULADORA]
// Propósito: Mapear los resultados del motor (dominio) a los items del panel.
fun mapConversiones(conversiones: List<Conversion>): List<AutoConversionItemUi> =
    conversiones.map { conversion ->
        AutoConversionItemUi(
            id = conversion.source.name,
            label = conversion.source.label(),
            convertedAmount = "${formatValor(conversion.result)} Bs",
            rateNote = "Tasa ${formatValor(conversion.rate)}"
        )
    }
