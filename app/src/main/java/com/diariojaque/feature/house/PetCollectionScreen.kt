package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.data.PetState
import com.diariojaque.core.data.SelfCareRepository
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchSheet
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.PixelLayer
import com.diariojaque.core.theme.components.PixelScene
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.ArtRect
import com.diariojaque.domain.pixel.PetActivity
import com.diariojaque.domain.pixel.PetChoreographer
import com.diariojaque.feature.common.appViewModel

/** Coleção dos 13 bichinhos em pixel art: escolher o ativo e renomear (FR-119). */
@Composable
fun PetCollectionScreen(
    onBack: () -> Unit,
    viewModel: HouseViewModel = appViewModel { HouseViewModel(it.selfCare, it.time) },
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    var renaming by remember { mutableStateOf<PetState?>(null) }
    SketchScreen(title = "Coleção", onBack = onBack) {
        val p = progress ?: return@SketchScreen
        item { SketchText("${p.pets.count { it.unlocked }} de ${p.pets.size} bichinhos", color = SketchTheme.palette.textSecondary) }
        items(p.pets, key = { it.def.id }) { pet ->
            val active = pet.def.id == p.activePet?.def?.id
            PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = active, seed = pet.def.id) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                    PetThumbnail(pet, Modifier.alpha(if (pet.unlocked) 1f else LOCKED_ALPHA))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                        SketchText(if (pet.unlocked) pet.name else "Ainda por chegar", style = SketchTheme.typography.title25)
                        SketchText(pet.def.species, style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
                        when {
                            !pet.unlocked -> SketchText("Chega com ${pet.def.xpRequired} XP", color = SketchTheme.palette.textSecondary)
                            active -> SketchText("Acompanhando você agora")
                            else -> IrregularMossButton("Escolher", onClick = { viewModel.setActive(pet.def.id) }, seed = pet.def.id)
                        }
                        if (pet.unlocked) QuietTextButton("Renomear", onClick = { renaming = pet })
                    }
                }
            }
        }
    }
    renaming?.let { pet -> RenameSheet(pet, onDismiss = { renaming = null }, viewModel = viewModel) }
}

private const val LOCKED_ALPHA = 0.35f

@Composable
private fun RenameSheet(pet: PetState, onDismiss: () -> Unit, viewModel: HouseViewModel) {
    var name by remember { mutableStateOf(pet.name) }
    var error by remember { mutableStateOf<String?>(null) }
    SketchSheet(onDismiss = onDismiss, title = "Novo nome") {
        SketchTextField(name, { name = it }, label = "Nome", error = error, maxLength = SelfCareRepository.MAX_PET_NAME)
        IrregularMossButton("Salvar", onClick = {
            viewModel.rename(pet.def.id, name) { e -> if (e == null) onDismiss() else error = e }
        })
    }
}

/** Quadro parado do bichinho em pixel art, num quadrado de 128 dp (miniatura sem animação). */
@Composable
fun PetThumbnail(pet: PetState, modifier: Modifier = Modifier) {
    val sheet = pet.def.sheet
    val still = PetChoreographer.stillFrame(sheet, PetActivity.IDLE)
    PixelScene(
        scale = (THUMB_DP / sheet.frameWidth).coerceAtLeast(1),
        layers = listOf(PixelLayer.Pet(sheet, still.row, still.frame, ArtPoint(sheet.frameWidth / 2, sheet.frameHeight), displayScale = 1f)),
        description = null,
        crop = ArtRect(0, 0, sheet.frameWidth, sheet.frameHeight),
        modifier = modifier,
    )
}

private const val THUMB_DP = 128
