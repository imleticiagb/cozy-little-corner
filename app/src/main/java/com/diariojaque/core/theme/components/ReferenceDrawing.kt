package com.diariojaque.core.theme.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.diariojaque.R
import kotlin.math.max

/** Os quatro desenhos de referência da autora (FR-130). */
enum class Reference(@param:DrawableRes val drawable: Int) {
    Elfo(R.drawable.ref_elfo),
    Galhadas(R.drawable.ref_galhadas),
    Coral(R.drawable.ref_coral),
    Lua(R.drawable.ref_lua),
}

/**
 * Desenho de referência com a borda esfumada no papel (máscara radial com `BlendMode.DstIn`),
 * sem recoloração nem filtro. É decorativo: o leitor de tela o ignora.
 */
@Composable
fun ReferenceDrawing(ref: Reference, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(ref.drawable),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clearAndSetSemantics {}
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.radialGradient(
                        0.55f to Color.Black,
                        1f to Color.Transparent,
                        center = center,
                        radius = max(size.width, size.height) / 2f,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
    )
}
