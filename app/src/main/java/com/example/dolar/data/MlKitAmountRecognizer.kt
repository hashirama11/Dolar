package com.example.dolar.data

import android.graphics.Bitmap
import com.example.dolar.domain.AmountParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognizer
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Reconocimiento con ML Kit Text Recognition v2 (bundled, on-device). */
class MlKitAmountRecognizer @Inject constructor(
    private val textRecognizer: TextRecognizer
) : AmountRecognizer {

    override suspend fun recognize(bitmap: Bitmap): Double? {
        val image = InputImage.fromBitmap(bitmap, 0)
        val text = textRecognizer.process(image).await()
        return AmountParser.parse(text.text)
    }
}
