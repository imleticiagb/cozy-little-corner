package com.diariojaque.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
object SketchShapes {
    val card16 = RoundedCornerShape(16.dp)
    val field12 = RoundedCornerShape(12.dp)
    val sheetTop = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

    /** Botão com raio 10 dp e contorno levemente irregular; nunca pílula. */
    fun button10Irregular(seed: Int): Shape = PencilShape(radius = 10.dp, seed = seed)
}

/** Retângulo arredondado com tremor de lápis determinístico ([PencilPath]). */
class PencilShape(private val radius: Dp, private val seed: Int, private val amplitude: Dp = 0.8.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            Outline.Generic(PencilPath.roundRect(size, radius.toPx(), seed, amplitude.toPx()))
        }

    override fun equals(other: Any?): Boolean =
        other is PencilShape && other.radius == radius && other.seed == seed && other.amplitude == amplitude

    override fun hashCode(): Int = (radius.hashCode() * 31 + seed) * 31 + amplitude.hashCode()
}

/** Grade de 8 dp, margens de 24 dp, 32–48 dp entre seções. */
@Immutable
object SketchSpacing {
    val half = 4.dp
    val x1 = 8.dp
    val x2 = 16.dp
    val x3 = 24.dp
    val x4 = 32.dp
    val x5 = 40.dp
    val x6 = 48.dp
    val screenHorizontal = 24.dp
    val sectionMin = 32.dp
    val sectionMax = 48.dp
}

/** Medidas recorrentes que não são espaçamento. */
@Immutable
object SketchSizes {
    val touchTarget = 48.dp
    val icon = 24.dp
    val iconLarge = 32.dp
    val strokeIcon = 1.5.dp
    val border = 1.dp
    val pencilStroke = 1.5.dp
    val shadowOffsetY = 8.dp
    val shadowBlur = 24.dp
    val meterHeight = 10.dp
    val dot = 6.dp
    val illustrationSmall = 96.dp
    val illustrationMedium = 160.dp
    val illustrationLarge = 240.dp
    /** Desenho redondo no topo de Séries, Música e Diário. */
    val headerArt = 200.dp
    val coverWidth = 72.dp
    val coverHeight = 104.dp
    /** Capa pequena nos resultados das buscas online (spec 003). */
    val resultCoverWidth = 48.dp
    val resultCoverHeight = 72.dp
    /** Miniatura quadrada da capa no histórico de músicas (spec 003 FR-235). */
    val listenArt = 48.dp
    /** Altura mínima da barra de scrobbles nos rankings (FR-234). */
    val rankBarHeight = 28.dp
    /** Largura mínima dos menus suspensos, para todos terem o mesmo tamanho. */
    val dropdownMinWidth = 136.dp
    val bottomBarHeight = 64.dp
    val riseOffset = 8.dp
    val blurRadius = 6.dp
}
