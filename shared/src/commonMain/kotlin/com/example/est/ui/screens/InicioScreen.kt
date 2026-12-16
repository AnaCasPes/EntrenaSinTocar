package com.example.est.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.est.domain.RUTINAS_EJEMPLO
import com.example.est.domain.Rutina
import com.example.est.ui.components.BigButton
import com.example.est.ui.components.EstadoPermiso
import com.example.est.ui.components.TarjetaPermiso

@Composable
fun InicioScreen(
    estadoPermisoCamara: EstadoPermiso,
    estadoPermisoMicrofono: EstadoPermiso,
    onSolicitarPermisoCamara: () -> Unit,
    onSolicitarPermisoMicrofono: () -> Unit,
    onAbrirAjustes: () -> Unit,
    onRutinaElegida: (Rutina) -> Unit,
    modifier: Modifier = Modifier
) {
    val permisosListos = estadoPermisoCamara == EstadoPermiso.CONCEDIDO &&
            estadoPermisoMicrofono == EstadoPermiso.CONCEDIDO

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🏋️ Entrenamiento en casa",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            TarjetaPermiso(
                nombrePermiso = "Cámara",
                estado = estadoPermisoCamara,
                onSolicitar = onSolicitarPermisoCamara,
                onAbrirAjustes = onAbrirAjustes
            )
        }

        item {
            TarjetaPermiso(
                nombrePermiso = "Micrófono",
                estado = estadoPermisoMicrofono,
                onSolicitar = onSolicitarPermisoMicrofono,
                onAbrirAjustes = onAbrirAjustes
            )
        }

        if (!permisosListos) {
            item {
                Text(
                    text = "⚠️ Concede los dos permisos para poder elegir una rutina",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            Text(
                text = "Elige tu rutina:",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(RUTINAS_EJEMPLO) { rutina ->
            Column {
                Text(rutina.nombre, style = MaterialTheme.typography.titleMedium)
                BigButton(
                    texto = "Empezar ${rutina.nombre}",
                    habilitado = permisosListos,
                    onClick = { onRutinaElegida(rutina) }
                )
            }
        }
    }
}