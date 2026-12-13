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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.dolar.domain.BcvRate
import com.example.dolar.domain.BestRate
import com.example.dolar.domain.ExchangeRate
import com.example.dolar.domain.RatesData
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.BackgroundLight
import com.example.dolar.ui.theme.DolarTheme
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

@Preview(showBackground = true)
@Composable
private fun RatesSuccessContentPreview() {
    DolarTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
        ) {
            RatesSuccessContent(
                data = RatesData(
                    binance = ExchangeRate(buyRate = 3001.25, sellRate = 3012.50, spread = 0.37),
                    bybit = ExchangeRate(buyRate = 2998.00, sellRate = 3008.00, spread = 0.33),
                    bcv = BcvRate(rate = 2850.00),
                    best = BestRate(source = "binance", buyRate = 3012.50),
                    brechaPct = 5.70,
                    capturedAt = "12/12/2026 18:00"
                ),
                onRefresh = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorContentPreview() {
    DolarTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight),
            contentAlignment = Alignment.Center
        ) {
            ErrorContent(
                message = "Error de conexión al obtener las tasas",
                onRetry = {}
            )
        }
    }
}