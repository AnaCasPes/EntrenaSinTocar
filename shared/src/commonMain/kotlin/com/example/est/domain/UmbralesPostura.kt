package com.example.est.domain


/**
 * Umbrales angulares (en grados) para detectar sentadillas y zancadas
 * a partir del ángulo cadera-rodilla-tobillo.
 *
 * ⚠️ IMPORTANTE para el informe (CE a / CE d):
 * Estos son valores de partida razonables para un cuerpo humano estándar.
 * Deben CALIBRARSE con datos propios (grabaciones reales a 2-3 m) antes
 * de la entrega final: grabar varias repeticiones, anotar el ángulo medido
 * en el punto más bajo y más alto, y ajustar estas constantes.
 */

/** Por debajo de este ángulo, se considera que la persona está "agachada". */
const val UMBRAL_RODILLA_ABAJO = 110f

/** Por encima de este ángulo, se considera que la persona está "de pie". */
const val UMBRAL_RODILLA_ARRIBA = 160f