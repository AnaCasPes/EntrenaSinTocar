package com.example.est.ui.navigation

import com.example.est.domain.ResumenEntrenamiento
import com.example.est.domain.Rutina

sealed class Screen {
    object Inicio : Screen()
    data class ZonaRA(val rutina: Rutina) : Screen()
    data class Entrenamiento(val rutina: Rutina) : Screen()
    data class Resumen(val resumen: ResumenEntrenamiento) : Screen()
}