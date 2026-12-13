package com.example.dolar.domain

/** Conversión pura USD ↔ VES. `rate` = VES por 1 USD. */
object AmountConverter {

    fun convert(amount: Double, from: Currency, to: Currency, rate: Double): Double = when {
        rate <= 0.0 -> 0.0
        from == to -> amount
        from == Currency.USD -> amount * rate   // USD → VES
        else -> amount / rate                    // VES → USD
    }
}
