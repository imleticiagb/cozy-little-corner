package com.diariojaque.navigation

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.LocalPaperPalette
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.feature.settings.SettingsScreen
import com.diariojaque.feature.settings.SettingsViewModel
import com.diariojaque.testing.TestEnv
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import com.diariojaque.testing.awaitCondition
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** US1 cenários 3, 5–8: quatro áreas, voltar, tema (T091). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp")
class NavigationTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun bottomBarReachesTheFiveAreasAndBackReturnsHome() {
        compose.setContent { SketchbookTheme(reducedMotion = true) { AppNavHost() } }
        fun tab(label: String) = compose.onNode(hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        tab("Início").assertIsSelected()
        listOf("Séries", "Música", "Diário", "Casinha").forEach { area ->
            tab(area).performClick()
            compose.waitForIdle()
            tab(area).assertIsSelected()
        }
        Espresso.pressBack()
        compose.waitForIdle()
        tab("Início").assertIsSelected()
    }

    @Test
    fun choosingDarkPersistsAndAppliesImmediately() {
        val env = TestEnv()
        try {
            val viewModel = SettingsViewModel(env.settings)
            compose.setContent { SketchbookTheme(reducedMotion = true) { SettingsScreen(onBack = {}, viewModel = viewModel) } }
            compose.onNodeWithText("Escuro").assertIsDisplayed().performClick()
            compose.awaitCondition { viewModel.state.value.themeMode == ThemeMode.DARK }
            assertEquals(ThemeMode.DARK, runBlocking { env.settings.current().themeMode })
        } finally {
            env.close()
        }
    }

    @Test
    fun defaultIsLightEvenWhenSystemIsDark() {
        var light = false
        var followsSystem = false
        compose.setContent {
            val night = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
            }
            CompositionLocalProvider(LocalConfiguration provides night) {
                SketchbookTheme(ThemeMode.LIGHT, reducedMotion = true) { light = !LocalPaperPalette.current.isDark }
                SketchbookTheme(ThemeMode.SYSTEM, reducedMotion = true) { followsSystem = LocalPaperPalette.current.isDark }
            }
        }
        compose.waitForIdle()
        assertTrue(light)
        assertTrue(followsSystem)
    }
}
