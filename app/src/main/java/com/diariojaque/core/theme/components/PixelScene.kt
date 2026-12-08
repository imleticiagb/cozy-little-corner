package com.diariojaque.core.theme.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.diariojaque.core.theme.illustration.PixelArt
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.ArtRect
import com.diariojaque.domain.pixel.AtlasRef
import com.diariojaque.domain.pixel.SceneScale
import com.diariojaque.domain.pixel.SpriteSheet
import kotlin.math.roundToInt

/** Uma camada da cena, em pixels da arte. Itens e bichinho são ancorados pelo centro da base. */
sealed interface PixelLayer {
    data class Room(val resource: String) : PixelLayer
    data class Item(val ref: AtlasRef, val at: ArtPoint) : PixelLayer
    /** [displayScale] vem da folha; a miniatura da Coleção usa 1 para mostrar o quadro inteiro. */
    data class Pet(
        val sheet: SpriteSheet,
        val row: Int,
        val frame: Int,
        val at: ArtPoint,
        val flipX: Boolean = false,
        val displayScale: Float = sheet.displayScale,
    ) : PixelLayer
}

/**
 * Cena em pixel art num único `Canvas` (ADR 0009, FR-104): toda camada usa a mesma escala
 * inteira [scale], pixel duro (`FilterQuality.None`) e destinos inteiros. Um pixel da arte vale
 * `round(scale × densidade)` pixels físicos. Folhas desenhadas em escala maior que a do quarto
 * entram reduzidas pelo `displayScale` delas, para ficarem proporcionais ao gato. [crop] mostra só uma parte do quarto (cartão da
 * Início). A cena é uma imagem só para o leitor de tela, descrita por [description].
 */
@Composable
fun PixelScene(
    scale: Int,
    layers: List<PixelLayer>,
    description: String?,
    modifier: Modifier = Modifier,
    crop: ArtRect = ArtRect(0, 0, SceneScale.ROOM_WIDTH_PX, SceneScale.ROOM_HEIGHT_PX),
) {
    val density = LocalDensity.current.density
    val unit = (scale * density).roundToInt().coerceAtLeast(1)
    val resources = LocalResources.current
    val names = layers.map { it.resource() }.toSet()
    val bitmaps = remember(names) { names.associateWith { ImageBitmap.imageResource(resources, PixelArt.drawable(it)) } }
    val widthPx = crop.width * unit
    val heightPx = crop.height * unit
    Canvas(
        modifier
            .layout { measurable, _ ->
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(widthPx, heightPx))
                layout(widthPx, heightPx) { placeable.place(0, 0) }
            }
            .clearAndSetSemantics { if (description != null) contentDescription = description },
    ) {
        clipRect {
            translate(-crop.x * unit.toFloat(), -crop.y * unit.toFloat()) {
                layers.forEach { layer -> drawLayer(layer, bitmaps.getValue(layer.resource()), unit) }
            }
        }
    }
}

private fun PixelLayer.resource(): String = when (this) {
    is PixelLayer.Room -> resource
    is PixelLayer.Item -> ref.resource
    is PixelLayer.Pet -> sheet.resource
}

private fun DrawScope.drawLayer(layer: PixelLayer, image: ImageBitmap, unit: Int) {
    when (layer) {
        is PixelLayer.Room -> drawPixels(image, ArtRect(0, 0, image.width, image.height), ArtPoint(image.width / 2, image.height), 1f, unit, flip = false)
        is PixelLayer.Item -> drawPixels(image, layer.ref.rect, layer.at, layer.ref.displayScale, unit, flip = false)
        is PixelLayer.Pet -> drawPixels(image, layer.sheet.frameRect(layer.row, layer.frame), layer.at, layer.displayScale, unit, flip = layer.flipX)
    }
}

/** Desenha [src] ancorado pelo centro da base em [at]; [factor] < 1 reduz o recorte. */
private fun DrawScope.drawPixels(image: ImageBitmap, src: ArtRect, at: ArtPoint, factor: Float, unit: Int, flip: Boolean) {
    val dstSize = IntSize((src.width * factor * unit).roundToInt(), (src.height * factor * unit).roundToInt())
    val dst = IntOffset(at.x * unit - dstSize.width / 2, at.y * unit - dstSize.height)
    val draw: DrawScope.() -> Unit = {
        drawImage(
            image = image,
            srcOffset = IntOffset(src.x, src.y),
            srcSize = IntSize(src.width, src.height),
            dstOffset = dst,
            dstSize = dstSize,
            filterQuality = FilterQuality.None,
        )
    }
    if (flip) {
        val pivot = androidx.compose.ui.geometry.Offset(dst.x + dstSize.width / 2f, dst.y + dstSize.height / 2f)
        scale(scaleX = -1f, scaleY = 1f, pivot = pivot) { draw() }
    } else {
        draw()
    }
}
