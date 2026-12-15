package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.diariojaque.core.theme.SketchTheme

/**
 * Uma música do histórico local de músicas (spec 003 FR-230): capa (FR-235), música, artista ·
 * álbum e quando foi ouvida ("tocando agora" em texto). [onSaveAlbum] só existe quando a música
 * tem álbum (FR-233). Sem capa guardada, mostra a ilustração substituta.
 */
@Composable
fun ListenRow(
    track: String,
    artist: String,
    album: String?,
    whenText: String,
    modifier: Modifier = Modifier,
    art: Any? = null,
    onSaveAlbum: (() -> Unit)? = null,
) {
    val secondary = listOfNotNull(artist, album).joinToString(" · ")
    Row(
        modifier.fillMaxWidth().heightIn(min = SketchTheme.sizes.touchTarget),
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ListenArt(art)
        Column(
            Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = "$track, $secondary, $whenText" },
            verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half),
        ) {
            SketchText(track, maxLines = 2, style = SketchTheme.typography.body16.copy(fontWeight = FontWeight.Bold))
            SketchText(secondary, color = SketchTheme.palette.textSecondary, maxLines = 2)
            SketchText(whenText, style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
        }
        if (onSaveAlbum != null) QuietTextButton("Guardar álbum", onClick = onSaveAlbum)
    }
}

/**
 * Uma linha dos rankings do histórico (FR-234): posição, capa (só nas músicas), nome, artista e
 * uma barra proporcional ao mais ouvido com o número de scrobbles escrito por cima. O número
 * sempre aparece em texto; a barra é só reforço visual.
 */
@Composable
fun RankRow(
    rank: Int,
    title: String,
    subtitle: String?,
    countText: String,
    fraction: Float,
    modifier: Modifier = Modifier,
    showArt: Boolean = false,
    art: Any? = null,
) {
    val spoken = listOfNotNull("${rank}º", title, subtitle, countText).joinToString(", ")
    Row(
        modifier.fillMaxWidth().heightIn(min = SketchTheme.sizes.touchTarget).clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SketchText(
            rank.toString(),
            Modifier.widthIn(min = SketchTheme.spacing.x3),
            style = SketchTheme.typography.label13,
            color = SketchTheme.palette.textSecondary,
        )
        if (showArt) ListenArt(art)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
            SketchText(title, maxLines = 2, style = SketchTheme.typography.body16.copy(fontWeight = FontWeight.Bold))
            subtitle?.let { SketchText(it, color = SketchTheme.palette.textSecondary, maxLines = 1) }
            ScrobbleBar(countText, fraction)
        }
    }
}

@Composable
private fun ScrobbleBar(text: String, fraction: Float) {
    Box(Modifier.fillMaxWidth().heightIn(min = SketchTheme.sizes.rankBarHeight), contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(MIN_BAR, 1f))
                .heightIn(min = SketchTheme.sizes.rankBarHeight)
                .clip(SketchTheme.shapes.field12)
                .background(SketchTheme.palette.surfaceMuted),
        )
        SketchText(text, Modifier.padding(horizontal = SketchTheme.spacing.x1), style = SketchTheme.typography.label13)
    }
}

/** Miniatura quadrada da capa; decorativa (o nome do álbum já está no texto). */
@Composable
private fun ListenArt(art: Any?) {
    VignetteImage(art, contentDescription = null, modifier = Modifier.size(SketchTheme.sizes.listenArt).clip(SketchTheme.shapes.field12))
}

private const val MIN_BAR = 0.08f
