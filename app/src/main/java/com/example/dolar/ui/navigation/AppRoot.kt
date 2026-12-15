package com.example.dolar.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dolar.ui.RatesViewModel
import com.example.dolar.ui.calculator.CalculatorScreen
import com.example.dolar.ui.common.ColdScreenFrame
import com.example.dolar.ui.home.MainRatesScreen
import com.example.dolar.ui.mappers.mapDetalle
import com.example.dolar.ui.mappers.mapFilas
import com.example.dolar.ui.mappers.mapHero
import com.example.dolar.ui.modals.ModalAaFavoriteRate
import com.example.dolar.ui.modals.ModalBbRateDetail
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.FaseApp
import com.example.dolar.ui.model.FavoriteRateOptionUi
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.RatesUiState
import com.example.dolar.ui.model.TasaHeroId
import com.example.dolar.ui.scanner.ScannerScreen
import com.example.dolar.ui.theme.ColdRatesTheme
import com.example.dolar.ui.theme.LocalColdExtendedColors

// [RAÍZ DE LA APP]
// Propósito: Orquestar la navegación de primer nivel según FaseApp, los modales y el estado global.
// Conecta con: RatesViewModel (única fuente de estado) y todas las pantallas/composables.
@Composable
fun AppRoot(viewModel: RatesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Ciclo de vida: pausa el sondeo en background y refresca al volver a primer plano.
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

            FaseApp.ESCANER -> ScannerScreen(
                onEscanear = viewModel::escanear,
                onCancel = { viewModel.onBottomBarSelect(BottomBarDestination.HOME) }
            )

            FaseApp.FALLING, FaseApp.SETTLED -> HomeContent(state, viewModel, showBottomBar = true)
        }
    }
}

// [CONTENIDO DE INICIO]
// Propósito: Componer la vista base (A+B+C) con su estado y el banner de error global.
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
// Propósito: Mostrar un aviso global (p. ej. "Sin datos aún") sin romper la vista base.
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
// Propósito: Derivar las opciones del selector desde el catálogo TasaHeroId.
@Composable
private fun favoriteOptions(): List<FavoriteRateOptionUi> =
    TasaHeroId.entries.map { FavoriteRateOptionUi(it.name, it.symbol, it.title) }
