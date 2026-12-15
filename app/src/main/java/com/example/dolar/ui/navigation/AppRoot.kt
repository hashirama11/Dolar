package com.example.dolar.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dolar.ui.RatesViewModel
import com.example.dolar.ui.ScannerViewModel
import com.example.dolar.ui.calculator.CalculatorScreen
import com.example.dolar.ui.common.ColdScreenFrame
import com.example.dolar.ui.home.MainRatesScreen
import com.example.dolar.ui.mappers.formatEpoch
import com.example.dolar.ui.mappers.mapDetalle
import com.example.dolar.ui.mappers.mapFilas
import com.example.dolar.ui.mappers.mapHero
import com.example.dolar.ui.modals.ModalAaFavoriteRate
import com.example.dolar.ui.modals.ModalBbRateDetail
import com.example.dolar.ui.modals.ModalProductCaptureSave
import com.example.dolar.ui.modals.ModalProductDetail
import com.example.dolar.ui.modals.ModalProductEdit
import com.example.dolar.ui.modals.ModalScanRateConversion
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.FaseApp
import com.example.dolar.ui.model.FavoriteRateOptionUi
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.RatesUiState
import com.example.dolar.ui.model.ScannerModal
import com.example.dolar.ui.model.ScannerUiState
import com.example.dolar.ui.model.TasaHeroId
import com.example.dolar.ui.scanner.SavedProductsCollectionScreen
import com.example.dolar.ui.scanner.ScannerScreen
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.ColdRatesTheme
import com.example.dolar.ui.theme.LocalColdExtendedColors

// [RAÍZ DE LA APP]
@Composable
fun AppRoot(
    viewModel: RatesViewModel = hiltViewModel(),
    scannerViewModel: ScannerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scannerState by scannerViewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(scannerViewModel::onEditPhotoSelected) }
    val onPickPhoto = {
        pickPhotoLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppForeground()
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Al salir del escáner/colección, limpia cualquier modal pendiente (evita "pegado").
    LaunchedEffect(state.fase) {
        if (state.fase != FaseApp.ESCANER && state.fase != FaseApp.COLECCION) {
            scannerViewModel.cerrarModal()
        }
    }

    ColdRatesTheme {
        when (state.fase) {
            FaseApp.MODAL_AA -> {
                ModalAaFavoriteRate(
                    currentHero = mapHero(state.tasaHeroId, state.hero),
                    options = favoriteOptions(),
                    onSelectFavorite = viewModel::setFavorita,
                    onClose = viewModel::cerrarModal,
                    blurredBackground = { HomeContent(state, viewModel, showBottomBar = false) }
                )
            }

            FaseApp.MODAL_BB -> {
                val moneda = state.detalleMoneda
                if (moneda != null) {
                    ModalBbRateDetail(
                        detail = mapDetalle(moneda, state.filas),
                        onClose = viewModel::cerrarModal,
                        blurredBackground = { HomeContent(state, viewModel, showBottomBar = false) }
                    )
                } else {
                    HomeContent(state, viewModel, showBottomBar = true)
                }
            }

            FaseApp.CALCULADORA -> ColdScreenFrame {
                CalculatorScreen(
                    enteredAmount = state.calculadora.monto,
                    selectedCurrency = state.calculadora.moneda,
                    conversions = state.calculadora.resultados,
                    onDigitPress = viewModel::onDigit,
                    onBackspacePress = viewModel::onBackspace,
                    onClearPress = viewModel::onClear,
                    onCurrencyPress = viewModel::onMoneda,
                    onBottomBarSelect = viewModel::onBottomBarSelect
                )
            }

            FaseApp.ESCANER -> ColdScreenFrame {
                ScannerContent(scannerState, scannerViewModel, viewModel, onPickPhoto)
            }

            FaseApp.COLECCION -> ColdScreenFrame {
                ColeccionContent(scannerState, scannerViewModel, viewModel, onPickPhoto)
            }

            FaseApp.FALLING, FaseApp.SETTLED -> HomeContent(state, viewModel, showBottomBar = true)
        }
    }
}

// [CONTENIDO DEL ESCÁNER + SUS MODALES]
@Composable
private fun ScannerContent(
    scannerState: ScannerUiState,
    scannerViewModel: ScannerViewModel,
    ratesViewModel: RatesViewModel,
    onPickPhoto: () -> Unit
) {
    val fondo: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().background(ColdPalette.AbyssNavy))
    }

    when (scannerState.modal) {
        ScannerModal.SCAN_RATE -> ModalScanRateConversion(
            detectedAmount = scannerState.scanAmount,
            selectedCurrency = scannerState.scanCurrency,
            conversions = scannerState.scanConversions,
            onAmountChange = scannerViewModel::onScanAmountChange,
            onCurrencyChange = scannerViewModel::onScanCurrencyChange,
            onClose = scannerViewModel::cerrarModal,
            blurredBackground = fondo
        )

        ScannerModal.PRODUCT_CAPTURE -> ModalProductCaptureSave(
            productTitle = scannerState.productTitle,
            priceInput = scannerState.productPrice,
            selectedCurrency = scannerState.productCurrency,
            convertedPreviewText = scannerState.productConversionPreview,
            capturedAtText = formatEpoch(scannerState.productCapturedAt),
            locationLabel = scannerState.productLocation,
            photoPreviewSlot = {
                scannerState.productPhoto?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            onTitleChange = scannerViewModel::onProductTitleChange,
            onPriceChange = scannerViewModel::onProductPriceChange,
            onCurrencyChange = scannerViewModel::onProductCurrencyChange,
            onSaveProduct = scannerViewModel::onSaveProduct,
            onClose = scannerViewModel::cerrarModal,
            blurredBackground = fondo
        )

        ScannerModal.PRODUCT_DETAIL -> ProductDetailModal(scannerState, scannerViewModel, fondo)

        ScannerModal.PRODUCT_EDIT -> ProductEditModal(scannerState, scannerViewModel, onPickPhoto, fondo)

        null -> ScannerScreen(
            state = scannerState,
            onModeSelect = scannerViewModel::onModeSelect,
            onToggleFlash = scannerViewModel::onToggleFlash,
            onCameraPermissionChanged = scannerViewModel::onCameraPermissionChanged,
            onEscanear = scannerViewModel::escanear,
            onFotoCapturada = scannerViewModel::onFotoCapturada,
            onOpenFullCollection = ratesViewModel::navegarAColeccion,
            onSavedItemClick = scannerViewModel::onSavedItemClick,
            onBottomBarSelect = ratesViewModel::onBottomBarSelect
        )
    }
}

// [CONTENIDO DE LA COLECCIÓN + DETALLE/EDICIÓN]
@Composable
private fun ColeccionContent(
    scannerState: ScannerUiState,
    scannerViewModel: ScannerViewModel,
    ratesViewModel: RatesViewModel,
    onPickPhoto: () -> Unit
) {
    val fondo: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxSize().background(ColdPalette.AbyssNavy))
    }

    when (scannerState.modal) {
        ScannerModal.PRODUCT_DETAIL -> ProductDetailModal(scannerState, scannerViewModel, fondo)

        ScannerModal.PRODUCT_EDIT -> ProductEditModal(scannerState, scannerViewModel, onPickPhoto, fondo)

        else -> SavedProductsCollectionScreen(
            items = scannerState.allItems,
            onBack = ratesViewModel::volverAlEscaner,
            onItemClick = scannerViewModel::onSavedItemClick,
            onDeleteItem = scannerViewModel::onDeleteItem,
            onBottomBarSelect = ratesViewModel::onBottomBarSelect
        )
    }
}

@Composable
private fun ProductDetailModal(
    scannerState: ScannerUiState,
    scannerViewModel: ScannerViewModel,
    fondo: @Composable () -> Unit
) {
    scannerState.detalleItem?.let { item ->
        ModalProductDetail(
            item = item,
            photo = scannerState.detallePhoto,
            onEdit = scannerViewModel::onEditItem,
            onDelete = scannerViewModel::onDeleteDetalle,
            onClose = scannerViewModel::cerrarModal,
            blurredBackground = fondo
        )
    }
}

@Composable
private fun ProductEditModal(
    scannerState: ScannerUiState,
    scannerViewModel: ScannerViewModel,
    onPickPhoto: () -> Unit,
    fondo: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ModalProductEdit(
        title = scannerState.editTitle,
        price = scannerState.editPrice,
        currency = scannerState.editCurrency,
        conversionPreview = scannerState.editConversionPreview,
        photoPreviewSlot = {
            val bmp = scannerState.editPhoto ?: scannerState.detallePhoto
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = "Sin fotografía",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryText
                )
            }
        },
        onPickPhoto = onPickPhoto,
        onTitleChange = scannerViewModel::onEditTitleChange,
        onPriceChange = scannerViewModel::onEditPriceChange,
        onCurrencyChange = scannerViewModel::onEditCurrencyChange,
        onSave = scannerViewModel::onSaveEdit,
        onClose = scannerViewModel::cerrarModal,
        blurredBackground = fondo
    )
}

// [CONTENIDO DE INICIO]
@Composable
private fun HomeContent(
    state: RatesUiState,
    viewModel: RatesViewModel,
    showBottomBar: Boolean
) {
    ColdScreenFrame {
        Box(modifier = Modifier.fillMaxSize()) {
            MainRatesScreen(
                heroRate = mapHero(state.tasaHeroId, state.hero),
                rows = mapFilas(state.filas),
                isDropping = state.fase == FaseApp.FALLING,
                showBottomBar = showBottomBar,
                onHeroClick = viewModel::onHeroClick,
                onRowClick = { row ->
                    Moneda.entries.firstOrNull { it.name == row.id }?.let(viewModel::onRowClick)
                },
                onAccelerateDrop = viewModel::onUserInteractionDuringDrop,
                onBottomBarSelect = viewModel::onBottomBarSelect
            )

            state.errorGlobal?.let { mensaje ->
                ErrorBanner(
                    mensaje = mensaje,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

// [BANNER DE ERROR / ESTADO VACÍO]
@Composable
private fun ErrorBanner(mensaje: String, modifier: Modifier = Modifier) {
    val ext = LocalColdExtendedColors.current

    Surface(
        color = ext.rowSurface,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.primaryText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

// [OPCIONES DE TASA FAVORITA]
@Composable
private fun favoriteOptions(): List<FavoriteRateOptionUi> =
    TasaHeroId.entries.map { FavoriteRateOptionUi(it.name, it.symbol, it.title) }
