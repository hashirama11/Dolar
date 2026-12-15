package com.example.dolar.ui.model

/**
 * Estado de navegación de primer nivel de la app. Una única fuente de verdad para decidir qué
 * pantalla o modal se muestra en [com.example.dolar.ui.navigation.AppRoot].
 */
enum class FaseApp {
    /** Caída inicial de la tasa hero a pantalla completa. */
    FALLING,

    /** Vista base de inicio (ComposeA + ComposeB + ComposeC) ya asentada. */
    SETTLED,

    /** Modal de ajuste de la tasa favorita (desde ComposeA). */
    MODAL_AA,

    /** Modal informativo de detalle de una moneda (desde ComposeB). */
    MODAL_BB,

    /** Vista de calculadora (ComposeD + panel de conversión + ComposeC). */
    CALCULADORA,

    /** Vista de escáner OCR. */
    ESCANER,

    /** Colección local completa de productos guardados. */
    COLECCION
}
