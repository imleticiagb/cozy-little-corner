package com.diariojaque.feature.house

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.diariojaque.core.data.PetState
import com.diariojaque.core.theme.components.SketchIllustration
import com.diariojaque.core.theme.illustration.ItemArt
import com.diariojaque.core.theme.illustration.PetAnchors
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.domain.gamification.UnlockCatalog

/** Fração da largura do bichinho ocupada por uma peça de roupa. */
private const val ITEM_SCALE = 0.42f

/** Ilustração do bichinho com as peças vestidas encaixadas nas âncoras (T139, FR-060, FR-070). */
@Composable
fun PetIllustration(pet: PetState, modifier: Modifier = Modifier) {
    val art = PetAnchors.forPet(pet.def.id) ?: return
    val worn = pet.equipped.entries.sortedBy { (slot, _) -> listOf(Slot.BODY, Slot.NECK, Slot.HEAD).indexOf(slot) }
    val description = buildString {
        append("${pet.name}, ${pet.def.creature}")
        if (worn.isNotEmpty()) {
            append(", vestindo ")
            append(worn.mapNotNull { UnlockCatalog.wardrobeItem(it.value)?.name?.lowercase() }.joinToString(" e "))
        }
    }
    BoxWithConstraints(modifier.semantics(mergeDescendants = true) { contentDescription = description }) {
        SketchIllustration(art.drawable, contentDescription = null, modifier = Modifier.fillMaxSize())
        val itemSize = maxWidth * ITEM_SCALE
        worn.forEach { (slot, itemId) ->
            val drawable = ItemArt.forItem(itemId) ?: return@forEach
            val anchor = when (slot) {
                Slot.HEAD -> art.head
                Slot.NECK -> art.neck
                Slot.BODY -> art.body
            }
            Box(Modifier.placedAt(anchor, maxWidth, maxHeight, itemSize)) {
                SketchIllustration(drawable, contentDescription = null, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

/** Centraliza um quadrado de lado [size] no ponto normalizado [anchor]. */
internal fun Modifier.placedAt(anchor: Offset, width: Dp, height: Dp, size: Dp): Modifier =
    offset(x = width * anchor.x - size / 2, y = height * anchor.y - size / 2).size(size)
