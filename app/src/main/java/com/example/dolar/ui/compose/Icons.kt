package com.example.dolar.ui.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun UsdtIcon(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        // Círculo base
        drawCircle(color = Color(0xFF26A17B))
        // Símbolo Tether 'T'
        val path = Path().apply {
            moveTo(w * 0.28f, h * 0.32f)
            lineTo(w * 0.72f, h * 0.32f)
            moveTo(w * 0.50f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.72f)
            // Barra superior de la T
            moveTo(w * 0.30f, h * 0.42f)
            lineTo(w * 0.70f, h * 0.42f)
        }
        drawPath(path, color = Color.White, style = Stroke(width = w * 0.08f))
    }
}

@Composable
fun BinanceIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = size.toPx()
        val h = size.toPx()
        val c = w / 2f
        val r = w * 0.22f
        // Rombo central
        val path = Path().apply {
            moveTo(c, c - r)
            lineTo(c + r, c)
            lineTo(c, c + r)
            lineTo(c - r, c)
            close()
            // Alas externas de Binance
            moveTo(c, c - r * 1.9f)
            lineTo(c + r * 0.9f, c - r)
            lineTo(c, c - r * 0.1f)
            lineTo(c - r * 0.9f, c - r)
            close()
            moveTo(c, c + r * 1.9f)
            lineTo(c + r * 0.9f, c + r)
            lineTo(c, c + r * 0.1f)
            lineTo(c - r * 0.9f, c + r)
            close()
        }
        drawPath(path, color = Color(0xFFF0B90B))
    }
}

@Composable
fun BcvIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        drawCircle(color = Color(0xFF1D4ED8))
        // Escudo / Columnas estilizadas simplificadas
        val w = size.toPx()
        val h = size.toPx()
        drawCircle(color = Color.White, radius = w * 0.30f, style = Stroke(width = w * 0.05f))
        val path = Path().apply {
            moveTo(w * 0.40f, h * 0.42f)
            lineTo(w * 0.40f, h * 0.58f)
            moveTo(w * 0.50f, h * 0.38f)
            lineTo(w * 0.50f, h * 0.62f)
            moveTo(w * 0.60f, h * 0.42f)
            lineTo(w * 0.60f, h * 0.58f)
        }
        drawPath(path, color = Color.White, style = Stroke(width = w * 0.06f))
    }
}

@Preview(showBackground = true)
@Composable
private fun UsdtIconPreview() {
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        UsdtIcon(size = 40.dp)
    }
}

@Preview(showBackground = true)
@Composable
private fun BinanceIconPreview() {
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        BinanceIcon(size = 40.dp)
    }
}

@Preview(showBackground = true)
@Composable
private fun BcvIconPreview() {
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        BcvIcon(size = 40.dp)
    }
}