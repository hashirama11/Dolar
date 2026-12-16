package com.example.dolar.data

import android.graphics.Bitmap
import android.util.Log
import com.example.dolar.domain.AmountParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognizer
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Reconocimiento con ML Kit Text Recognition v2 (bundled, on-device), optimizado para texto impreso. */
class MlKitAmountRecognizer @Inject constructor(
    private val textRecognizer: TextRecognizer
) : AmountRecognizer {

    override suspend fun recognize(bitmap: Bitmap): Double? {
        val image = InputImage.fromBitmap(bitmap, 0)
        val text = textRecognizer.process(image).await()
        Log.d("DolarOCR", "raw=${text.text}")

        // Elige el bloque con dígitos más cercano al centro del visor (ignora ruido del fondo).
        val digitBlocks = text.textBlocks.filter { block -> block.text.any { it.isDigit() } }
        val raw = if (digitBlocks.isEmpty()) {
            text.text
        } else {
            val cx = image.width / 2f
            val cy = image.height / 2f
            val target = digitBlocks.minByOrNull { block ->
                val box = block.boundingBox
                if (box == null) Float.MAX_VALUE else {
                    val dx = box.centerX() - cx
                    val dy = box.centerY() - cy
                    dx * dx + dy * dy
                }
            }
            target?.text ?: text.text
        }

        var result = AmountParser.parse(raw)

        // Si el OCR no detectó separador pero la imagen tiene uno pequeño (punto/coma en la
        // línea base), forzar 2 decimales (caso "1450" leído donde en realidad era "14.50").
        if (result != null && !raw.contains('.') && !raw.contains(',')) {
            if (detectarSeparador(bitmap)) {
                val n = raw.filter { it.isDigit() }.toLongOrNull()
                if (n != null && n > 99) result = n / 100.0
            }
        }

        Log.d("DolarOCR", "parsed=$result")
        return result
    }

    /** Detecta si hay un componente conectado pequeño en la mitad inferior (el separador decimal). */
    private fun detectarSeparador(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val visited = BooleanArray(w * h)
        val areas = mutableListOf<Int>()

        for (y in h / 2 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                if (!visited[idx] && esOscuro(pixels[idx])) {
                    areas.add(floodFill(pixels, visited, x, y, w, h))
                }
            }
        }
        if (areas.isEmpty()) return false
        val maxArea = areas.maxOrNull() ?: 0
        return areas.any { it in 2..(maxArea / 8) }
    }

    private fun floodFill(pixels: IntArray, visited: BooleanArray, sx: Int, sy: Int, w: Int, h: Int): Int {
        val stack = ArrayDeque<Int>()
        var area = 0
        stack.addLast(sy * w + sx)
        visited[sy * w + sx] = true
        val dirs = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
        while (stack.isNotEmpty()) {
            val idx = stack.removeLast()
            area++
            val x = idx % w
            val y = idx / w
            for (d in dirs) {
                val nx = x + d[0]
                val ny = y + d[1]
                if (nx in 0 until w && ny in 0 until h) {
                    val ni = ny * w + nx
                    if (!visited[ni] && esOscuro(pixels[ni])) {
                        visited[ni] = true
                        stack.addLast(ni)
                    }
                }
            }
        }
        return area
    }

    private fun esOscuro(p: Int): Boolean {
        val lum = 0.299 * ((p shr 16) and 0xFF) + 0.587 * ((p shr 8) and 0xFF) + 0.114 * (p and 0xFF)
        return lum < 128
    }
}
