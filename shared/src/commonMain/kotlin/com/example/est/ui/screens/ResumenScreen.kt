package com.example.est.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.est.domain.Accion
import com.example.est.domain.OrigenAccion
import com.example.est.domain.ResultadoEjercicio
import com.example.est.domain.ResumenEntrenamiento
import com.example.est.domain.TipoAccion
import com.example.est.ui.components.BigButton
import com.example.est.ui.components.DetectorSonrisa
import kotlinx.coroutines.delay

/** Tiempo que hay que mantener la sonrisa para confirmar el favorito. */
private const val DURACION_SONRISA_MS = 800L

@Composable
fun ResumenScreen(
    resumen: ResumenEntrenamiento,
    onGuardarFavorito: () -> Unit,
    onVolverInicio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sonriendoActivo by remember { mutableStateOf(false) }
    var progresoSonrisaPorcentaje by remember { mutableStateOf(0) }

    // 😊 Igual que "brazos en cruz 2 s" en Entrenamiento: hay que MANTENER
    // la sonrisa 0,8 s seguidos, no basta un instante.
    LaunchedEffect(sonriendoActivo, resumen.esFavorito) {
        if (sonriendoActivo && !resumen.esFavorito) {
            var transcurrido = 0L
            while (transcurrido < DURACION_SONRISA_MS && sonriendoActivo) {
                delay(100)
                transcurrido += 100
                progresoSonrisaPorcentaje = ((transcurrido * 100) / DURACION_SONRISA_MS).toInt()
            }
            if (transcurrido >= DURACION_SONRISA_MS) {
                onGuardarFavorito()
            }
        } else {
            progresoSonrisaPorcentaje = 0
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "📋 Resumen: ${resumen.rutina.nombre}",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Text("⏱ Tiempo total: ${resumen.tiempoTotalSegundos / 60}m ${resumen.tiempoTotalSegundos % 60}s")
        }

        item {
            Text("Ejercicios:", style = MaterialTheme.typography.titleLarge)
        }

        items(resumen.resultados) { resultado: ResultadoEjercicio ->
            Text("• ${resultado.ejercicio.nombre}: ${resultado.repeticionesCompletadas}/${resultado.ejercicio.objetivoRepeticiones}")
        }

        item {
            Text("Últimas órdenes:", style = MaterialTheme.typography.titleLarge)
        }

        items(resumen.ultimasOrdenes) { accion: Accion ->
            Text("${textoAccion(accion)} — ${textoOrigen(accion)}")
        }

        if (!resumen.esFavorito) {
            item {
                Text(
                    text = "😊 Sonríe para guardar como favorito",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            item {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                    DetectorSonrisa(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        onSonriendoCambiado = { sonriendoActivo = it }
                    )
                }
            }

            if (progresoSonrisaPorcentaje > 0) {
                item {
                    Text(
                        text = "😊 Manteniendo sonrisa... $progresoSonrisaPorcentaje%",
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { liveRegion = LiveRegionMode.Assertive }
                    )
                }
            }
        }

        item {
            BigButton(
                texto = if (resumen.esFavorito) "⭐ Guardado como favorito" else "Guardar como favorito",
                habilitado = !resumen.esFavorito,
                onClick = onGuardarFavorito
            )
        }

        item {
            BigButton(
                texto = "Volver al inicio",
                onClick = onVolverInicio
            )
        }
    }
}

private fun textoAccion(accion: Accion): String = when (accion.tipo) {
    TipoAccion.EMPEZAR -> "Empezar"
    TipoAccion.PAUSA -> "Pausa"
    TipoAccion.SIGUIENTE -> "Siguiente ejercicio"
    TipoAccion.TERMINAR -> "Terminar"
    TipoAccion.AYUDA -> "Ayuda"
    TipoAccion.FAVORITO -> "Favorito"
}

private fun textoOrigen(accion: Accion): String = when (accion.origen) {
    OrigenAccion.VOZ -> "🎤 Voz"
    OrigenAccion.POSTURA -> "🧍 Postura"
    OrigenAccion.TOQUE -> "👆 Toque"
    OrigenAccion.TECLADO -> "⌨️ Teclado"
    OrigenAccion.AUTOMATICO -> "⏱️ Automático"
}