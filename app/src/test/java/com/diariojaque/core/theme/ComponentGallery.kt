package com.diariojaque.core.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.diariojaque.R
import com.diariojaque.core.theme.components.BottomBarItem
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.MoonRating
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.PencilCircleReveal
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchBottomBar
import com.diariojaque.core.theme.components.SketchCheckbox
import com.diariojaque.core.theme.components.SketchIcon
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.SoftMeter
import com.diariojaque.core.theme.components.UndoBar
import com.diariojaque.core.theme.components.VignetteImage
import com.diariojaque.core.theme.components.WatercolorFill

/** Galeria fixa de componentes para capturas de tela (sem dados de produção). */
@Composable
fun ComponentGallery() {
    PaperSurface {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SketchSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(SketchSpacing.x2),
        ) {
            SketchText("Sábado, 5 de dezembro", style = SketchTheme.typography.display31)
            SketchText("Um dia quieto de papel e névoa.", style = SketchTheme.typography.body16)
            PencilStrokeCard(highlighted = true, seed = 3) {
                SketchText("Cartão em destaque", style = SketchTheme.typography.title25)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(SketchSpacing.x1)) {
                IrregularMossButton("+200 ml", onClick = {}, leadingIcon = R.drawable.ic_water)
                QuietTextButton("Ver todos", onClick = {})
            }
            SketchTextField(value = "Vitamina D", onValueChange = {}, label = "Nome")
            SketchCheckbox(checked = true, onCheckedChange = {}, label = "Comprar pão")
            Row(horizontalArrangement = Arrangement.spacedBy(SketchSpacing.x1)) {
                FilterTag("Notas", selected = true, onClick = {})
                FilterTag("Listas", selected = false, onClick = {})
            }
            SoftMeter("Humor", 75)
            Row(horizontalArrangement = Arrangement.spacedBy(SketchSpacing.x2)) {
                WatercolorFill(0.6f, "60% da meta", Modifier.size(96.dp))
                VignetteImage(model = null, contentDescription = null, modifier = Modifier.width(72.dp).size(72.dp, 104.dp))
                PencilCircleReveal(active = true) { SketchIcon(R.drawable.ic_heart_filled, null, tint = SketchTheme.palette.accent) }
            }
            MoonRating(value = 3, onValueChange = {})
            NightEmptyState("Nada por aqui ainda.", R.drawable.empty_diary)
            UndoBar("Refeição excluída", onUndo = {})
            SketchBottomBar(
                items = listOf(
                    BottomBarItem("Início", R.drawable.ic_home),
                    BottomBarItem("Séries", R.drawable.ic_series),
                    BottomBarItem("Diário", R.drawable.ic_diary),
                    BottomBarItem("Casinha", R.drawable.ic_house),
                ),
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}
