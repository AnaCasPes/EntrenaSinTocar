package com.example.est.domain



enum class EstadoAvanceAutomatico { INACTIVO, CONTANDO, CANCELADO, EJECUTADO }

object AvanceAutomatico {

    const val DURACION_CUENTA_MS = 3000L

    fun objetivoAlcanzado(repeticionesActuales: Int, objetivoRepeticiones: Int): Boolean =
        repeticionesActuales >= objetivoRepeticiones

    fun nombreLegible(tipo: TipoEjercicio): String = when (tipo) {
        TipoEjercicio.SENTADILLAS -> "sentadillas"
        TipoEjercicio.ZANCADAS -> "zancadas"
    }

    fun mensajeSiguienteEjercicio(siguienteEjercicio: Ejercicio): String =
        "Siguiente ejercicio: ${siguienteEjercicio.nombre}"

    const val MENSAJE_ENTRENAMIENTO_COMPLETADO = "Entrenamiento completado"

    const val MENSAJE_CANCELACION = "Avance cancelado, en pausa"

    fun debeCancelarPorVoz(accion: TipoAccion?): Boolean = accion == TipoAccion.PAUSA
}