# ARBOL.md — Proyecto `dolar`

App Android (Kotlin + Jetpack Compose) de tasas de Venezuela, 100 % offline.
Fuentes: `ve.dolarapi.com` (dólar/euro oficial y paralelo) y `usdt.com.ve` (P2P + BCV).
Escanea montos con la cámara (ML Kit on-device) y convierte con tasas persistidas.
Arquitectura: MVVM + Repository + Hilt + DataStore.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp
│  ├─ MainActivity.kt            — Host Compose: DolarAppTheme + DolarMainShell
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Json/OkHttp(timeouts) + 2 Retrofit (@Named) + 2 services
│  │  ├─ DataStoreModule.kt      — DataStore<Preferences> ("rates")
│  │  ├─ RecognitionModule.kt    — TextRecognizer (ML Kit) + AmountRecognizer
│  │  └─ RepositoryModule.kt     — @Binds de repos + RatesSnapshotProvider
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Interfaz agregadora (contrato UI)
│  │  ├─ DolarApiRepository.kt   — estado + oficial/paralelo (dólar y euro)
│  │  ├─ UsdtComRepository.kt    — P2P usdt.com.ve
│  │  ├─ RatesSnapshotProvider.kt— Tasas persistidas (interfaz)
│  │  ├─ BrechaCalculator.kt     — Brecha local ((valor-base)/base)*100
│  │  ├─ Conversion.kt           — Currency{VES,USD,EUR}, RateSource, Conversion, ConversionRates
│  │  ├─ AmountParser.kt         — Parsea monto desde texto OCR (todos los formatos)
│  │  ├─ AmountConverter.kt      — VES/USD/EUR (rate = VES por 1 unidad)
│  │  ├─ ConvertAmountUseCase.kt — Monto → conversiones por fuente
│  │  ├─ SourceUnavailableException.kt — Excepciones con booleano isAvailable
│  │  ├─ dolarapi/               — DolarApiService + DolarApiStatus + DolarApiRate
│  │  └─ usdtcom/                — UsdtApiService + DTOs usdt
│  ├─ data/
│  │  ├─ RateRepositoryImpl.kt   — Agregador (hoy delega en P2P)
│  │  ├─ DolarApiRepositoryImpl.kt — Oficial (1/día) + paralelo (5 min) + fallback offline
│  │  ├─ UsdtComRepositoryImpl.kt  — P2P + fallback offline
│  │  ├─ LocalRatesStore.kt      — DataStore: oficial (1+día) y actual+anterior (P2P/paralelo)
│  │  ├─ PersistedRatesSnapshotProvider.kt — Lee tasas persistidas (sin red)
│  │  ├─ AmountRecognizer.kt     — Imagen → monto (interfaz)
│  │  └─ MlKitAmountRecognizer.kt — ML Kit v2 bundled (on-device) + AmountParser
│  └─ ui/
│     ├─ DolarViewModel.kt       — Collect tasas (60s/5min/diario) → OfflineRatesState; recognize
│     ├─ model/RateModels.kt     — CurrencyType, OfflineRatesState, ConversionItem, mapeadores
│     ├─ components/DolarComponents.kt — RateTileWidget, P2pMarketWidget, TripleConversionList…
│     ├─ navigation/DolarNavigation.kt — DolarRoute + CentralScannerBottomBar (3 atajos)
│     ├─ screens/DolarScreens.kt — DolarMainShell, RatesScreen, CalculatorScreen, ScannerScreen, ScanResultScreen
│     └─ theme/                  — DolarAppTheme (light/dark) + Color/Shape/Type
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP/DataStore/MLKit/CameraX
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Flujo de datos (tasas)

1. `DolarViewModel` consulta TODO fresco al arrancar/volver a primer plano (oficial forzado con `force=true`).
   Durante uso activo: oficial (cache diario), paralelo (5 min), P2P (60 s).
2. Los repos hacen fallback offline (sirven el último persistido; excepción booleana si no hay).
3. `DolarViewModel` mapea a `OfflineRatesState` (con brechas calculadas localmente).

## Escaneo + conversión (offline)

1. `ScannerScreen` usa CameraX + `AmountRecognizer` (ML Kit bundled) → monto, con
   estabilización (emite solo si se repite) y bloque de texto más cercano al centro.
2. Al confirmar → `ScanResultScreen` (pantalla de resultado) con las conversiones.
3. `CalculatorScreen`/`ScanResultScreen` convierten con `AmountConverter` (VES/USD/EUR)
   vía `computeConversions` (mapeador de `RateModels`).
3. P2P: USD→VES `max(buyRate)`; VES→USD `min(sellRate)`. Oficial/paralelo: `promedio`.

## Deuda conocida

1. Retrofit `*ApiService` en `domain/*/` (filtración de capa).
2. `RateRepository`/`RateRepositoryImpl` quedan sin uso directo (la UI usa los repos fuente).
3. Scanner: sin linterna (torch) ni overlay de ROI fino; `isStaleWarning` fijo en `false`.
4. `README.md` desactualizado. Strings hardcodeados; tests solo plantilla.
