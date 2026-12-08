package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture

/** Folga lateral da telinha; a cena calcula a largura útil descontando as duas. */
val DeviceSideMargin: Dp = 0.dp

/**
 * Telinha da Casinha (FR-100, FR-101): a cena em pixel art dentro de um recorte arredondado
 * com borda fina, centralizado na largura. Sem casca em volta: o fundo da telinha é o próprio
 * quarto. Só tokens do tema; as cores da pixel art ficam dentro de [screen].
 */
@Composable
fun TamagotchiDevice(modifier: Modifier = Modifier, screen: @Composable () -> Unit) {
    val palette = SketchTheme.palette
    val screenShape = SketchTheme.shapes.field12
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .clip(screenShape)
                .background(palette.deviceScreen)
                .paperGrainTexture(palette.grainAlpha)
                .border(2.dp, palette.boundaryIndicator, screenShape),
        ) { screen() }
    }
}
