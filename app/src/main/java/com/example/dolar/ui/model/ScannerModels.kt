package com.example.dolar.ui.model

import android.graphics.Bitmap

/** Modo de captura del escáner. */
enum class ScannerCaptureMode { RATE_SCAN, PRODUCT_CAPTURE }

/** Modal superpuesto activo dentro de la vista de escáner. */
enum class ScannerModal { SCAN_RATE, PRODUCT_CAPTURE, PRODUCT_DETAIL, PRODUCT_EDIT }

/** Producto guardado, listo para mostrar en la tira y en la colección. */
data class ScannedProductItemUi(
    val id: String,
    val title: String,
    val photoPath: String?,
    val originalAmount: Double,
    val originalCurrency: String,
    val capturedAtEpochMillis: Long,
    val originalPriceText: String,
    val convertedUsdHistoricalText: String,
    val convertedUsdCurrentText: String,
    val usdVariationText: String?,
    val appliedRateNote: String,
    val capturedAtText: String,
    val locationLabel: String
)

/** Estado del escáner + colección (producido por ScannerViewModel). */
data class ScannerUiState(
    val captureMode: ScannerCaptureMode = ScannerCaptureMode.RATE_SCAN,
    val hasCameraPermission: Boolean = false,
    val isFlashOn: Boolean = false,
    val recentItems: List<ScannedProductItemUi> = emptyList(),
    val allItems: List<ScannedProductItemUi> = emptyList(),
    val totalCount: Int = 0,
    val modal: ScannerModal? = null,
    // ModalScanRate (conversión instantánea)
    val scanAmount: String = "",
    val scanCurrency: Moneda? = null,
    val scanConversions: List<AutoConversionItemUi> = emptyList(),
    // ModalProductCapture (guardar producto nuevo)
    val productPhoto: Bitmap? = null,
    val productTitle: String = "",
    val productPrice: String = "",
    val productCurrency: Moneda? = null,
    val productConversionPreview: String = "",
    val productLocation: String = "Ubicación no disponible",
    val productCapturedAt: Long = 0L,
    // Detalle + edición de un item guardado
    val detalleItem: ScannedProductItemUi? = null,
    val detallePhoto: Bitmap? = null,
    val editTitle: String = "",
    val editPrice: String = "",
    val editCurrency: Moneda? = null,
    val editConversionPreview: String = "",
    val editPhoto: Bitmap? = null
)
