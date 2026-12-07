package com.diariojaque.accessibility

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.testing.TestEnv
import com.diariojaque.testing.awaitCondition
import com.diariojaque.testing.typicalDayScreens
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Todas as telas com fonte 2,0× (T147): referência para conferir que nada é cortado. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class FontScaleScreenshotTest {

    @get:Rule
    val compose = createComposeRule()
    private val env = TestEnv()

    @After
    fun tearDown() = env.close()

    @Test
    fun allScreensAtDoubleFont() {
        val screens = env.typicalDayScreens()
        var current by mutableIntStateOf(0)
        compose.setContent {
            SketchbookTheme(reducedMotion = true) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                    key(current) { screens[current].content() }
                }
            }
        }
        screens.forEachIndexed { index, screen ->
            current = index
            compose.awaitCondition(10_000, screen.ready)
            val file = screen.name.lowercase().replace(" ", "_").replace("í", "i").replace("é", "e").replace("ç", "c").replace("õ", "o").replace("á", "a").replace("ã", "a")
            compose.onRoot().captureRoboImage("src/test/snapshots/font2x_$file.png")
        }
    }
}
