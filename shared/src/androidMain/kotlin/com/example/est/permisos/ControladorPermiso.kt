package com.example.est.permisos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.est.ui.components.EstadoPermiso

private fun estadoInicial(context: android.content.Context, permiso: String): EstadoPermiso {
    val concedido = ContextCompat.checkSelfPermission(context, permiso) ==
            PackageManager.PERMISSION_GRANTED
    return if (concedido) EstadoPermiso.CONCEDIDO else EstadoPermiso.NO_SOLICITADO
}

private fun abrirAjustesApp(context: android.content.Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

@Composable
actual fun rememberControladorPermisoCamara(): ControladorPermiso {
    val context = LocalContext.current
    var estado by remember {
        mutableStateOf(estadoInicial(context, Manifest.permission.CAMERA))
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        estado = if (concedido) EstadoPermiso.CONCEDIDO else EstadoPermiso.DENEGADO
    }

    return ControladorPermiso(
        estado = estado,
        solicitar = { launcher.launch(Manifest.permission.CAMERA) },
        abrirAjustes = { abrirAjustesApp(context) }
    )
}

@Composable
actual fun rememberControladorPermisoMicrofono(): ControladorPermiso {
    val context = LocalContext.current
    var estado by remember {
        mutableStateOf(estadoInicial(context, Manifest.permission.RECORD_AUDIO))
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        estado = if (concedido) EstadoPermiso.CONCEDIDO else EstadoPermiso.DENEGADO
    }

    return ControladorPermiso(
        estado = estado,
        solicitar = { launcher.launch(Manifest.permission.RECORD_AUDIO) },
        abrirAjustes = { abrirAjustesApp(context) }
    )
}