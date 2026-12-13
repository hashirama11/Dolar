package com.example.dolar.domain

/**
 * Cálculo local de la brecha cambiaria, sin depender del campo `brecha_pct` de la API.
 */
object BrechaCalculator {

    /**
     * Brecha porcentual entre un [valor] y su [base] oficial: ((valor - base) / base) * 100.
     */
    fun porcentaje(valor: Double, base: Double): Double =
        if (base == 0.0) 0.0 else ((valor - base) / base) * 100.0
}
