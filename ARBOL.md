# ARBOL.md — Proyecto `dolar`

App Android (Kotlin + Jetpack Compose) que muestra tasas en Venezuela.
Dos fuentes: `ve.dolarapi.com` (dólar/euro oficial y paralelo) y `usdt.com.ve`
(P2P Binance/Bybit + BCV). Arquitectura: MVVM + Repository + Hilt + DataStore.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp; arranca el grafo Hilt
│  ├─ MainActivity.kt            — Host Compose; crea ViewModel y muestra RatesScreen
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Json/OkHttp(timeouts) + 2 Retrofit (@Named) + 2 services
│  │  ├─ DataStoreModule.kt      — DataStore<Preferences> (persistencia local "rates")
│  │  └─ RepositoryModule.kt     — @Binds de los 3 repos (Rate/DolarApi/UsdtCom)
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Interfaz agregadora; contrato que consume la UI
│  │  ├─ DolarApiRepository.kt   — Interfaz: estado + oficial/paralelo (dólar y euro)
│  │  ├─ UsdtComRepository.kt    — Interfaz: tasas P2P de usdt.com.ve
│  │  ├─ BrechaCalculator.kt     — Brecha local ((valor-base)/base)*100
│  │  ├─ SourceUnavailableException.kt — Excepciones con booleano isAvailable
│  │  ├─ dolarapi/
│  │  │  ├─ DolarApiService.kt   — Retrofit @GET estado + 4 endpoints individuales
│  │  │  ├─ DolarApiStatus.kt    — { estado }
│  │  │  └─ DolarApiRate.kt      — { nombre, promedio, fechaActualizacion }
│  │  └─ usdtcom/
│  │     ├─ UsdtApiService.kt    — Retrofit @GET api/v1/rates/current
│  │     ├─ UsdtRatesResponse.kt — { success, data }
│  │     ├─ RatesData.kt         — { binance, bybit, bcv, capturedAt }
│  │     ├─ ExchangeRate.kt      — { buyRate, sellRate }
│  │     └─ BcvRate.kt           — { rate }
│  ├─ data/
│  │  ├─ RateRepositoryImpl.kt   — Agregador (hoy delega en P2P; TODO coordinador)
│  │  ├─ DolarApiRepositoryImpl.kt — Oficial (1/día) + paralelo (5 min) + fallback offline
│  │  ├─ UsdtComRepositoryImpl.kt  — P2P + fallback offline
│  │  └─ LocalRatesStore.kt      — DataStore: oficial (1+día) y actual+anterior (P2P/paralelo)
│  └─ ui/
│     ├─ compose/                — RatesViewModel, RatesScreen, etc. (se rehará)
│     └─ theme/
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP/DataStore
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Cómo se relacionan las piezas

**Cadencia de consulta (scheduler diferido):**
- Oficial (dólar BCV + euro): **1 vez/día** (el repo chequea `fetchedToday` y sirve cache).
- Paralelo (dólar + euro): **cada 5 min** (polling lento).
- P2P (usdt): **cada 60 s** (foreground).

**Persistencia (DataStore Preferences, JSON):**
- Oficial: 1 valor + fecha "hoy".
- P2P y paralelo: ventana rodante de 2 (actual + anterior); el último queda como actual para offline.
- Al fallar la red, el repo sirve el último persistido; sin cache lanza la excepción booleana.

**Brecha local:** `BrechaCalculator.porcentaje(valor, base)` contra la tasa oficial; se elimina `brecha_pct` de la API.

**Cableado Hilt:**
- `NetworkModule` provee 2 `Retrofit` (@Named), `Json`, `OkHttpClient` con timeouts y 2 services.
- `DataStoreModule` provee `DataStore<Preferences>`.
- `RepositoryModule` (@Binds) une los 3 impl a sus interfaces.

## Deuda conocida

1. Retrofit `*ApiService` viven en `domain/*/` — filtración de capa; idealmente en `data`.
2. `RateRepositoryImpl` aún no combina oficial+paralelo+P2P ni calcula brecha (TODO fase coordinador).
3. Scheduler (60s/5min/diario) + Activity/UI: pendiente de implementar.
4. UI (`RatesUiState`/`RatesScreen`) sin compilar: referencia `RatesData`/`BestRate`/`brechaPct` antiguos; se rehará.
5. `README.md` desactualizado.
6. Strings hardcodeados en composables; tests solo los de plantilla.
