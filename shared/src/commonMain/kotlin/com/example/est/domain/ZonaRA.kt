package com.example.est.domain

/**
 * Acciones propias de la Zona RA. Son independientes de TipoAccion/
 * ControlEntrenamiento a propósito: la Zona RA ocurre ANTES del
 * entrenamiento y no debe arriesgar la lógica ya probada (40/40 tests).
 */
enum class AccionZonaRA { COLOCAR, QUITAR }

private fun normalizarZonaRA(texto: String): String {
    return texto
        .lowercase()
        .replace("á", "a").replace("é", "e").replace("í", "i")
        .replace("ó", "o").replace("ú", "u").replace("ü", "u")
        .trim()
}

private fun contieneFraseZonaRA(textoNormalizado: String, fraseNormalizada: String): Boolean {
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

private val sinonimosZonaRA: Map<AccionZonaRA, List<String>> = mapOf(
    AccionZonaRA.COLOCAR to listOf("colocar", "coloca", "pon", "poner", "listo"),
    AccionZonaRA.QUITAR to listOf("quitar", "quita", "retirar", "retira", "deshacer")
)

/** Interpreta una orden de voz propia de la Zona RA ("colocar" / "quitar"). */
fun interpretarOrdenZonaRA(texto: String): AccionZonaRA? {
    val normalizado = normalizarZonaRA(texto)
    for ((accion, sinonimos) in sinonimosZonaRA) {
        for (sinonimo in sinonimos) {
            if (contieneFraseZonaRA(normalizado, normalizarZonaRA(sinonimo))) {
                return accion
            }
        }
    }
    return null
}