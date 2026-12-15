package com.example.dolar.ui.model

/**
 * Estado inmutable de la capa UI (UI-State hoisting). Un único [RatesUiState] es la fuente de
 * verdad observada por los composables; el ViewModel es el único que lo produce.
 */

/** Procedencia de un dato: consulta en vivo o snapshot persistido en DataStore. */
enum class OrigenDato { LIVE, PERSISTED }

/** Estado de una tasa-fuente concreta. */
data class TasaUI(
    val valor: Double?,          // valor compacto a mostrar (sell en P2P)
    val fecha: String?,
    val origen: OrigenDato,
    val brecha: Double?,         // null si no aplica (oficial / BCV)
    val valorAlterno: Double? = null  // P2P: buy (vender USD)
)

/** Resumen de una moneda para una fila de ComposeB: sus tasas-fuente disponibles. */
data class MonedaResumen(
    val moneda: Moneda,
    val tasas: Map<TasaHeroId, TasaUI>
)

/** Estado del flujo de calculadora (ComposeD + panel de conversión). */
data class EstadoCalculadora(
    val monto: String = "",
    val moneda: Moneda? = null,
    val resultados: List<AutoConversionItemUi> = emptyList()
)

/** Estado raíz de la app. */
data class RatesUiState(
    val fase: FaseApp = FaseApp.FALLING,
    val tasaHeroId: TasaHeroId = TasaHeroId.DEFAULT,
    val hero: TasaUI? = null,
    val filas: List<MonedaResumen> = emptyList(),
    val disponible: Boolean = true,
    val errorGlobal: String? = null,
    val detalleMoneda: Moneda? = null,
    val calculadora: EstadoCalculadora = EstadoCalculadora()
)
