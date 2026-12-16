package com.example.est.voz


import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import com.example.est.ui.components.EstadoVoz

class ReconocedorVozAndroid(private val context: Context) : ReconocedorVoz {

    private var speechRecognizer: SpeechRecognizer? = null
    private var escuchando = false
    private val handler = Handler(Looper.getMainLooper())

    override fun iniciar(onResultado: (String) -> Unit, onEstado: (EstadoVoz) -> Unit) {
        if (escuchando) return
        if (!tienePermisoMicrofono() || !SpeechRecognizer.isRecognitionAvailable(context)) {
            onEstado(EstadoVoz.INACTIVO)
            return
        }
        escuchando = true
        crearYEscuchar(onResultado, onEstado)
    }

    private fun tienePermisoMicrofono(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun crearYEscuchar(onResultado: (String) -> Unit, onEstado: (EstadoVoz) -> Unit) {
        if (!escuchando) return

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onEstado(EstadoVoz.ESCUCHANDO)
                }

                override fun onResults(results: Bundle?) {
                    onEstado(EstadoVoz.PROCESANDO)
                    val texto = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (texto.isNotBlank()) {
                        onResultado(texto)
                    } else {
                        onEstado(EstadoVoz.NO_ENTENDIDO)
                    }
                    reiniciarEscucha(onResultado, onEstado)
                }

                override fun onError(error: Int) {
                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> onEstado(EstadoVoz.NO_ENTENDIDO)
                        else -> onEstado(EstadoVoz.INACTIVO)
                    }
                    reiniciarEscucha(onResultado, onEstado)
                }

                override fun onEndOfSpeech() {
                    onEstado(EstadoVoz.PROCESANDO)
                }

                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }

        speechRecognizer?.startListening(intent)
    }

    /** Escucha "continua": en cuanto termina una frase, se reinicia sola. */
    private fun reiniciarEscucha(onResultado: (String) -> Unit, onEstado: (EstadoVoz) -> Unit) {
        if (!escuchando) return
        handler.postDelayed({ crearYEscuchar(onResultado, onEstado) }, 300)
    }

    override fun detener() {
        escuchando = false
        handler.removeCallbacksAndMessages(null)
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}