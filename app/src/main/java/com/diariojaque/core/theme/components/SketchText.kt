package com.diariojaque.core.theme.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.diariojaque.core.theme.SketchTheme

/** Texto com tokens do tema. Telas nunca usam `BasicText` com estilo ou cor soltos. */
@Composable
fun SketchText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = SketchTheme.typography.body16,
    color: Color = SketchTheme.palette.textPrimary,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color),
        maxLines = maxLines,
        overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis,
    )
}
