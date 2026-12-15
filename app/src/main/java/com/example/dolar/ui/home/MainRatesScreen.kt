package com.example.dolar.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.model.BottomBarDestination
import com.example.dolar.ui.model.HeroRateUiModel
import com.example.dolar.ui.model.RateRowUiModel
import com.example.dolar.ui.theme.ColdPalette
import com.example.dolar.ui.theme.LocalColdExtendedColors
import kotlinx.coroutines.launch

private const val DROP_MS = 650

// [PANTALLA PRINCIPAL: CONTENEDOR DE A + B + C]
// Propósito: Combinar la caída inicial, ComposeA (2/3 -> 1/3), ComposeB y ComposeC en la vista base.
// Conecta con: Los callbacks de gesto, apertura de ModalAa/ModalBb y navegación de ComposeC.
@Composable
fun MainRatesScreen(
    heroRate: HeroRateUiModel?,
    rows: List<RateRowUiModel>,
    isDropping: Boolean,
    showBottomBar: Boolean,
    onHeroClick: () -> Unit,
    onRowClick: (RateRowUiModel) -> Unit,
    onAccelerateDrop: () -> Unit,
    onBottomBarSelect: (BottomBarDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current
    val scope = rememberCoroutineScope()
    val progreso = remember { mutableFloatStateOf(0f) }
    val drop = remember { Animatable(1f) }

    // Animación de caída: corre en paralelo con el drop del ViewModel (FALLING -> SETTLED).
    LaunchedEffect(isDropping) {
        if (isDropping) {
            drop.snapTo(1f)
            drop.animateTo(0f, tween(DROP_MS))
        }
    }

    fun acelerarDrop() {
        onAccelerateDrop()
        scope.launch { drop.animateTo(0f, tween(150)) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ColdPalette.AbyssNavy)
    ) {
        val heroFraction = ext.heroInitialFraction -
            progreso.floatValue * (ext.heroInitialFraction - ext.heroMinFraction)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(rememberNestedScrollConnection(progreso, constraints.maxHeight))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
            // [COMPOSE A: CONTENEDOR SUPERIOR VARIABLE 2/3 -> 1/3]
            ComposeAPoolContainer(
                heroRate = heroRate,
                compactness = progreso.floatValue,
                onClick = {
                    acelerarDrop()
                    onHeroClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(heroFraction)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )

            // [COMPOSE B: LISTA VERTICAL DE TASAS EN 3 SECCIONES]
            ComposeBRatesCarousel(
                rows = rows,
                onRowClick = onRowClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // [COMPOSE C: BARRA INFERIOR FIJA DE 3 BOTONES]
            if (showBottomBar) {
                ComposeCBottomBar(
                    selectedDestination = BottomBarDestination.HOME,
                    onSelect = onBottomBarSelect,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // [CAPA DE CAÍDA INICIAL A PANTALLA COMPLETA]
        if (isDropping && drop.value > 0.01f) {
            FullScreenHeroDropOverlay(
                heroRate = heroRate,
                dropProgress = 1f - drop.value,
                onInteract = ::acelerarDrop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = drop.value
                        translationY = (1f - drop.value) * 180f
                    }
            )
            }
        }
    }
}

// [CONEXIÓN DE SCROLL ANIDADO]
// Propósito: Coordinar "primero encoge ComposeA (progreso 0->1) y luego scrollea la lista de ComposeB".
// El recorrido completo de progreso equivale a 1/3 de la altura útil (gesto 1:1 con lo que se mueve).
@Composable
private fun rememberNestedScrollConnection(
    progreso: androidx.compose.runtime.MutableFloatState,
    alturaMaxima: Int
): NestedScrollConnection = remember(alturaMaxima) {
    val maxScrollPx = alturaMaxima / 3f
    object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy < 0 && progreso.floatValue < 1f) {
                val consumido = minOf(-dy, maxScrollPx * (1f - progreso.floatValue))
                progreso.floatValue = (progreso.floatValue + consumido / maxScrollPx).coerceIn(0f, 1f)
                return Offset(0f, -consumido)
            }
            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            val dy = available.y
            if (dy > 0 && progreso.floatValue > 0f) {
                val consumido = minOf(dy, maxScrollPx * progreso.floatValue)
                progreso.floatValue = (progreso.floatValue - consumido / maxScrollPx).coerceIn(0f, 1f)
                return Offset(0f, consumido)
            }
            return Offset.Zero
        }
    }
}

// [PIEZA COMPOSE A]
// Propósito: Renderizar la tasa favorita dentro de una superficie fría tipo piscina con borde luminoso.
// Conecta con: HeroRateUiModel y el evento de apertura de ModalAa.
@Composable
fun ComposeAPoolContainer(
    heroRate: HeroRateUiModel?,
    compactness: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, ColdPalette.GlacialBorder, MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        color = ext.poolSurface,
        shape = MaterialTheme.shapes.large
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ColdPalette.IceSurface.copy(alpha = 0.65f),
                            ext.poolSurface,
                            ColdPalette.AbyssNavy.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = if (compactness > 0.5f) 10.dp else 18.dp)
        ) {
            Text(
                text = "Toca para ajustar",
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactness > 0.5f) 4.dp else 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compactness > 0.5f) 38.dp else 54.dp)
                        .clip(CircleShape)
                        .background(ColdPalette.CyanGlowSoft)
                        .border(1.dp, ext.highlightAccent.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = heroRate?.symbol ?: "·",
                        style = if (compactness > 0.5f) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        color = ext.highlightAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = heroRate?.formattedValue ?: "—",
                    style = if (compactness > 0.5f) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.displayLarge
                    },
                    color = ext.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = listOfNotNull(
                        heroRate?.title,
                        heroRate?.updatedAtText,
                        heroRate?.sourceBadge
                    ).joinToString(" • ").ifBlank { "Cargando…" },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// [SUPERPOSICIÓN DE CAÍDA INICIAL]
// Propósito: Cubrir toda la pantalla al abrir la app con la tasa favorita antes de asentarse en A.
// Conecta con: Arranque de la app y aceleración por toque/arrastre del usuario.
@Composable
private fun FullScreenHeroDropOverlay(
    heroRate: HeroRateUiModel?,
    dropProgress: Float,
    onInteract: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ColdPalette.AbyssNavy,
                        ColdPalette.SlatePool,
                        ColdPalette.AbyssNavy
                    )
                )
            )
            .clickable(onClick = onInteract),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = heroRate?.symbol ?: "·",
                style = MaterialTheme.typography.displayLarge,
                color = ext.highlightAccent
            )
            Text(
                text = heroRate?.formattedValue ?: "—",
                style = MaterialTheme.typography.displayLarge,
                color = ext.primaryText
            )
            Text(
                text = if (dropProgress < 0.5f) "Cargando tasa..." else "Asentando en piscina...",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryText
            )
        }
    }
}

// [PIEZA COMPOSE B]
// Propósito: Mostrar la lista de tasas en franjas horizontales de 3 secciones separadas.
// Conecta con: El scroll anidado del contenedor raíz y el tap en cada fila para abrir ModalBb.
@Composable
fun ComposeBRatesCarousel(
    rows: List<RateRowUiModel>,
    onRowClick: (RateRowUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Column(
        modifier = modifier
            .background(ColdPalette.AbyssNavy)
    ) {
        Text(
            text = "Desliza hacia arriba para ver más tasas",
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 6.dp, bottom = 6.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(rows, key = { it.id }) { row ->
                ComposeBRateRow(
                    row = row,
                    onClick = { onRowClick(row) }
                )
            }
        }
    }
}

// [FILA DE COMPOSE B: 3 SECCIONES ESPACIADAS]
// Propósito: Separar visualmente Símbolo/Divisa, Tasa Oficial y Tasa Paralela/Referencia sin formato de tabla rígida.
// Conecta con: RateRowUiModel y apertura de ModalBb al tocar la fila.
@Composable
fun ComposeBRateRow(
    row: RateRowUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, ColdPalette.GlacialBorder.copy(alpha = 0.65f), MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        color = ext.rowSurface,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Sección 1: Nombre y símbolo de la divisa
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1.1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ColdPalette.IceSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = row.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.highlightAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = row.currencyName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Divisa",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Sección 2: Tasa oficial (o compra en P2P)
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(0.95f)
            ) {
                Text(
                    text = row.officialLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText
                )
                Text(
                    text = row.officialValue,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Sección 3: Tasa paralela o referencia
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(0.95f)
            ) {
                Text(
                    text = row.parallelLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.referenceAccent
                )
                Text(
                    text = row.parallelValue,
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.referenceAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (row.deltaText != null) {
                    Text(
                        text = row.deltaText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                }
            }
        }
    }
}

// [PIEZA COMPOSE C]
// Propósito: Mantener la barra inferior fija con Inicio (izq), Escáner (centro) y Calculadora (der).
// Conecta con: Navegación entre vistas base; no se muestra dentro de ModalAa ni ModalBb.
@Composable
fun ComposeCBottomBar(
    selectedDestination: BottomBarDestination,
    onSelect: (BottomBarDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current

    Surface(
        modifier = modifier
            .border(1.dp, ColdPalette.GlacialBorder.copy(alpha = 0.5f), RoundedCornerShape(0.dp)),
        color = ext.poolSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarActionItem(
                label = "Inicio",
                icon = Icons.Outlined.Home,
                selected = selectedDestination == BottomBarDestination.HOME,
                onClick = { onSelect(BottomBarDestination.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomBarActionItem(
                label = "Escáner",
                icon = Icons.Outlined.QrCodeScanner,
                selected = selectedDestination == BottomBarDestination.SCANNER,
                onClick = { onSelect(BottomBarDestination.SCANNER) },
                modifier = Modifier.weight(1f)
            )
            BottomBarActionItem(
                label = "Calculadora",
                icon = Icons.Outlined.Calculate,
                selected = selectedDestination == BottomBarDestination.CALCULATOR,
                onClick = { onSelect(BottomBarDestination.CALCULATOR) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomBarActionItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalColdExtendedColors.current
    val tint = if (selected) ext.highlightAccent else ext.secondaryText

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
