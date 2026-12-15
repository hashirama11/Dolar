package com.example.dolar.ui.modals

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.model.DetailRow
import com.example.dolar.ui.model.FavoriteRateOptionUi
import com.example.dolar.ui.model.HeroRateUiModel
import com.example.dolar.ui.model.RateDetailModalUi
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors

// [MARCO COMPARTIDO DE MODAL ~75% SOBRE FONDO DIFUMINADO]
// Propósito: Encapsular el fondo con blur, bloqueo táctil del fondo, marco rectangular y botón X superior.
// Conecta con: ModalAa y ModalBb; mantiene ComposeC oculto mientras esté abierto.
@Composable
internal fun ColdModalFrame(
    headerTag: String,
    onDismiss: () -> Unit,
    blurredBackground: @Composable () -> Unit,
    modalBody: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo difuminado de la pantalla base. `Modifier.blur` requiere API 31+; en APIs previas
        // se mantiene el velo frío (scrim) como única separación.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(ext.modalBlurRadius)
                    } else {
                        Modifier
                    }
                )
        ) {
            blurredBackground()
        }

        // Velo frío semitransparente que absorbe toques fuera del modal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ext.modalScrim)
                .clickable(enabled = true, onClick = {})
        )

        // Marco rectangular ~75% del alto/ancho útil
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.88f)
                .fillMaxSize(ext.modalScreenFraction)
                .border(1.5.dp, ext.highlightAccent.copy(alpha = 0.55f), MaterialTheme.shapes.large),
            color = ext.poolSurface,
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ColdPalette.IceSurface)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = ext.primaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                modalBody()
            }
        }
    }
}

// [MODAL AA: DETALLE INTERACTIVO + CAMBIO DE TASA PREDETERMINADA]
// Propósito: Mostrar icono grande, monto y fecha de la tasa hero y permitir elegir la tasa predeterminada.
// Conecta con: Tap en ComposeA y guardado de la tasa favorita en DataStore.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModalAaFavoriteRate(
    currentHero: HeroRateUiModel?,
    options: List<FavoriteRateOptionUi>,
    onSelectFavorite: (String) -> Unit,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "TASA PRINCIPAL • AJUSTE DE INICIO",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ColdPalette.CyanGlowSoft)
                    .border(1.dp, ext.highlightAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentHero?.symbol ?: "·",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.highlightAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = currentHero?.formattedValue ?: "—",
                style = MaterialTheme.typography.displayLarge,
                color = ext.primaryText
            )

            Text(
                text = "Última actualización: ${currentHero?.updatedAtText ?: "—"}",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryText
            )

            Surface(
                color = ColdPalette.IceSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Puedes modificar la tasa de uso más frecuente para verla siempre al abrir la app. Tu elección queda guardada hasta cambiarla de nuevo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.primaryText
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        options.forEach { option ->
                            val isSelected = option.id == currentHero?.id
                            val bg = if (isSelected) ext.highlightAccent else ColdPalette.PetrolBand
                            val fg = if (isSelected) ColdPalette.AbyssNavy else ext.primaryText

                            Box(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .background(bg)
                                    .clickable { onSelectFavorite(option.id) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${option.symbol} ${option.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

// [MODAL BB: DETALLE DE TASA DE COMPOSE B SIN MODIFICAR FAVORITA]
// Propósito: Mostrar la información ampliada y última fecha de actualización de la moneda tocada en B.
// Conecta con: Tap en cualquier fila de ComposeB; es de solo consulta y no altera la tasa hero.
@Composable
fun ModalBbRateDetail(
    detail: RateDetailModalUi,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "DETALLE DE TASA • CONSULTA",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(ColdPalette.PetrolBand)
                    .border(1.dp, ext.referenceAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = detail.symbol,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.referenceAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = detail.title,
                style = MaterialTheme.typography.titleMedium,
                color = ext.primaryText
            )

            Text(
                text = detail.primaryValue,
                style = MaterialTheme.typography.displayLarge,
                color = ext.highlightAccent
            )

            Text(
                text = detail.secondaryInfo,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.referenceAccent
            )

            if (detail.extraRows.isNotEmpty()) {
                DetailRowList(rows = detail.extraRows)
            }

            Text(
                text = "Última actualización: ${detail.updatedAtText}",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryText
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

// [FILAS DE DETALLE EXTRA]
// Propósito: Renderizar valores adicionales (p. ej. compra/venta de P2P) de forma declarativa.
@Composable
private fun DetailRowList(rows: List<DetailRow>) {
    val ext = LocalColdExtendedColors.current

    Surface(
        color = ColdPalette.IceSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText
                    )
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.primaryText
                    )
                }
            }
        }
    }
}
