package com.example.dolar.ui.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.DolarTheme
import com.example.dolar.ui.theme.DividerColor
import com.example.dolar.ui.theme.EmeraldGreen
import com.example.dolar.ui.theme.SurfaceCardLight
import com.example.dolar.ui.theme.TextPrimary
import com.example.dolar.ui.theme.UsdtGreenBg


@Composable
fun AppHeader(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(UsdtGreenBg),
                contentAlignment = Alignment.Center
            ) {
                UsdtIcon(size = 20.dp)
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Dólar USDT",
                        style = AppTypography.titleLarge
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreen)
                    )
                }
                Text(
                    text = "usdt.com.ve • Actualizado hace unos instantes",
                    style = AppTypography.bodySmall
                )
            }
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .size(40.dp)
                .background(SurfaceCardLight, CircleShape)
                .border(1.dp, DividerColor, CircleShape)
        ) {
            Canvas(
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onRefresh)
            ) {
                val stroke = size.minDimension * 0.12f
                val padding = stroke * 1.2f
                drawArc(
                    color = TextPrimary,
                    startAngle = 35f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(padding, padding),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - padding * 2,
                        size.height - padding * 2
                    ),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppHeaderPreview() {
    DolarTheme {
        AppHeader(onRefresh = {})
    }
}