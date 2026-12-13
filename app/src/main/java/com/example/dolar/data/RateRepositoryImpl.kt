package com.example.dolar.data

import com.example.dolar.domain.DolarApiRepository
import com.example.dolar.domain.RateRepository
import com.example.dolar.domain.UsdtComRepository
import com.example.dolar.domain.usdtcom.UsdtRatesResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class RateRepositoryImpl @Inject constructor(
    private val dolarApiRepository: DolarApiRepository,
    private val usdtComRepository: UsdtComRepository
) : RateRepository {

    override suspend fun getCurrentRates(): UsdtRatesResponse {
        // 1) Validación de disponibilidad de DolarApi (condicional booleano).
        val dolarApiAvailable = dolarApiRepository.isAvailable()

        if (dolarApiAvailable) {
            // 2) Solo si está disponible, se consultan dólares y euros en paralelo.
            try {
                coroutineScope {
                    val dolares = async { dolarApiRepository.getDolares() }
                    val euros = async { dolarApiRepository.getEuros() }
                    // TODO(fase UI): exponer dólar/euro oficial + paralelo en el modelo agregado.
                    dolares.await()
                    euros.await()
                }
            } catch (_: Exception) {
                // DolarApi falló en la consulta; se ignora y usdt.com.ve sigue siendo válido.
            }
        } else {
            // TODO(fase UI): DolarApi no disponible. Aquí no se hace nada aún; la UI decidirá qué mostrar.
        }

        // 3) P2P + BCV desde usdt.com.ve (fuente de esta fase).
        // TODO(fase UI): fallback — si DolarApi no publica la tasa oficial, usar bcv.rate de usdt.
        return usdtComRepository.getCurrentRates()
    }
}
