package com.example.dolar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Base Light Palette
val LightBackground = Color(0xFFF3F4F6)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE5E7EB)
val LightOnBackground = Color(0xFF111827)
val LightOnSurface = Color(0xFF111827)
val LightOnSurfaceVariant = Color(0xFF4B5563)
val LightOutline = Color(0xFFD1D5DB)
val LightOutlineVariant = Color(0xFFE5E7EB)

// Semantic Accents - Light
val LightOfficialAccent = Color(0xFF059669)
val LightOfficialContainer = Color(0xFFECFDF5)
val LightOnOfficialContainer = Color(0xFF065F46)

val LightParallelAccent = Color(0xFFD97706)
val LightParallelContainer = Color(0xFFFFFBEB)
val LightOnParallelContainer = Color(0xFF92400E)

val LightP2pAccent = Color(0xFF4F46E5)
val LightP2pContainer = Color(0xFFEEF2FF)
val LightOnP2pContainer = Color(0xFF3730A3)

val LightScannerButtonBg = Color(0xFF059669)
val LightScannerButtonFg = Color(0xFFFFFFFF)

// Base Dark Palette
val DarkBackground = Color(0xFF0B0F17)
val DarkSurface = Color(0xFF131A26)
val DarkSurfaceVariant = Color(0xFF1C2536)
val DarkOnBackground = Color(0xFFF9FAFB)
val DarkOnSurface = Color(0xFFF9FAFB)
val DarkOnSurfaceVariant = Color(0xFF9CA3AF)
val DarkOutline = Color(0xFF2B364B)
val DarkOutlineVariant = Color(0xFF1F2937)

// Semantic Accents - Dark
val DarkOfficialAccent = Color(0xFF34D399)
val DarkOfficialContainer = Color(0xFF064E3B)
val DarkOnOfficialContainer = Color(0xFFA7F3D0)

val DarkParallelAccent = Color(0xFFFBBF24)
val DarkParallelContainer = Color(0xFF451A03)
val DarkOnParallelContainer = Color(0xFFFDE68A)

val DarkP2pAccent = Color(0xFF818CF8)
val DarkP2pContainer = Color(0xFF1E1B4B)
val DarkOnP2pContainer = Color(0xFFC7D2FE)

val DarkScannerButtonBg = Color(0xFF10B981)
val DarkScannerButtonFg = Color(0xFF06281E)

@Immutable
data class DolarExtendedColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val border: Color,
    val officialAccent: Color,
    val officialContainer: Color,
    val onOfficialContainer: Color,
    val parallelAccent: Color,
    val parallelContainer: Color,
    val onParallelContainer: Color,
    val p2pAccent: Color,
    val p2pContainer: Color,
    val onP2pContainer: Color,
    val scannerButtonBg: Color,
    val scannerButtonFg: Color,
    val isDark: Boolean
)

val LightDolarColors = DolarExtendedColors(
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    border = LightOutlineVariant,
    officialAccent = LightOfficialAccent,
    officialContainer = LightOfficialContainer,
    onOfficialContainer = LightOnOfficialContainer,
    parallelAccent = LightParallelAccent,
    parallelContainer = LightParallelContainer,
    onParallelContainer = LightOnParallelContainer,
    p2pAccent = LightP2pAccent,
    p2pContainer = LightP2pContainer,
    onP2pContainer = LightOnP2pContainer,
    scannerButtonBg = LightScannerButtonBg,
    scannerButtonFg = LightScannerButtonFg,
    isDark = false
)

val DarkDolarColors = DolarExtendedColors(
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    border = DarkOutline,
    officialAccent = DarkOfficialAccent,
    officialContainer = DarkOfficialContainer,
    onOfficialContainer = DarkOnOfficialContainer,
    parallelAccent = DarkParallelAccent,
    parallelContainer = DarkParallelContainer,
    onParallelContainer = DarkOnParallelContainer,
    p2pAccent = DarkP2pAccent,
    p2pContainer = DarkP2pContainer,
    onP2pContainer = DarkOnP2pContainer,
    scannerButtonBg = DarkScannerButtonBg,
    scannerButtonFg = DarkScannerButtonFg,
    isDark = true
)

val LocalDolarColors = staticCompositionLocalOf { LightDolarColors }
