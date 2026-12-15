package com.diariojaque.core.theme.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture
import kotlin.math.max
import kotlin.math.roundToInt

/** Quanto das cores do desenho tinge o fundo: pouco, para o texto manter o contraste. */
private const val BACKDROP_ALPHA = 0.26f

/** Desfoque forte: do desenho só sobram manchas de cor, sem forma. */
private val BACKDROP_BLUR = 128.dp

/**
 * Fundo da tela com as cores do desenho dela muito desfocadas (desfoque, sem gradiente), para o
 * papel não ficar chapado. Sem desenho, usa o do elfo. O desenho
 * é multiplicado sobre o fundo, então o papel branco some e só as manchas de cor ficam. Precisa
 * do desfoque do Android 12+; antes disso o fundo fica liso, como era.
 */
@Composable
fun BoxScope.BlurredBackdrop(ref: Reference?) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    // Sem desenho próprio, o elfo: o suéter verde combina com as telas verdes. (A pixel art fica
    // só no espaço do bichinho.)
    val art = ref ?: Reference.Elfo
    val image = ImageBitmap.imageResource(art.drawable)
    val filter: ColorFilter = art.paperToWhite
    val background = SketchTheme.palette.background
    Canvas(Modifier.matchParentSize().blur(BACKDROP_BLUR, BlurredEdgeTreatment.Rectangle)) {
        drawRect(background)
        val scale = max(size.width / image.width, size.height / image.height)
        val cw = (size.width / scale).roundToInt().coerceIn(1, image.width)
        val ch = (size.height / scale).roundToInt().coerceIn(1, image.height)
        drawImage(
            image,
            srcOffset = IntOffset((image.width - cw) / 2, (image.height - ch) / 2),
            srcSize = IntSize(cw, ch),
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            alpha = BACKDROP_ALPHA,
            blendMode = BlendMode.Multiply,
            colorFilter = filter,
        )
    }
    // O grão de papel volta por cima da névoa (Princípio XV: nada de fundo liso).
    Box(Modifier.matchParentSize().paperGrainTexture(SketchTheme.palette.grainAlpha))
}
