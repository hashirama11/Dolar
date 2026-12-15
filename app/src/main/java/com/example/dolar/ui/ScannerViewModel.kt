package com.example.dolar.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dolar.data.AmountRecognizer
import com.example.dolar.data.HandwrittenDigitRecognizer
import com.example.dolar.domain.AmountParser
import com.example.dolar.domain.ConvertAmountUseCase
import com.example.dolar.domain.Currency
import com.example.dolar.domain.LocationResolver
import com.example.dolar.domain.RateSource
import com.example.dolar.domain.ScannedProductRecord
import com.example.dolar.domain.ScannedProductsRepository
import com.example.dolar.ui.mappers.formatBrecha
import com.example.dolar.ui.mappers.formatEpoch
import com.example.dolar.ui.mappers.formatValor
import com.example.dolar.ui.mappers.simboloMoneda
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.ScannedProductItemUi
import com.example.dolar.ui.model.ScannerCaptureMode
import com.example.dolar.ui.model.ScannerModal
import com.example.dolar.ui.model.ScannerUiState
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.inject.Inject

/** Estado del escáner (cámara/modo), conversión instantánea y colección local de productos. */
@HiltViewModel
class ScannerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productsRepository: ScannedProductsRepository,
    private val locationResolver: LocationResolver,
    private val convertAmountUseCase: ConvertAmountUseCase,
    private val amountRecognizer: AmountRecognizer,
    private val digitRecognizer: HandwrittenDigitRecognizer
) : ViewModel() {

    private val _state = MutableStateFlow(ScannerUiState())
    val state: StateFlow<ScannerUiState> = _state.asStateFlow()

    init {
        cargarColeccion()
    }

    // ---------- Colección ----------

    private fun cargarColeccion() {
        viewModelScope.launch {
            val items = productsRepository.list().map { mapItem(it) }
            _state.value = _state.value.copy(
                allItems = items,
                recentItems = items.take(3),
                totalCount = items.size
            )
        }
    }

    fun onDeleteItem(id: String) {
        viewModelScope.launch {
            productsRepository.delete(id)
            cargarColeccion()
        }
    }

    // ---------- Detalle + edición de un item guardado ----------

    fun onSavedItemClick(item: ScannedProductItemUi) {
        _state.value = _state.value.copy(
            modal = ScannerModal.PRODUCT_DETAIL,
            detalleItem = item,
            detallePhoto = null
        )
        cargarFoto(item)
    }

    fun onEditItem() {
        val item = _state.value.detalleItem ?: return
        _state.value = _state.value.copy(
            modal = ScannerModal.PRODUCT_EDIT,
            editTitle = item.title,
            editPrice = montoTexto(item.originalAmount),
            editCurrency = Moneda.entries.firstOrNull { it.name == item.originalCurrency } ?: Moneda.USD,
            editConversionPreview = "",
            editPhoto = null
        )
        recalcularEdit()
    }

    /** Recibe el Uri elegido en el PhotoPicker y lo carga como nueva foto de edición. */
    fun onEditPhotoSelected(uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                }.getOrNull()
            }
            if (bmp != null) {
                _state.value = _state.value.copy(editPhoto = bmp)
            }
        }
    }

    fun onEditTitleChange(texto: String) {
        _state.value = _state.value.copy(editTitle = texto)
    }

    fun onEditPriceChange(texto: String) {
        _state.value = _state.value.copy(editPrice = texto)
        recalcularEdit()
    }

    fun onEditCurrencyChange(moneda: Moneda) {
        _state.value = _state.value.copy(editCurrency = moneda)
        recalcularEdit()
    }

    private fun recalcularEdit() {
        val s = _state.value
        val moneda = s.editCurrency ?: return
        val precio = AmountParser.parse(s.editPrice)
        viewModelScope.launch {
            val preview = if (precio == null) "" else {
                val (usd, _, fuente) = convertirAUsd(precio, moneda)
                "${formatValor(usd)} \$ · $fuente"
            }
            _state.value = _state.value.copy(editConversionPreview = preview)
        }
    }

    fun onSaveEdit() {
        val s = _state.value
        val item = s.detalleItem ?: return
        val moneda = s.editCurrency ?: return
        val precio = AmountParser.parse(s.editPrice) ?: return
        viewModelScope.launch {
            val (usd, rate, fuente) = convertirAUsd(precio, moneda)
            val jpeg = s.editPhoto?.let { bmp ->
                ByteArrayOutputStream().use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    out.toByteArray()
                }
            }
            val record = ScannedProductRecord(
                id = item.id,
                title = s.editTitle,
                photoRelativePath = item.photoPath,
                originalAmount = precio,
                originalCurrency = moneda.name,
                convertedAmountUsd = usd,
                appliedRateValue = rate,
                appliedRateSource = fuente,
                capturedAtEpochMillis = item.capturedAtEpochMillis,
                locationLabel = item.locationLabel,
                latitude = null,
                longitude = null
            )
            productsRepository.save(record, jpeg)
            _state.value = _state.value.copy(
                modal = null,
                detalleItem = null,
                detallePhoto = null,
                editPhoto = null
            )
            cargarColeccion()
        }
    }

    fun onDeleteDetalle() {
        val item = _state.value.detalleItem ?: return
        viewModelScope.launch {
            productsRepository.delete(item.id)
            _state.value = _state.value.copy(modal = null, detalleItem = null, detallePhoto = null)
            cargarColeccion()
        }
    }

    private fun cargarFoto(item: ScannedProductItemUi) {
        val path = item.photoPath ?: return
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    BitmapFactory.decodeFile(File(context.filesDir, path).absolutePath)
                }.getOrNull()
            }
            if (_state.value.detalleItem?.id == item.id) {
                _state.value = _state.value.copy(detallePhoto = bmp)
            }
        }
    }

    private fun montoTexto(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

    // ---------- Cámara / modo ----------

    fun onModeSelect(mode: ScannerCaptureMode) {
        _state.value = _state.value.copy(captureMode = mode)
    }

    fun onCameraPermissionChanged(granted: Boolean) {
        _state.value = _state.value.copy(hasCameraPermission = granted)
    }

    fun onToggleFlash() {
        _state.value = _state.value.copy(isFlashOn = !_state.value.isFlashOn)
    }

    // ---------- Modo Capturar Tasa ----------

    fun escanear(bitmap: Bitmap) {
        viewModelScope.launch {
            // 1. TFLite (dígitos manuscritos, si el modelo está y la confianza es alta)
            val tflite = withContext(Dispatchers.Default) { digitRecognizer.reconocer(bitmap) }
            // 2. Fallback a ML Kit (OCR de texto)
            val monto = tflite ?: amountRecognizer.recognize(InputImage.fromBitmap(bitmap, 0))
                ?: return@launch

            val texto = if (monto == monto.toLong().toDouble()) monto.toLong().toString() else monto.toString()
            val moneda = Moneda.USD
            val conversiones = AmountParser.parse(texto)
                ?.let { convertirMonto(convertAmountUseCase, it, moneda) }
                ?: emptyList()
            _state.value = _state.value.copy(
                modal = ScannerModal.SCAN_RATE,
                scanAmount = texto,
                scanCurrency = moneda,
                scanConversions = conversiones
            )
        }
    }

    fun onScanAmountChange(texto: String) {
        _state.value = _state.value.copy(scanAmount = texto)
        recalcularScan()
    }

    fun onScanCurrencyChange(moneda: Moneda) {
        _state.value = _state.value.copy(scanCurrency = moneda)
        recalcularScan()
    }

    private fun recalcularScan() {
        val s = _state.value
        val moneda = s.scanCurrency ?: return
        val cantidad = AmountParser.parse(s.scanAmount)
        viewModelScope.launch {
            val conversiones = cantidad
                ?.let { convertirMonto(convertAmountUseCase, it, moneda) }
                ?: emptyList()
            _state.value = _state.value.copy(scanConversions = conversiones)
        }
    }

    // ---------- Modo Capturar Producto ----------

    fun onFotoCapturada(bitmap: Bitmap) {
        _state.value = _state.value.copy(
            modal = ScannerModal.PRODUCT_CAPTURE,
            productPhoto = bitmap,
            productCapturedAt = System.currentTimeMillis(),
            productTitle = "",
            productPrice = "",
            productCurrency = Moneda.USD,
            productConversionPreview = "",
            productLocation = "Ubicación no disponible"
        )
        resolverUbicacion()
    }

    private fun resolverUbicacion() {
        viewModelScope.launch {
            val result = locationResolver.resolve()
            _state.value = _state.value.copy(productLocation = result?.label ?: "Ubicación no disponible")
        }
    }

    fun onProductTitleChange(texto: String) {
        _state.value = _state.value.copy(productTitle = texto)
    }

    fun onProductPriceChange(texto: String) {
        _state.value = _state.value.copy(productPrice = texto)
        recalcularProducto()
    }

    fun onProductCurrencyChange(moneda: Moneda) {
        _state.value = _state.value.copy(productCurrency = moneda)
        recalcularProducto()
    }

    private fun recalcularProducto() {
        val s = _state.value
        val moneda = s.productCurrency ?: return
        val precio = AmountParser.parse(s.productPrice)
        viewModelScope.launch {
            val preview = if (precio == null) "" else {
                val (usd, _, fuente) = convertirAUsd(precio, moneda)
                "${formatValor(usd)} \$ · $fuente"
            }
            _state.value = _state.value.copy(productConversionPreview = preview)
        }
    }

    fun onSaveProduct() {
        val s = _state.value
        val moneda = s.productCurrency ?: return
        val precio = AmountParser.parse(s.productPrice) ?: return
        viewModelScope.launch {
            val (usd, rate, fuente) = convertirAUsd(precio, moneda)
            val jpeg = s.productPhoto?.let { bmp ->
                ByteArrayOutputStream().use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    out.toByteArray()
                }
            }
            val record = ScannedProductRecord(
                id = UUID.randomUUID().toString(),
                title = s.productTitle,
                photoRelativePath = null,
                originalAmount = precio,
                originalCurrency = moneda.name,
                convertedAmountUsd = usd,
                appliedRateValue = rate,
                appliedRateSource = fuente,
                capturedAtEpochMillis = s.productCapturedAt,
                locationLabel = s.productLocation,
                latitude = null,
                longitude = null
            )
            productsRepository.save(record, jpeg)
            _state.value = _state.value.copy(modal = null)
            cargarColeccion()
        }
    }

    fun cerrarModal() {
        _state.value = _state.value.copy(modal = null, detalleItem = null, detallePhoto = null)
    }

    // ---------- interno ----------

    /**
     * Normaliza cualquier moneda a USD (referencia del informe):
     * - USD/USDT → 1:1 (sin tasa).
     * - VES → USD con Paralelo.
     * - EUR → USD con Paralelo (cruce vía VES).
     */
    private suspend fun convertirAUsd(precio: Double, moneda: Moneda): Triple<Double, Double?, String> {
        return when (moneda) {
            Moneda.USD -> Triple(precio, null, "Moneda USD")
            Moneda.USDT -> Triple(precio, null, "USDT ≈ USD")

            Moneda.VES -> {
                val conv = convertAmountUseCase.convert(precio, Currency.VES, Currency.USD)
                    .firstOrNull { it.source == RateSource.PARALELO }
                if (conv != null) Triple(conv.result, conv.rate, "Paralelo") else Triple(precio, null, "Sin tasa")
            }

            Moneda.EUR -> {
                val conv = convertAmountUseCase.convert(precio, Currency.EUR, Currency.USD)
                    .firstOrNull { it.source == RateSource.PARALELO }
                if (conv != null) Triple(conv.result, conv.rate, "Paralelo") else Triple(precio, null, "Sin tasa")
            }
        }
    }

    private suspend fun mapItem(r: ScannedProductRecord): ScannedProductItemUi {
        val moneda = Moneda.entries.firstOrNull { it.name == r.originalCurrency }
        val currentUsd = moneda?.let { convertirAUsd(r.originalAmount, it).first }
        val variacion = if (currentUsd != null && r.convertedAmountUsd > 0.0) {
            formatBrecha(((currentUsd - r.convertedAmountUsd) / r.convertedAmountUsd) * 100.0)
        } else {
            null
        }
        return ScannedProductItemUi(
            id = r.id,
            title = r.title,
            photoPath = r.photoRelativePath,
            originalAmount = r.originalAmount,
            originalCurrency = r.originalCurrency,
            capturedAtEpochMillis = r.capturedAtEpochMillis,
            originalPriceText = "${formatValor(r.originalAmount)} ${simboloMoneda(r.originalCurrency)}",
            convertedUsdHistoricalText = "${formatValor(r.convertedAmountUsd)} \$",
            convertedUsdCurrentText = currentUsd?.let { "${formatValor(it)} \$" } ?: "—",
            usdVariationText = variacion,
            appliedRateNote = if (r.appliedRateValue != null) {
                "${r.appliedRateSource} · ${formatValor(r.appliedRateValue)}"
            } else {
                r.appliedRateSource
            },
            capturedAtText = formatEpoch(r.capturedAtEpochMillis),
            locationLabel = r.locationLabel
        )
    }
}
