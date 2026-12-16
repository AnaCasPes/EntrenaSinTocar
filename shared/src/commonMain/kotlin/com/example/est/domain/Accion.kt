package com.example.est.domain


data class Accion(
    val tipo: TipoAccion,
    val origen: OrigenAccion,
    val instanteMs: Long
)