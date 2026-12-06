package com.diariojaque.core.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember

enum class ThemeMode { LIGHT, DARK, SYSTEM }

/** Acesso aos tokens dentro de composables: `SketchTheme.palette.textPrimary`. */
object SketchTheme {
    val palette: PaperPalette
        @Composable @ReadOnlyComposable get() = LocalPaperPalette.current
    val typography: SketchTypography
        @Composable @ReadOnlyComposable get() = LocalSketchTypography.current
    val motion: SketchMotion
        @Composable @ReadOnlyComposable get() = LocalSketchMotion.current
    val shapes get() = SketchShapes
    val spacing get() = SketchSpacing
    val sizes get() = SketchSizes
}

@Composable
fun SketchbookTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    reducedMotion: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (dark) DarkPaperPalette else LightPaperPalette
    val motion = remember(reducedMotion) { SketchMotion(reducedMotion) }
    val indication = remember(palette.glow, motion) { MoonlightHaloIndication(palette.glow, motion) }
    val selection = remember(palette) {
        TextSelectionColors(handleColor = palette.boundaryIndicator, backgroundColor = palette.selected.copy(alpha = 0.6f))
    }
    CompositionLocalProvider(
        LocalPaperPalette provides palette,
        LocalSketchTypography provides DefaultSketchTypography,
        LocalSketchMotion provides motion,
        LocalReducedMotion provides reducedMotion,
        LocalIndication provides indication,
        LocalTextSelectionColors provides selection,
        content = content,
    )
}
