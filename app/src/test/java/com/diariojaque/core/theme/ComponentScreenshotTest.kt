package com.diariojaque.core.theme

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp-xxhdpi")
class ComponentScreenshotTest {

    @Test
    fun galleryLight() = captureRoboImage("src/test/snapshots/components_light.png") {
        SketchbookTheme(ThemeMode.LIGHT, reducedMotion = true) { ComponentGallery() }
    }

    @Test
    fun galleryDark() = captureRoboImage("src/test/snapshots/components_dark.png") {
        SketchbookTheme(ThemeMode.DARK, reducedMotion = true) { ComponentGallery() }
    }

    @Test
    fun galleryLargeFont() = captureRoboImage("src/test/snapshots/components_font2x.png") {
        SketchbookTheme(ThemeMode.LIGHT, reducedMotion = true) {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                ComponentGallery()
            }
        }
    }

    @Test
    fun onlineLight() = captureRoboImage("src/test/snapshots/components_online_light.png") {
        SketchbookTheme(ThemeMode.LIGHT, reducedMotion = true) { OnlineComponentGallery() }
    }

    @Test
    fun onlineDark() = captureRoboImage("src/test/snapshots/components_online_dark.png") {
        SketchbookTheme(ThemeMode.DARK, reducedMotion = true) { OnlineComponentGallery() }
    }
}
