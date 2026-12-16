package com.example.est.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.est.ui.components.BigButton


private const val MOSTRAR_PANEL_PRUEBAS = false

@Composable
fun PanelPruebas(
    encuadreCorrecto: Boolean,
    onCambiarEncuadre: (Boolean) -> Unit,
    onSimularRepeticion: () -> Unit,
    onOrdenEscrita: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!MOSTRAR_PANEL_PRUEBAS) return

    var textoOrden by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        HorizontalDivider()

        Text("🧪 Panel de pruebas (solo desarrollo, sin cámara/mic)")

        Row {
            Checkbox(checked = encuadreCorrecto, onCheckedChange = onCambiarEncuadre)
            Text("Encuadre correcto (simulado)")
        }

        BigButton(
            texto = "Simular repetición",
            onClick = onSimularRepeticion
        )

        OutlinedTextField(
            value = textoOrden,
            onValueChange = { textoOrden = it },
            label = { Text("Orden escrita (empezar, pausa...)") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )

        BigButton(
            texto = "Enviar",
            modifier = Modifier.padding(top = 8.dp),
            onClick = {
                onOrdenEscrita(textoOrden)
                textoOrden = ""
            }
        )
    }
}