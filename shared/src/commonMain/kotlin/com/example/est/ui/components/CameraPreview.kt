package com.example.est.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.est.domain.TipoEjercicio

/**
 * Muestra la cámara con el esqueleto detectado superpuesto y reporta
 * el resultado de la detección de postura mediante callbacks.
 *
 * @param usarCamaraTrasera false = cámara frontal (Entrenamiento), true =
 *        cámara trasera (Zona RA). Solo una cámara puede estar activa a la vez.
 * @param tipoEjercicioActual se consulta en cada fotograma (puede cambiar
 *        durante el entrenamiento al avanzar de ejercicio).
 * @param onEncuadreCambiado true si la persona está correctamente encuadrada.
 * @param onRepeticionDetectada se llama una vez por cada repetición completa
 *        (ciclo abajo→arriba); quien lo reciba decide si cuenta o no.
 * @param onBrazosEnCruzCambiado true mientras se mantiene la postura de
 *        brazos en cruz; quien lo reciba gestiona el "mantener 2 s".
 */
@Composable
expect fun CameraPreview(
    modifier: Modifier = Modifier,
    usarCamaraTrasera: Boolean = false,
    tipoEjercicioActual: () -> TipoEjercicio,
    onEncuadreCambiado: (Boolean) -> Unit,
    onRepeticionDetectada: () -> Unit,
    onBrazosEnCruzCambiado: (Boolean) -> Unit
)