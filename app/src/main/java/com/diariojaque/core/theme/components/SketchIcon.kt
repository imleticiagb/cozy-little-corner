package com.diariojaque.core.theme.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.diariojaque.core.theme.SketchTheme

/** Ícone de traço 1,5 dp (res/drawable/ic_*.xml) tingido com um papel de cor do tema. */
@Composable
fun SketchIcon(
    icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = SketchTheme.palette.iconPrimary,
    size: Dp = SketchTheme.sizes.icon,
) {
    Image(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}

/** Ilustração em grafite sem tingimento (cores próprias do desenho). */
@Composable
fun SketchIllustration(
    drawable: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    Image(
        painter = painterResource(drawable),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = tint?.let { ColorFilter.tint(it) },
    )
}
