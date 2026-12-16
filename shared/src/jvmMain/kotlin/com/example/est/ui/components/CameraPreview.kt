package com.example.est.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.est.domain.TipoEjercicio

/**
 * Sin cámara/micrófono reales en escritorio, se usa el Panel de pruebas
 * (checkbox de encuadre + "Simular repetición") como alternativa, tal
 * como permite el enunciado cuando no hay dispositivo real disponible.
 */
@Composable
actual fun CameraPreview(
    modifier: Modifier,
    usarCamaraTrasera: Boolean,
    tipoEjercicioActual: () -> TipoEjercicio,
    onEncuadreCambiado: (Boolean) -> Unit,
    onRepeticionDetectada: () -> Unit,
    onBrazosEnCruzCambiado: (Boolean) -> Unit
) {
    val etiquetaCamara = if (usarCamaraTrasera) "trasera (Zona RA)" else "frontal (Entrenamiento)"
    Box(
        modifier = modifier.fillMaxSize().background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Cámara $etiquetaCamara (escritorio) — pendiente de integrar\n" +
                    "Usa el Panel de pruebas para simular encuadre y repeticiones"
        )
        // TODO: captura de webcam + pose detection en escritorio
    }
}