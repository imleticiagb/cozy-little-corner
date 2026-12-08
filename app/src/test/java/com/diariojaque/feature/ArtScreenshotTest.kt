package com.diariojaque.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.data.PetState
import com.diariojaque.core.data.PlacedRoomItem
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.TamagotchiDevice
import com.diariojaque.domain.gamification.PetCatalog
import com.diariojaque.domain.gamification.PetVitals
import com.diariojaque.domain.gamification.RoomCatalog
import com.diariojaque.domain.pixel.RoomArea
import com.diariojaque.feature.house.HouseScene
import com.diariojaque.feature.loading.LoadingScreen
import com.diariojaque.feature.settings.CreditsScreen
import com.diariojaque.feature.welcome.WelcomeScreen
import com.diariojaque.feature.house.PetThumbnail
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.ui.unit.dp

/** Revisão visual da pixel art (spec 002): referência permanente, verificada no `check`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ArtScreenshotTest {
    private fun pet(id: Int) = PetState(PetCatalog.pet(id), PetCatalog.pet(id).defaultName, true, true, PetVitals.Initial)

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun pets() = captureRoboImage("src/test/snapshots/art_pets.png") {
        SketchbookTheme(reducedMotion = true) {
            PaperSurface {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PetCatalog.pets.forEach { def ->
                        Column { PetThumbnail(pet(def.id)); SketchText(def.defaultName) }
                    }
                }
            }
        }
    }

    /** Os 24 itens do quarto colocados, para conferir recortes e áreas. */
    @Test
    fun house() = captureRoboImage("src/test/snapshots/art_house.png") {
        val items = RoomCatalog.items.mapIndexed { i, def ->
            val wall = def.area == RoomArea.WALL
            val col = i % 6
            PlacedRoomItem(def.id, (14f + col * 22f) / 144f, if (wall) (40f + (i % 2) * 60f) / 256f else (150f + (i / 6) * 26f) / 256f)
        }
        SketchbookTheme(reducedMotion = true) {
            PaperSurface {
                TamagotchiDevice { HouseScene(pet(1), items, scale = 2) }
            }
        }
    }

    /** Tela de carregamento com um dos desenhos da autora. */
    @Test
    fun loading() = captureRoboImage("src/test/snapshots/art_loading.png") {
        SketchbookTheme(reducedMotion = true) { LoadingScreen(Reference.Galhadas, onFinished = {}) }
    }

    @Test
    fun loadingDark() = captureRoboImage("src/test/snapshots/art_loading_dark.png") {
        SketchbookTheme(themeMode = ThemeMode.DARK, reducedMotion = true) { LoadingScreen(Reference.Lua, onFinished = {}) }
    }

    /** Boas-vindas do primeiro uso (FR-131). */
    @Test
    fun welcome() = captureRoboImage("src/test/snapshots/art_welcome.png") {
        SketchbookTheme(reducedMotion = true) { WelcomeScreen(onStart = {}) }
    }

    /** Créditos das artes (FR-140). */
    @Test
    fun credits() = captureRoboImage("src/test/snapshots/art_credits.png") {
        SketchbookTheme(reducedMotion = true) { CreditsScreen(onBack = {}) }
    }
}
