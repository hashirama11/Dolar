package com.example.dolar.data

import android.graphics.Bitmap

/** Reconoce un monto numérico desde una imagen binarizada (on-device, sin red). */
interface AmountRecognizer {
    suspend fun recognize(bitmap: Bitmap): Double?
}
