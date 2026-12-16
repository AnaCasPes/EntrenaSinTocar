package com.example.est.ui.components



import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Detecta si la cara (cámara frontal) está sonriendo en cada fotograma.
 * [onSonriendoCambiado] se llama con true mientras se detecta sonrisa,
 * false en caso contrario; quien lo reciba decide cuánto tiempo mantenido
 * equivale a confirmar la acción (ver DURACION_SONRISA_MS en ResumenScreen).
 */
@Composable
expect fun DetectorSonrisa(
    modifier: Modifier = Modifier,
    onSonriendoCambiado: (Boolean) -> Unit
)