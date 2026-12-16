package com.example.est.ui.components



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Sin cámara real en escritorio, no hay detección de sonrisa disponible.
 * El usuario puede guardar como favorito directamente con el botón.
 */
@Composable
actual fun DetectorSonrisa(
    modifier: Modifier,
    onSonriendoCambiado: (Boolean) -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize().background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Text("Detección de sonrisa (escritorio) — no disponible\nUsa el botón para guardar como favorito")
    }
}