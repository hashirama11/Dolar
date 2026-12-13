package com.example.dolar.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.BcvBlueBg
import com.example.dolar.ui.theme.BybitOrange
import com.example.dolar.ui.theme.DividerColor
import com.example.dolar.ui.theme.EmeraldGreen
import com.example.dolar.ui.theme.EmeraldGreenBg

@Composable
fun MarketRatesSection(
    binanceBuy: String,
    binanceSell: String,
    bybitBuy: String,
    bybitSell: String,
    bcvRate: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mercado hoy",
            style = AppTypography.titleSmall,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Fila Binance
        MarketRow(
            icon = { BinanceIcon() },
            title = "Binance P2P",
            tag = "Mejor",
            tagColor = EmeraldGreenBg,
            tagTextColor = EmeraldGreen,
            buyRate = binanceBuy,
            sellRate = binanceSell
        )

        Divider(color = DividerColor, thickness = 1.dp)

        // Fila Bybit
        MarketRow(
            icon = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BybitOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text("B", color = Color.White, style = AppTypography.labelSmall)
                }
            },
            title = "Bybit P2P",
            buyRate = bybitBuy,
            sellRate = bybitSell
        )

        Divider(color = DividerColor, thickness = 1.dp)

        // Fila BCV
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BcvBlueBg),
                    contentAlignment = Alignment.Center
                ) {
                    BcvIcon()
                }
                Column {
                    Text("Banco Central (BCV)", style = AppTypography.bodyLarge)
                    Text("Tasa oficial", style = AppTypography.bodySmall)
                }
            }
            Text(
                text = "$bcvRate VES",
                style = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun MarketRow(
    icon: @Composable () -> Unit,
    title: String,
    buyRate: String,
    sellRate: String,
    tag: String? = null,
    tagColor: Color = Color.Transparent,
    tagTextColor: Color = Color.Transparent
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(title, style = AppTypography.bodyLarge)
                    if (tag != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(tagColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(tag, style = AppTypography.labelSmall, color = tagTextColor)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(horizontalAlignment = Alignment.End) {
                Text(buyRate, style = AppTypography.bodyLarge.copy(color = EmeraldGreen))
                Text("Compra", style = AppTypography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(sellRate, style = AppTypography.bodyLarge)
                Text("Venta", style = AppTypography.bodySmall)
            }
        }
    }
}