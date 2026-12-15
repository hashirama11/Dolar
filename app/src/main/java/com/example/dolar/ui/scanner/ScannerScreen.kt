package com.example.dolar.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.dolar.ui.home.ComposeCBottomBar
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.ScannedProductItemUi
import com.example.dolar.ui.model.ScannerCaptureMode
import com.example.dolar.ui.model.ScannerUiState
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

private data class Frame(val bitmap: Bitmap, val rotation: Int)

// [PANTALLA DE ESCÁNER: VISOR CÁMARA + CONTROLES + ÚLTIMOS GUARDADOS + COMPOSE C]
@Composable
fun ScannerScreen(
    state: ScannerUiState,
    onModeSelect: (ScannerCaptureMode) -> Unit,
    onToggleFlash: () -> Unit,
    onCameraPermissionChanged: (Boolean) -> Unit,
    onEscanear: (Bitmap) -> Unit,
    onFotoCapturada: (Bitmap) -> Unit,
    onOpenFullCollection: () -> Unit,
    onSavedItemClick: (ScannedProductItemUi) -> Unit,
    onBottomBarSelect: (BottomBarDestination) -> Unit,
    showBottomBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onCameraPermissionChanged(granted) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // Cámara CameraX: Preview + ImageAnalysis (OCR) + ImageCapture (foto)
    val previewView = remember { PreviewView(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val lastFrame = remember { AtomicReference<Frame?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    }
    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        onCameraPermissionChanged(granted)
    }

    DisposableEffect(Unit) {
        imageAnalysis.setAnalyzer(executor) { proxy ->
            lastFrame.set(Frame(proxy.toRgbaBitmap(), proxy.imageInfo.rotationDegrees))
            proxy.close()
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis,
                imageCapture
            )
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { future.get().unbindAll() }
            imageAnalysis.clearAnalyzer()
            executor.shutdown()
        }
    }

    fun disparar() {
        when (state.captureMode) {
            ScannerCaptureMode.RATE_SCAN -> {
                lastFrame.get()?.let { frame ->
                    val pre = preprocesarPrecio(frame.bitmap)
                    onEscanear(pre)
                }
            }

            ScannerCaptureMode.PRODUCT_CAPTURE -> {
                imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val bitmap = image.toJpegBitmap()
                        image.close()
                        ContextCompat.getMainExecutor(context).execute {
                            bitmap?.let(onFotoCapturada)
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        // sin acción por ahora
                    }
                })
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColdPalette.AbyssNavy)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Escáner de Tasas y Precios",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.primaryText
                    )
                    Text(
                        text = if (state.hasCameraPermission) "Cámara activa • Listo para capturar"
                        else "Permiso de cámara requerido",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.hasCameraPermission) ext.referenceAccent else ext.secondaryText
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleFlash,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ext.rowSurface)
                    ) {
                        Icon(
                            imageVector = if (state.isFlashOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                            contentDescription = "Linterna",
                            tint = if (state.isFlashOn) ext.highlightAccent else ext.primaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenFullCollection,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ext.rowSurface)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CollectionsBookmark,
                            contentDescription = "Colección guardada",
                            tint = ext.referenceAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Visor de cámara + marco guía
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(ext.poolSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center
            ) {
                if (state.hasCameraPermission) {
                    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

                    // Marco guía solo en modo Capturar Tasa (en foto no tiene sentido)
                    if (state.captureMode == ScannerCaptureMode.RATE_SCAN) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(150.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(ColdPalette.CyanGlowSoft.copy(alpha = 0.14f))
                                .border(2.dp, ext.highlightAccent, MaterialTheme.shapes.medium),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Text(
                                text = "Alinea el precio dentro del marco",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.primaryText,
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(ColdPalette.AbyssNavy.copy(alpha = 0.78f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Activa la cámara para escanear tasas o fotografiar productos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.primaryText
                        )
                        Box(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .background(ext.highlightAccent)
                                .clickable { cameraLauncher.launch(Manifest.permission.CAMERA) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Conceder permiso de cámara",
                                style = MaterialTheme.typography.titleMedium,
                                color = ColdPalette.AbyssNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Selector de modo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScannerModePill(
                    title = "Capturar Precio",
                    subtitle = "Conversión al instante",
                    icon = Icons.Outlined.QrCodeScanner,
                    selected = state.captureMode == ScannerCaptureMode.RATE_SCAN,
                    onClick = { onModeSelect(ScannerCaptureMode.RATE_SCAN) },
                    modifier = Modifier.weight(1f)
                )
                ScannerModePill(
                    title = "Capturar Producto",
                    subtitle = "Guardar con precio y lugar",
                    icon = Icons.Outlined.PhotoCamera,
                    selected = state.captureMode == ScannerCaptureMode.PRODUCT_CAPTURE,
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) !=
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                        onModeSelect(ScannerCaptureMode.PRODUCT_CAPTURE)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Disparador
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(ColdPalette.CyanGlowSoft)
                        .border(2.dp, ext.highlightAccent, CircleShape)
                        .clickable(onClick = ::disparar),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(ext.highlightAccent)
                    )
                }
            }

            // Tira últimos guardados
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ÚLTIMOS GUARDADOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                    Text(
                        text = "Ver todos (${state.totalCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.highlightAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onOpenFullCollection)
                    )
                }

                if (state.recentItems.isEmpty()) {
                    Text(
                        text = "Aún no hay productos guardados en el dispositivo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(state.recentItems, key = { it.id }) { item ->
                            SavedProductMiniCard(item = item, onClick = { onSavedItemClick(item) })
                        }
                    }
                }
            }
        }

        if (showBottomBar) {
            ComposeCBottomBar(
                selectedDestination = BottomBarDestination.SCANNER,
                onSelect = onBottomBarSelect,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ScannerModePill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current
    val bg = if (selected) ColdPalette.IceSurface else ext.rowSurface
    val border = if (selected) ext.highlightAccent else ColdPalette.GlacialBorder

    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(bg)
            .border(1.5.dp, border, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (selected) ext.highlightAccent else ext.secondaryText,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ext.primaryText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SavedProductMiniCard(item: ScannedProductItemUi, onClick: () -> Unit) {
    val ext = LocalColdExtendedColors.current

    Surface(
        modifier = Modifier
            .width(168.dp)
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, ColdPalette.GlacialBorder.copy(alpha = 0.7f), MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = ext.rowSurface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.originalPriceText,
                style = MaterialTheme.typography.labelSmall,
                color = ext.primaryText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.convertedUsdHistoricalText,
                style = MaterialTheme.typography.titleMedium,
                color = ext.referenceAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.capturedAtText} • ${item.locationLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// [PANTALLA DE COLECCIÓN LOCAL]
@Composable
fun SavedProductsCollectionScreen(
    items: List<ScannedProductItemUi>,
    onBack: () -> Unit,
    onItemClick: (ScannedProductItemUi) -> Unit,
    onDeleteItem: (String) -> Unit,
    onBottomBarSelect: (BottomBarDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColdPalette.AbyssNavy)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver al escáner",
                    tint = ext.primaryText
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Colección Guardada",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.primaryText
                )
                Text(
                    text = "${items.size} registros en dispositivo",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(items, key = { it.id }) { item ->
                Surface(
                    color = ext.rowSurface,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium)
                        .clickable { onItemClick(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title.ifBlank { "Producto capturado" },
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.primaryText
                            )
                            Text(
                                text = "${item.originalPriceText}  →  ${item.convertedUsdHistoricalText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.referenceAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${item.appliedRateNote} • ${item.capturedAtText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = ext.highlightAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = item.locationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteItem(item.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Eliminar registro",
                                tint = ext.secondaryText
                            )
                        }
                    }
                }
            }
        }

        ComposeCBottomBar(
            selectedDestination = BottomBarDestination.SCANNER,
            onSelect = onBottomBarSelect,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun ImageProxy.toRgbaBitmap(): Bitmap {
    val plane = planes[0]
    val buffer = plane.buffer
    val pixelStride = plane.pixelStride
    val rowStride = plane.rowStride
    val rowPadding = rowStride - pixelStride * width
    val paddedWidth = width + rowPadding / pixelStride
    val bitmap = Bitmap.createBitmap(paddedWidth, height, Bitmap.Config.ARGB_8888)
    bitmap.copyPixelsFromBuffer(buffer)
    return if (paddedWidth == width) bitmap else Bitmap.createBitmap(bitmap, 0, 0, width, height)
}

/** Decodifica un ImageProxy JPEG (foto capturada) y aplica la rotación del sensor. */
private fun ImageProxy.toJpegBitmap(): Bitmap? {
    val buffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val rotation = imageInfo.rotationDegrees
    if (rotation == 0) return decoded
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
}

/**
 * Preprocesa el frame para OCR: recorta la ROI central (zona del marco guía) y binariza
 * (umbral sobre luminancia) para eliminar ruido de fondo y mejorar el reconocimiento.
 */
private fun preprocesarPrecio(src: Bitmap): Bitmap {
    val w = src.width
    val h = src.height
    val roiW = (w * 0.76f).toInt().coerceAtLeast(1)
    val roiH = (h * 0.50f).toInt().coerceAtLeast(1)
    val x = (w - roiW) / 2
    val y = (h - roiH) / 2
    val roi = Bitmap.createBitmap(src, x, y, roiW, roiH)

    val out = Bitmap.createBitmap(roiW, roiH, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(roiW * roiH)
    roi.getPixels(pixels, 0, roiW, 0, 0, roiW, roiH)
    for (i in pixels.indices) {
        val p = pixels[i]
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        val lum = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        pixels[i] = if (lum > 160) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
    }
    out.setPixels(pixels, 0, roiW, 0, 0, roiW, roiH)
    return out
}
