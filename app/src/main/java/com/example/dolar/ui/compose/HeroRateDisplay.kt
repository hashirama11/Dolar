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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.AmberBrechaBg
import com.example.dolar.ui.theme.DolarTheme
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.EmeraldGreen
import com.example.dolar.ui.theme.EmeraldGreenBg
import com.example.dolar.ui.theme.TextSecondary

@Composable
fun HeroRateDisplay(
    bestRate: String,
    bcvRate: String,
    gapPercent: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Badge superior
        Surface(
            color = EmeraldGreenBg,
            shape = RoundedCornerShape(100.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(EmeraldGreen)
                )
                Text(
                    text = "Binance • Mejor precio",
                    style = AppTypography.labelSmall,
                    color = EmeraldGreen
                )
            }
        }

        // Tasa gigante
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = bestRate,
                style = AppTypography.displayLarge
            )
            Text(
                text = " VES",
                style = AppTypography.titleLarge.copy(color = TextSecondary),
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
        }

        // Subtítulo de brecha y BCV
        Surface(
            color = AmberBrechaBg.copy(alpha = 0.5f),
            shape = RoundedCornerShape(100.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = "BCV $bcvRate • Brecha $gapPercent",
                style = AppTypography.bodySmall.copy(
                    color = Color(0xFFB45309), // Ámbar oscuro legible
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HeroRateDisplayPreview() {
    DolarTheme {
        HeroRateDisplay(
            bestRate = "3.012,50",
            bcvRate = "2.850,00",
            gapPercent = "+5,70%"
        )
    }
}