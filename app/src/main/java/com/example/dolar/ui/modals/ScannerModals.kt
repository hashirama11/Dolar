package com.example.dolar.ui.modals

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.model.AutoConversionItemUi
import com.example.dolar.ui.model.Moneda
import com.example.dolar.ui.model.ScannedProductItemUi
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors

// [SELECTOR DE MONEDA REUTILIZABLE]
@Composable
private fun CurrencySelector(
    selected: Moneda?,
    onSelect: (Moneda) -> Unit
) {
    val ext = LocalColdExtendedColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Moneda.entries.forEach { moneda ->
            val isSelected = moneda == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (isSelected) ext.highlightAccent else ColdPalette.PetrolBand)
                    .clickable { onSelect(moneda) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = moneda.symbol,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) ColdPalette.AbyssNavy else ext.primaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// [MODAL DE ESCANEO DE TASA: CONVERSIÓN INSTANTÁNEA EDITABLE]
@Composable
fun ModalScanRateConversion(
    detectedAmount: String,
    selectedCurrency: Moneda?,
    conversions: List<AutoConversionItemUi>,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (Moneda) -> Unit,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "ESCÁNER • CONVERSIÓN INSTANTÁNEA",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Monto detectado (editable)",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText
            )

            OutlinedTextField(
                value = detectedAmount,
                onValueChange = onAmountChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(color = ext.primaryText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.highlightAccent,
                    unfocusedBorderColor = ColdPalette.GlacialBorder,
                    focusedContainerColor = ColdPalette.IceSurface,
                    unfocusedContainerColor = ColdPalette.IceSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            CurrencySelector(selected = selectedCurrency, onSelect = onCurrencyChange)

            conversions.forEachIndexed { index, item ->
                Surface(
                    color = if (index == 0) ColdPalette.IceSurface else ColdPalette.PetrolBand,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (index == 0) ext.highlightAccent.copy(alpha = 0.5f) else ColdPalette.GlacialBorder,
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText
                        )
                        Text(
                            text = item.convertedAmount,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (index == 0) ext.highlightAccent else ext.referenceAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// [MODAL DE CAPTURA DE PRODUCTO: FOTO + PRECIO + CONVERSIÓN + GUARDADO LOCAL]
@Composable
fun ModalProductCaptureSave(
    productTitle: String,
    priceInput: String,
    selectedCurrency: Moneda?,
    convertedPreviewText: String,
    capturedAtText: String,
    locationLabel: String,
    photoPreviewSlot: @Composable () -> Unit,
    onTitleChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onCurrencyChange: (Moneda) -> Unit,
    onSaveProduct: () -> Unit,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "GUARDAR PRODUCTO EN COLECCIÓN",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(ColdPalette.IceSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                photoPreviewSlot()
            }

            OutlinedTextField(
                value = productTitle,
                onValueChange = onTitleChange,
                singleLine = true,
                placeholder = { Text("Nombre o nota del producto", color = ext.secondaryText) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ext.primaryText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.highlightAccent,
                    unfocusedBorderColor = ColdPalette.GlacialBorder,
                    focusedContainerColor = ColdPalette.IceSurface,
                    unfocusedContainerColor = ColdPalette.IceSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = priceInput,
                onValueChange = onPriceChange,
                singleLine = true,
                placeholder = { Text("Precio (ej. 14.50)", color = ext.secondaryText) },
                textStyle = MaterialTheme.typography.titleMedium.copy(color = ext.primaryText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.highlightAccent,
                    unfocusedBorderColor = ColdPalette.GlacialBorder,
                    focusedContainerColor = ColdPalette.IceSurface,
                    unfocusedContainerColor = ColdPalette.IceSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            CurrencySelector(selected = selectedCurrency, onSelect = onCurrencyChange)

            Surface(
                color = ColdPalette.PetrolBand,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Conversión al momento: ${convertedPreviewText.ifBlank { "—" }}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.referenceAccent
                    )
                    Text(
                        text = "$capturedAtText • $locationLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                }
            }

            Button(
                onClick = onSaveProduct,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.highlightAccent,
                    contentColor = ColdPalette.AbyssNavy
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Guardar en colección local",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// [MODAL DE DETALLE DE PRODUCTO GUARDADO: FOTO + INFO + EDITAR/ELIMINAR]
@Composable
fun ModalProductDetail(
    item: ScannedProductItemUi,
    photo: Bitmap?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "DETALLE DE PRODUCTO",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(ColdPalette.IceSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                if (photo != null) {
                    Image(
                        bitmap = photo.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = "Sin fotografía",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText
                    )
                }
            }

            Text(
                text = item.title.ifBlank { "Producto capturado" },
                style = MaterialTheme.typography.titleMedium,
                color = ext.primaryText
            )

            Text(
                text = "Precio capturado: ${item.originalPriceText}",
                style = MaterialTheme.typography.titleMedium,
                color = ext.primaryText
            )

            // Conversión a USD: histórica (día de guardado) vs actual (hoy)
            Surface(
                color = ColdPalette.PetrolBand,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "USD al guardar",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText
                        )
                        Text(
                            text = item.convertedUsdHistoricalText,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.referenceAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "USD hoy",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText
                        )
                        Text(
                            text = item.convertedUsdCurrentText,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.highlightAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (item.usdVariationText != null) {
                        Text(
                            text = "Variación: ${item.usdVariationText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText
                        )
                    }
                }
            }

            Text(
                text = "${item.appliedRateNote} • ${item.capturedAtText}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = ext.highlightAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.locationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.highlightAccent,
                        contentColor = ColdPalette.AbyssNavy
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Editar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColdPalette.PetrolBand,
                        contentColor = ext.primaryText
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Eliminar",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Eliminar",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// [MODAL DE EDICIÓN DE PRODUCTO GUARDADO]
@Composable
fun ModalProductEdit(
    title: String,
    price: String,
    currency: Moneda?,
    conversionPreview: String,
    photoPreviewSlot: @Composable () -> Unit,
    onPickPhoto: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onCurrencyChange: (Moneda) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    blurredBackground: @Composable () -> Unit
) {
    val ext = LocalColdExtendedColors.current

    ColdModalFrame(
        headerTag = "EDITAR PRODUCTO",
        onDismiss = onClose,
        blurredBackground = blurredBackground
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(ColdPalette.IceSurface)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                photoPreviewSlot()
            }

            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(ColdPalette.PetrolBand)
                    .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.small)
                    .clickable(onClick = onPickPhoto)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cambiar foto",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.primaryText,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                singleLine = true,
                placeholder = { Text("Nombre o nota del producto", color = ext.secondaryText) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ext.primaryText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.highlightAccent,
                    unfocusedBorderColor = ColdPalette.GlacialBorder,
                    focusedContainerColor = ColdPalette.IceSurface,
                    unfocusedContainerColor = ColdPalette.IceSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = price,
                onValueChange = onPriceChange,
                singleLine = true,
                placeholder = { Text("Precio (ej. 14.50)", color = ext.secondaryText) },
                textStyle = MaterialTheme.typography.titleMedium.copy(color = ext.primaryText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.highlightAccent,
                    unfocusedBorderColor = ColdPalette.GlacialBorder,
                    focusedContainerColor = ColdPalette.IceSurface,
                    unfocusedContainerColor = ColdPalette.IceSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            CurrencySelector(selected = currency, onSelect = onCurrencyChange)

            Surface(
                color = ColdPalette.PetrolBand,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Conversión: ${conversionPreview.ifBlank { "—" }}",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.referenceAccent,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.highlightAccent,
                    contentColor = ColdPalette.AbyssNavy
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
