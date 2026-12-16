package com.example.est.domain



class SesionEntrenamiento(
    private val rutina: Rutina,
    private val control: ControlEntrenamiento = ControlEntrenamiento()
) {
    private var indice: Int = 0
    private var repeticiones: Int = 0
    private val resultados: MutableList<ResultadoEjercicio> = mutableListOf()
    private val historialAcciones: MutableList<Accion> = mutableListOf()

    /** Se asigna desde la UI con el encuadre real (cámara o Panel de pruebas). */
    var encuadreCorrecto: Boolean = false

    var anuncioPendiente: String? = null
        private set

    val estado: EstadoEntrenamientoUI get() = control.estadoActual

    val ejercicioActual: Ejercicio get() = rutina.ejercicios[indice]

    val indiceEjercicio: Int get() = indice

    val repeticionesActuales: Int get() = repeticiones

    fun procesarAccion(tipo: TipoAccion, origen: OrigenAccion, instanteMs: Long): ResultadoAccion {
        // Si hay un avance automático en curso y llega una PAUSA, se cancela
        // ANTES de delegar en el control (coincide igualmente con la regla
        // "PAUSA solo válida en EN_CURSO", porque durante la cuenta seguimos en EN_CURSO).
        if (anuncioPendiente != null && AvanceAutomatico.debeCancelarPorVoz(tipo)) {
            anuncioPendiente = null
        }

        val resultado = control.procesarAccion(tipo, origen, instanteMs)

        if (resultado is ResultadoAccion.Aplicada) {
            historialAcciones.add(Accion(tipo, origen, instanteMs))

            if (tipo == TipoAccion.SIGUIENTE) {
                avanzarManualmente()
            }
        }

        return resultado
    }

    /** Llamar cuando la cámara (o el Panel de pruebas) detecta una repetición. */
    fun registrarRepeticion() {
        if (!encuadreCorrecto) return
        if (control.estadoActual != EstadoEntrenamientoUI.EN_CURSO) return

        repeticiones++

        if (AvanceAutomatico.objetivoAlcanzado(repeticiones, ejercicioActual.objetivoRepeticiones)) {
            registrarResultadoEjercicioActual()

            anuncioPendiente = if (indice < rutina.ejercicios.lastIndex) {
                AvanceAutomatico.mensajeSiguienteEjercicio(rutina.ejercicios[indice + 1])
            } else {
                AvanceAutomatico.MENSAJE_ENTRENAMIENTO_COMPLETADO
            }
        }
    }

    /** Llamar desde la UI tras anunciar el mensaje y esperar DURACION_CUENTA_MS. */
    fun avanzarAutomaticamente() {
        if (anuncioPendiente == null) return // fue cancelado por una "pausa" mientras tanto

        anuncioPendiente = null
        avanzarOTerminar()
    }

    private fun avanzarManualmente() {
        anuncioPendiente = null
        registrarResultadoEjercicioActual()
        avanzarOTerminar()
    }

    private fun registrarResultadoEjercicioActual() {
        if (resultados.none { it.ejercicio == ejercicioActual }) {
            resultados.add(ResultadoEjercicio(ejercicioActual, repeticiones))
        }
    }

    private fun avanzarOTerminar() {
        if (indice < rutina.ejercicios.lastIndex) {
            indice++
            repeticiones = 0
        } else {
            control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.AUTOMATICO, 0L)
        }
    }

    fun ultimasOrdenes(): List<Accion> = historialAcciones.takeLast(10)

    fun obtenerResultados(): List<ResultadoEjercicio> = resultados.toList()
}