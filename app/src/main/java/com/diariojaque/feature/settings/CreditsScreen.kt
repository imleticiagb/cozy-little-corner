package com.diariojaque.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.credits.ArtCredit
import com.diariojaque.domain.credits.ArtCredits
import com.diariojaque.domain.credits.ArtOrigin

/**
 * Créditos das artes (FR-140): autor, obra e endereço de cada pack, como texto que dá para
 * selecionar e copiar; nada é aberto nem carregado da internet.
 */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    val packs = ArtCredits.all.filter { it.origin == ArtOrigin.PACK }
    val others = ArtCredits.all.filter { it.origin != ArtOrigin.PACK }
    SketchScreen(title = "Créditos das artes", onBack = onBack) {
        item { SectionTitle("Pixel art") }
        items(packs, key = { it.work }) { CreditCard(it) }
        item { SectionTitle("Outras artes") }
        items(others, key = { it.work }) { CreditCard(it) }
        item { SectionTitle("Dados e capas") }
        item {
            PencilStrokeCard(Modifier.fillMaxWidth(), seed = 31) {
                SelectionContainer {
                    Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                        SketchText(TMDB_NOTICE)
                        SketchText(MUSIC_NOTICE)
                    }
                }
            }
        }
    }
}

/** Atribuições pedidas pelos termos dos serviços (spec 003, research.md R10); só texto. */
internal const val TMDB_NOTICE = "Este app usa a API do TMDB, mas não é endossado nem certificado pelo TMDB."
internal const val MUSIC_NOTICE = "Dados de álbuns do MusicBrainz (MetaBrainz Foundation); capas do Cover Art Archive."

@Composable
private fun CreditCard(credit: ArtCredit) {
    PencilStrokeCard(Modifier.fillMaxWidth(), seed = credit.work.hashCode()) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                SketchText(credit.work, style = SketchTheme.typography.title25)
                SketchText(credit.author)
                credit.address?.let { SketchText(it, style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary) }
            }
        }
    }
}
