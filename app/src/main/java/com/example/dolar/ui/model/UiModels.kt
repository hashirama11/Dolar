package com.example.dolar.ui.model

/**
 * Modelos de presentación (UI models) desacoplados del dominio. Son el contrato entre el
 * ViewModel y los composables: los composables reciben estos inmutables y no conocen ni DTOs
 * de red ni entidades de dominio.
 */

/** Destinos de la barra inferior ComposeC. */
enum class BottomBarDestination { HOME, SCANNER, CALCULATOR }

/** Modelo de fila para ComposeB (una fila por moneda, 3 secciones). */
data class RateRowUiModel(
    val id: String,
    val symbol: String,
    val currencyName: String,
    val officialLabel: String,
    val officialValue: String,
    val parallelLabel: String,
    val parallelValue: String,
    val deltaText: String? = null
)

/** Modelo de la tasa hero (ComposeA y caída inicial). */
data class HeroRateUiModel(
    val id: String,
    val symbol: String,
    val title: String,
    val formattedValue: String,
    val updatedAtText: String,
    val sourceBadge: String,
    val isFavorite: Boolean = true
)

/** Opción elegible como favorita en ModalAa. */
data class FavoriteRateOptionUi(
    val id: String,
    val symbol: String,
    val label: String
)

/** Una fila de detalle extra (por ejemplo compra/venta de P2P) en ModalBb. */
data class DetailRow(val label: String, val value: String)

/** Modelo de detalle para ModalBb (solo lectura, una moneda con sus fuentes). */
data class RateDetailModalUi(
    val id: String,
    val symbol: String,
    val title: String,
    val primaryValue: String,
    val secondaryInfo: String,
    val updatedAtText: String,
    val extraRows: List<DetailRow> = emptyList()
)

/** Un resultado de conversión automática en el panel de la calculadora. */
data class AutoConversionItemUi(
    val id: String,
    val label: String,
    val convertedAmount: String,
    val rateNote: String? = null
)
