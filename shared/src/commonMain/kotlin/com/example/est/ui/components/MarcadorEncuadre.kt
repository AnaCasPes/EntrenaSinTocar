package com.example.est.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MarcadorEncuadre(
    encuadreCorrecto: Boolean,
    modifier: Modifier = Modifier
) {
    val color = if (encuadreCorrecto) Color(0xFF4CAF50) else Color(0xFFE53935)
    val texto = if (encuadreCorrecto) "✅ Encuadre correcto" else "⚠️ Colócate dentro del encuadre"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.65f))
            .border(width = 4.dp, color = color)
            .padding(8.dp)
    ) {
        Text(
            text = texto,
            color = Color.White
        )
    }}