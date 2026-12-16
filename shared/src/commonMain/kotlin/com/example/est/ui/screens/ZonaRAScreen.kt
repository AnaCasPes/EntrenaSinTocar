package com.example.est.ui.screens



import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.est.domain.TipoEjercicio
import com.example.est.ui.components.BigButton
import com.example.est.ui.components.CameraPreview
import com.example.est.ui.components.EstadoVoz
import com.example.est.ui.components.IndicadorVoz


@Composable
fun ZonaRAScreen(
    esterillaColocada: Boolean,
    estadoVoz: EstadoVoz,
    onColocar: () -> Unit,
    onQuitar: () -> Unit,
    onContinuarAEntrenamiento: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {

        Text(
            text = "📍 Zona RA",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Apunta con la cámara trasera al suelo donde vas a colocar la esterilla.",
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clickable(enabled = !esterillaColocada) { onColocar() }
        ) {
            CameraPreview(
                modifier = Modifier.fillMaxWidth().height(320.dp),
                usarCamaraTrasera = true,
                tipoEjercicioActual = { TipoEjercicio.SENTADILLAS },
                onEncuadreCambiado = {},
                onRepeticionDetectada = {},
                onBrazosEnCruzCambiado = {}
            )
        }

        Text(
            text = if (esterillaColocada) {
                "✅ Esterilla colocada. Ya puedes continuar al entrenamiento."
            } else {
                "⬜ Esterilla no colocada: toca la zona del suelo, pulsa \"Colocar\" o di «colocar»."
            },
            color = if (esterillaColocada) Color(0xFF4CAF50) else Color(0xFF757575),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )

        IndicadorVoz(
            estado = estadoVoz,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (!esterillaColocada) {
            BigButton(
                texto = "Colocar",
                onClick = onColocar,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            BigButton(
                texto = "Quitar",
                onClick = onQuitar,
                modifier = Modifier.padding(top = 16.dp)
            )

            Text(
                text = "🔄 Al continuar, la cámara cambiará de trasera a frontal para el entrenamiento.",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            BigButton(
                texto = "Continuar al entrenamiento",
                onClick = onContinuarAEntrenamiento,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}