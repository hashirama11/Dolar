# DolarApi Venezuela

Fuente ve.dolarapi.com (DolarApi.com)

-- EndPoints Directos
### Todas las tasas (Oficial y Paralelo/P2P)
-- GET 
        https://ve.dolarapi.com/v1/dolares
        https://ve.dolarapi.com/v1/dolares
### Solo Oficial (BCV)
-- GET 
        https://ve.dolarapi.com/v1/dolares/oficial
        https://ve.dolarapi.com/v1/dolares/oficial
### Solo Paralelo
-- GET 
        https://ve.dolarapi.com/v1/dolares/paralelo
        https://ve.dolarapi.com/v1/dolares/paralelo
### Para diferencias precio de compra y venta Binance P2P
-- GET 
        https://www.usdt.com.ve/api/v1/rates/current
        https://www.usdt.com.ve/api/v1/rates/current


# Dependencias
-- Corrutinas (kotlinx-coroutines-android): ejecución asíncrona de red y flujos de datos.

-- Red / JSON (retrofit + converter-kotlinx-serialization + kotlinx-serialization-json + okhttp + logging-interceptor): consumo HTTP de ve.dolarapi.com y parseo de respuestas.

-- Inyección de dependencias (hilt-android + hilt-compiler con ksp): provisión y enlace de dependencias entre capas.

-- Persistencia local (room-runtime + room-ktx + room-compiler con ksp): guardado de muestras y resúmenes/patrones mensuales.

-- Segundo plano (work-runtime-ktx): ejecución periódica de consultas y cierre mensual.


### Dependencias (sin capa UI)

* Corrutinas (kotlinx-coroutines-android): ejecución asíncrona de consultas de red.

* Red / JSON (retrofit + converter-kotlinx-serialization + kotlinx-serialization-json + okhttp + logging-interceptor): consumo HTTP de ve.dolarapi.com y parseo de respuestas.

* Inyección de dependencias (hilt-android + hilt-compiler con ksp): provisión y enlace de dependencias entre capas.