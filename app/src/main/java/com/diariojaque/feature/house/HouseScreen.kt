package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.data.PetState
import com.diariojaque.core.data.Progress
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.DeviceSideMargin
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SoftMeter
import com.diariojaque.core.theme.components.TamagotchiDevice
import com.diariojaque.domain.gamification.CareAction
import com.diariojaque.domain.pixel.Camera
import com.diariojaque.domain.pixel.PetActivity
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.appViewModel

data class HouseActions(val openCollection: () -> Unit = {}, val openDecorate: () -> Unit = {})

/**
 * Casinha (US1 da spec 002): aparelho de tamagotchi com o bichinho no quarto, as quatro ações
 * de cuidado, as necessidades em texto e número, um convite gentil e os atalhos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HouseScreen(
    actions: HouseActions = HouseActions(),
    viewModel: HouseViewModel = appViewModel { HouseViewModel(it.selfCare, it.time) },
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val reaction by viewModel.reaction.collectAsStateWithLifecycle()
    val activity by viewModel.activity.collectAsStateWithLifecycle()
    val spacing = SketchTheme.spacing
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.leftHouse() }
    SketchScreen(title = "Casinha") {
        val p = progress ?: return@SketchScreen
        val pet = p.activePet ?: return@SketchScreen
        p.pendingAnnouncements.firstOrNull()?.let { newcomer ->
            item {
                PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = true, seed = newcomer.def.id) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                        SketchText("${newcomer.name} chegou para morar na Casinha.", style = SketchTheme.typography.note20)
                        SketchText("${newcomer.def.species.replaceFirstChar { it.uppercase() }}, agora parte da sua coleção.", color = SketchTheme.palette.textSecondary)
                        QuietTextButton("Que bom", onClick = { viewModel.announced(newcomer.def.id) })
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.half)) {
                SketchText(pet.name, style = SketchTheme.typography.title25)
                SketchText("Nível ${p.level} · ${p.xpInLevel} de ${p.xpForNextLevel} XP", style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
            }
        }
        item {
            HouseDevice(p, pet, reaction, activity, onReactionFinished = viewModel::reactionFinished)
        }
        item { SectionTitle("Cuidar") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                CareAction.entries.forEach { action -> IrregularMossButton(action.label, onClick = { viewModel.care(action) }, seed = action.ordinal + 30) }
            }
        }
        item { RewardNote(message, onShown = viewModel::messageShown) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.x2)) {
                SoftMeter("Humor", pet.vitals.mood, seed = 11)
                SoftMeter("Fome", pet.vitals.hunger, seed = 12)
                SoftMeter("Carinho", pet.vitals.affection, seed = 13)
                SoftMeter("Descanso", pet.vitals.rest, seed = 14)
            }
        }
        HouseViewModel.nudge(pet.vitals)?.let { text ->
            item { SketchText(text, style = SketchTheme.typography.note20, color = SketchTheme.palette.textSecondary) }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1)) {
                QuietTextButton("Coleção", onClick = actions.openCollection)
                QuietTextButton("Decorar", onClick = actions.openDecorate)
            }
        }
    }
}

/** Aparelho com a telinha da câmera a 4×, que acompanha o bichinho (FR-105, FR-106). */
@Composable
private fun HouseDevice(
    progress: Progress,
    pet: PetState,
    reaction: Reaction?,
    activity: PetActivity,
    onReactionFinished: (Long) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val availableDp = (maxWidth - DeviceSideMargin * 2).value.toInt()
        TamagotchiDevice {
            HouseScene(
                pet = pet,
                items = progress.items,
                scale = Camera.SCALE,
                viewport = Camera.viewport(availableDp),
                reaction = reaction,
                activity = activity,
                onReactionFinished = onReactionFinished,
            )
        }
    }
}
