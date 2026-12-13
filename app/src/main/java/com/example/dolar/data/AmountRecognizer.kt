package com.example.dolar.data

import com.google.mlkit.vision.common.InputImage

/** Reconoce un monto numérico desde una imagen (on-device, sin red). */
interface AmountRecognizer {
    suspend fun recognize(image: InputImage): Double?
}
