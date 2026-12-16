package com.example.est.voz



class SintetizadorVozJvm : SintetizadorVoz {
    override fun hablar(texto: String) {
        // TODO: integrar una librería de TTS real en escritorio si hace falta
        println("🔊 (TTS escritorio simulado): $texto")
    }
}