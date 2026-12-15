package com.example.dolar.ui.scanner

import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

// [FRAME CAPTURADO]
// Propósito: Retener el último bitmap del analizador junto a su rotación para construir el InputImage.
private data class Frame(val bitmap: Bitmap, val rotation: Int)

// [PANTALLA DE ESCÁNER]
// Propósito: Mostrar la vista previa de cámara y permitir capturar un monto vía OCR.
// Conecta con: AmountRecognizer (ML Kit) en el ViewModel y la inyección del monto en ComposeD.
@Composable
fun ScannerScreen(
    onEscanear: (InputImage) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val lastFrame = remember { AtomicReference<Frame?>(null) }

    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    DisposableEffect(Unit) {
        imageAnalysis.setAnalyzer(executor) { proxy ->
            lastFrame.set(Frame(proxy.toRgbaBitmap(), proxy.imageInfo.rotationDegrees))
            proxy.close()
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder()
                .build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
            )
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { future.get().unbindAll() }
            imageAnalysis.clearAnalyzer()
            executor.shutdown()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(ColdPalette.AbyssNavy)) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScannerAction(
                label = "Escanear",
                isPrimary = true,
                onClick = { lastFrame.get()?.let { onEscanear(InputImage.fromBitmap(it.bitmap, it.rotation)) } }
            )
            ScannerAction(
                label = "Cancelar",
                isPrimary = false,
                onClick = onCancel
            )
        }
    }
}

// [ACCIÓN DEL ESCÁNER]
// Propósito: Botón estilizado consistente con la paleta fría.
@Composable
private fun ScannerAction(
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (isPrimary) ColdPalette.IceSurface else ext.rowSurface)
            .border(
                1.dp,
                if (isPrimary) ext.highlightAccent else ColdPalette.GlacialBorder,
                MaterialTheme.shapes.medium
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (isPrimary) ext.highlightAccent else ext.primaryText
        )
    }
}

// [CONVERSIÓN RGBA -> BITMAP]
// Propósito: Copiar el buffer RGBA del ImageProxy a un Bitmap (desacopla del ciclo de vida del Image).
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
