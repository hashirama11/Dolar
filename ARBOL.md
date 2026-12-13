# ARBOL.md — Proyecto `dolar`

App Android (Kotlin + Jetpack Compose) que muestra tasas USDT/VES en Venezuela
(Binance P2P, Bybit P2P, BCV) con calculadora. Fuente: `usdt.com.ve/api/v1/rates/current`.
Arquitectura: MVVM + Repository + Hilt.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp; arranca el grafo Hilt
│  ├─ MainActivity.kt            — Host Compose; crea ViewModel y muestra RatesScreen
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Fabrica Json/OkHttp/Retrofit/UsdtApiService (singletons)
│  │  └─ RepositoryModule.kt     — Une RateRepositoryImpl → RateRepository (Hilt @Binds)
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Contrato que consume el ViewModel (no conoce Retrofit)
│  │  ├─ UsdtApiService.kt       — Retrofit @GET api/v1/rates/current; creado por NetworkModule
│  │  ├─ UsdtRatesResponse.kt    — Envoltorio success/data/meta de la API
│  │  ├─ RatesData.kt            — Modelo que viaja de API → UI
│  │  ├─ ExchangeRate.kt         — buy/sell/spread de Binance y Bybit
│  │  ├─ BestRate.kt             — Mejor tasa (source, buy_rate)
│  │  ├─ BcvRate.kt              — Tasa oficial BCV
│  │  ├─ MetaData.kt             — Metadatos de la respuesta
│  │  └─ DollarRateDto.kt        — Sin uso (API antigua del README)
│  ├─ data/
│  │  ├─ RateRepositoryImpl.kt   — Implementa RateRepository; delega en UsdtApiService
│  │  └─ DolarApiService.kt      — Vacía (código muerto)
│  └─ ui/
│     ├─ compose/
│     │  ├─ RatesViewModel.kt    — Expone StateFlow; inyecta RateRepository; polling 60s
│     │  ├─ RatesUiState.kt      — sealed Loading/Success/Error; contrato VM↔UI
│     │  ├─ RatesScreen.kt       — Colecta uiState; elige Loading/Error/Success
│     │  ├─ AppHeader.kt         — Header; dispara onRefresh del VM
│     │  ├─ HeroRateDisplay.kt   — Tasa principal + brecha; datos ya formateados
│     │  ├─ MarketRatesSection.kt— Filas Binance/Bybit/BCV (reusa MarketRow)
│     │  ├─ CalculatorWidget.kt  — USDT→VES local; solo recibe Doubles
│     │  ├─ Icons.kt             — Iconos Canvas; usados por Header y Market
│     │  └─ RateFormatters.kt    — formatVes/formatSignedPercent; usado por RatesScreen
│     └─ theme/                  — Theme/Type/Color; consumido por todos los composables
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Cómo se relacionan las piezas

**Flujo de datos (lectura):**
`RatesScreen` —colecta→ `RatesViewModel.uiState` —llama→ `RateRepository.getCurrentRates()` —implementa→ `RateRepositoryImpl` —delega→ `UsdtApiService` (Retrofit) —HTTP→ `usdt.com.ve/api/v1/rates/current` → JSON decodificado a `UsdtRatesResponse`/`RatesData` → vuelve por la misma cadena hasta `RatesUiState.Success(data)` → la UI formatea con `RateFormatters` y reparte `data` entre `HeroRateDisplay`, `MarketRatesSection` y `CalculatorWidget`.

**Cableado Hilt (quién crea a quién):**
- `NetworkModule` provee `Json`, `OkHttpClient`, `Retrofit` y `UsdtApiService` (singletons).
- `RepositoryModule` (@Binds) inyecta `RateRepositoryImpl` donde se pide `RateRepository`.
- `RatesViewModel` (@HiltViewModel) recibe `RateRepository` automáticamente; `MainActivity` lo obtiene con `by viewModels()`.

**Contrato de capas:**
- `domain` define **qué** (`RateRepository`, modelos) y no conoce HTTP.
- `data` define **cómo** (Retrofit vía `UsdtApiService`, implementación del contrato).
- `ui` solo habla con `domain` y no sabe que existe Retrofit/Hilt.
- `di` es el único punto que conoce todas las capas y las ensambla.

**Ciclo de vida de la pantalla:**
`RatesScreen` usa `repeatOnLifecycle(RESUMED)` → refresca cada 60s y al volver a primer plano; el `fetchJob` del VM evita refrescos concurrentes.

## Deuda conocida

1. `data/DolarApiService.kt` — clase vacía, código muerto.
2. `UsdtApiService` (interface Retrofit) vive en `domain` — filtración de capa; debería estar en `data`.
3. `DollarRateDto` sin uso — resto de la API antigua (`ve.dolarapi.com`) del README.
4. `README.md` desactualizado: menciona `ve.dolarapi.com`, Room y WorkManager que no existen en el proyecto.
5. Strings hardcodeados en composables (no en `strings.xml`); tests solo los de plantilla.
