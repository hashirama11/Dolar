package com.example.dolar.ui.compose


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.dolar.domain.RatesData
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.BackgroundLight
import com.example.dolar.ui.theme.EmeraldGreen
import com.example.dolar.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun RatesScreen(
    viewModel: RatesViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                viewModel.refreshRates()
                delay(60_000L)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        when (val state = uiState) {
            is RatesUiState.Loading -> {
                CircularProgressIndicator(
                    color = EmeraldGreen,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is RatesUiState.Error -> {
                ErrorContent(
                    message = state.message,
                    onRetry = { viewModel.refreshRates() },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is RatesUiState.Success -> {
                RatesSuccessContent(
                    data = state.data,
                    onRefresh = { viewModel.refreshRates() }
                )
            }
        }
    }
}

@Composable
private fun RatesSuccessContent(
    data: RatesData,
    onRefresh: () -> Unit
) {
    // Reemplaza estos accesos por las propiedades reales de tu RatesData
    val bestRateValue = data.best.buyRate
    val bcvRateValue = data.bcv.rate
    val gapPctValue = data.brechaPct

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppHeader(onRefresh = onRefresh)

        Spacer(modifier = Modifier.height(8.dp))

        HeroRateDisplay(
            bestRate = formatVes(bestRateValue),
            bcvRate = formatVes(bcvRateValue),
            gapPercent = formatSignedPercent(gapPctValue)
        )

        Spacer(modifier = Modifier.height(8.dp))

        MarketRatesSection(
            binanceBuy = formatVes(data.binance.buyRate),
            binanceSell = formatVes(data.binance.sellRate),
            bybitBuy = formatVes(data.bybit.buyRate),
            bybitSell = formatVes(data.bybit.sellRate),
            bcvRate = formatVes(bcvRateValue)
        )

        CalculatorWidget(
            bestRateDouble = bestRateValue,
            bcvRateDouble = bcvRateValue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "usdt.com.ve • Actualizado ${data.capturedAt}",
            style = AppTypography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            style = AppTypography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
        ) {
            Text(text = "Reintentar")
        }
    }
}