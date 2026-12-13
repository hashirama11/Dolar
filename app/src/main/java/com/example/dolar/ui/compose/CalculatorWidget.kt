package com.example.dolar.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.AppTypography
import com.example.dolar.ui.theme.DolarTheme
import com.example.dolar.ui.theme.DividerColor
import com.example.dolar.ui.theme.SurfaceCardLight

@Composable
fun CalculatorWidget(
    bestRateDouble: Double,
    bcvRateDouble: Double,
    modifier: Modifier = Modifier
) {
    var usdtAmount by remember { mutableStateOf("100") }
    val amount = usdtAmount.toDoubleOrNull() ?: 0.0
    val vesTotal = amount * bestRateDouble
    val bcvTotal = amount * bcvRateDouble
    val diff = vesTotal - bcvTotal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCardLight)
                .border(1.dp, DividerColor, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Input compacto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                BasicTextField(
                    value = usdtAmount,
                    onValueChange = { usdtAmount = it.filter { char -> char.isDigit() } },
                    textStyle = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(60.dp)
                )
                Text("USDT", style = AppTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
            }

            // Resultado equivalente
            Text(
                text = "≈ ${String.format("%,.2f", vesTotal)} VES",
                style = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Text(
            text = "En BCV serían ${String.format("%,.2f", bcvTotal)} VES (Diferencia de +${String.format("%,.2f", diff)} VES)",
            style = AppTypography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorWidgetPreview() {
    DolarTheme {
        CalculatorWidget(
            bestRateDouble = 3012.50,
            bcvRateDouble = 2850.00
        )
    }
}