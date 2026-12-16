package com.example.est

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.est.domain.AccionZonaRA
import com.example.est.domain.AvanceAutomatico
import com.example.est.domain.EstadoEntrenamientoUI as EstadoDominio
import com.example.est.domain.OrigenAccion
import com.example.est.domain.ResumenEntrenamiento
import com.example.est.domain.SesionEntrenamiento
import com.example.est.domain.TipoAccion
import com.example.est.domain.interpretarOrdenDeVoz
import com.example.est.domain.interpretarOrdenZonaRA
import com.example.est.permisos.rememberControladorPermisoCamara
import com.example.est.permisos.rememberControladorPermisoMicrofono
import com.example.est.ui.components.EstadoVoz
import com.example.est.ui.navigation.Screen
import com.example.est.ui.screens.EntrenamientoScreen
import com.example.est.ui.screens.EstadoEntrenamientoUI
import com.example.est.ui.screens.InicioScreen
import com.example.est.ui.screens.PanelPruebas
import com.example.est.ui.screens.ResumenScreen
import com.example.est.ui.screens.ZonaRAScreen
import com.example.est.ui.theme.ESTTheme
import com.example.est.util.currentTimeMillis
import com.example.est.voz.rememberReconocedorVoz
import com.example.est.voz.rememberSintetizadorVoz
import kotlinx.coroutines.delay

@Composable
fun App() {
    ESTTheme {
        var pantalla by remember { mutableStateOf<Screen>(Screen.Inicio) }

        val controladorCamara = rememberControladorPermisoCamara()
        val controladorMicrofono = rememberControladorPermisoMicrofono()

        val reconocedor = rememberReconocedorVoz()
        val sintetizador = rememberSintetizadorVoz()
        var estadoVoz by remember { mutableStateOf(EstadoVoz.INACTIVO) }

        when (val actual = pantalla) {

            is Screen.Inicio -> {
                InicioScreen(
                    estadoPermisoCamara = controladorCamara.estado,
                    estadoPermisoMicrofono = controladorMicrofono.estado,
                    onSolicitarPermisoCamara = controladorCamara.solicitar,
                    onSolicitarPermisoMicrofono = controladorMicrofono.solicitar,
                    onAbrirAjustes = controladorCamara.abrirAjustes,
                    onRutinaElegida = { rutina -> pantalla = Screen.ZonaRA(rutina) }
                )
            }

            is Screen.ZonaRA -> {
                var esterillaColocada by remember { mutableStateOf(false) }

                // 🎤 Escucha continua propia de esta pantalla (colocar/quitar)
                DisposableEffect(Unit) {
                    reconocedor.iniciar(
                        onResultado = { texto ->
                            when (interpretarOrdenZonaRA(texto)) {
                                AccionZonaRA.COLOCAR -> esterillaColocada = true
                                AccionZonaRA.QUITAR -> esterillaColocada = false
                                null -> {
                                    estadoVoz = EstadoVoz.NO_ENTENDIDO
                                    sintetizador.hablar("No te he entendido")
                                }
                            }
                        },
                        onEstado = { nuevoEstado -> estadoVoz = nuevoEstado }
                    )
                    onDispose { reconocedor.detener() }
                }

                ZonaRAScreen(
                    esterillaColocada = esterillaColocada,
                    estadoVoz = estadoVoz,
                    onColocar = { esterillaColocada = true },
                    onQuitar = { esterillaColocada = false },
                    onContinuarAEntrenamiento = {
                        pantalla = Screen.Entrenamiento(actual.rutina)
                    }
                )
            }

            is Screen.Entrenamiento -> {
                val control = remember(actual.rutina) { SesionEntrenamiento(actual.rutina) }
                var tick by remember { mutableStateOf(0) }
                var cronometroSegundos by remember { mutableStateOf(0) }

                // Encuadre: el Panel de pruebas (manual) es el valor por defecto;
                // si la cámara real reporta algo (Android), tiene prioridad.
                var encuadreManual by remember { mutableStateOf(true) }
                var encuadreCamara by remember { mutableStateOf<Boolean?>(null) }
                val encuadreFinal = encuadreCamara ?: encuadreManual

                // Postura: brazos en cruz mantenidos 2 s → Empezar/Pausa
                var brazosEnCruzActivo by remember { mutableStateOf(false) }
                var progresoPosturaPausa by remember { mutableStateOf(0f) }

                LaunchedEffect(encuadreFinal) {
                    control.encuadreCorrecto = encuadreFinal
                }

                // 🎤 Escucha continua mientras se está en esta pantalla
                DisposableEffect(Unit) {
                    reconocedor.iniciar(
                        onResultado = { texto ->
                            val tipo = interpretarOrdenDeVoz(texto)
                            if (tipo != null) {
                                control.procesarAccion(tipo, OrigenAccion.VOZ, currentTimeMillis())
                                tick++
                            } else {
                                estadoVoz = EstadoVoz.NO_ENTENDIDO
                                sintetizador.hablar("No te he entendido")
                            }
                        },
                        onEstado = { nuevoEstado -> estadoVoz = nuevoEstado }
                    )
                    onDispose { reconocedor.detener() }
                }

                // 🧍 Brazos en cruz mantenidos 2 s → acción por POSTURA
                LaunchedEffect(brazosEnCruzActivo) {
                    if (brazosEnCruzActivo) {
                        var transcurrido = 0L
                        while (transcurrido < 2000 && brazosEnCruzActivo) {
                            delay(100)
                            transcurrido += 100
                            progresoPosturaPausa = transcurrido / 2000f
                        }
                        if (transcurrido >= 2000) {
                            val tipo = if (control.estado == EstadoDominio.EN_CURSO)
                                TipoAccion.PAUSA else TipoAccion.EMPEZAR
                            control.procesarAccion(tipo, OrigenAccion.POSTURA, currentTimeMillis())
                            tick++
                        }
                    } else {
                        progresoPosturaPausa = 0f
                    }
                }

                LaunchedEffect(control.estado, tick) {
                    while (control.estado == EstadoDominio.EN_CURSO) {
                        delay(1000)
                        cronometroSegundos++
                    }
                }

                LaunchedEffect(control.anuncioPendiente) {
                    val anuncio = control.anuncioPendiente
                    if (anuncio != null) {
                        sintetizador.hablar(anuncio)
                        delay(AvanceAutomatico.DURACION_CUENTA_MS)
                        control.avanzarAutomaticamente()
                        tick++
                    }
                }

                LaunchedEffect(control.estado, tick) {
                    if (control.estado == EstadoDominio.TERMINADO) {
                        pantalla = Screen.Resumen(
                            ResumenEntrenamiento(
                                rutina = actual.rutina,
                                resultados = control.obtenerResultados(),
                                tiempoTotalSegundos = cronometroSegundos,
                                ultimasOrdenes = control.ultimasOrdenes()
                            )
                        )
                    }
                }

                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    EntrenamientoScreen(
                        ejercicioActual = control.ejercicioActual,
                        numeroEjercicio = control.indiceEjercicio + 1,
                        totalEjercicios = actual.rutina.ejercicios.size,
                        repeticionesActuales = control.repeticionesActuales,
                        cronometroSegundos = cronometroSegundos,
                        estado = when (control.estado) {
                            EstadoDominio.EN_CURSO -> EstadoEntrenamientoUI.EN_CURSO
                            EstadoDominio.PAUSADO -> EstadoEntrenamientoUI.PAUSADO
                            else -> EstadoEntrenamientoUI.PREPARADO
                        },
                        encuadreCorrecto = encuadreFinal,
                        estadoVoz = estadoVoz,
                        progresoPosturaPausa = progresoPosturaPausa,
                        anuncioAutomatico = control.anuncioPendiente,
                        tipoEjercicioActual = { control.ejercicioActual.tipo },
                        onEncuadreCambiado = { encuadreCamara = it },
                        onRepeticionDetectada = {
                            control.registrarRepeticion()
                            tick++
                        },
                        onBrazosEnCruzCambiado = { brazosEnCruzActivo = it },
                        onPausaSeguir = {
                            val tipo = if (control.estado == EstadoDominio.EN_CURSO)
                                TipoAccion.PAUSA else TipoAccion.EMPEZAR
                            control.procesarAccion(tipo, OrigenAccion.TOQUE, currentTimeMillis())
                            tick++
                        },
                        onSiguiente = {
                            control.procesarAccion(TipoAccion.SIGUIENTE, OrigenAccion.TOQUE, currentTimeMillis())
                            tick++
                        },
                        onTerminar = {
                            control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.TOQUE, currentTimeMillis())
                            tick++
                        },
                        onAyuda = {
                            control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, currentTimeMillis())
                            tick++
                        }
                    )

                    PanelPruebas(
                        encuadreCorrecto = encuadreManual,
                        onCambiarEncuadre = { encuadreManual = it },
                        onSimularRepeticion = {
                            control.registrarRepeticion()
                            tick++
                        },
                        onOrdenEscrita = { texto ->
                            val tipo = interpretarOrdenDeVoz(texto)
                            if (tipo != null) {
                                control.procesarAccion(tipo, OrigenAccion.VOZ, currentTimeMillis())
                                tick++
                            } else {
                                estadoVoz = EstadoVoz.NO_ENTENDIDO
                                sintetizador.hablar("No te he entendido")
                            }
                        }
                    )
                }
            }

            is Screen.Resumen -> {
                var resumenActual by remember(actual.resumen) { mutableStateOf(actual.resumen) }

                DisposableEffect(Unit) {
                    reconocedor.iniciar(
                        onResultado = { texto ->
                            if (interpretarOrdenDeVoz(texto) == TipoAccion.FAVORITO) {
                                resumenActual = resumenActual.copy(esFavorito = true)
                            }
                        },
                        onEstado = { nuevoEstado -> estadoVoz = nuevoEstado }
                    )
                    onDispose { reconocedor.detener() }
                }

                ResumenScreen(
                    resumen = resumenActual,
                    onGuardarFavorito = { resumenActual = resumenActual.copy(esFavorito = true) },
                    onVolverInicio = { pantalla = Screen.Inicio }
                )
            }
        }
    }
}