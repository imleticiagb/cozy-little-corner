package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SoftMeter
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.appViewModel

data class HouseActions(val openCollection: () -> Unit = {}, val openWardrobe: () -> Unit = {}, val openDecorate: () -> Unit = {})

/** Casinha: bichinho no cenário, Nível, Humor, Fome, Carinho, Descanso e cuidados (US5, RF25, RF26). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HouseScreen(
    actions: HouseActions = HouseActions(),
    viewModel: HouseViewModel = appViewModel { HouseViewModel(it.selfCare, it.time) },
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val spacing = SketchTheme.spacing
    SketchScreen(title = "Casinha") {
        val p = progress ?: return@SketchScreen
        val pet = p.activePet ?: return@SketchScreen
        p.pendingAnnouncements.firstOrNull()?.let { newcomer ->
            item {
                PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = true, seed = newcomer.def.id) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                        SketchText("${newcomer.name} chegou para morar na Casinha.", style = SketchTheme.typography.note20)
                        SketchText("Um ${newcomer.def.creature} agora faz parte da sua coleção.", color = SketchTheme.palette.textSecondary)
                        QuietTextButton("Que bom", onClick = { viewModel.announced(newcomer.def.id) })
                    }
                }
            }
        }
        item { HouseScene(pet = pet, decor = p.decor) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                SketchText(pet.name, style = SketchTheme.typography.title25)
                SketchText("Nível ${p.level} · ${p.xpInLevel} de ${p.xpForNextLevel} XP", style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.x2)) {
                SoftMeter("Humor", pet.vitals.mood, seed = 11)
                SoftMeter("Fome", pet.vitals.hunger, seed = 12)
                SoftMeter("Carinho", pet.vitals.affection, seed = 13)
                SoftMeter("Descanso", pet.vitals.rest, seed = 14)
            }
        }
        item { SectionTitle("Cuidar") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                CareAction.entries.forEach { action -> IrregularMossButton(action.label, onClick = { viewModel.care(action) }, seed = action.ordinal + 30) }
            }
        }
        item { RewardNote(message, onShown = viewModel::messageShown) }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1)) {
                QuietTextButton("Coleção", onClick = actions.openCollection)
                QuietTextButton("Guarda-roupa", onClick = actions.openWardrobe)
                QuietTextButton("Decorar", onClick = actions.openDecorate)
            }
        }
    }
}
