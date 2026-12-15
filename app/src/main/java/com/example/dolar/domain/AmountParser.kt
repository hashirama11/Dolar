package com.example.dolar.domain

/**
 * Parsea un monto numérico desde el texto crudo que devuelve el OCR.
 *
 * Mejoras sobre la versión anterior:
 * - Limpia letras que el OCR confunde con dígitos **solo en contexto numérico** (adyacente a un dígito).
 * - Captura todas las secuencias candidatas y elige la más plausible.
 * - Resuelve puntuación ambigua (punto y coma mixtos, varios separadores, "1.234.56").
 */
object AmountParser {

    private val numberRegex = Regex("""\d[\d.,\s]*""")

    fun parse(raw: String): Double? {
        val limpio = limpiarTexto(raw)
        val candidatos = numberRegex.findAll(limpio)
            .map { it.value.trim() }
            .mapNotNull { token -> normalizar(token)?.let { n -> token to n } }
            .toList()

        if (candidatos.isEmpty()) return null

        // Elige el candidato con más dígitos (el precio suele ser el número más significativo);
        // a igualdad de dígitos, el último del texto.
        val mejor = candidatos
            .withIndex()
            .maxWithOrNull(
                compareBy<IndexedValue<Pair<String, String>>> { it.value.first.count(Char::isDigit) }
                    .thenBy { it.index }
            )
            ?: return null

        return mejor.value.second.toDoubleOrNull()
    }

    /** Reemplaza letras confundibles por dígitos solo si están junto a un dígito. */
    private fun limpiarTexto(raw: String): String {
        val chars = raw.toCharArray()
        for (i in chars.indices) {
            val c = chars[i]
            val reemplazo = when (c) {
                'O', 'o', 'Q' -> '0'
                'I', 'l', '|' -> '1'
                'S', 's' -> '5'
                'B' -> '8'
                'Z', 'z' -> '2'
                'G' -> '6'
                else -> null
            }
            if (reemplazo != null) {
                val prevDigit = i > 0 && chars[i - 1].isDigit()
                val nextDigit = i < chars.lastIndex && chars[i + 1].isDigit()
                if (prevDigit || nextDigit) chars[i] = reemplazo
            }
        }
        return String(chars)
    }

    /** Normaliza un token numérico a un string parseable (el último separador es decimal). */
    private fun normalizar(token: String): String? {
        var t = token.replace(" ", "")
        if (t.isBlank()) return null

        val lastComma = t.lastIndexOf(',')
        val lastDot = t.lastIndexOf('.')

        when {
            lastComma >= 0 && lastDot >= 0 -> {
                t = if (lastComma > lastDot) {
                    // coma decimal, puntos miles → "1.234,56"
                    t.replace(".", "").replace(',', '.')
                } else {
                    // punto decimal, comas miles → "1,234.56"
                    t.replace(",", "")
                }
            }

            lastComma >= 0 -> {
                val comas = t.count { it == ',' }
                t = if (comas == 1) {
                    t.replace(',', '.')
                } else {
                    // varias comas: la última es decimal, las demás miles
                    val ultima = t.lastIndexOf(',')
                    t.substring(0, ultima).replace(",", "") + "." + t.substring(ultima + 1)
                }
            }

            lastDot >= 0 -> {
                val puntos = t.count { it == '.' }
                t = if (puntos == 1) {
                    val digitsAfter = t.length - lastDot - 1
                    // 3 dígitos tras el punto → miles; 1-2 → decimal
                    if (digitsAfter == 3) t.replace(".", "") else t
                } else {
                    // varios puntos: el último es decimal, los anteriores miles → "1.234.56"
                    val ultima = t.lastIndexOf('.')
                    t.substring(0, ultima).replace(".", "") + "." + t.substring(ultima + 1)
                }
            }
        }

        return t.trimEnd('.', ',').ifBlank { null }
    }
}
