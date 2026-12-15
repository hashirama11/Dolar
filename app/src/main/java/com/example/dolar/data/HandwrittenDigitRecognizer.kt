package com.example.dolar.data

import android.graphics.Bitmap
import android.graphics.Canvas
import kotlin.math.min
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reconoce un número manuscrito segmentando los dígitos (proyección de columnas) y clasificando
 * cada uno con el modelo MNIST. Devuelve null si no es confiable (fallback a OCR).
 */
@Singleton
class HandwrittenDigitRecognizer @Inject constructor(
    private val classifier: DigitClassifier
) {

    /** Reconoce un número a partir de un bitmap ya binarizado; null si no confiable. */
    fun reconocer(bitmap: Bitmap): Double? {
        if (!classifier.isAvailable()) return null

        val bloques = segmentar(bitmap)
        if (bloques.isEmpty() || bloques.size > 8) return null

        val resultados = mutableListOf<Pair<Int, Float>>()
        for (b in bloques) {
            resultados.add(classifier.classify(b))
        }
        val confianza = resultados.map { it.second }.average()
        if (confianza < 0.7f) return null

        val raw = resultados.joinToString("") { it.first.toString() }
        return parsearPrecio(raw)
    }

    /** Segmenta el bitmap binarizado en bloques (dígitos) por proyección de columnas. */
    private fun segmentar(bitmap: Bitmap): List<Bitmap> {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val colDark = IntArray(w)
        for (x in 0 until w) {
            var count = 0
            for (y in 0 until h) {
                if (esOscuro(pixels[y * w + x])) count++
            }
            colDark[x] = count
        }

        val bloques = mutableListOf<Pair<Int, Int>>()
        var i = 0
        while (i < w) {
            if (colDark[i] > 0) {
                val inicio = i
                while (i < w && colDark[i] > 0) i++
                bloques.add(inicio to (i - 1))
            } else {
                i++
            }
        }

        return bloques.map { (x0, x1) ->
            var y0 = h
            var y1 = 0
            for (y in 0 until h) {
                for (x in x0..x1) {
                    if (esOscuro(pixels[y * w + x])) {
                        if (y < y0) y0 = y
                        if (y > y1) y1 = y
                    }
                }
            }
            if (y1 < y0) y1 = y0
            val crop = Bitmap.createBitmap(bitmap, x0, y0, x1 - x0 + 1, y1 - y0 + 1)
            escalarACentrado(crop)
        }
    }

    /** Escala el dígito a 20x20 manteniendo aspecto y lo centra en 28x28 (formato MNIST). */
    private fun escalarACentrado(crop: Bitmap): Bitmap {
        val scale = min(20f / crop.width, 20f / crop.height)
        val newW = (crop.width * scale).toInt().coerceAtLeast(1)
        val newH = (crop.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(crop, newW, newH, true)
        val canvas = Bitmap.createBitmap(28, 28, Bitmap.Config.ARGB_8888)
        val c = Canvas(canvas)
        c.drawColor(0xFFFFFFFF.toInt())
        c.drawBitmap(scaled, ((28 - newW) / 2).toFloat(), ((28 - newH) / 2).toFloat(), null)
        return canvas
    }

    private fun esOscuro(p: Int): Boolean {
        val lum = 0.299 * ((p shr 16) and 0xFF) + 0.587 * ((p shr 8) and 0xFF) + 0.114 * (p and 0xFF)
        return lum < 128
    }

    /** Asume precios con 2 decimales: "1450" -> 14.50. */
    private fun parsearPrecio(raw: String): Double? {
        if (raw.isBlank() || raw.length > 10) return null
        val n = raw.toLongOrNull() ?: return null
        return n / 100.0
    }
}
