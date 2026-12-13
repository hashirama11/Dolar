package com.example.dolar.ui

import androidx.lifecycle.ViewModel
import com.example.dolar.data.AmountRecognizer
import com.example.dolar.domain.BrechaCalculator
import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.domain.dolarapi.DolarApiRate
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import com.example.dolar.ui.model.OfflineRatesState
import com.example.dolar.ui.model.P2pMarketSnapshot
import com.example.dolar.ui.model.P2pVenueRate
import com.example.dolar.ui.model.RateSnapshot
import com.example.dolar.ui.model.formatTimestampLabel
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DolarViewModel @Inject constructor(
    private val dolarApiRepository: DolarApiRepository,
    private val usdtComRepository: UsdtComRepository,
    private val amountRecognizer: AmountRecognizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfflineRatesState())
    val uiState: StateFlow<OfflineRatesState> = _uiState.asStateFlow()

    private var usdOficial: DolarApiRate? = null
    private var usdParalelo: DolarApiRate? = null
    private var eurOficial: DolarApiRate? = null
    private var eurParalelo: DolarApiRate? = null
    private var p2p: UsdtRatesResponse? = null

    /** Consulta todas las fuentes (forzando el oficial). Se llama al arrancar y al volver a primer plano. */
    suspend fun refreshAll() {
        refreshOficialInternal(force = true)
        refreshParaleloInternal()
        refreshP2PInternal()
        publish()
    }

    suspend fun refreshP2P() {
        refreshP2PInternal()
        publish()
    }

    suspend fun refreshParalelo() {
        refreshParaleloInternal()
        publish()
    }

    /** Solo durante uso activo: usa el cache diario del oficial. */
    suspend fun refreshOficial() {
        refreshOficialInternal(force = false)
        publish()
    }

    suspend fun recognize(image: InputImage): Double? = amountRecognizer.recognize(image)

    private suspend fun refreshOficialInternal(force: Boolean) {
        usdOficial = runCatching { dolarApiRepository.getDolarOficial(force) }.getOrNull() ?: usdOficial
        eurOficial = runCatching { dolarApiRepository.getEuroOficial(force) }.getOrNull() ?: eurOficial
    }

    private suspend fun refreshParaleloInternal() {
        usdParalelo = runCatching { dolarApiRepository.getDolarParalelo() }.getOrNull() ?: usdParalelo
        eurParalelo = runCatching { dolarApiRepository.getEuroParalelo() }.getOrNull() ?: eurParalelo
    }

    private suspend fun refreshP2PInternal() {
        p2p = runCatching { usdtComRepository.getCurrentRates() }.getOrNull() ?: p2p
    }

    private fun publish() {
        _uiState.value = buildUiState()
    }

    private fun buildUiState(): OfflineRatesState {
        val officialUsd = usdOficial?.promedio
        val officialEur = eurOficial?.promedio

        val dollarOfficial = usdOficial?.let { RateSnapshot(it.promedio, formatTimestampLabel(it.fechaActualizacion)) }
        val dollarParallel = usdParalelo?.let {
            RateSnapshot(
                averageVes = it.promedio,
                updatedAtLabel = formatTimestampLabel(it.fechaActualizacion),
                gapPercent = officialUsd?.let { base -> BrechaCalculator.porcentaje(it.promedio, base) }
            )
        }
        val euroOfficial = eurOficial?.let { RateSnapshot(it.promedio, formatTimestampLabel(it.fechaActualizacion)) }
        val euroParallel = eurParalelo?.let {
            RateSnapshot(
                averageVes = it.promedio,
                updatedAtLabel = formatTimestampLabel(it.fechaActualizacion),
                gapPercent = officialEur?.let { base -> BrechaCalculator.porcentaje(it.promedio, base) }
            )
        }
        val p2pMarket = p2p?.data?.let { data ->
            val bestBuy = maxOf(data.binance.buyRate, data.bybit.buyRate)
            P2pMarketSnapshot(
                binance = P2pVenueRate("Binance", data.binance.buyRate, data.binance.sellRate),
                bybit = P2pVenueRate("Bybit", data.bybit.buyRate, data.bybit.sellRate),
                gapPercent = officialUsd?.let { BrechaCalculator.porcentaje(bestBuy, it) } ?: 0.0,
                updatedAtLabel = formatTimestampLabel(data.capturedAt)
            )
        }

        return OfflineRatesState(
            lastLocalSyncLabel = p2p?.data?.let { formatTimestampLabel(it.capturedAt) } ?: "Datos locales",
            isStaleWarning = false,
            dollarOfficial = dollarOfficial,
            dollarParallel = dollarParallel,
            euroOfficial = euroOfficial,
            euroParallel = euroParallel,
            p2pMarket = p2pMarket
        )
    }
}
