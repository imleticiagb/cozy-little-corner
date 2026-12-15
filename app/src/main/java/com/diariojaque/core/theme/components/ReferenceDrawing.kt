package com.diariojaque.core.theme.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.diariojaque.R
import com.diariojaque.core.theme.ScreenMood
import com.diariojaque.core.theme.SketchTheme
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Os quatro desenhos de referência da autora (FR-130). [paperRgb] é a cor do papel do desenho
 * (medida nas bordas): o papel claro some multiplicado no fundo; o fundo escuro da lua some
 * clareado (tela) no cartão noturno.
 */
enum class Reference(@param:DrawableRes val drawable: Int, val mood: ScreenMood?, private val paperRgb: Int) {
    Elfo(R.drawable.ref_elfo, ScreenMood.BLUE, 0xE8ECEE),
    Galhadas(R.drawable.ref_galhadas, ScreenMood.GRAPHITE, 0xEEEBDB),
    Coral(R.drawable.ref_coral, ScreenMood.CORAL, 0xF8F9F6),
    Lua(R.drawable.ref_lua, null, 0x404A40),
    ;

    private val r get() = paperRgb shr 16 and 0xFF
    private val g get() = paperRgb shr 8 and 0xFF
    private val b get() = paperRgb and 0xFF

    /** Papel claro → branco, para multiplicar sobre o fundo da tela. */
    internal val paperToWhite: ColorFilter
        get() = ColorFilter.colorMatrix(ColorMatrix().apply { setToScale(255f / r, 255f / g, 255f / b, 1f) })

    /** Fundo escuro → preto, para clarear (tela) sobre o cartão noturno. */
    internal val paperToBlack: ColorFilter
        get() {
            fun s(c: Int) = 255f / (255 - c)
            return ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        s(r), 0f, 0f, 0f, -r * s(r),
                        0f, s(g), 0f, 0f, -g * s(g),
                        0f, 0f, s(b), 0f, -b * s(b),
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }

    /** O desenho tem fundo escuro (a lua): vai sobre o cartão noturno. */
    val darkPaper: Boolean get() = r + g + b < 384
}

/**
 * Desenho de referência num recorte redondo esfumado, sem moldura nem filtro de cor sobre o
 * traço. O papel do desenho é trocado por [backdrop] (a cor de onde ele está): claro some por
 * multiplicação, escuro por clareamento, então o desenho parece pintado direto na página ou no
 * cartão. É decorativo: o leitor de tela o ignora.
 */
@Composable
fun ReferenceDrawing(
    ref: Reference,
    modifier: Modifier = Modifier,
    backdrop: Color = SketchTheme.palette.background,
) {
    val image = ImageBitmap.imageResource(ref.drawable)
    // Papel e fundo de claridades opostas (desenho claro em tela escura, lua no papel): misturar
    // apagaria o traço, então o desenho fica como é, só esfumado.
    val lightOnDark = ref.darkPaper != (backdrop.luminance() < 0.4f)
    Canvas(
        modifier
            .clearAndSetSemantics {}
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.radialGradient(
                        0.55f to Color.Black,
                        1f to Color.Transparent,
                        center = center,
                        radius = min(size.width, size.height) / 2f,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    ) {
        val (srcOffset, srcSize) = cropToFill(image.width, image.height, size.width, size.height)
        val dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
        if (lightOnDark) {
            drawImage(image, srcOffset = srcOffset, srcSize = srcSize, dstSize = dstSize)
        } else {
            drawRect(backdrop)
            drawImage(
                image,
                srcOffset = srcOffset,
                srcSize = srcSize,
                dstSize = dstSize,
                blendMode = if (ref.darkPaper) BlendMode.Screen else BlendMode.Multiply,
                colorFilter = if (ref.darkPaper) ref.paperToBlack else ref.paperToWhite,
            )
        }
    }
}

/** O desenho de onde vêm as cores de cada [ScreenMood]. */
val ScreenMood.reference: Reference
    get() = when (this) {
        ScreenMood.CORAL -> Reference.Coral
        ScreenMood.BLUE -> Reference.Elfo
        ScreenMood.GRAPHITE -> Reference.Galhadas
    }

/** Recorte central da imagem com a proporção do destino (como `ContentScale.Crop`). */
private fun cropToFill(w: Int, h: Int, dw: Float, dh: Float): Pair<IntOffset, IntSize> {
    val scale = max(dw / w, dh / h)
    val cw = (dw / scale).roundToInt().coerceIn(1, w)
    val ch = (dh / scale).roundToInt().coerceIn(1, h)
    return IntOffset((w - cw) / 2, (h - ch) / 2) to IntSize(cw, ch)
}
