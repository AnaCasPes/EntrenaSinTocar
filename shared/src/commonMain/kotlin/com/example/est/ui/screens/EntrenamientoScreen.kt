package com.example.est.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.est.domain.Ejercicio
import com.example.est.domain.TipoEjercicio
import com.example.est.ui.components.BarraPosturaPausa
import com.example.est.ui.components.BigButton
import com.example.est.ui.components.CameraPreview
import com.example.est.ui.components.EstadoVoz
import com.example.est.ui.components.IndicadorVoz
import com.example.est.ui.components.MarcadorEncuadre

enum class EstadoEntrenamientoUI { PREPARADO, EN_CURSO, PAUSADO }

@Composable
fun EntrenamientoScreen(
    ejercicioActual: Ejercicio,
    numeroEjercicio: Int,
    totalEjercicios: Int,
    repeticionesActuales: Int,
    cronometroSegundos: Int,
    estado: EstadoEntrenamientoUI,
    encuadreCorrecto: Boolean,
    estadoVoz: EstadoVoz,
    progresoPosturaPausa: Float,
    anuncioAutomatico: String?,
    tipoEjercicioActual: () -> TipoEjercicio,
    onEncuadreCambiado: (Boolean) -> Unit,
    onRepeticionDetectada: () -> Unit,
    onBrazosEnCruzCambiado: (Boolean) -> Unit,
    onPausaSeguir: () -> Unit,
    onSiguiente: () -> Unit,
    onTerminar: () -> Unit,
    onAyuda: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarConfirmacionTerminar by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {

        Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
            CameraPreview(
                modifier = Modifier.fillMaxWidth().height(320.dp),
                tipoEjercicioActual = tipoEjercicioActual,
                onEncuadreCambiado = onEncuadreCambiado,
                onRepeticionDetectada = onRepeticionDetectada,
                onBrazosEnCruzCambiado = onBrazosEnCruzCambiado
            )
            MarcadorEncuadre(
                encuadreCorrecto = encuadreCorrecto,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = "Ejercicio $numeroEjercicio de $totalEjercicios: ${ejercicioActual.nombre}",
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = "$repeticionesActuales / ${ejercicioActual.objetivoRepeticiones}",
            style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .semantics { liveRegion = LiveRegionMode.Assertive }
        )

        Text(text = "Tiempo: ${formatTiempo(cronometroSegundos)}")

        if (!encuadreCorrecto) {
            Text(
                text = "⚠️ Sin encuadre correcto no se cuenta",
                color = Color(0xFFE53935),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (estado == EstadoEntrenamientoUI.PAUSADO) {
            Text(
                text = "⏸️ En pausa: no se cuenta hasta reanudar",
                color = Color(0xFFE53935),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        IndicadorVoz(
            estado = estadoVoz,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (progresoPosturaPausa > 0f) {
            BarraPosturaPausa(
                progreso = progresoPosturaPausa,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (anuncioAutomatico != null) {
            Text(
                text = "📢 $anuncioAutomatico",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            BigButton(
                texto = if (estado == EstadoEntrenamientoUI.EN_CURSO) "Pausa" else "Seguir",
                onClick = onPausaSeguir,
                modifier = Modifier.weight(1f)
            )
            BigButton(
                texto = "Siguiente",
                onClick = onSiguiente,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BigButton(
                texto = "Terminar",
                onClick = { mostrarConfirmacionTerminar = true },
                modifier = Modifier.weight(1f)
            )
            BigButton(
                texto = "Ayuda",
                onClick = onAyuda,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (mostrarConfirmacionTerminar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionTerminar = false },
            title = { Text("¿Terminar entrenamiento?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmacionTerminar = false
                    onTerminar()
                }) { Text("Sí, terminar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionTerminar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun formatTiempo(segundos: Int): String {
    val minutos = segundos / 60
    val segs = segundos % 60
    return "${minutos.toString().padStart(2, '0')}:${segs.toString().padStart(2, '0')}"
}