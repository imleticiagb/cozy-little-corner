package com.diariojaque.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.diariojaque.R

/** As três únicas famílias permitidas, empacotadas em res/font (research.md §R3). */
object SketchFonts {
    val Cormorant = FontFamily(
        Font(R.font.cormorant_garamond_medium, FontWeight.Medium, FontStyle.Normal),
        Font(R.font.cormorant_garamond_medium_italic, FontWeight.Medium, FontStyle.Italic),
    )
    val NunitoSans = FontFamily(
        Font(R.font.nunito_sans_regular, FontWeight.Normal),
        Font(R.font.nunito_sans_semibold, FontWeight.SemiBold),
    )
    val Caveat = FontFamily(Font(R.font.caveat_regular, FontWeight.Normal))
}

/** Escala modular 1,25: 13 / 16 / 20 / 25 / 31 / 39 sp. */
object TypeScale {
    val Step13 = 13.sp
    val Step16 = 16.sp
    val Step20 = 20.sp
    val Step25 = 25.sp
    val Step31 = 31.sp
    val Step39 = 39.sp
    val all = listOf(Step13, Step16, Step20, Step25, Step31, Step39)
}

@Immutable
data class SketchTypography(
    val display39: TextStyle,
    val display31: TextStyle,
    val title25: TextStyle,
    val body16: TextStyle,
    val label13: TextStyle,
    val note20: TextStyle,
)

private fun title(size: androidx.compose.ui.unit.TextUnit) = TextStyle(
    fontFamily = SketchFonts.Cormorant,
    fontWeight = FontWeight.Medium,
    fontSize = size,
    lineHeight = 1.15.em,
)

val DefaultSketchTypography = SketchTypography(
    display39 = title(TypeScale.Step39),
    display31 = title(TypeScale.Step31),
    title25 = title(TypeScale.Step25),
    body16 = TextStyle(
        fontFamily = SketchFonts.NunitoSans,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.Step16,
        lineHeight = 1.6.em,
    ),
    label13 = TextStyle(
        fontFamily = SketchFonts.NunitoSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.Step13,
        lineHeight = 1.4.em,
        letterSpacing = 0.02.em,
    ),
    note20 = TextStyle(
        fontFamily = SketchFonts.Caveat,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.Step20,
        lineHeight = 1.3.em,
    ),
)

val LocalSketchTypography = staticCompositionLocalOf { DefaultSketchTypography }
