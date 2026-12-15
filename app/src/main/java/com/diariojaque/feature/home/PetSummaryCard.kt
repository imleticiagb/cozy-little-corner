package com.diariojaque.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import com.diariojaque.core.data.Progress
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SoftMeter
import androidx.compose.foundation.layout.BoxWithConstraints
import com.diariojaque.domain.pixel.Camera
import com.diariojaque.domain.pixel.SceneScale
import com.diariojaque.feature.house.HouseScene

/** Altura, em pixels da arte, do recorte do quarto no cartão (FR-118). */
private const val CARD_HEIGHT_PX = 44

/** Cartão do bichinho ativo: o bichinho parado num recorte do quarto, nome, nível e XP (FR-118). */
@Composable
fun PetSummaryCard(progress: Progress, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val pet = progress.activePet ?: return
    PencilStrokeCard(
        modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Visitar a Casinha", onClick = onOpen)
            .semantics(mergeDescendants = true) {},
        seed = pet.def.id,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Recorte do quarto que acompanha o bichinho, na escala da Casinha (FR-118).
                val width = ((maxWidth.value.toInt()) / Camera.SCALE).coerceAtMost(SceneScale.ROOM_WIDTH_PX)
                // Cantos arredondados, sem moldura.
                HouseScene(
                    pet = pet,
                    items = progress.items,
                    scale = Camera.SCALE,
                    viewport = width to CARD_HEIGHT_PX,
                    modifier = Modifier.clip(SketchTheme.shapes.card16),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                SketchText(pet.name, style = SketchTheme.typography.title25)
                SketchText("Nível ${progress.level}", style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
                SoftMeter(
                    label = "${progress.xpInLevel} de ${progress.xpForNextLevel} XP",
                    value = progress.xpInLevel * 100 / progress.xpForNextLevel,
                    seed = pet.def.id,
                )
            }
        }
    }
}
