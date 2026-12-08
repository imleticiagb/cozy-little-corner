package com.diariojaque.core.theme

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.components.PixelLayer
import com.diariojaque.core.theme.components.PixelScene
import com.diariojaque.core.theme.illustration.PixelArt
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.ArtRect
import com.diariojaque.domain.pixel.AtlasRef
import com.diariojaque.domain.pixel.PixelAtlas
import com.diariojaque.domain.pixel.Prop
import com.diariojaque.domain.pixel.SpriteSheet
import com.diariojaque.domain.pixel.SpriteSheets
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt

/**
 * Fila de comparação no chão do quarto, na escala da Casinha (4×): os 13 bichinhos, a tigela e
 * o brinquedo lado a lado, para ajustar os tamanhos a olho.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w600dp-h891dp-xxhdpi")
class ProportionScreenshotTest {

    /** Largura visível de cada folha (medida nas imagens), para espaçar a fila. */
    private val visibleWidth = mapOf(
        SpriteSheets.cat to 12, SpriteSheets.hamster to 22, SpriteSheets.ourico to 23,
        SpriteSheets.tartaruga to 26, SpriteSheets.axolote to 28, SpriteSheets.patinho to 19,
        SpriteSheets.sapo to 22, SpriteSheets.cobra to 30, SpriteSheets.peixinho to 25,
        SpriteSheets.toffeeCat to 41, SpriteSheets.toffeeCatBlack to 41,
        SpriteSheets.toffeeBunny to 27, SpriteSheets.toffeeGolden to 45,
    )

    private sealed interface Thing { val width: Int }
    private data class P(val sheet: SpriteSheet, override val width: Int) : Thing
    private data class I(val ref: AtlasRef) : Thing { override val width get() = ref.displayWidth }

    private fun pet(sheet: SpriteSheet) = P(sheet, (visibleWidth.getValue(sheet) * sheet.displayScale).roundToInt())

    private fun row(things: List<Thing>, y: Int): List<PixelLayer> {
        var x = 14
        return things.map { t ->
            val cx = x + t.width / 2
            x += t.width + 5
            when (t) {
                is P -> PixelLayer.Pet(t.sheet, 0, 0, ArtPoint(cx, y))
                is I -> PixelLayer.Item(t.ref, ArtPoint(cx, y))
            }
        }
    }

    private val layers = buildList {
        add(PixelLayer.Room(PixelArt.ROOM_DAY))
        addAll(
            row(
                listOf(
                    pet(SpriteSheets.cat), I(PixelAtlas.props.getValue(Prop.BOWL)), I(PixelAtlas.props.getValue(Prop.TOY)),
                    pet(SpriteSheets.toffeeCat), pet(SpriteSheets.toffeeCatBlack), pet(SpriteSheets.toffeeGolden),
                ),
                y = 190,
            ),
        )
        addAll(
            row(
                listOf(
                    pet(SpriteSheets.cat), pet(SpriteSheets.toffeeBunny), pet(SpriteSheets.hamster), pet(SpriteSheets.ourico),
                    pet(SpriteSheets.tartaruga), pet(SpriteSheets.axolote),
                ),
                y = 214,
            ),
        )
        addAll(
            row(
                listOf(pet(SpriteSheets.cat), pet(SpriteSheets.patinho), pet(SpriteSheets.sapo), pet(SpriteSheets.cobra), pet(SpriteSheets.peixinho)),
                y = 238,
            ),
        )
    }

    @Test
    fun lineup() = captureRoboImage("src/test/snapshots/pixel_proportions.png") {
        PixelScene(scale = 4, layers = layers, description = null, crop = ArtRect(0, 150, 144, 96))
    }
}
