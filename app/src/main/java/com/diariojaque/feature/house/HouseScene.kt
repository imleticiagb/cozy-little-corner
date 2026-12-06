package com.diariojaque.feature.house

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.diariojaque.R
import com.diariojaque.core.data.PlacedDecor
import com.diariojaque.core.data.PetState
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.SketchIllustration
import com.diariojaque.core.theme.illustration.ItemArt
import com.diariojaque.core.theme.components.radialVignetteSoft
import com.diariojaque.domain.gamification.UnlockCatalog

private const val PET_SCALE = 0.5f
private const val DECOR_SCALE = 0.24f
private val PET_CENTER = Offset(0.5f, 0.66f)

/**
 * Cenário da Casinha: parede e chão, itens de decoração posicionados (0..1) e o bichinho no
 * centro. Com [onMoveDecor], os itens podem ser arrastados (há também botões, FR-072).
 */
@Composable
fun HouseScene(
    pet: PetState?,
    decor: List<PlacedDecor>,
    modifier: Modifier = Modifier,
    onMoveDecor: ((String, Float, Float) -> Unit)? = null,
) {
    val placed = decor.filter { it.x != null && it.y != null }
    val description = buildString {
        append("Casinha")
        pet?.let { append(" com ${it.name}") }
        if (placed.isNotEmpty()) append(". Decoração: " + placed.mapNotNull { UnlockCatalog.decorItem(it.itemId)?.name?.lowercase() }.joinToString(", "))
    }
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(SketchTheme.shapes.card16)
            .radialVignetteSoft()
            .semantics { contentDescription = description },
    ) {
        SketchIllustration(R.drawable.house_scene, contentDescription = null, modifier = Modifier.fillMaxSize())
        val w = maxWidth
        val h = maxHeight
        placed.forEach { item ->
            val drawable = ItemArt.forItem(item.itemId) ?: return@forEach
            val anchor = Offset(item.x ?: 0f, item.y ?: 0f)
            Box(
                Modifier
                    .placedAt(anchor, w, h, w * DECOR_SCALE)
                    .then(
                        if (onMoveDecor == null) Modifier else Modifier.pointerInput(item.itemId, anchor) {
                            var current = anchor
                            detectDragGestures(onDragEnd = { onMoveDecor(item.itemId, current.x, current.y) }) { change, drag ->
                                change.consume()
                                current = Offset(
                                    (current.x + drag.x / (w.toPx())).coerceIn(0f, 1f),
                                    (current.y + drag.y / (h.toPx())).coerceIn(0f, 1f),
                                )
                            }
                        },
                    ),
            ) {
                SketchIllustration(drawable, contentDescription = null, modifier = Modifier.fillMaxSize())
            }
        }
        if (pet != null) {
            PetIllustration(pet, Modifier.placedAt(PET_CENTER, w, h, w * PET_SCALE))
        }
    }
}
