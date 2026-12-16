package com.example.est.domain

/**
 * Tipos de acción que el usuario puede desencadenar durante el entrenamiento,
 * sea por voz, por toque en pantalla o por detección de postura.
 */
enum class TipoAccion {
    EMPEZAR,
    PAUSA,
    SIGUIENTE,
    TERMINAR,
    AYUDA,
    FAVORITO
}

/**
 * Origen de la acción, para diferenciar en ControlEntrenamiento si viene
 * de voz, de un toque táctil, de la detección de postura o del teclado
 * (atajo de escritorio, ver nota de "barra" más abajo).
 */
enum class OrigenAccion {
    VOZ,
    TOQUE,
    POSTURA,
    TECLADO,
    AUTOMATICO
}

/**
 * Normaliza texto reconocido por voz: minúsculas, sin tildes, sin espacios extra.
 */
private fun normalizar(texto: String): String {
    return texto
        .lowercase()
        .replace("á", "a").replace("é", "e").replace("í", "i")
        .replace("ó", "o").replace("ú", "u").replace("ü", "u")
        .trim()
}

/**
 * Comprueba si [fraseNormalizada] aparece como secuencia de palabras completas
 * dentro de [textoNormalizado]. Evita falsos positivos como "fin" dentro de
 * "Finlandia" o "para" dentro de "parabrisas".
 */
private fun contieneFrase(textoNormalizado: String, fraseNormalizada: String): Boolean {
    val palabrasTexto = textoNormalizado.split(" ").filter { it.isNotBlank() }
    val palabrasFrase = fraseNormalizada.split(" ").filter { it.isNotBlank() }
    if (palabrasFrase.isEmpty() || palabrasFrase.size > palabrasTexto.size) return false
    for (inicio in 0..(palabrasTexto.size - palabrasFrase.size)) {
        if (palabrasTexto.subList(inicio, inicio + palabrasFrase.size) == palabrasFrase) {
            return true
        }
    }
    return false
}

/**
 * Mapa de sinónimos por cada acción. Ninguna de estas frases debe usarse
 * en mensajes hablados de respuesta del sistema (ver MENSAJE_NO_ENTENDIDO),
 * para no crear bucles de reconocimiento accidental.
 */
private val sinonimosPorAccion: Map<TipoAccion, List<String>> = mapOf(
    TipoAccion.EMPEZAR to listOf(
        "empezar", "empieza", "comenzar", "comienza", "inicia", "iniciar",
        "arranca", "arrancar", "vamos", "dale"
    ),
    TipoAccion.PAUSA to listOf(
        "pausa", "pausar", "para", "parar", "detente", "detener",
        "espera", "esperar", "alto"
    ),
    TipoAccion.SIGUIENTE to listOf(
        "siguiente", "continua", "continuar", "avanza", "avanzar",
        "proximo", "proxima", "sigue"
    ),
    TipoAccion.TERMINAR to listOf(
        "terminar", "termina", "finalizar", "finaliza", "acabar",
        "acaba", "fin", "salir"
    ),
    TipoAccion.AYUDA to listOf(
        "ayuda", "ayudame", "socorro", "opciones", "comandos"
    ),
    TipoAccion.FAVORITO to listOf(
        "favorito", "favoritos", "marcar favorito", "guardar favorito",
        "anadir a favoritos", "me gusta"
    )
)

/**
 * Interpreta un texto reconocido por voz y devuelve la acción correspondiente,
 * buscando en TODAS las alternativas de reconocimiento y en TODOS los
 * sinónimos de TODAS las acciones.
 *
 * @param alternativas lista de hipótesis de texto que devuelve el reconocedor.
 * @return la acción detectada, o null si ninguna alternativa coincide.
 */
fun interpretarOrdenDeVoz(alternativas: List<String>): TipoAccion? {
    for (alternativaOriginal in alternativas) {
        val alternativa = normalizar(alternativaOriginal)
        for ((accion, sinonimos) in sinonimosPorAccion) {
            for (sinonimo in sinonimos) {
                if (contieneFrase(alternativa, normalizar(sinonimo))) {
                    return accion
                }
            }
        }
    }
    return null
}

/** Versión de compatibilidad para una única hipótesis de texto. */
fun interpretarOrdenDeVoz(texto: String): TipoAccion? = interpretarOrdenDeVoz(listOf(texto))

/**
 * Frase de respuesta hablada cuando no se reconoce ninguna orden válida.
 * Verificado: no contiene ningún sinónimo de ninguna acción.
 */
const val MENSAJE_NO_ENTENDIDO = "No te he entendido"