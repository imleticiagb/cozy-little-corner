package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.DeviceSideMargin
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.PixelLayer
import com.diariojaque.core.theme.components.PixelScene
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.TamagotchiDevice
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.gamification.RoomItemDef
import com.diariojaque.domain.gamification.RoomUnlock
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.ArtRect
import com.diariojaque.domain.pixel.PixelAtlas
import com.diariojaque.domain.pixel.RoomArea
import com.diariojaque.domain.pixel.RoomLayout
import com.diariojaque.domain.pixel.SceneScale
import com.diariojaque.feature.common.appViewModel

private const val STEP = 0.05f
private const val THUMB_SCALE = 1

/**
 * Decorar o quarto com os 24 itens dos packs (FR-120 a FR-124): arrastar na telinha ou usar
 * os botões de posição, alternativa acessível. Cada item fica só na sua área (chão ou parede).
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
        item {
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val scale = SceneScale.fit((maxWidth - DeviceSideMargin * 2).value.toInt())
                TamagotchiDevice {
                    HouseScene(pet = p.activePet, items = p.items, scale = scale, onMoveItem = viewModel::placeItem)
                }
            }
        }
        val owned = p.items.associateBy { it.itemId }
        listOf(
            "Por XP" to RoomCatalog.items.filter { it.unlock is RoomUnlock.ByXp },
            "Por nível" to RoomCatalog.items.filter { it.unlock is RoomUnlock.ByLevel },
        ).forEach { (title, defs) ->
            item(key = title) { SectionTitle(title) }
            defs.forEach { def ->
                item(key = def.id) {
                    val item = owned[def.id]
                    val placed = item?.placed == true
                    PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = placed, seed = def.id.hashCode()) {
                        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
                                ItemThumbnail(def, Modifier.alpha(if (item != null) 1f else LOCKED_ITEM_ALPHA))
                                Column(Modifier.weight(1f)) {
                                    SketchText(def.name)
                                    SketchText(
                                        when {
                                            item == null -> lockedText(def)
                                            placed -> "no quarto"
                                            else -> "guardado"
                                        },
                                        style = SketchTheme.typography.label13,
                                        color = SketchTheme.palette.textSecondary,
                                    )
                                }
                                when {
                                    item == null -> Unit
                                    placed -> QuietTextButton("Guardar", onClick = { viewModel.removeItem(def.id) })
                                    else -> {
                                        val start = defaultSpot(def.area)
                                        IrregularMossButton("Colocar", onClick = { viewModel.placeItem(def.id, start.first, start.second) }, seed = def.id.length)
                                    }
                                }
                            }
                            if (placed) {
                                val x = item!!.x!!
                                val y = item.y!!
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                                    SketchIconButton(R.drawable.ic_back, "Mover ${def.name} para a esquerda", onClick = { viewModel.placeItem(def.id, x - STEP, y) })
                                    SketchIconButton(R.drawable.ic_forward, "Mover ${def.name} para a direita", onClick = { viewModel.placeItem(def.id, x + STEP, y) })
                                    QuietTextButton("Subir", onClick = { viewModel.placeItem(def.id, x, y - STEP) })
                                    QuietTextButton("Descer", onClick = { viewModel.placeItem(def.id, x, y + STEP) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val LOCKED_ITEM_ALPHA = 0.35f

private fun lockedText(def: RoomItemDef): String = when (val u = def.unlock) {
    is RoomUnlock.ByXp -> "Chega com ${u.xp} XP"
    is RoomUnlock.ByLevel -> "Chega no nível ${u.level}"
}

/** Ponto inicial ao colocar: meio do chão, ou na parte de baixo da parede, que a Casinha mostra. */
private fun defaultSpot(area: RoomArea): Pair<Float, Float> {
    val r = RoomLayout.rect(area)
    val depth = if (area == RoomArea.WALL) 0.85f else 0.7f
    return (r.x + r.width / 2f) / SceneScale.ROOM_WIDTH_PX to (r.y + r.height * depth) / SceneScale.ROOM_HEIGHT_PX
}

@Composable
private fun ItemThumbnail(def: RoomItemDef, modifier: Modifier = Modifier) {
    // Miniatura no tamanho da folha, sem a redução da cena.
    val ref = PixelAtlas.item(def.id).copy(displayScale = 1f)
    val w = ref.rect.width
    val h = ref.rect.height
    PixelScene(
        scale = if (maxOf(w, h) <= 32) 2 else THUMB_SCALE,
        layers = listOf(PixelLayer.Item(ref, ArtPoint(w / 2, h))),
        description = null,
        crop = ArtRect(0, 0, w, h),
        modifier = modifier,
    )
}
