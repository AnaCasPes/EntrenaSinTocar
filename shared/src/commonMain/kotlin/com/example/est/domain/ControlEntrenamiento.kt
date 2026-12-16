package com.example.est.domain

/** Estado del entrenamiento desde el punto de vista de la interfaz. */
enum class EstadoEntrenamientoUI {
    PREPARADO,
    EN_CURSO,
    PAUSADO,
    TERMINADO
}

/** Resultado de procesar una acción: si se aplicó o se descartó, y por qué. */
sealed class ResultadoAccion {
    data class Aplicada(
        val accion: TipoAccion,
        val origen: OrigenAccion,
        val estadoResultante: EstadoEntrenamientoUI
    ) : ResultadoAccion()

    data class DescartadaPorEnfriamiento(
        val accion: TipoAccion,
        val origen: OrigenAccion,
        val tiempoRestanteMs: Long
    ) : ResultadoAccion()

    data class DescartadaPorEstadoInvalido(
        val accion: TipoAccion,
        val origen: OrigenAccion,
        val estadoActual: EstadoEntrenamientoUI
    ) : ResultadoAccion()
}

/**
 * Controlador central del entrenamiento. Recibe acciones desde voz, toque,
 * postura o teclado, aplica reglas de qué acción es válida en qué estado,
 * y un enfriamiento por tipo de acción para evitar que detecciones repetidas
 * en poco tiempo (parpadeo de postura, reconocimiento duplicado) disparen
 * la misma acción varias veces seguidas.
 */
class ControlEntrenamiento(
    private val duracionEnfriamientoMs: Long = 1500L
) {
    var estadoActual: EstadoEntrenamientoUI = EstadoEntrenamientoUI.PREPARADO
        private set

    var ultimoOrigen: OrigenAccion? = null
        private set

    private val ultimaEjecucionPorAccion: MutableMap<TipoAccion, Long> = mutableMapOf()

    fun procesarAccion(
        accion: TipoAccion,
        origen: OrigenAccion,
        instanteMs: Long
    ): ResultadoAccion {
        if (!esAccionValidaEnEstado(accion, estadoActual)) {
            return ResultadoAccion.DescartadaPorEstadoInvalido(accion, origen, estadoActual)
        }

        val ultimaVez = ultimaEjecucionPorAccion[accion]
        if (ultimaVez != null) {
            val transcurrido = instanteMs - ultimaVez
            if (transcurrido < duracionEnfriamientoMs) {
                return ResultadoAccion.DescartadaPorEnfriamiento(
                    accion, origen, duracionEnfriamientoMs - transcurrido
                )
            }
        }

        ultimaEjecucionPorAccion[accion] = instanteMs
        ultimoOrigen = origen
        estadoActual = calcularNuevoEstado(accion, estadoActual)

        return ResultadoAccion.Aplicada(accion, origen, estadoActual)
    }

    private fun esAccionValidaEnEstado(
        accion: TipoAccion,
        estado: EstadoEntrenamientoUI
    ): Boolean = when (accion) {
        TipoAccion.EMPEZAR -> estado == EstadoEntrenamientoUI.PREPARADO || estado == EstadoEntrenamientoUI.PAUSADO
        TipoAccion.PAUSA -> estado == EstadoEntrenamientoUI.EN_CURSO
        TipoAccion.SIGUIENTE -> estado == EstadoEntrenamientoUI.EN_CURSO || estado == EstadoEntrenamientoUI.PAUSADO
        TipoAccion.TERMINAR -> estado != EstadoEntrenamientoUI.TERMINADO
        TipoAccion.AYUDA -> true
        TipoAccion.FAVORITO -> true
    }

    private fun calcularNuevoEstado(
        accion: TipoAccion,
        estadoPrevio: EstadoEntrenamientoUI
    ): EstadoEntrenamientoUI = when (accion) {
        TipoAccion.EMPEZAR -> EstadoEntrenamientoUI.EN_CURSO
        TipoAccion.PAUSA -> EstadoEntrenamientoUI.PAUSADO
        TipoAccion.SIGUIENTE -> estadoPrevio
        TipoAccion.TERMINAR -> EstadoEntrenamientoUI.TERMINADO
        TipoAccion.AYUDA -> estadoPrevio
        TipoAccion.FAVORITO -> estadoPrevio
    }

    /** Reinicia el controlador (tests y nuevo entrenamiento tras el Resumen). */
    fun reiniciar() {
        estadoActual = EstadoEntrenamientoUI.PREPARADO
        ultimaEjecucionPorAccion.clear()
        ultimoOrigen = null
    }
}