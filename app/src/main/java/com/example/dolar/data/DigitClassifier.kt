package com.example.dolar.data

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Clasificador de un dígito manuscrito (0-9) usando un modelo MNIST de TensorFlow Lite.
 * Entrada: 28x28 escala de grises; salida: 10 scores (índice = dígito).
 */
@Singleton
class DigitClassifier @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private companion object {
        const val MODEL = "mnist.tflite"
        const val SIZE = 28
    }

    private var interpreter: Interpreter? = null

    /** Verifica si el modelo está presente en assets. */
    fun isAvailable(): Boolean = runCatching {
        context.assets.openFd(MODEL).use { true }
    }.getOrDefault(false)

    /**
     * Clasifica un [bitmap] (ya recortado al dígito) devolviendo el dígito y su confianza (0..1).
     */
    fun classify(bitmap: Bitmap): Pair<Int, Float> {
        val model = interpreter ?: cargar()
        val resized = Bitmap.createScaledBitmap(bitmap, SIZE, SIZE, true)
        val input = FloatArray(SIZE * SIZE)
        val pixels = IntArray(SIZE * SIZE)
        resized.getPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE)
        for (i in pixels.indices) {
            val p = pixels[i]
            val lum = (0.299f * ((p shr 16) and 0xFF) +
                0.587f * ((p shr 8) and 0xFF) +
                0.114f * (p and 0xFF)) / 255f
            // MNIST usa dígito claro sobre fondo oscuro: invertimos la luminancia.
            input[i] = 1f - lum
        }
        val output = Array(1) { FloatArray(10) }
        model.run(input, output)
        val scores = output[0]
        val digit = scores.indices.maxByOrNull { scores[it] } ?: -1
        return digit to scores[digit]
    }

    private fun cargar(): Interpreter {
        val fd = context.assets.openFd(MODEL)
        val buffer = FileInputStream(fd.fileDescriptor).channel.map(
            FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength
        )
        return Interpreter(buffer).also { interpreter = it }
    }
}
