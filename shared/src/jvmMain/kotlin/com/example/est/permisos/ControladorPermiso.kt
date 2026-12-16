package com.example.est.permisos


import androidx.compose.runtime.Composable
import com.example.est.ui.components.EstadoPermiso

/**
 * En escritorio no existe un sistema de permisos de cámara/micrófono
 * gestionado por la app (lo gestiona el sistema operativo si acaso).
 * Se consideran siempre concedidos, como ya se venía haciendo.
 */
@Composable
actual fun rememberControladorPermisoCamara(): ControladorPermiso =
    ControladorPermiso(estado = EstadoPermiso.CONCEDIDO, solicitar = {}, abrirAjustes = {})

@Composable
actual fun rememberControladorPermisoMicrofono(): ControladorPermiso =
    ControladorPermiso(estado = EstadoPermiso.CONCEDIDO, solicitar = {}, abrirAjustes = {})