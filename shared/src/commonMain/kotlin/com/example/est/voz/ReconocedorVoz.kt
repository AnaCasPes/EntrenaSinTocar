package com.example.est.voz

import com.example.est.ui.components.EstadoVoz

/**
 * Contrato común para el reconocimiento de voz continuo.
 * Cada plataforma (Android, escritorio) lo implementa a su manera.
 */
interface ReconocedorVoz {
    /**
     * Empieza a escuchar de forma continua.
     * [onResultado] se llama con el texto reconocido cada vez que el usuario dice algo.
     * [onEstado] se llama cada vez que cambia el estado (escuchando, procesando...).
     */
    fun iniciar(onResultado: (String) -> Unit, onEstado: (EstadoVoz) -> Unit)

    /** Detiene la escucha. Debe poder llamarse varias veces sin error. */
    fun detener()
}