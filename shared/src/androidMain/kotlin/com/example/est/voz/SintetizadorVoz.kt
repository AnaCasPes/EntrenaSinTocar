package com.example.est.voz



import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SintetizadorVozAndroid(context: Context) : SintetizadorVoz {

    private var listo = false
    private val tts: TextToSpeech = TextToSpeech(context) { estado ->
        listo = estado == TextToSpeech.SUCCESS
    }

    init {
        tts.language = Locale("es", "ES")
    }

    override fun hablar(texto: String) {
        if (!listo) return
        tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "anuncio_est")
    }
}