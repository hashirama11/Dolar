# ARBOL.md — Proyecto `dolar`

App Android (Kotlin + Jetpack Compose) que muestra tasas en Venezuela y, con la
cámara, escanea un monto (USD/Bs) y lo convierte con las tasas persistidas (offline).
Fuentes: `ve.dolarapi.com` (dólar/euro oficial y paralelo) y `usdt.com.ve` (P2P + BCV).
Arquitectura: MVVM + Repository + Hilt + DataStore.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp
│  ├─ MainActivity.kt            — Host Compose (UI, se rehará)
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Json/OkHttp(timeouts) + 2 Retrofit (@Named) + 2 services
│  │  ├─ DataStoreModule.kt      — DataStore<Preferences> ("rates")
│  │  ├─ RecognitionModule.kt    — TextRecognizer (ML Kit) + AmountRecognizer
│  │  └─ RepositoryModule.kt     — @Binds de repos + RatesSnapshotProvider
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Interfaz agregadora (contrato UI)
│  │  ├─ DolarApiRepository.kt   — estado + oficial/paralelo (dólar y euro)
│  │  ├─ UsdtComRepository.kt    — P2P usdt.com.ve
│  │  ├─ RatesSnapshotProvider.kt— Tasas persistidas (interfaz; impl en data)
│  │  ├─ BrechaCalculator.kt     — Brecha local ((valor-base)/base)*100
│  │  ├─ Conversion.kt           — Currency, RateSource, Conversion, ConversionRates
│  │  ├─ AmountParser.kt         — Parsea monto desde texto OCR (todos los formatos)
│  │  ├─ AmountConverter.kt      — VES/USD/EUR (rate = VES por 1 unidad)
│  │  ├─ ConvertAmountUseCase.kt — Monto → conversiones por fuente (VES/USD/EUR)
│  │  ├─ SourceUnavailableException.kt — Excepciones con booleano isAvailable
│  │  ├─ dolarapi/               — DolarApiService + DolarApiStatus + DolarApiRate
│  │  └─ usdtcom/                — UsdtApiService + UsdtRatesResponse + RatesData + ExchangeRate + BcvRate
│  ├─ data/
│  │  ├─ RateRepositoryImpl.kt   — Agregador (hoy delega en P2P; TODO coordinador)
│  │  ├─ DolarApiRepositoryImpl.kt — Oficial (1/día) + paralelo (5 min) + fallback offline
│  │  ├─ UsdtComRepositoryImpl.kt  — P2P + fallback offline
│  │  ├─ LocalRatesStore.kt      — DataStore: oficial (1+día) y actual+anterior (P2P/paralelo)
│  │  ├─ PersistedRatesSnapshotProvider.kt — Lee tasas persistidas (sin red)
│  │  ├─ AmountRecognizer.kt     — Interfaz: imagen → monto
│  │  └─ MlKitAmountRecognizer.kt — ML Kit v2 bundled (on-device) + AmountParser
│  └─ ui/
│     ├─ compose/                — (se rehará)
│     └─ theme/
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP/DataStore/MLKit
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Flujo de datos (tasas)

1. Oficial (dólar BCV + euro): 1 vez/día (el repo sirve cache si ya consultó hoy).
2. Paralelo (dólar + euro): cada 5 min. P2P: cada 60 s.
3. Al fallar la red, el repo sirve el último persistido; sin cache lanza excepción booleana.

## Escaneo + conversión (offline)

1. `AmountRecognizer` (ML Kit bundled) → texto crudo → `AmountParser` → `Double`.
2. `ConvertAmountUseCase.convert(amount, from, to)` lee `RatesSnapshotProvider.snapshot()`
   (tasas persistidas, **sin red**) y devuelve una `Conversion` por fuente aplicable.
3. Fuentes por par: VES↔USD = oficial/paralelo/P2P; VES↔EUR y USD↔EUR = oficial/paralelo.
   P2P: USD→VES = `max(buyRate)`; VES→USD = `min(sellRate)`.

## Deuda conocida

1. Retrofit `*ApiService` en `domain/*/` (filtración de capa).
2. `RateRepositoryImpl` aún no combina las 3 fuentes ni calcula brecha (TODO coordinador).
3. Scheduler (60s/5min/diario) + cámara (CameraX) + permisos + UI: pendientes.
4. UI (`RatesUiState`/`RatesScreen`) sin compilar; se rehará.
5. `README.md` desactualizado. Strings hardcodeados; tests solo plantilla.
