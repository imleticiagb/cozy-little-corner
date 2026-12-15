package com.diariojaque.feature.settings

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.testing.waitForText
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** US5 (T057): os 4 packs, a nota de IA e a de origem desconhecida; nenhum link é aberto. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h2400dp")
class CreditsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun listsEveryCreditWithoutOpeningAnything() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { CreditsScreen(onBack = {}) } }
        listOf(
            "Elthen's Pixel Art Shop", "ToffeeCraft", "shubibubi", "Kelano Studio",
            "elthen.itch.io/2d-pixel-art-cat-sprites", "kelano-studio.itch.io/cozy-houseplants",
            "origem desconhecida",
        ).forEach { text ->
            compose.onNode(hasScrollAction()).performScrollToNode(hasText(text))
            compose.waitForText(text)
        }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Quartos de dia e de noite"))
        compose.onNode(hasText("Quartos de dia e de noite")).assertExists()
        // Tocar num endereço não abre nada.
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("shubibubi.itch.io/cozy-interior"))
        compose.onNodeWithText("shubibubi.itch.io/cozy-interior").performClick()
        assertNull(shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity)
        // Spec 003 T060: atribuição do TMDB e do Last.fm.
        listOf(TMDB_NOTICE, MUSIC_NOTICE).forEach { text ->
            compose.onNode(hasScrollAction()).performScrollToNode(hasText(text))
            compose.waitForText(text)
        }
    }
}
