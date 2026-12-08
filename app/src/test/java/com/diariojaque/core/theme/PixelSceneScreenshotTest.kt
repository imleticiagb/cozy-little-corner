package com.diariojaque.core.theme

import android.graphics.Bitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.components.PixelLayer
import com.diariojaque.core.theme.components.PixelScene
import com.diariojaque.core.theme.illustration.PixelArt
import com.diariojaque.domain.pixel.ArtPoint
import com.diariojaque.domain.pixel.PixelAtlas
import com.diariojaque.domain.pixel.SceneScale
import com.diariojaque.domain.pixel.SpriteSheets
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * SC-102: na mesma cena, quarto, bichinho e item usam o mesmo tamanho de pixel, sem borrão.
 * Com densidade 3 (xxhdpi), escala 2 → cada pixel da arte é um bloco de 6 × 6 de uma só cor.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w480dp-h891dp-xxhdpi")
class PixelSceneScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val layers = listOf(
        PixelLayer.Room(PixelArt.ROOM_DAY),
        PixelLayer.Item(PixelAtlas.item("room_xp_monstera"), ArtPoint(120, 170)),
        // Tamanho da folha (fator 1): a grade exata só vale sem a redução/ampliação dos bichinhos.
        PixelLayer.Pet(SpriteSheets.cat, 0, 0, ArtPoint(70, 210), displayScale = 1f),
    )

    private fun render(scale: Int): Bitmap {
        compose.setContent { PixelScene(scale = scale, layers = layers, description = "cena") }
        return compose.onRoot().captureToImage().asAndroidBitmap()
    }

    private fun assertHardBlocks(bitmap: Bitmap, unit: Int) {
        assertEquals(SceneScale.ROOM_WIDTH_PX * unit, bitmap.width)
        assertEquals(SceneScale.ROOM_HEIGHT_PX * unit, bitmap.height)
        // Amostra o quarto, a planta e o gatinho: cada bloco precisa ter uma cor só.
        val samples = (0 until SceneScale.ROOM_WIDTH_PX step 7).flatMap { x -> (0 until SceneScale.ROOM_HEIGHT_PX step 9).map { y -> x to y } } +
            (110..130).flatMap { x -> (140..170).map { y -> x to y } } +
            (58..82).flatMap { x -> (186..210).map { y -> x to y } }
        samples.forEach { (ax, ay) ->
            val first = bitmap.getPixel(ax * unit, ay * unit)
            for (dx in 0 until unit) for (dy in 0 until unit) {
                assertTrue("borrão no pixel da arte ($ax, $ay)", bitmap.getPixel(ax * unit + dx, ay * unit + dy) == first)
            }
        }
    }

    @Test
    fun scale2IsHardAndUniform() = assertHardBlocks(render(2), unit = 6)

    @Test
    fun scale3IsHardAndUniform() = assertHardBlocks(render(3), unit = 9)

    @Test
    fun snapshot() = captureRoboImage("src/test/snapshots/pixel_scene_2x.png") {
        PixelScene(scale = 2, layers = layers, description = "cena")
    }
}
