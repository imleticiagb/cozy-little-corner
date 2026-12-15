package com.diariojaque.core.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.diariojaque.core.theme.components.ConsentCard
import com.diariojaque.core.theme.components.ListenRow
import com.diariojaque.core.theme.components.OnlineSearchField
import com.diariojaque.core.theme.components.PaperSurface
import com.diariojaque.core.theme.components.SearchResultRow

/** Galeria dos componentes da spec 003 (T028), com textos de exemplo só para captura. */
@Composable
fun OnlineComponentGallery() {
    PaperSurface {
        Column(
            modifier = Modifier.fillMaxWidth().padding(SketchSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(SketchSpacing.x2),
        ) {
            OnlineSearchField(value = "mushishi", onValueChange = {}, label = "Buscar no TMDB", status = "Nada encontrado com esse nome.")
            SearchResultRow(coverModel = null, title = "Mushi-Shi", supporting = "2005", onClick = {})
            SearchResultRow(coverModel = null, title = "Um título bem longo que ocupa duas linhas na lista de resultados", supporting = null, onClick = {})
            ConsentCard(
                title = "Buscar no TMDB?",
                explanation = "O nome que você digitar será enviado ao TMDB para achar a obra. Nada mais sai do aparelho.",
                onAllow = {},
                onManualOnly = {},
            )
            ListenRow(track = "Ivy", artist = "Frank Ocean", album = "Blonde", whenText = "ouvindo agora", onSaveAlbum = {})
            ListenRow(track = "Faixa solta", artist = "Alguém", album = null, whenText = "há 2 horas")
            com.diariojaque.core.theme.components.RankRow(1, "Ivy", "Frank Ocean", "6 scrobbles", 1f, showArt = true)
            com.diariojaque.core.theme.components.RankRow(2, "Hidden Place", "Björk", "3", 0.5f, showArt = true)
            com.diariojaque.core.theme.components.RankRow(3, "Frank Ocean", null, "1", 1f / 6)
        }
    }
}
