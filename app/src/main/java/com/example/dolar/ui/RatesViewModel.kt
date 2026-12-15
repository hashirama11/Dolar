package com.example.dolar.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dolar.data.AmountRecognizer
import com.example.dolar.domain.AmountParser
import com.example.dolar.domain.BrechaCalculator
import com.example.dolar.domain.ConversionRates
import com.example.dolar.domain.ConvertAmountUseCase
import com.example.dolar.domain.Currency
import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.FavoriteRateRepository
import com.example.dolar.domain.RateSource
import com.example.dolar.domain.RatesSnapshotProvider
import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.ui.mappers.formatValor
import com.example.dolar.ui.mappers.mapConversiones
import com.example.dolar.ui.model.AutoConversionItemUi
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.EstadoCalculadora
import com.example.dolar.ui.model.FaseApp
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.MonedaResumen
import com.example.dolar.ui.model.OrigenDato
import com.example.dolar.ui.model.RatesUiState
import com.example.dolar.ui.model.TasaHeroId
import com.example.dolar.ui.model.TasaUI
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Único productor de [RatesUiState]. Orquesta:
 *  - Fase 0: carga de favorita + snapshot offline + consulta prioritaria (hero + base de brecha).
 *  - Fase 1: consulta del resto de fuentes.
 *  - Fase 2: sondeo periódico con ventanas (P2P 60 s, paralelo 5 min, oficial diario).
 *  - Cálculo de conversión y navegación.
 */
@HiltViewModel
class RatesViewModel @Inject constructor(
    private val dolarApiRepository: DolarApiRepository,
    private val usdtComRepository: UsdtComRepository,
    private val convertAmountUseCase: ConvertAmountUseCase,
    private val snapshotProvider: RatesSnapshotProvider,
    private val favoriteRateRepository: FavoriteRateRepository,
    private val amountRecognizer: AmountRecognizer
) : ViewModel() {

    private companion object {
        const val TAG = "RatesVM"
        const val DROP_MS = 650L
        const val TICK_MS = 60_000L
        const val PARALELO_MS = 5 * 60_000L
        const val FOREGROUND_REFRESH_MS = 60_000L
    }

    private val _state = MutableStateFlow(RatesUiState())
    val state: StateFlow<RatesUiState> = _state.asStateFlow()

    // Estado de navegación / favorito / calculadora.
    private var tasaHeroId: TasaHeroId = TasaHeroId.DEFAULT
    private var detalleMoneda: Moneda? = null
    private var calculadora = EstadoCalculadora()
    private var disponible = true

    // Último snapshot persistido (respaldo offline) y valores en vivo de la sesión.
    private var snapshot: ConversionRates = ConversionRates()
    private val live = mutableMapOf<TasaHeroId, Double>()
    private val liveAlt = mutableMapOf<TasaHeroId, Double>()
    private val fechas = mutableMapOf<TasaHeroId, String>()
    private var bcv: Double? = null

    // Control de cadencia.
    private var lastParalelo = 0L
    private var lastRefresh = 0L
    private var dropJob: Job? = null
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            tasaHeroId = TasaHeroId.fromName(favoriteRateRepository.current())
            snapshot = snapshotProvider.snapshot()
            emitir(FaseApp.FALLING)
            refreshAll(force = true)
        }
        dropJob = viewModelScope.launch {
            delay(DROP_MS)
            if (_state.value.fase == FaseApp.FALLING) emitir(FaseApp.SETTLED)
        }
        startTimer()
    }

    // ---------- Estado / emisión ----------

    private fun emitir(fase: FaseApp? = null) {
        val tasas = buildTasas()
        val sinDatos = tasas.values.all { it.valor == null }
        _state.value = RatesUiState(
            fase = fase ?: _state.value.fase,
            tasaHeroId = tasaHeroId,
            hero = tasas[tasaHeroId],
            filas = buildFilas(tasas),
            disponible = disponible,
            errorGlobal = if (sinDatos) "Sin datos aún. Reintentando…" else null,
            detalleMoneda = detalleMoneda,
            calculadora = calculadora
        )
    }

    private fun valorEfectivo(id: TasaHeroId): Double? = live[id] ?: id.valor(snapshot)

    private fun origen(id: TasaHeroId): OrigenDato =
        if (live[id] != null) OrigenDato.LIVE else OrigenDato.PERSISTED

    private fun brecha(valor: Double?, base: Double?): Double? =
        if (valor == null || base == null) null else BrechaCalculator.porcentaje(valor, base)

    private fun buildTasas(): Map<TasaHeroId, TasaUI> = mapOf(
        TasaHeroId.USD_OFICIAL to TasaUI(
            valorEfectivo(TasaHeroId.USD_OFICIAL), fechas[TasaHeroId.USD_OFICIAL],
            origen(TasaHeroId.USD_OFICIAL), null
        ),
        TasaHeroId.USD_PARALELO to TasaUI(
            valorEfectivo(TasaHeroId.USD_PARALELO), fechas[TasaHeroId.USD_PARALELO],
            origen(TasaHeroId.USD_PARALELO),
            brecha(valorEfectivo(TasaHeroId.USD_PARALELO), valorEfectivo(TasaHeroId.USD_OFICIAL))
        ),
        TasaHeroId.EUR_OFICIAL to TasaUI(
            valorEfectivo(TasaHeroId.EUR_OFICIAL), fechas[TasaHeroId.EUR_OFICIAL],
            origen(TasaHeroId.EUR_OFICIAL), null
        ),
        TasaHeroId.EUR_PARALELO to TasaUI(
            valorEfectivo(TasaHeroId.EUR_PARALELO), fechas[TasaHeroId.EUR_PARALELO],
            origen(TasaHeroId.EUR_PARALELO),
            brecha(valorEfectivo(TasaHeroId.EUR_PARALELO), valorEfectivo(TasaHeroId.EUR_OFICIAL))
        ),
        TasaHeroId.USDT_P2P to TasaUI(
            valorEfectivo(TasaHeroId.USDT_P2P), fechas[TasaHeroId.USDT_P2P],
            origen(TasaHeroId.USDT_P2P),
            brecha(valorEfectivo(TasaHeroId.USDT_P2P), bcv),
            valorAlterno = liveAlt[TasaHeroId.USDT_P2P] ?: snapshot.usdP2pBuy
        )
    )

    private fun buildFilas(tasas: Map<TasaHeroId, TasaUI>): List<MonedaResumen> =
        Moneda.entries
            .filter { it.fuentes.isNotEmpty() } // excluye VES (moneda base, sin fila propia)
            .map { moneda ->
                MonedaResumen(
                    moneda = moneda,
                    tasas = TasaHeroId.entries
                        .filter { it.moneda == moneda }
                        .associateWith { tasas[it]!! }
                )
            }

    // ---------- Ciclo de carga ----------

    /** Refresca TODAS las fuentes en paralelo (arranque y retorno a primer plano). */
    private suspend fun refreshAll(force: Boolean) {
        coroutineScope {
            listOf(
                async { fetchUsdOficial(force) },
                async { fetchUsdParalelo() },
                async { fetchEurOficial(force) },
                async { fetchEurParalelo() },
                async { fetchP2p() }
            ).awaitAll()
        }
        lastParalelo = System.currentTimeMillis()
        lastRefresh = System.currentTimeMillis()
        actualizarDisponible()
    }

    /** Tick periódico (60 s) con ventanas por fuente: P2P siempre, paralelo cada 5 min, oficial diario. */
    private suspend fun refreshPeriodico() {
        val now = System.currentTimeMillis()
        fetchUsdOficial(force = false)
        fetchEurOficial(force = false)
        if (now - lastParalelo >= PARALELO_MS) {
            fetchUsdParalelo()
            fetchEurParalelo()
            lastParalelo = now
        }
        fetchP2p()
    }

    private fun startTimer() {
        if (timerJob != null) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MS)
                refreshPeriodico()
            }
        }
    }

    /** App vuelve a primer plano: refresca todo si pasó el umbral; reanuda el tick. */
    fun onAppForeground() {
        if (System.currentTimeMillis() - lastRefresh >= FOREGROUND_REFRESH_MS) {
            viewModelScope.launch { refreshAll(force = false) }
        }
        startTimer()
    }

    /** App pasa a background: pausa el sondeo. */
    fun onAppBackground() {
        timerJob?.cancel()
        timerJob = null
    }

    private suspend fun fetchUsdOficial(force: Boolean) {
        try {
            val r = dolarApiRepository.getDolarOficial(force)
            live[TasaHeroId.USD_OFICIAL] = r.promedio
            fechas[TasaHeroId.USD_OFICIAL] = r.fechaActualizacion
        } catch (e: Exception) {
            Log.w(TAG, "USD oficial falló (se conserva snapshot)", e)
        }
        emitir()
    }

    private suspend fun fetchUsdParalelo() {
        try {
            val r = dolarApiRepository.getDolarParalelo()
            live[TasaHeroId.USD_PARALELO] = r.promedio
            fechas[TasaHeroId.USD_PARALELO] = r.fechaActualizacion
        } catch (e: Exception) {
            Log.w(TAG, "USD paralelo falló", e)
        }
        emitir()
    }

    private suspend fun fetchEurOficial(force: Boolean) {
        try {
            val r = dolarApiRepository.getEuroOficial(force)
            live[TasaHeroId.EUR_OFICIAL] = r.promedio
            fechas[TasaHeroId.EUR_OFICIAL] = r.fechaActualizacion
        } catch (e: Exception) {
            Log.w(TAG, "EUR oficial falló", e)
        }
        emitir()
    }

    private suspend fun fetchEurParalelo() {
        try {
            val r = dolarApiRepository.getEuroParalelo()
            live[TasaHeroId.EUR_PARALELO] = r.promedio
            fechas[TasaHeroId.EUR_PARALELO] = r.fechaActualizacion
        } catch (e: Exception) {
            Log.w(TAG, "EUR paralelo falló", e)
        }
        emitir()
    }

    private suspend fun fetchP2p() {
        try {
            val d = usdtComRepository.getCurrentRates().data
            live[TasaHeroId.USDT_P2P] = minOf(d.binance.sellRate, d.bybit.sellRate)
            liveAlt[TasaHeroId.USDT_P2P] = maxOf(d.binance.buyRate, d.bybit.buyRate)
            bcv = d.bcv.rate
            fechas[TasaHeroId.USDT_P2P] = d.capturedAt
        } catch (e: Exception) {
            Log.w(TAG, "P2P falló", e)
        }
        emitir()
    }

    private suspend fun actualizarDisponible() {
        disponible = try {
            dolarApiRepository.isAvailable()
        } catch (_: Exception) {
            false
        }
        emitir()
    }

    // ---------- Interacción ----------

    /** Acelera el asentamiento de la caída inicial ante un toque/arrastre del usuario. */
    fun onUserInteractionDuringDrop() {
        dropJob?.cancel()
        if (_state.value.fase == FaseApp.FALLING) emitir(FaseApp.SETTLED)
    }

    fun onHeroClick() = emitir(FaseApp.MODAL_AA)

    fun onRowClick(moneda: Moneda) {
        detalleMoneda = moneda
        emitir(FaseApp.MODAL_BB)
    }

    fun cerrarModal() {
        detalleMoneda = null
        emitir(FaseApp.SETTLED)
    }

    fun setFavorita(id: String) {
        val nueva = TasaHeroId.fromName(id)
        if (nueva != tasaHeroId) {
            tasaHeroId = nueva
            viewModelScope.launch { favoriteRateRepository.save(nueva.name) }
        }
        emitir()
    }

    fun onBottomBarSelect(destino: BottomBarDestination) {
        when (destino) {
            BottomBarDestination.HOME -> emitir(FaseApp.SETTLED)
            BottomBarDestination.SCANNER -> emitir(FaseApp.ESCANER)
            BottomBarDestination.CALCULATOR -> emitir(FaseApp.CALCULADORA)
        }
    }

    // ---------- Calculadora ----------

    fun onDigit(digito: String) {
        if (digito == "." || digito == ",") {
            if (calculadora.monto.contains('.') || calculadora.monto.contains(',')) return
        }
        calculadora = calculadora.copy(monto = calculadora.monto + digito)
        emitir()
        recalcular()
    }

    fun onBackspace() {
        if (calculadora.monto.isNotEmpty()) {
            calculadora = calculadora.copy(monto = calculadora.monto.dropLast(1))
            emitir()
            recalcular()
        }
    }

    fun onClear() {
        calculadora = calculadora.copy(monto = "", resultados = emptyList())
        emitir()
    }

    fun onMoneda(moneda: Moneda) {
        calculadora = calculadora.copy(moneda = moneda)
        emitir()
        recalcular()
    }

    fun onMontoEscaneado(monto: Double) {
        val texto = if (monto == monto.toLong().toDouble()) monto.toLong().toString() else monto.toString()
        calculadora = calculadora.copy(monto = texto)
        emitir(FaseApp.CALCULADORA)
        recalcular()
    }

    /** Reconoce un monto desde un frame del escáner y, si es válido, salta a la calculadora. */
    fun escanear(image: InputImage) {
        viewModelScope.launch {
            val monto = amountRecognizer.recognize(image)
            if (monto != null) onMontoEscaneado(monto)
        }
    }

    private fun recalcular() {
        val moneda = calculadora.moneda ?: return
        val cantidad = AmountParser.parse(calculadora.monto) ?: run {
            calculadora = calculadora.copy(resultados = emptyList())
            emitir()
            return
        }
        viewModelScope.launch {
            val resultados = if (moneda == Moneda.VES) {
                convertirDesdeBs(cantidad)
            } else {
                convertirADivisa(cantidad, moneda)
            }
            calculadora = calculadora.copy(resultados = resultados)
            emitir()
        }
    }

    /** Divisa → Bs: resultados por fuente aplicable. */
    private suspend fun convertirADivisa(cantidad: Double, moneda: Moneda): List<AutoConversionItemUi> {
        val todas = convertAmountUseCase.convert(cantidad, moneda.currency, Currency.VES)
        return mapConversiones(todas.filter { it.source in moneda.fuentes })
    }

    /** Bs → divisas: una tarjeta por divisa con su fuente principal (Paralelo USD/EUR, P2P USDT). */
    private suspend fun convertirDesdeBs(cantidad: Double): List<AutoConversionItemUi> {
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
}
