package com.example.est.permisos



import androidx.compose.runtime.Composable
import com.example.est.ui.components.EstadoPermiso

/**
 * Representa el estado actual de un permiso y las acciones disponibles.
 */
data class ControladorPermiso(
    val estado: EstadoPermiso,
    val solicitar: () -> Unit,
    val abrirAjustes: () -> Unit
)

@Composable
expect fun rememberControladorPermisoCamara(): ControladorPermiso

@Composable
expect fun rememberControladorPermisoMicrofono(): ControladorPermiso