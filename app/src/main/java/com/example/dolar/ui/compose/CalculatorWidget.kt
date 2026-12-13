package com.example.dolar.ui.compose

import androidx.compose.runtime.Composable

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