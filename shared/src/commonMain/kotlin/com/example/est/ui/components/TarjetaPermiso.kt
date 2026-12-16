package com.example.est.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.est.ui.components.BigButton

enum class EstadoPermiso {
    NO_SOLICITADO,
    CONCEDIDO,
    DENEGADO
}

@Composable
fun TarjetaPermiso(
    nombrePermiso: String,
    estado: EstadoPermiso,
    onSolicitar: () -> Unit,
    onAbrirAjustes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = when (estado) {
        EstadoPermiso.CONCEDIDO -> Color(0xFF1B5E20)
        EstadoPermiso.DENEGADO -> Color(0xFFB71C1C)
        EstadoPermiso.NO_SOLICITADO -> Color(0xFF424242)
    }

    val textoEstado = when (estado) {
        EstadoPermiso.CONCEDIDO -> "concedido ✅"
        EstadoPermiso.DENEGADO -> "denegado ❌"
        EstadoPermiso.NO_SOLICITADO -> "pendiente"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorFondo)
            .padding(16.dp)
    ) {
        Text(text = "Permiso de $nombrePermiso: $textoEstado")

        Spacer(modifier = Modifier.height(8.dp))

        when (estado) {
            EstadoPermiso.NO_SOLICITADO -> {
                BigButton(
                    texto = "Conceder $nombrePermiso",
                    onClick = onSolicitar
                )
            }
            EstadoPermiso.DENEGADO -> {
                BigButton(
                    texto = "Abrir Ajustes",
                    onClick = onAbrirAjustes
                )
            }
            EstadoPermiso.CONCEDIDO -> {
                // No se necesita botón, el permiso ya está concedido
            }
        }
    }
}