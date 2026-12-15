package com.example.dolar.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dolar.ui.home.ComposeCBottomBar
import com.example.dolar.ui.model.AutoConversionItemUi
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors

// [PANTALLA DE CALCULADORA]
// Propósito: Componer el panel superior (~30%), ComposeD (~70%) y ComposeC fija al pie.
// Conecta con: Eventos de teclado numérico, selección de moneda y navegación de ComposeC.
@Composable
fun CalculatorScreen(
    enteredAmount: String,
    selectedCurrency: Moneda?,
    conversions: List<AutoConversionItemUi>,
    onDigitPress: (String) -> Unit,
    onBackspacePress: () -> Unit,
    onClearPress: () -> Unit,
    onCurrencyPress: (Moneda) -> Unit,
    onBottomBarSelect: (BottomBarDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColdPalette.AbyssNavy)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // [PANEL SUPERIOR ~30%: CONVERSIÓN AUTOMÁTICA]
            AutomaticConversionPanel(
                enteredAmount = enteredAmount,
                selectedCurrency = selectedCurrency,
                conversions = conversions,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(
                        ext.calculatorSummaryFraction /
                            (ext.calculatorSummaryFraction + ext.calculatorKeypadFraction)
                    )
            )

            // [COMPOSE D ~70%: TECLADO NUMÉRICO + TECLAS $, €, USDT]
            ComposeDKeypad(
                selectedCurrency = selectedCurrency,
                onDigitPress = onDigitPress,
                onBackspacePress = onBackspacePress,
                onClearPress = onClearPress,
                onCurrencyPress = onCurrencyPress,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }

        // [COMPOSE C FIJA AL PIE]
        ComposeCBottomBar(
            selectedDestination = BottomBarDestination.CALCULATOR,
            onSelect = onBottomBarSelect,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// [PANEL DE CONVERSIÓN AUTOMÁTICA (~30% SUPERIOR)]
// Propósito: Destacar el valor de entrada y la conversión automática (ej. 34 en $ -> Bs).
// Conecta con: Los cálculos automáticos del estado de calculadora.
@Composable
fun AutomaticConversionPanel(
    enteredAmount: String,
    selectedCurrency: Moneda?,
    conversions: List<AutoConversionItemUi>,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Surface(
        modifier = modifier
            .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.large),
        color = ext.poolSurface,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monto: ${enteredAmount.ifBlank { "0" }} ${selectedCurrency?.symbol ?: ""}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Auto",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.highlightAccent
                )
            }

            if (conversions.isEmpty()) {
                Text(
                    text = "Toca una moneda para convertir",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryText
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    conversions.forEachIndexed { index, item ->
                        val isPrimaryResult = index == 0
                        val cardBg = if (isPrimaryResult) ColdPalette.IceSurface else ext.rowSurface
                        val amountColor = if (isPrimaryResult) ext.highlightAccent else ext.referenceAccent

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    if (isPrimaryResult) ext.highlightAccent.copy(alpha = 0.5f) else ColdPalette.GlacialBorder,
                                    MaterialTheme.shapes.medium
                                ),
                            color = cardBg,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.convertedAmount,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = adaptiveAmountFontSize(item.convertedAmount)
                                    ),
                                    color = amountColor,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.rateNote != null) {
                                    Text(
                                        text = item.rateNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// [FUENTE ADAPTATIVA PARA MONTOS]
// Propósito: Reducir el tamaño del monto convertido de forma proporcional a su longitud,
// para que montos grandes no desborden las tarjetas del panel.
private fun adaptiveAmountFontSize(text: String): TextUnit = when {
    text.length >= 20 -> 12.sp
    text.length >= 15 -> 14.sp
    text.length >= 10 -> 16.sp
    else -> 18.sp
}

// [PIEZA COMPOSE D (~60%)]
// Propósito: Proveer teclas de moneda (Bs, $, €, USDT) y teclado numérico en azul frío, compacto.
// Conecta con: La entrada numérica y selección de divisa de la calculadora.
@Composable
fun ComposeDKeypad(
    selectedCurrency: Moneda?,
    onDigitPress: (String) -> Unit,
    onBackspacePress: () -> Unit,
    onClearPress: () -> Unit,
    onCurrencyPress: (Moneda) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Fila de teclas de moneda: $, €, USDT
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Moneda.entries.forEach { currency ->
                val isSelected = currency == selectedCurrency
                val bg = if (isSelected) ColdPalette.IceSurface else ext.rowSurface
                val borderColor = if (isSelected) ext.highlightAccent else ColdPalette.GlacialBorder
                val textColor = if (isSelected) ext.highlightAccent else ext.primaryText

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(bg)
                        .border(1.5.dp, borderColor, MaterialTheme.shapes.medium)
                        .clickable { onCurrencyPress(currency) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Teclado numérico base (con separador decimal punto y coma)
        val rows = listOf(
            listOf("7", "8", "9"),
            listOf("4", "5", "6"),
            listOf("1", "2", "3"),
            listOf(",", "0", ".")
        )

        rows.forEach { keys ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                keys.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.medium)
                            .background(ext.rowSurface)
                            .border(1.dp, ColdPalette.GlacialBorder.copy(alpha = 0.7f), MaterialTheme.shapes.medium)
                            .clickable { onDigitPress(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.primaryText
                        )
                    }
                }
            }
        }

        // Acciones: borrar y limpiar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(ColdPalette.IceSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium)
                    .clickable(onClick = onBackspacePress)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⌫",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ext.referenceAccent
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(ColdPalette.IceSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium)
                    .clickable(onClick = onClearPress)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Limpiar",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.secondaryText
                )
            }
        }
    }
}
