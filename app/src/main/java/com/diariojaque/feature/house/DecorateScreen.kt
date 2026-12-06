package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchIllustration
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.illustration.ItemArt
import com.diariojaque.domain.gamification.UnlockCatalog
import com.diariojaque.feature.common.appViewModel

private const val STEP = 0.05f
private const val DEFAULT_X = 0.5f
private const val DEFAULT_Y = 0.82f

/**
 * Decoração: arrastar os itens no cenário ou usar os botões de posição, alternativa acessível
 * (FR-071, FR-072).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DecorateScreen(
    onBack: () -> Unit,
    viewModel: HouseViewModel = appViewModel { HouseViewModel(it.selfCare, it.time) },
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    SketchScreen(title = "Decorar", onBack = onBack) {
        val p = progress ?: return@SketchScreen
        item { HouseScene(pet = p.activePet, decor = p.decor, onMoveDecor = viewModel::placeDecor) }
        val owned = p.decor.associateBy { it.itemId }
        UnlockCatalog.decor.forEach { def ->
            item(key = def.id) {
                val item = owned[def.id]
                val placed = item?.x != null && item.y != null
                PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = placed, seed = def.id.hashCode()) {
                    Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                            ItemArt.forItem(def.id)?.let {
                                SketchIllustration(it, null, Modifier.size(SketchTheme.sizes.touchTarget).alpha(if (item != null) 1f else LOCKED_ITEM_ALPHA))
                            }
                            Column(Modifier.weight(1f)) {
                                SketchText(def.name)
                                SketchText(
                                    when {
                                        item == null -> "Chega com ${def.xpRequired} XP"
                                        placed -> "na Casinha"
                                        else -> "guardado"
                                    },
                                    style = SketchTheme.typography.label13,
                                    color = SketchTheme.palette.textSecondary,
                                )
                            }
                            when {
                                item == null -> Unit
                                placed -> QuietTextButton("Guardar", onClick = { viewModel.placeDecor(def.id, null, null) })
                                else -> IrregularMossButton("Colocar", onClick = { viewModel.placeDecor(def.id, DEFAULT_X, DEFAULT_Y) }, seed = def.xpRequired)
                            }
                        }
                        if (placed) {
                            val x = item!!.x!!
                            val y = item.y!!
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                                SketchIconButton(R.drawable.ic_back, "Mover ${def.name} para a esquerda", onClick = { viewModel.placeDecor(def.id, (x - STEP).coerceAtLeast(0f), y) })
                                SketchIconButton(R.drawable.ic_forward, "Mover ${def.name} para a direita", onClick = { viewModel.placeDecor(def.id, (x + STEP).coerceAtMost(1f), y) })
                                QuietTextButton("Subir", onClick = { viewModel.placeDecor(def.id, x, (y - STEP).coerceAtLeast(0f)) })
                                QuietTextButton("Descer", onClick = { viewModel.placeDecor(def.id, x, (y + STEP).coerceAtMost(1f)) })
                            }
                        }
                    }
                }
            }
        }
    }
}
