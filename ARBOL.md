# ARBOL.md — Proyecto `dolar`

App Android (Kotlin) de tasas de Venezuela, 100 % offline. Backend listo; **UI reimplementada en Compose (MVVM)**.
Fuentes: `ve.dolarapi.com` (dólar/euro oficial y paralelo) y `usdt.com.ve` (P2P + BCV).
Arquitectura: Repository + Hilt + DataStore + **MVVM (UI-State hoisting)**.

## Árbol

```
dolar/
├─ app/src/main/java/com/example/dolar/
│  ├─ DolarApplication.kt        — Entry @HiltAndroidApp
│  ├─ MainActivity.kt            — Monta AppRoot (setContent)
│  ├─ di/
│  │  ├─ NetworkModule.kt        — Json/OkHttp(timeouts) + 2 Retrofit (@Named) + 2 services
│  │  ├─ DataStoreModule.kt      — DataStore<Preferences> ("rates")
│  │  ├─ RecognitionModule.kt    — TextRecognizer (ML Kit) + AmountRecognizer
│  │  ├─ RepositoryModule.kt     — @Binds de repos + RatesSnapshotProvider + FavoriteRateRepository
│  │  └─ ScannerModule.kt        — @Binds ScannedProductsRepository + LocationResolver
│  ├─ domain/
│  │  ├─ RateRepository.kt       — Interfaz agregadora (contrato, sin uso directo)
│  │  ├─ DolarApiRepository.kt   — estado + oficial/paralelo (dólar y euro), force
│  │  ├─ UsdtComRepository.kt    — P2P usdt.com.ve
│  │  ├─ FavoriteRateRepository.kt — Persistencia de la tasa favorita (TasaHero)
│  │  ├─ ScannedProductRecord.kt — Registro de producto (@Serializable)
│  │  ├─ ScannedProductsRepository.kt — CRUD colección local (JSON + fotos)
│  │  ├─ LocationResolver.kt     — Ubicación con timeout (interfaz)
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
│  │  ├─ RateRepositoryImpl.kt   — Agregador (delega en P2P)
│  │  ├─ DolarApiRepositoryImpl.kt — Oficial (1/día) + paralelo (5 min) + fallback offline
│  │  ├─ UsdtComRepositoryImpl.kt  — P2P + fallback offline
│  │  ├─ FavoriteRateRepositoryImpl.kt — tasaHeroId vía LocalRatesStore
│  │  ├─ ScannedProductsRepositoryImpl.kt — JSON atómico + fotos JPEG en filesDir
│  │  ├─ LocationResolverImpl.kt — FusedLocation + Geocoder (timeout ~3s)
│  │  ├─ LocalRatesStore.kt      — DataStore: oficial (1+día), actual+anterior (P2P/paralelo), tasaHeroId
│  │  ├─ PersistedRatesSnapshotProvider.kt — Lee tasas persistidas (sin red)
│  │  ├─ AmountRecognizer.kt     — Imagen → monto (interfaz)
│  │  ├─ MlKitAmountRecognizer.kt — ML Kit v2 bundled (on-device) + AmountParser
│  │  ├─ DigitClassifier.kt      — Clasificador MNIST (28x28 → 0-9) vía TFLite
│  │  └─ HandwrittenDigitRecognizer.kt — Segmenta + clasifica dígitos manuscritos
│  └─ ui/                        — Capa Compose (MVVM, paleta fría)
│     ├─ RatesViewModel.kt       — @HiltViewModel: refresh paralelo, lifecycle, conversión, navegación
│     ├─ ScannerViewModel.kt     — @HiltViewModel: escáner (modo/cámara) + colección local
│     ├─ ConversionEngine.kt     — Conversión monto+moneda → resultados (compartido)
│     ├─ model/
│     │  ├─ Moneda.kt            — Catálogo VES/USD/EUR/USDT (currency + fuentes)
│     │  ├─ TasaHeroId.kt        — Catálogo 5 tasas-fuente + reader de ConversionRates
│     │  ├─ FaseApp.kt           — FALLING/SETTLED/MODAL_AA/MODAL_BB/CALCULADORA/ESCANER/COLECCION
│     │  ├─ UiModels.kt          — Hero/RateRow/FavoriteOption/Detail/Conversion UI models
│     │  ├─ RatesUiState.kt      — Estado raíz inmutable (UI-State hoisting)
│     │  └─ ScannerModels.kt     — CaptureMode/Modal/ItemUi/ScannerUiState
│     ├─ mappers/UiMappers.kt    — Mapeo puro dominio ↔ UI + fechas legibles + formatos
│     ├─ navigation/AppRoot.kt   — Host de navegación + lifecycle + modales + colección
│     ├─ common/ScreenFrame.kt   — Marco fino global (borde + márgenes anti-desborde)
│     ├─ home/MainRatesScreen.kt — ComposeA (2/3→1/3) + ComposeB + ComposeC + caída + nestedScroll
│     ├─ calculator/CalculatorScreen.kt — ComposeD + panel conversión (punto+coma, 4 teclas)
│     ├─ modals/ColdRateModals.kt — ModalAa (favorita) + ModalBb (detalle) + marco modal
│     ├─ modals/ScannerModals.kt — ModalScanRate + ModalProductCapture (con Moneda)
│     ├─ scanner/ScannerScreen.kt — Cámara (OCR+foto) + modo + disparador + tira + colección
│     └─ theme/ColdRatesTheme.kt — Paleta fría, ColorScheme, tokens, tipografía, formas
├─ app/src/main/assets/mnist.tflite — Modelo MNIST (dígitos manuscritos, TFLite)
├─ app/build.gradle.kts          — AGP 9.5.3, Kotlin 2.2.10, Hilt/KSP/DataStore/MLKit/CameraX/Compose/TFLite
└─ gradle/libs.versions.toml     — Catálogo de versiones
```

## Estado

- **Backend completo**: endpoints (DolarApi + usdt), persistencia, conversión, brecha y OCR.
- **UI implementada** (Compose, MVVM): caída, ComposeA/B/C, modales Aa/Bb, calculadora bidireccional y escáner dual.
- **Escáner**: OCR (Capturar Tasa → conversión instantánea) + foto (Capturar Producto → colección local).
- **Colección local**: JSON atómico + fotos JPEG en `filesDir`, con ubicación opcional (GPS + Geocoding).
- **Sondeo**: tick 60 s con ventanas (P2P 60 s, paralelo 5 min, oficial diario).

## Deuda conocida

1. Retrofit `*ApiService` en `domain/*/` (filtración de capa).
2. `RateRepository`/`RateRepositoryImpl` quedan sin uso directo (el VM usa los repos por fuente).
3. `README.md` desactualizado. Tests solo plantilla.
4. El coordinador de cadencia (60 s/5 min/diario) vive en el ViewModel; no hay un scheduler de dominio.
5. La linterna del escáner solo cambia el estado (no controla el torch real de la cámara).
6. La foto del producto no se renderiza en la colección (solo en el modal de captura previo al guardado).
