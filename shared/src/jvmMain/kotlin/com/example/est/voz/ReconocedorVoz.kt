package com.example.est.voz

import com.example.est.ui.components.EstadoVoz

/**
 * En escritorio no hay reconocimiento de voz real todavía (requeriría
 * una librería offline como Vosk). Mientras tanto se usa el campo de
 * texto del Panel de pruebas, tal y como permite el enunciado cuando
 * no hay micrófono disponible en el ordenador.
 */
class ReconocedorVozJvm : ReconocedorVoz {
    override fun iniciar(onResultado: (String) -> Unit, onEstado: (EstadoVoz) -> Unit) {
        onEstado(EstadoVoz.INACTIVO)
        // TODO: integrar Vosk (offline) si se necesita voz real en escritorio
    }

    override fun detener() = Unit
}