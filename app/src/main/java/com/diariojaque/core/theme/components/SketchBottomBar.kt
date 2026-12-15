package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Box
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture

data class BottomBarItem(val label: String, val icon: Int, val iconSelected: Int = icon)

/**
 * Barra inferior com 4 destinos, ícone + rótulo. O destino atual é marcado por traço de lápis
 * sob o rótulo e ícone preenchido — não só por cor.
 */
@Composable
fun SketchBottomBar(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SketchTheme.palette
    val stroke = SketchTheme.sizes.pencilStroke
    Box(modifier.fillMaxWidth()) {
        // Borda de cima desfocada: o conteúdo que rola some aos poucos sob a barra, sem linha.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -BAR_EDGE_RISE)
                    .fillMaxWidth()
                    .height(BAR_EDGE_HEIGHT)
                    .blur(BAR_EDGE_BLUR, BlurredEdgeTreatment.Unbounded)
                    .background(palette.surface),
            )
        }
        BarRow(items, selectedIndex, onSelect, stroke)
    }
}

private val BAR_EDGE_HEIGHT = 28.dp
private val BAR_EDGE_RISE = 16.dp
private val BAR_EDGE_BLUR = 12.dp

@Composable
private fun BarRow(items: List<BottomBarItem>, selectedIndex: Int, onSelect: (Int) -> Unit, stroke: androidx.compose.ui.unit.Dp) {
    val palette = SketchTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface)
            .paperGrainTexture(palette.grainAlpha)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(SketchTheme.sizes.bottomBarHeight)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val color = if (selected) palette.textPrimary else palette.textSecondary
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(SketchTheme.sizes.bottomBarHeight)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .drawBehind {
                        if (selected) {
                            val path = pencilUnderline(size.width * 0.5f, 0f, index + 7, stroke.toPx() * 0.6f)
                            translate(left = size.width * 0.25f, top = size.height - stroke.toPx() * 4) {
                                drawPath(path, palette.iconPrimary, style = Stroke(stroke.toPx(), cap = StrokeCap.Round))
                            }
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                SketchIcon(if (selected) item.iconSelected else item.icon, contentDescription = null, tint = color)
                SketchText(item.label, style = SketchTheme.typography.label13, color = color)
            }
        }
    }
}
