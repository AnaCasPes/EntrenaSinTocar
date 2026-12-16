package com.example.est.voz


import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberReconocedorVoz(): ReconocedorVoz {
    val context = LocalContext.current
    return remember { ReconocedorVozAndroid(context) }
}

@Composable
actual fun rememberSintetizadorVoz(): SintetizadorVoz {
    val context = LocalContext.current
    return remember { SintetizadorVozAndroid(context) }
}