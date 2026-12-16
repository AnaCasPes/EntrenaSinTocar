package com.example.est.domain

enum class TipoEjercicio { SENTADILLAS, ZANCADAS }

data class Ejercicio(
    val id: String,
    val tipo: TipoEjercicio,
    val nombre: String,
    val objetivoRepeticiones: Int
)

data class Rutina(
    val id: String,
    val nombre: String,
    val ejercicios: List<Ejercicio>
)

data class ResultadoEjercicio(
    val ejercicio: Ejercicio,
    val repeticionesCompletadas: Int
)

data class ResumenEntrenamiento(
    val rutina: Rutina,
    val resultados: List<ResultadoEjercicio>,
    val tiempoTotalSegundos: Int,
    val ultimasOrdenes: List<Accion> = emptyList(),
    val esFavorito: Boolean = false
)

val RUTINAS_EJEMPLO = listOf(
    Rutina(
        id = "suave",
        nombre = "Suave",
        ejercicios = listOf(
            Ejercicio("suave-1", TipoEjercicio.SENTADILLAS, "Sentadillas", 8),
            Ejercicio("suave-2", TipoEjercicio.ZANCADAS, "Zancadas", 8),
            Ejercicio("suave-3", TipoEjercicio.SENTADILLAS, "Sentadillas", 8)
        )
    ),
    Rutina(
        id = "intensa",
        nombre = "Intensa",
        ejercicios = listOf(
            Ejercicio("intensa-1", TipoEjercicio.SENTADILLAS, "Sentadillas", 15),
            Ejercicio("intensa-2", TipoEjercicio.ZANCADAS, "Zancadas", 16),
            Ejercicio("intensa-3", TipoEjercicio.SENTADILLAS, "Sentadillas", 20)
        )
    )
)