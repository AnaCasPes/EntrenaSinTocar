package com.example.est.voz


import androidx.compose.runtime.Composable

@Composable
expect fun rememberReconocedorVoz(): ReconocedorVoz

@Composable
expect fun rememberSintetizadorVoz(): SintetizadorVoz