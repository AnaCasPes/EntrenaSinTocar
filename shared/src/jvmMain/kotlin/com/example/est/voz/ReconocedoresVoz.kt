package com.example.est.voz



import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberReconocedorVoz(): ReconocedorVoz = remember { ReconocedorVozJvm() }

@Composable
actual fun rememberSintetizadorVoz(): SintetizadorVoz = remember { SintetizadorVozJvm() }