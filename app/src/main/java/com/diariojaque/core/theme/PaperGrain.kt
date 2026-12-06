package com.diariojaque.core.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.runtime.remember
import com.diariojaque.R

const val GRAIN_ALPHA_MIN = 0.03f
const val GRAIN_ALPHA_MAX = 0.05f

/**
 * Ruído de papel repetido sobre o fundo, com opacidade entre 3% e 5% (research.md §R13).
 * Fundos creme lisos sem grão são proibidos (Princípio XV).
 */
fun Modifier.paperGrainTexture(alpha: Float = 0.04f): Modifier {
    require(alpha in GRAIN_ALPHA_MIN..GRAIN_ALPHA_MAX) { "Grão de papel deve ficar entre 3% e 5%." }
    return composed {
        val grain = ImageBitmap.imageResource(R.drawable.paper_grain)
        val brush = remember(grain) { ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated)) }
        drawBehind { drawRect(brush = brush, alpha = alpha) }
    }
}
