package com.example.dolar.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors

/**
 * Marco fino que delimita el área de contenido de cada pantalla: un borde sutil con margen
 * exterior e interior, para que los Compose internos no se vean desbordados contra el borde.
 */
@Composable
fun ColdScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalColdExtendedColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColdPalette.AbyssNavy)
            .padding(10.dp)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, ext.modalBorder, MaterialTheme.shapes.large)
            .padding(8.dp),
        content = content
    )
}
