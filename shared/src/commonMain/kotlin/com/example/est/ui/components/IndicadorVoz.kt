package com.example.est.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class EstadoVoz {
    ESCUCHANDO,
    PROCESANDO,
    INACTIVO,
    NO_ENTENDIDO
}

@Composable
fun IndicadorVoz(
    estado: EstadoVoz,
    modifier: Modifier = Modifier
) {
    val (texto, color) = when (estado) {
        EstadoVoz.ESCUCHANDO -> "🎤 Escuchando..." to Color(0xFF4CAF50)
        EstadoVoz.PROCESANDO -> "⏳ Procesando..." to Color(0xFF2196F3)
        EstadoVoz.NO_ENTENDIDO -> "❓ No te he entendido" to Color(0xFFE53935)
        EstadoVoz.INACTIVO -> "🔇 Micrófono inactivo" to Color(0xFF757575)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color)
            .padding(12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Text(text = texto)
    }
}