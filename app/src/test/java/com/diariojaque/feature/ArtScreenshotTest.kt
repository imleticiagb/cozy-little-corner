package com.diariojaque.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.PetState
import com.diariojaque.core.data.PlacedDecor
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.gamification.Slot
import com.diariojaque.domain.gamification.UnlockCatalog
import com.diariojaque.feature.house.HouseScene
import com.diariojaque.feature.house.PetIllustration
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Revisão visual da arte (research.md §R14): referência permanente, verificada no `check`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ArtScreenshotTest {
    private fun pet(id: Int, equipped: Map<Slot, String> = emptyMap()) =
        PetState(UnlockCatalog.pet(id), UnlockCatalog.pet(id).defaultName, true, true, PetVitals.Initial, equipped)

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun pets() = captureRoboImage("src/test/snapshots/art_pets.png") {
        SketchbookTheme(reducedMotion = true) {
            PaperSurface {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..10).forEach { id ->
                        Column { PetIllustration(pet(id), Modifier.size(120.dp)); SketchText(UnlockCatalog.pet(id).defaultName) }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun dressed() = captureRoboImage("src/test/snapshots/art_dressed.png") {
        SketchbookTheme(reducedMotion = true) {
            PaperSurface {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val outfits = listOf(
                        mapOf(Slot.HEAD to "wardrobe_flower_crown", Slot.NECK to "wardrobe_knit_scarf"),
                        mapOf(Slot.HEAD to "wardrobe_wool_hat", Slot.BODY to "wardrobe_moss_sweater"),
                        mapOf(Slot.HEAD to "wardrobe_moon_crown", Slot.NECK to "wardrobe_silver_bell", Slot.BODY to "wardrobe_mist_cape"),
                    )
                    listOf(1, 2, 4, 5, 8, 10).forEachIndexed { i, id -> PetIllustration(pet(id, outfits[i % 3]), Modifier.size(130.dp)) }
                }
            }
        }
    }

    @Test
    fun house() = captureRoboImage("src/test/snapshots/art_house.png") {
        SketchbookTheme(reducedMotion = true) {
            PaperSurface {
                HouseScene(
                    pet(1, mapOf(Slot.HEAD to "wardrobe_flower_crown")),
                    UnlockCatalog.decor.mapIndexed { i, d -> PlacedDecor(d.id, 0.1f + (i % 4) * 0.27f, if (i < 4) 0.86f else if (i < 8) 0.3f else 0.55f) },
                    Modifier.size(400.dp),
                )
            }
        }
    }
}
