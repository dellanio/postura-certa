package br.com.posturacerta.analysis

import kotlin.math.abs
import kotlin.math.atan2

/** Posição na imagem, em pixels. Coordenadas normalizadas distorcem ângulos quando a imagem não é quadrada. */
data class Point(val x: Double, val y: Double)

/**
 * Ângulo em [vertex] entre os segmentos que vão até [a] e [c], de 0 a 180 graus: 180 é articulação esticada.
 * Nulo quando não existe ângulo: [a] ou [c] coincide com o vértice, ou alguma coordenada não é um número finito.
 */
fun jointAngle(a: Point, vertex: Point, c: Point): Double? {
    val ax = a.x - vertex.x
    val ay = a.y - vertex.y
    val cx = c.x - vertex.x
    val cy = c.y - vertex.y
    if (!(ax + ay + cx + cy).isFinite()) return null
    if ((ax == 0.0 && ay == 0.0) || (cx == 0.0 && cy == 0.0)) return null
    return Math.toDegrees(atan2(abs(ax * cy - ay * cx), ax * cx + ay * cy))
}
