package com.example.est.domain


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ControlEntrenamientoTest {

    @Test
    fun estadoInicialEsPreparado() {
        val control = ControlEntrenamiento()
        assertEquals(EstadoEntrenamientoUI.PREPARADO, control.estadoActual)
    }

    @Test
    fun empezarDesdePreparadoPasaAEnCurso() {
        val control = ControlEntrenamiento()
        val resultado = control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.EN_CURSO, control.estadoActual)
        assertEquals(EstadoEntrenamientoUI.EN_CURSO, (resultado as ResultadoAccion.Aplicada).estadoResultante)
    }

    @Test
    fun pausaDesdeEnCursoPasaAPausado() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.PAUSA, OrigenAccion.TOQUE, 2000L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.PAUSADO, control.estadoActual)
    }

    @Test
    fun empezarDesdePausadoReanudaAEnCurso() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        control.procesarAccion(TipoAccion.PAUSA, OrigenAccion.TOQUE, 2000L)
        val resultado = control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 4000L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.EN_CURSO, control.estadoActual)
    }

    @Test
    fun pausaDesdePreparadoEsInvalida() {
        val control = ControlEntrenamiento()
        val resultado = control.procesarAccion(TipoAccion.PAUSA, OrigenAccion.TOQUE, 0L)

        assertTrue(resultado is ResultadoAccion.DescartadaPorEstadoInvalido)
        assertEquals(EstadoEntrenamientoUI.PREPARADO, control.estadoActual)
    }

    @Test
    fun siguienteDesdePreparadoEsInvalida() {
        val control = ControlEntrenamiento()
        val resultado = control.procesarAccion(TipoAccion.SIGUIENTE, OrigenAccion.TOQUE, 0L)

        assertTrue(resultado is ResultadoAccion.DescartadaPorEstadoInvalido)
    }

    @Test
    fun siguienteDesdeEnCursoNoCambiaElEstado() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.SIGUIENTE, OrigenAccion.TOQUE, 2000L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.EN_CURSO, control.estadoActual)
    }

    @Test
    fun terminarDesdeCualquierEstadoNoTerminadoPasaATerminado() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.TOQUE, 2000L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.TERMINADO, control.estadoActual)
    }

    @Test
    fun terminarDosVecesLaSegundaEsInvalida() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.TOQUE, 2000L)
        val resultado = control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.TOQUE, 4000L)

        assertTrue(resultado is ResultadoAccion.DescartadaPorEstadoInvalido)
    }

    @Test
    fun ayudaEsValidaEnCualquierEstadoYNoCambiaElEstado() {
        val control = ControlEntrenamiento()
        val resultado = control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 0L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.PREPARADO, control.estadoActual)
    }

    @Test
    fun favoritoEsValidoEnCualquierEstadoYNoCambiaElEstado() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.FAVORITO, OrigenAccion.TOQUE, 2000L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
        assertEquals(EstadoEntrenamientoUI.EN_CURSO, control.estadoActual)
    }

    @Test
    fun segundaEjecucionInmediataDeLaMismaAccionSeDescartaPorEnfriamiento() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 500L)

        assertTrue(resultado is ResultadoAccion.DescartadaPorEnfriamiento)
        assertEquals(1000L, (resultado as ResultadoAccion.DescartadaPorEnfriamiento).tiempoRestanteMs)
    }

    @Test
    fun pasadoElEnfriamientoLaMismaAccionVuelveAAplicarse() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 1500L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
    }

    @Test
    fun elEnfriamientoEsIndependientePorTipoDeAccion() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        val resultado = control.procesarAccion(TipoAccion.AYUDA, OrigenAccion.TOQUE, 100L)

        assertTrue(resultado is ResultadoAccion.Aplicada)
    }

    @Test
    fun ultimoOrigenSeActualizaSoloCuandoLaAccionSeAplica() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.VOZ, 0L)
        assertEquals(OrigenAccion.VOZ, control.ultimoOrigen)

        control.procesarAccion(TipoAccion.PAUSA, OrigenAccion.POSTURA, 2000L)
        assertEquals(OrigenAccion.POSTURA, control.ultimoOrigen)
    }

    @Test
    fun reiniciarVuelveAlEstadoInicialYLimpiaEnfriamientos() {
        val control = ControlEntrenamiento()
        control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        control.procesarAccion(TipoAccion.TERMINAR, OrigenAccion.TOQUE, 1000L)

        control.reiniciar()

        assertEquals(EstadoEntrenamientoUI.PREPARADO, control.estadoActual)
        assertNull(control.ultimoOrigen)

        val resultado = control.procesarAccion(TipoAccion.EMPEZAR, OrigenAccion.TOQUE, 0L)
        assertTrue(resultado is ResultadoAccion.Aplicada)
    }
}

class OrdenesVozTest {

    @Test
    fun reconoceEmpezarPorSinonimoDirecto() {
        assertEquals(TipoAccion.EMPEZAR, interpretarOrdenDeVoz("empezar"))
    }

    @Test
    fun reconoceEmpezarPorOtroSinonimo() {
        assertEquals(TipoAccion.EMPEZAR, interpretarOrdenDeVoz("vamos"))
    }

    @Test
    fun reconocePausaPorSinonimoDirecto() {
        assertEquals(TipoAccion.PAUSA, interpretarOrdenDeVoz("pausa"))
    }

    @Test
    fun reconocePausaPorOtroSinonimo() {
        assertEquals(TipoAccion.PAUSA, interpretarOrdenDeVoz("detente"))
    }

    @Test
    fun reconoceSiguientePorSinonimoDirecto() {
        assertEquals(TipoAccion.SIGUIENTE, interpretarOrdenDeVoz("siguiente"))
    }

    @Test
    fun reconoceSiguientePorOtroSinonimo() {
        assertEquals(TipoAccion.SIGUIENTE, interpretarOrdenDeVoz("sigue"))
    }

    @Test
    fun reconoceTerminarPorSinonimoDirecto() {
        assertEquals(TipoAccion.TERMINAR, interpretarOrdenDeVoz("terminar"))
    }

    @Test
    fun reconoceTerminarPorOtroSinonimo() {
        assertEquals(TipoAccion.TERMINAR, interpretarOrdenDeVoz("fin"))
    }

    @Test
    fun reconoceAyudaPorSinonimoDirecto() {
        assertEquals(TipoAccion.AYUDA, interpretarOrdenDeVoz("ayuda"))
    }

    @Test
    fun reconoceAyudaPorOtroSinonimo() {
        assertEquals(TipoAccion.AYUDA, interpretarOrdenDeVoz("socorro"))
    }

    @Test
    fun reconoceFavoritoPorSinonimoDirecto() {
        assertEquals(TipoAccion.FAVORITO, interpretarOrdenDeVoz("favorito"))
    }

    @Test
    fun reconoceFavoritoPorFraseCompuesta() {
        assertEquals(TipoAccion.FAVORITO, interpretarOrdenDeVoz("guardar favorito"))
    }

    @Test
    fun noReconoceFraseSinSentido() {
        assertNull(interpretarOrdenDeVoz("xyz abracadabra"))
    }

    @Test
    fun esInsensibleAMayusculas() {
        assertEquals(TipoAccion.EMPEZAR, interpretarOrdenDeVoz("EMPEZAR"))
    }

    @Test
    fun esInsensibleATildes() {
        assertEquals(TipoAccion.PAUSA, interpretarOrdenDeVoz("PARA"))
    }

    @Test
    fun noConfundeSubcadenaDentroDeOtraPalabra() {
        assertNull(interpretarOrdenDeVoz("Finlandia"))
    }

    @Test
    fun buscaEnTodasLasAlternativasNoSoloLaPrimera() {
        val alternativas = listOf("ruido sin sentido", "", "empezar ahora")
        assertEquals(TipoAccion.EMPEZAR, interpretarOrdenDeVoz(alternativas))
    }

    @Test
    fun devuelveNullSiNingunaAlternativaCoincide() {
        val alternativas = listOf("abracadabra", "sin sentido alguno")
        assertNull(interpretarOrdenDeVoz(alternativas))
    }

    @Test
    fun mensajeNoEntendidoNoContieneNingunSinonimoDeAccion() {
        assertNull(interpretarOrdenDeVoz(MENSAJE_NO_ENTENDIDO))
    }

    @Test
    fun versionDeUnTextoEquivaleAListaDeUnElemento() {
        assertEquals(interpretarOrdenDeVoz(listOf("pausa")), interpretarOrdenDeVoz("pausa"))
    }
}

class UmbralesPosturaTest {

    @Test
    fun umbralAbajoEsMenorQueUmbralArriba() {
        assertTrue(UMBRAL_RODILLA_ABAJO < UMBRAL_RODILLA_ARRIBA)
    }

    @Test
    fun umbralAbajoTieneElValorDePartidaEsperado() {
        assertEquals(110f, UMBRAL_RODILLA_ABAJO)
    }

    @Test
    fun umbralArribaTieneElValorDePartidaEsperado() {
        assertEquals(160f, UMBRAL_RODILLA_ARRIBA)
    }

    @Test
    fun ambosUmbralesSonAngulosValidosEntreCeroYCientoOchenta() {
        assertTrue(UMBRAL_RODILLA_ABAJO in 0f..180f)
        assertTrue(UMBRAL_RODILLA_ARRIBA in 0f..180f)
    }
}