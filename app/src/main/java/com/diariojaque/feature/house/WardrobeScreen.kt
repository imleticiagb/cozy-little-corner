package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchIllustration
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.illustration.ItemArt
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.domain.gamification.UnlockCatalog
import com.diariojaque.feature.common.appViewModel

private val slotTitles = mapOf(Slot.HEAD to "Cabeça", Slot.NECK to "Pescoço", Slot.BODY to "Corpo")

/** Guarda-roupa: peças liberadas por nível, uma por posição (FR-069, FR-070). */
@Composable
fun WardrobeScreen(
    onBack: () -> Unit,
    viewModel: HouseViewModel = appViewModel { HouseViewModel(it.selfCare, it.time) },
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    SketchScreen(title = "Guarda-roupa", onBack = onBack) {
        val p = progress ?: return@SketchScreen
        val pet = p.activePet ?: return@SketchScreen
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                PetIllustration(pet, Modifier.size(SketchTheme.sizes.illustrationMedium))
                SketchText("Vestindo ${pet.name}", style = SketchTheme.typography.title25)
            }
        }
        Slot.entries.forEach { slot ->
            item(key = "slot-$slot") { SectionTitle(slotTitles.getValue(slot)) }
            UnlockCatalog.wardrobe.filter { it.slot == slot }.forEach { def ->
                item(key = def.id) {
                    val unlocked = def.id in p.unlockedWardrobe
                    val worn = pet.equipped[slot] == def.id
                    PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = worn, seed = def.id.hashCode()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                            ItemArt.forItem(def.id)?.let {
                                SketchIllustration(it, null, Modifier.size(SketchTheme.sizes.touchTarget).alpha(if (unlocked) 1f else LOCKED_ITEM_ALPHA))
                            }
                            Column(Modifier.weight(1f)) {
                                SketchText(def.name)
                                SketchText(
                                    when {
                                        worn -> "vestindo"
                                        unlocked -> "liberado"
                                        else -> "Liberado no nível ${def.level}"
                                    },
                                    style = SketchTheme.typography.label13,
                                    color = SketchTheme.palette.textSecondary,
                                )
                            }
                            when {
                                worn -> QuietTextButton("Retirar", onClick = { viewModel.equip(pet.def.id, null, slot) })
                                unlocked -> IrregularMossButton("Vestir", onClick = { viewModel.equip(pet.def.id, def.id, slot) }, seed = def.level)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal const val LOCKED_ITEM_ALPHA = 0.35f
