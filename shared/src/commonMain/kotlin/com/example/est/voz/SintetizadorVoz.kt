package com.example.est.voz

interface SintetizadorVoz {
    /** Dice [texto] en voz alta. Nunca debe contener una orden de voz. */
    fun hablar(texto: String)
}