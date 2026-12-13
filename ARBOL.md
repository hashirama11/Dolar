# ARBOL.md — Proyecto `dolar`

App Android (Kotlin + Jetpack Compose) que muestra tasas en Venezuela.
Dos fuentes: `ve.dolarapi.com` (dólar/euro oficial y paralelo) y `usdt.com.ve`
(P2P Binance/Bybit + BCV). Arquitectura: MVVM + Repository + Hilt.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp; arranca el grafo Hilt
│  ├─ MainActivity.kt            — Host Compose; crea ViewModel y muestra RatesScreen
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Json/OkHttp(timeouts) + 2 Retrofit (@Named) + 2 services
│  │  └─ RepositoryModule.kt     — @Binds de los 3 repos (Rate/DolarApi/UsdtCom)
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Interfaz agregadora; contrato que consume la UI
│  │  ├─ DolarApiRepository.kt   — Interfaz: isAvailable() + dolares + euros
│  │  ├─ UsdtComRepository.kt    — Interfaz: tasas P2P de usdt.com.ve
│  │  ├─ SourceUnavailableException.kt — Excepciones con booleano isAvailable
│  │  ├─ dolarapi/
│  │  │  ├─ DolarApiService.kt   — Retrofit @GET v1/estado|dolares|euros
│  │  │  ├─ DolarApiStatus.kt    — { estado, aleatorio }
│  │  │  └─ DolarApiRate.kt      — { moneda, fuente, nombre, compra?, venta?, promedio, fecha }
│  │  └─ usdtcom/
│  │     ├─ UsdtApiService.kt    — Retrofit @GET api/v1/rates/current
│  │     ├─ UsdtRatesResponse.kt — Envoltorio success/data/meta
│  │     ├─ RatesData.kt         — Modelo binance/bybit/bcv/best
│  │     ├─ ExchangeRate.kt      — buy/sell/spread
│  │     ├─ BestRate.kt          — Mejor tasa (source, buy_rate)
│  │     ├─ BcvRate.kt           — Tasa oficial BCV
│  │     └─ MetaData.kt          — Metadatos
│  ├─ data/
│  │  ├─ RateRepositoryImpl.kt   — Orquestador: valida DolarApi y une ambas fuentes
│  │  ├─ DolarApiRepositoryImpl.kt — Estado (boolean) + dolares/euros
│  │  └─ UsdtComRepositoryImpl.kt  — P2P + BCV de usdt.com.ve
│  └─ ui/
│     ├─ compose/
│     │  ├─ RatesViewModel.kt    — StateFlow; inyecta RateRepository; polling 60s
│     │  ├─ RatesUiState.kt      — sealed Loading/Success/Error
│     │  ├─ RatesScreen.kt       — Colecta uiState; elige Loading/Error/Success
│     │  ├─ AppHeader.kt         — Header; onRefresh
│     │  ├─ HeroRateDisplay.kt   — Tasa principal + brecha
│     │  ├─ MarketRatesSection.kt— Filas Binance/Bybit/BCV (MarketRow)
│     │  ├─ CalculatorWidget.kt  — USDT→VES
│     │  ├─ Icons.kt             — Iconos Canvas
│     │  └─ RateFormatters.kt    — formatVes/formatSignedPercent
│     └─ theme/
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Cómo se relacionan las piezas

**Flujo de datos (lectura):**
`RatesScreen` → `RatesViewModel` → `RateRepository.getCurrentRates()` →
`RateRepositoryImpl` (orquestador):
1. `DolarApiRepository.isAvailable()` → booleano (`estado == "Disponible"`).
2. Si disponible → `getDolares()` + `getEuros()` en paralelo (aún no se exponen a la UI).
3. `UsdtComRepository.getCurrentRates()` → P2P + BCV.
4. Retorna el contrato usdt (la UI todavía no consume DolarApi).

**Cableado Hilt (quién crea a quién):**
- `NetworkModule` provee dos `Retrofit` (@Named "dolarapi" / "usdtcom"), un `OkHttpClient`
  con timeouts y los dos services (`DolarApiService`, `UsdtApiService`).
- `RepositoryModule` (@Binds) inyecta los 3 impl donde se piden sus interfaces.
- `RatesViewModel` (@HiltViewModel) recibe `RateRepository`; `MainActivity` lo obtiene con `by viewModels()`.

**Contrato de capas:**
- `domain` define **qué** (interfaces y modelos) y no conoce HTTP.
- `data` define **cómo** (Retrofit vía los services, implementación del contrato).
- `ui` solo habla con `domain` (vía `RateRepository`).
- `di` es el único punto que conoce todas las capas y las ensambla.

**Ciclo de vida de la pantalla:**
`RatesScreen` usa `repeatOnLifecycle(RESUMED)` → refresca cada 60s y al volver a primer plano; el `fetchJob` del VM evita refrescos concurrentes.

## Deuda conocida

1. Retrofit `*ApiService` viven en `domain/*/` — filtración de capa; idealmente en `data`.
2. `RateRepositoryImpl` obtiene dólar/euro de DolarApi pero aún no los expone (TODO fase UI: modelo agregado + fallback oficial + brecha).
3. `README.md` desactualizado: menciona `ve.dolarapi.com`, Room y WorkManager.
4. Strings hardcodeados en composables (no en `strings.xml`); tests solo los de plantilla.
