package com.example.est.ui.components

import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.est.domain.TipoEjercicio
import com.example.est.domain.UMBRAL_RODILLA_ABAJO
import com.example.est.domain.UMBRAL_RODILLA_ARRIBA
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.abs
import kotlin.math.atan2
import android.util.Log

@OptIn(ExperimentalGetImage::class)
@Composable
actual fun CameraPreview(
    modifier: Modifier,
    usarCamaraTrasera: Boolean,
    tipoEjercicioActual: () -> TipoEjercicio,
    onEncuadreCambiado: (Boolean) -> Unit,
    onRepeticionDetectada: () -> Unit,
    onBrazosEnCruzCambiado: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var puntosEsqueleto by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var anchoImagen by remember { mutableStateOf(1) }
    var altoImagen by remember { mutableStateOf(1) }
    var enFaseAbajo by remember { mutableStateOf(false) }

    val onEncuadreCambiadoActual by rememberUpdatedState(onEncuadreCambiado)
    val onRepeticionDetectadaActual by rememberUpdatedState(onRepeticionDetectada)
    val onBrazosEnCruzCambiadoActual by rememberUpdatedState(onBrazosEnCruzCambiado)
    val tipoEjercicioActualState by rememberUpdatedState(tipoEjercicioActual)

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    // 🔑 usarCamaraTrasera como key: si cambia (Zona RA -> Entrenamiento),
    // se reconfigura la cámara con el selector correcto. El resto del
    // comportamiento (no reiniciar en cada recomposición normal) se mantiene.
    DisposableEffect(usarCamaraTrasera) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val options = PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build()
            val detector = PoseDetection.getClient(options)

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    anchoImagen = imageProxy.width
                    altoImagen = imageProxy.height
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage, imageProxy.imageInfo.rotationDegrees
                    )
                    detector.process(inputImage)
                        .addOnSuccessListener { pose ->
                            procesarPose(
                                pose = pose,
                                tipoEjercicio = tipoEjercicioActualState(),
                                enFaseAbajoActual = enFaseAbajo,
                                onCambiarFaseAbajo = { enFaseAbajo = it },
                                onEncuadreCambiado = onEncuadreCambiadoActual,
                                onRepeticionDetectada = onRepeticionDetectadaActual,
                                onBrazosEnCruzCambiado = onBrazosEnCruzCambiadoActual,
                                onPuntos = { puntosEsqueleto = it }
                            )
                        }
                        .addOnCompleteListener { imageProxy.close() }
                } else {
                    imageProxy.close()
                }
            }

            val selectorCamara = if (usarCamaraTrasera) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    selectorCamara,
                    preview,
                    analysis
                )
            } catch (e: Exception) {
                onEncuadreCambiadoActual(false)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { previewView }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            if (puntosEsqueleto.isNotEmpty() && anchoImagen > 0 && altoImagen > 0) {
                val escalaX = size.width / anchoImagen.toFloat()
                val escalaY = size.height / altoImagen.toFloat()
                puntosEsqueleto.forEach { punto ->
                    drawCircle(
                        color = Color(0xFF4CAF50),
                        radius = 6f,
                        center = Offset(punto.x * escalaX, punto.y * escalaY)
                    )
                }
            }
        }
    }
}

private fun procesarPose(
    pose: Pose,
    tipoEjercicio: TipoEjercicio,
    enFaseAbajoActual: Boolean,
    onCambiarFaseAbajo: (Boolean) -> Unit,
    onEncuadreCambiado: (Boolean) -> Unit,
    onRepeticionDetectada: () -> Unit,
    onBrazosEnCruzCambiado: (Boolean) -> Unit,
    onPuntos: (List<Offset>) -> Unit
) {
    val necesarios = listOf(
        PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER,
        PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP,
        PoseLandmark.LEFT_KNEE, PoseLandmark.RIGHT_KNEE,
        PoseLandmark.LEFT_ANKLE, PoseLandmark.RIGHT_ANKLE,
        PoseLandmark.LEFT_ELBOW, PoseLandmark.RIGHT_ELBOW,
        PoseLandmark.LEFT_WRIST, PoseLandmark.RIGHT_WRIST
    )

    val landmarksEncontrados = necesarios.mapNotNull { pose.getPoseLandmark(it) }

    val encuadreCorrecto = landmarksEncontrados.size == necesarios.size &&
            landmarksEncontrados.all { it.inFrameLikelihood > 0.7f }

    onEncuadreCambiado(encuadreCorrecto)
    onPuntos(pose.allPoseLandmarks.map { Offset(it.position.x, it.position.y) })

    if (!encuadreCorrecto) {
        onBrazosEnCruzCambiado(false)
        return
    }

    onBrazosEnCruzCambiado(esBrazosEnCruz(pose))

    val anguloRodilla = anguloRodillaPromedio(pose)
    if (anguloRodilla != null) {
        // --- LOG TEMPORAL ---
        Log.d(
            "Calibracion",
            "tipoEjercicio=$tipoEjercicio angulo=$anguloRodilla " +
                    "umbralAbajo=$UMBRAL_RODILLA_ABAJO umbralArriba=$UMBRAL_RODILLA_ARRIBA"
        )
        // --- FIN LOG TEMPORAL ---

        when {
            !enFaseAbajoActual && anguloRodilla < UMBRAL_RODILLA_ABAJO -> {
                onCambiarFaseAbajo(true)
                // --- LOG TEMPORAL ---
                Log.d("Calibracion", "➡️ ENTRA EN ABAJO angulo=$anguloRodilla")
                // --- FIN LOG TEMPORAL ---
            }
            enFaseAbajoActual && anguloRodilla > UMBRAL_RODILLA_ARRIBA -> {
                onCambiarFaseAbajo(false)
                onRepeticionDetectada()
                // --- LOG TEMPORAL ---
                Log.d(
                    "Calibracion",
                    "⬆️ VUELVE A ARRIBA angulo=$anguloRodilla -> REPETICIÓN CONTADA"
                )
                // --- FIN LOG TEMPORAL ---
            }
        }
    }
}

private fun esBrazosEnCruz(pose: Pose): Boolean {
    val hombroI = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER) ?: return false
    val hombroD = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER) ?: return false
    val munecaI = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST) ?: return false
    val munecaD = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST) ?: return false
    val codoI = pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW) ?: return false
    val codoD = pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW) ?: return false

    val tolerancia = abs(hombroI.position.y - hombroD.position.y) + 40f

    val izquierdoExtendido = abs(munecaI.position.y - hombroI.position.y) < tolerancia &&
            abs(codoI.position.y - hombroI.position.y) < tolerancia &&
            munecaI.position.x < hombroI.position.x

    val derechoExtendido = abs(munecaD.position.y - hombroD.position.y) < tolerancia &&
            abs(codoD.position.y - hombroD.position.y) < tolerancia &&
            munecaD.position.x > hombroD.position.x

    return izquierdoExtendido && derechoExtendido
}

private fun anguloRodillaPromedio(pose: Pose): Float? {
    val anguloIzq = anguloEntreTresPuntos(
        pose.getPoseLandmark(PoseLandmark.LEFT_HIP)?.position,
        pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)?.position,
        pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)?.position
    )
    val anguloDer = anguloEntreTresPuntos(
        pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)?.position,
        pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)?.position,
        pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)?.position
    )
    val validos = listOfNotNull(anguloIzq, anguloDer)
    if (validos.isEmpty()) return null
    return validos.sum() / validos.size
}

private fun anguloEntreTresPuntos(
    a: android.graphics.PointF?,
    b: android.graphics.PointF?,
    c: android.graphics.PointF?
): Float? {
    if (a == null || b == null || c == null) return null
    val anguloAB = atan2((a.y - b.y).toDouble(), (a.x - b.x).toDouble())
    val anguloCB = atan2((c.y - b.y).toDouble(), (c.x - b.x).toDouble())
    var angulo = Math.toDegrees(anguloAB - anguloCB)
    angulo = abs(angulo)
    if (angulo > 180) angulo = 360 - angulo
    return angulo.toFloat()
}