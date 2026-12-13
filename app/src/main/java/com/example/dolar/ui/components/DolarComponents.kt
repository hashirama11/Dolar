package com.example.dolar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.model.ConversionItem
import com.example.dolar.ui.model.CurrencyType
import com.example.dolar.ui.model.P2pMarketSnapshot
import com.example.dolar.ui.model.RateKind
import com.example.dolar.ui.model.formatSignedPercent
import com.example.dolar.ui.model.formatVes
import com.example.dolar.ui.theme.ConvertedValueStyle
import com.example.dolar.ui.theme.DolarTheme
import com.example.dolar.ui.theme.P2pPriceStyle
import com.example.dolar.ui.theme.RateValueStyle

@Composable
fun OfflineStatusPill(
    label: String,
    isStaleWarning: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    val bgColor = if (isStaleWarning) colors.parallelContainer else colors.surfaceVariant
    val fgColor = if (isStaleWarning) colors.onParallelContainer else colors.onSurfaceVariant
    val dotColor = if (isStaleWarning) colors.parallelAccent else colors.officialAccent

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, colors.border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Icon(
            imageVector = Icons.Outlined.Storage,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
fun RateTileWidget(
    title: String,
    valueFormatted: String,
    updatedLabel: String,
    accentColor: Color,
    badgeText: String? = null,
    badgeContainerColor: Color? = null,
    badgeTextColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (badgeText != null && badgeContainerColor != null && badgeTextColor != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeContainerColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeTextColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = valueFormatted,
                    style = RateValueStyle,
                    color = colors.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Act. $updatedLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun P2pMarketWidget(
    market: P2pMarketSnapshot,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(colors.p2pContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = colors.p2pAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Mercado P2P USDT",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.parallelContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Brecha ${formatSignedPercent(market.gapPercent)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onParallelContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                P2pExchangeMiniCard(
                    venue = market.binance.venueName,
                    buyFormatted = formatVes(market.binance.buyVes),
                    sellFormatted = formatVes(market.binance.sellVes),
                    modifier = Modifier.weight(1f)
                )
                P2pExchangeMiniCard(
                    venue = market.bybit.venueName,
                    buyFormatted = formatVes(market.bybit.buyVes),
                    sellFormatted = formatVes(market.bybit.sellVes),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun P2pExchangeMiniCard(
    venue: String,
    buyFormatted: String,
    sellFormatted: String,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = venue,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.p2pAccent
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Compra",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = buyFormatted,
                style = P2pPriceStyle,
                color = colors.onSurface
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Venta",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = sellFormatted,
                style = P2pPriceStyle,
                color = colors.onSurface
            )
        }
    }
}

@Composable
fun CurrencySegmentedSwitch(
    selectedCurrency: CurrencyType,
    onSelectCurrency: (CurrencyType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CurrencyType.entries.forEach { currency ->
            val selected = currency == selectedCurrency
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (selected) colors.surface else Color.Transparent)
                    .then(
                        if (selected) {
                            Modifier.border(1.dp, colors.border, RoundedCornerShape(11.dp))
                        } else {
                            Modifier
                        }
                    )
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currency.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) colors.onSurface else colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TripleConversionList(
    items: List<ConversionItem>,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val accent = when (item.kind) {
                RateKind.OFICIAL -> colors.officialAccent
                RateKind.PARALELO -> colors.parallelAccent
                RateKind.P2P -> colors.p2pAccent
            }
            val icon = when (item.kind) {
                RateKind.OFICIAL -> Icons.Rounded.AccountBalance
                RateKind.PARALELO -> Icons.Rounded.CurrencyExchange
                RateKind.P2P -> Icons.Rounded.Hub
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                if (item.gapBadgeText != null) {
                                    Text(
                                        text = item.gapBadgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onParallelContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.parallelContainer)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.subtitleRateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = item.convertedAmountFormatted,
                        style = ConvertedValueStyle,
                        color = accent
                    )
                }
            }
        }
    }
}
