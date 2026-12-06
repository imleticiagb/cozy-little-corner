package com.diariojaque.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.diariojaque.core.data.Progress
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SoftMeter
import com.diariojaque.feature.house.PetIllustration

/** Cartão do bichinho ativo: ilustração, nome, nível e XP no nível (FR-004, RF02). */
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
            PetIllustration(pet = pet, modifier = Modifier.size(SketchTheme.sizes.illustrationSmall))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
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
