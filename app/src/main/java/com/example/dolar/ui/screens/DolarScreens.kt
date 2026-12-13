package com.example.dolar.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.dolar.ui.DolarViewModel
import com.example.dolar.ui.components.CurrencySegmentedSwitch
import com.example.dolar.ui.components.OfflineStatusPill
import com.example.dolar.ui.components.P2pMarketWidget
import com.example.dolar.ui.components.RateTileWidget
import com.example.dolar.ui.components.TripleConversionList
import com.example.dolar.ui.model.CurrencyType
import com.example.dolar.ui.model.OfflineRatesState
import com.example.dolar.ui.model.computeConversions
import com.example.dolar.ui.model.formatAmount
import com.example.dolar.ui.model.formatSignedPercent
import com.example.dolar.ui.model.formatVes
import com.example.dolar.ui.model.toDomain
import com.example.dolar.ui.navigation.CentralScannerBottomBar
import com.example.dolar.ui.navigation.DolarRoute
import com.example.dolar.ui.theme.DolarTheme
import com.example.dolar.ui.theme.HeroAmountStyle
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun DolarMainShell(viewModel: DolarViewModel) {
    val ratesState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentRoute by remember { mutableStateOf(DolarRoute.RATES) }

    // Polling: solo en primer plano (RESUMED). P2P 60s, paralelo 5min, oficial diario (vía cache).
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.refreshAll()
            var tick = 0
            while (isActive) {
                delay(60_000L)
                tick++
                viewModel.refreshP2P()
                if (tick % 5 == 0) {
                    viewModel.refreshParalelo()
                    viewModel.refreshOficial()
                }
            }
        }
    }

    Scaffold(
        containerColor = DolarTheme.colors.background,
        bottomBar = {
            CentralScannerBottomBar(
                currentRoute = currentRoute,
                onSelectRoute = { currentRoute = it }
            )
        }
    ) { innerPadding ->
        when (currentRoute) {
            DolarRoute.RATES -> RatesScreen(rates = ratesState, contentPadding = innerPadding)
            DolarRoute.CALCULATOR -> CalculatorScreen(rates = ratesState, contentPadding = innerPadding)
            DolarRoute.SCAN -> ScannerScreen(rates = ratesState, viewModel = viewModel, contentPadding = innerPadding)
        }
    }
}

@Composable
fun RatesScreen(
    rates: OfflineRatesState,
    contentPadding: PaddingValues = PaddingValues()
) {
    val colors = DolarTheme.colors
    val spacing = DolarTheme.spacing

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.lg,
            bottom = contentPadding.calculateBottomPadding() + spacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tasas",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )
                OfflineStatusPill(
                    label = rates.lastLocalSyncLabel,
                    isStaleWarning = rates.isStaleWarning
                )
            }
        }

        if (rates.dollarOfficial != null || rates.dollarParallel != null) {
            item {
                Text(
                    text = "Dólar (USD)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    RateTileWidget(
                        title = "Oficial (BCV)",
                        valueFormatted = rates.dollarOfficial?.let { formatVes(it.averageVes) } ?: "—",
                        updatedLabel = rates.dollarOfficial?.updatedAtLabel ?: "—",
                        accentColor = colors.officialAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RateTileWidget(
                        title = "Paralelo",
                        valueFormatted = rates.dollarParallel?.let { formatVes(it.averageVes) } ?: "—",
                        updatedLabel = rates.dollarParallel?.updatedAtLabel ?: "—",
                        accentColor = colors.parallelAccent,
                        badgeText = rates.dollarParallel?.gapPercent?.let { formatSignedPercent(it) },
                        badgeContainerColor = colors.parallelContainer,
                        badgeTextColor = colors.onParallelContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (rates.euroOfficial != null || rates.euroParallel != null) {
            item {
                Text(
                    text = "Euro (EUR)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(spacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    RateTileWidget(
                        title = "Oficial",
                        valueFormatted = rates.euroOfficial?.let { formatVes(it.averageVes) } ?: "—",
                        updatedLabel = rates.euroOfficial?.updatedAtLabel ?: "—",
                        accentColor = colors.officialAccent,
                        modifier = Modifier.weight(1f)
                    )
                    RateTileWidget(
                        title = "Paralelo",
                        valueFormatted = rates.euroParallel?.let { formatVes(it.averageVes) } ?: "—",
                        updatedLabel = rates.euroParallel?.updatedAtLabel ?: "—",
                        accentColor = colors.parallelAccent,
                        badgeText = rates.euroParallel?.gapPercent?.let { formatSignedPercent(it) },
                        badgeContainerColor = colors.parallelContainer,
                        badgeTextColor = colors.onParallelContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        rates.p2pMarket?.let { market ->
            item {
                P2pMarketWidget(market = market)
            }
        }
    }
}

@Composable
fun CalculatorScreen(
    rates: OfflineRatesState,
    contentPadding: PaddingValues = PaddingValues()
) {
    val colors = DolarTheme.colors
    val spacing = DolarTheme.spacing

    var rawInput by remember { mutableStateOf("100") }
    var fromCurrency by remember { mutableStateOf(CurrencyType.USD) }
    var toCurrency by remember { mutableStateOf(CurrencyType.VES) }

    val numericAmount = rawInput.replace(",", ".").toDoubleOrNull() ?: 0.0
    val conversions = remember(numericAmount, fromCurrency, toCurrency, rates) {
        computeConversions(numericAmount, fromCurrency.toDomain(), toCurrency.toDomain(), rates)
    }

    fun selectFrom(currency: CurrencyType) {
        fromCurrency = currency
        if (toCurrency == currency) {
            toCurrency = if (currency == CurrencyType.USD) CurrencyType.VES else CurrencyType.USD
        }
    }

    fun selectTo(currency: CurrencyType) {
        toCurrency = currency
        if (fromCurrency == currency) {
            fromCurrency = if (currency == CurrencyType.USD) CurrencyType.VES else CurrencyType.USD
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.lg,
            bottom = contentPadding.calculateBottomPadding() + spacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Calculadora",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )
                OfflineStatusPill(
                    label = rates.lastLocalSyncLabel,
                    isStaleWarning = rates.isStaleWarning
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                        .padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Text(
                        text = "De",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    CurrencySegmentedSwitch(
                        selectedCurrency = fromCurrency,
                        onSelectCurrency = ::selectFrom
                    )

                    Text(
                        text = "A",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    CurrencySegmentedSwitch(
                        selectedCurrency = toCurrency,
                        onSelectCurrency = ::selectTo
                    )

                    TextField(
                        value = rawInput,
                        onValueChange = { updated ->
                            if (updated.length <= 15 && updated.all { it.isDigit() || it == '.' || it == ',' }) {
                                rawInput = updated
                            }
                        },
                        textStyle = HeroAmountStyle.copy(color = colors.onSurface),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        leadingIcon = {
                            Text(
                                text = fromCurrency.symbol,
                                style = HeroAmountStyle.copy(color = colors.officialAccent)
                            )
                        },
                        trailingIcon = {
                            if (rawInput.isNotEmpty()) {
                                IconButton(onClick = { rawInput = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpiar monto",
                                        tint = colors.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = colors.officialAccent,
                            unfocusedIndicatorColor = colors.border,
                            cursorColor = colors.officialAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("10", "50", "100", "500").forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceVariant.copy(alpha = 0.7f))
                                    .clickable { rawInput = preset }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${fromCurrency.symbol}$preset",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Conversión simultánea (offline)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            TripleConversionList(items = conversions)
        }
    }
}

@Composable
fun ScannerScreen(
    rates: OfflineRatesState,
    viewModel: DolarViewModel,
    contentPadding: PaddingValues = PaddingValues()
) {
    val colors = DolarTheme.colors
    val spacing = DolarTheme.spacing
    val context = LocalContext.current

    var scannedCurrency by remember { mutableStateOf(CurrencyType.USD) }
    var detectedAmount by remember { mutableStateOf<Double?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }

    val targetCurrency = if (scannedCurrency == CurrencyType.VES) CurrencyType.USD else CurrencyType.VES
    val conversions = remember(detectedAmount, scannedCurrency, rates) {
        detectedAmount?.let { computeConversions(it, scannedCurrency.toDomain(), targetCurrency.toDomain(), rates) }
            ?: emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E131A))
            .padding(bottom = contentPadding.calculateBottomPadding())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.lg, vertical = spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Escanear monto",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }

        // Viewfinder con cámara + selector de moneda + monto detectado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                CameraPreview(
                    recognizer = viewModel::recognize,
                    onAmountDetected = { detectedAmount = it },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = "Permiso de cámara requerido",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { permissionLauncher.launch(Manifest.permission.CAMERA) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyType.entries.forEach { currency ->
                        val active = currency == scannedCurrency
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (active) colors.scannerButtonBg else Color.White.copy(alpha = 0.18f)
                                )
                                .clickable { scannedCurrency = currency }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = currency.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) colors.scannerButtonFg else Color.White
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg)
                        .height(76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .border(2.dp, colors.scannerButtonBg, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = detectedAmount?.let { formatAmount(it, scannedCurrency) } ?: "Apuntando…",
                        style = HeroAmountStyle,
                        color = Color.White
                    )
                }
            }
        }

        // Panel inferior de resultados
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = spacing.lg, vertical = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = "Resultado del escaneo",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground
                )
                if (conversions.isEmpty()) {
                    Text(
                        text = "Apunta la cámara a un monto para convertirlo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                TripleConversionList(items = conversions)
            }
        }
    }
}

@Composable
private fun CameraPreview(
    recognizer: suspend (InputImage) -> Double?,
    onAmountDetected: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val analysisScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val processing = AtomicBoolean(false)
        var bound = false

        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    if (!processing.compareAndSet(false, true)) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        processing.set(false)
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    analysisScope.launch {
                        try {
                            recognizer(inputImage)?.let { amount ->
                                withContext(Dispatchers.Main) { onAmountDetected(amount) }
                            }
                        } finally {
                            processing.set(false)
                            imageProxy.close()
                        }
                    }
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
                bound = true
            }
        }, executor)

        onDispose {
            runCatching {
                if (cameraProviderFuture.isDone) cameraProviderFuture.get().unbindAll()
            }
            analysisScope.cancel()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
