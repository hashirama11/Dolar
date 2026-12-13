package com.example.dolar.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightM3Scheme = lightColorScheme(
    primary = LightOfficialAccent,
    onPrimary = LightSurface,
    primaryContainer = LightOfficialContainer,
    onPrimaryContainer = LightOnOfficialContainer,
    secondary = LightParallelAccent,
    onSecondary = LightSurface,
    secondaryContainer = LightParallelContainer,
    onSecondaryContainer = LightOnParallelContainer,
    tertiary = LightP2pAccent,
    onTertiary = LightSurface,
    tertiaryContainer = LightP2pContainer,
    onTertiaryContainer = LightOnP2pContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val DarkM3Scheme = darkColorScheme(
    primary = DarkOfficialAccent,
    onPrimary = DarkBackground,
    primaryContainer = DarkOfficialContainer,
    onPrimaryContainer = DarkOnOfficialContainer,
    secondary = DarkParallelAccent,
    onSecondary = DarkBackground,
    secondaryContainer = DarkParallelContainer,
    onSecondaryContainer = DarkOnParallelContainer,
    tertiary = DarkP2pAccent,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkP2pContainer,
    onTertiaryContainer = DarkOnP2pContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

object DolarTheme {
    val colors: DolarExtendedColors
        @Composable get() = LocalDolarColors.current

    val spacing: DolarSpacing
        @Composable get() = LocalDolarSpacing.current
}

@Composable
fun DolarAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val extendedColors = if (darkTheme) DarkDolarColors else LightDolarColors
    val colorScheme = if (darkTheme) DarkM3Scheme else LightM3Scheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalDolarColors provides extendedColors,
        LocalDolarSpacing provides DolarSpacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DolarTypography,
            shapes = DolarShapes,
            content = content
        )
    }
}
