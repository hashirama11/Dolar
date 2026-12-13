package com.example.dolar.ui.compose

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val vesFormatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("es", "VE")))

fun formatVes(value: Double): String = vesFormatter.format(value)

fun formatSignedPercent(value: Double): String {
    val sign = if (value > 0) "+" else ""
    return "$sign${vesFormatter.format(value)}%"
}