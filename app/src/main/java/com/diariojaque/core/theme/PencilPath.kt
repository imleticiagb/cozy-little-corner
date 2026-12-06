package com.diariojaque.core.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * Contornos com tremor de lápis. O mesmo [seed] sempre gera o mesmo caminho, para que a forma
 * não mude entre recomposições e possa ser verificada em teste (research.md §R12).
 */
object PencilPath {

    /** Ruído de valor 1D em [-1, 1], suave e determinístico. */
    fun noise(x: Float, seed: Int): Float {
        val i = floor(x).toInt()
        val t = x - i
        val smooth = t * t * (3 - 2 * t)
        return lerp(hash(i, seed), hash(i + 1, seed), smooth)
    }

    /** Pontos do perímetro de um retângulo arredondado, deslocados pelo tremor. */
    fun roundRectPoints(size: Size, radius: Float, seed: Int, amplitude: Float, steps: Int = 96): List<Offset> {
        val r = min(radius, min(size.width, size.height) / 2f)
        val w = size.width
        val h = size.height
        val straightH = (w - 2 * r).coerceAtLeast(0f)
        val straightV = (h - 2 * r).coerceAtLeast(0f)
        val arc = (PI.toFloat() / 2f) * r
        val perimeter = 2 * straightH + 2 * straightV + 4 * arc
        return List(steps) { index ->
            val d = perimeter * index / steps
            val (p, normal) = pointAt(d, w, h, r, straightH, straightV, arc)
            val jitter = noise(index * 0.35f, seed) * amplitude
            Offset(p.x + normal.x * jitter, p.y + normal.y * jitter)
        }
    }

    fun roundRect(size: Size, radius: Float, seed: Int, amplitude: Float): Path =
        closedPath(roundRectPoints(size, radius, seed, amplitude))

    /** Círculo com tremor, usado no traço de favoritar/concluir. */
    fun circlePoints(center: Offset, radius: Float, seed: Int, amplitude: Float, steps: Int = 72): List<Offset> =
        List(steps) { index ->
            val angle = 2 * PI.toFloat() * index / steps - PI.toFloat() / 2
            val r = radius + noise(index * 0.4f, seed) * amplitude
            Offset(center.x + cos(angle) * r, center.y + sin(angle) * r)
        }

    fun closedPath(points: List<Offset>): Path = Path().apply {
        if (points.isEmpty()) return@apply
        moveTo(points.first().x, points.first().y)
        for (i in points.indices) {
            val current = points[i]
            val next = points[(i + 1) % points.size]
            quadraticTo(current.x, current.y, (current.x + next.x) / 2f, (current.y + next.y) / 2f)
        }
        close()
    }

    /** Caminho aberto com a fração [fraction] (0..1) dos pontos, para animar um traço. */
    fun partialPath(points: List<Offset>, fraction: Float): Path = Path().apply {
        val count = (points.size * fraction.coerceIn(0f, 1f)).toInt()
        if (count < 2) return@apply
        moveTo(points.first().x, points.first().y)
        for (i in 1 until count) lineTo(points[i].x, points[i].y)
    }

    private fun pointAt(
        distance: Float, w: Float, h: Float, r: Float, sh: Float, sv: Float, arc: Float,
    ): Pair<Offset, Offset> {
        var d = distance
        // Topo
        if (d < sh) return Offset(r + d, 0f) to Offset(0f, -1f)
        d -= sh
        if (d < arc) return corner(Offset(w - r, r), r, -PI.toFloat() / 2 + d / r.coerceAtLeast(0.001f))
        d -= arc
        // Direita
        if (d < sv) return Offset(w, r + d) to Offset(1f, 0f)
        d -= sv
        if (d < arc) return corner(Offset(w - r, h - r), r, d / r.coerceAtLeast(0.001f))
        d -= arc
        // Base
        if (d < sh) return Offset(w - r - d, h) to Offset(0f, 1f)
        d -= sh
        if (d < arc) return corner(Offset(r, h - r), r, PI.toFloat() / 2 + d / r.coerceAtLeast(0.001f))
        d -= arc
        // Esquerda
        if (d < sv) return Offset(0f, h - r - d) to Offset(-1f, 0f)
        d -= sv
        return corner(Offset(r, r), r, PI.toFloat() + d / r.coerceAtLeast(0.001f))
    }

    private fun corner(center: Offset, r: Float, angle: Float): Pair<Offset, Offset> {
        val normal = Offset(cos(angle), sin(angle))
        return Offset(center.x + normal.x * r, center.y + normal.y * r) to normal
    }

    private fun hash(i: Int, seed: Int): Float {
        var h = i * 374761393 + seed * 668265263
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 32767.5f - 1f
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}
