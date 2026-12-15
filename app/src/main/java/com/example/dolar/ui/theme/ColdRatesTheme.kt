package com.example.dolar.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// [PALETA FRÍA BASE]
// Propósito: Definir los colores crudos del modelo frío sin acoplarlos aún a un componente.
// Conecta con: ColdColorScheme y ColdExtendedColors.
object ColdPalette {
    val AbyssNavy = Color(0xFF06101D)         // Fondo principal (abismo frío)
    val SlatePool = Color(0xFF0D2137)       // Superficie elevada ("piscina" de ComposeA)
    val PetrolBand = Color(0xFF122B46)      // Franjas de ComposeB y teclas secundarias
    val IceSurface = Color(0xFF173554)      // Contenedores internos y tarjetas de resultado
    val ElectricCyan = Color(0xFF29E3FF)    // Acento principal (tasa activa, foco, selección)
    val CyanGlowSoft = Color(0x3329E3FF)    // Halo/brillo sutil frío para caída y bordes activos
    val ColdAqua = Color(0xFF5EEAD4)        // Acento secundario (paralelo, referencia, brecha)
    val FrostWhite = Color(0xFFF0F9FF)      // Texto primario de alto contraste
    val MistBlue = Color(0xFF8FAAC4)        // Texto secundario (fechas, etiquetas, origen)
    val GlacialBorder = Color(0xFF284B6E)   // Borde fino frío para marcos y separadores
    val ScrimBlurTint = Color(0x99040B14)   // Velo frío sobre el fondo difuminado de modales
}

// [ESQUEMA MATERIAL 3]
// Propósito: Mapear la paleta fría a los roles estándar de MaterialTheme.
// Conecta con: Componentes Material 3 y tipografía/formas del tema.
val ColdColorScheme: ColorScheme = darkColorScheme(
    primary = ColdPalette.ElectricCyan,
    onPrimary = ColdPalette.AbyssNavy,
    primaryContainer = ColdPalette.IceSurface,
    onPrimaryContainer = ColdPalette.FrostWhite,
    secondary = ColdPalette.ColdAqua,
    onSecondary = ColdPalette.AbyssNavy,
    secondaryContainer = ColdPalette.PetrolBand,
    onSecondaryContainer = ColdPalette.ColdAqua,
    background = ColdPalette.AbyssNavy,
    onBackground = ColdPalette.FrostWhite,
    surface = ColdPalette.SlatePool,
    onSurface = ColdPalette.FrostWhite,
    surfaceVariant = ColdPalette.PetrolBand,
    onSurfaceVariant = ColdPalette.MistBlue,
    outline = ColdPalette.GlacialBorder,
    outlineVariant = ColdPalette.CyanGlowSoft,
    scrim = ColdPalette.ScrimBlurTint
)

// [TOKENS EXTENDIDOS DE SUPERFICIE Y RITMO VISUAL]
// Propósito: Exponer superficies y medidas visuales específicas del modelo que no cubren los roles base.
// Conecta con: ComposeA (caída/piscina), ComposeB (franjas), ComposeC (barra), ModalAa/Bb y ComposeD.
@Immutable
data class ColdExtendedColors(
    val poolSurface: Color,
    val rowSurface: Color,
    val highlightAccent: Color,
    val referenceAccent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val modalScrim: Color,
    val modalBorder: Color,
    val heroMinFraction: Float = 1f / 3f,
    val heroInitialFraction: Float = 2f / 3f,
    val modalScreenFraction: Float = 0.75f,
    val calculatorKeypadFraction: Float = 0.70f,
    val calculatorSummaryFraction: Float = 0.30f,
    val modalBlurRadius: Dp = 18.dp
)

val LocalColdExtendedColors = staticCompositionLocalOf {
    ColdExtendedColors(
        poolSurface = ColdPalette.SlatePool,
        rowSurface = ColdPalette.PetrolBand,
        highlightAccent = ColdPalette.ElectricCyan,
        referenceAccent = ColdPalette.ColdAqua,
        primaryText = ColdPalette.FrostWhite,
        secondaryText = ColdPalette.MistBlue,
        modalScrim = ColdPalette.ScrimBlurTint,
        modalBorder = ColdPalette.GlacialBorder
    )
}

// [TIPOGRAFÍA DEL MODELO]
// Propósito: Dar jerarquía entre cifras grandes (tasa hero / conversión), etiquetas y metadatos.
// Conecta con: Todos los textos de A, B, C, Aa, Bb y calculadora/D.
val ColdTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

// [FORMAS DEL MODELO]
// Propósito: Definir el carácter de "piscina" redondeada, franjas y marco rectangular de modales.
// Conecta con: ComposeA, filas de ComposeB, ModalAa/Bb y teclas de ComposeD.
val ColdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

// [TEMA PRINCIPAL]
// Propósito: Proveer MaterialTheme y ColdExtendedColors a cualquier pantalla o vista previa.
// Conecta con: Raíz de la app, pantallas principales y previews aisladas.
@Composable
fun ColdRatesTheme(
    content: @Composable () -> Unit
) {
    val extended = ColdExtendedColors(
        poolSurface = ColdPalette.SlatePool,
        rowSurface = ColdPalette.PetrolBand,
        highlightAccent = ColdPalette.ElectricCyan,
        referenceAccent = ColdPalette.ColdAqua,
        primaryText = ColdPalette.FrostWhite,
        secondaryText = ColdPalette.MistBlue,
        modalScrim = ColdPalette.ScrimBlurTint,
        modalBorder = ColdPalette.GlacialBorder
    )

    CompositionLocalProvider(LocalColdExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = ColdColorScheme,
            typography = ColdTypography,
            shapes = ColdShapes,
            content = content
        )
    }
}
