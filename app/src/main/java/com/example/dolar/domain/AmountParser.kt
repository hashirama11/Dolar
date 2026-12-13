package com.example.dolar.domain

/**
 * Parsea un monto numérico desde el texto crudo que devuelve el OCR.
 *
 * Reglas (cubren los formatos habituales de Venezuela e internacionales):
 * - Toma la primera secuencia de dígitos/separadores del texto.
 * - Ambos '.' y ',': el último separador es el decimal y el otro son miles.
 *   `1.234,56` → 1234.56 · `1,234.56` → 1234.56
 * - Solo ',': decimal → `1234,56` → 1234.56 · `1,234` → 1.234
 * - Solo '.': miles si hay exactamente 3 dígitos tras el último punto
 *   `1.234` → 1234; si no, decimal `12.34` → 12.34
 * - Espacios: miles → `1 234,56` → 1234.56
 */
object AmountParser {

    private val numberRegex = Regex("""\d[\d.,\s]*""")

    fun parse(raw: String): Double? {
        val token = numberRegex.find(raw)?.value?.trim() ?: return null
        val normalized = normalize(token).trimEnd('.', ',')
        return normalized.toDoubleOrNull()
    }

    private fun normalize(token: String): String {
        var t = token.replace(" ", "")
        val lastComma = t.lastIndexOf(',')
        val lastDot = t.lastIndexOf('.')

        when {
            lastComma >= 0 && lastDot >= 0 -> {
                t = if (lastComma > lastDot) {
                    t.replace(".", "").replace(',', '.')
                } else {
                    t.replace(",", "")
                }
            }
            lastComma >= 0 -> t = t.replace(',', '.')
            lastDot >= 0 -> {
                val digitsAfter = t.length - lastDot - 1
                if (digitsAfter == 3) t = t.replace(".", "")
            }
        }
        return t
    }
}
