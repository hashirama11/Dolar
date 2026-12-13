package com.example.dolar.data

import android.util.Log
import com.example.dolar.domain.AmountParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognizer
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Reconocimiento con ML Kit Text Recognition v2 (bundled, on-device). */
class MlKitAmountRecognizer @Inject constructor(
    private val textRecognizer: TextRecognizer
) : AmountRecognizer {

    override suspend fun recognize(image: InputImage): Double? {
        val text = textRecognizer.process(image).await()
        Log.d("DolarOCR", "raw=${text.text}")

        // Elige el bloque con dígitos más cercano al centro del visor (ignora ruido del fondo).
        val digitBlocks = text.textBlocks.filter { block -> block.text.any { it.isDigit() } }
        val result = if (digitBlocks.isEmpty()) {
            null
        } else {
            val cx = image.width / 2f
            val cy = image.height / 2f
            val target = digitBlocks.minByOrNull { block ->
                val box = block.boundingBox
                if (box == null) {
                    Float.MAX_VALUE
                } else {
                    val dx = box.centerX() - cx
                    val dy = box.centerY() - cy
                    dx * dx + dy * dy
                }
            }
            AmountParser.parse(target?.text ?: text.text)
        }

        Log.d("DolarOCR", "parsed=$result")
        return result
    }
}
