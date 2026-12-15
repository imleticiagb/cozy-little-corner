package com.diariojaque.feature.friends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.diariojaque.core.cloud.Person
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SketchText

/**
 * Cartão de uma amiga no Início (spec 004 FR-317). Nesta fase mostra só o apelido; o bichinho e o
 * "ouvindo …" entram quando ela liberar (US3).
 */
@Composable
fun FriendCard(person: Person, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    PencilStrokeCard(
        modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Abrir a tela de ${person.nickname}", onClick = onOpen)
            .semantics(mergeDescendants = true) {},
        seed = person.uid.hashCode(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
            SketchText(person.nickname, style = SketchTheme.typography.title25)
            SketchText("Amizade", style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
        }
    }
}

/** Aviso de pedidos novos no Início (FR-312): texto, sem selo colorido (Princípio XV). */
@Composable
fun PendingRequestsNote(count: Int, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    PencilStrokeCard(
        modifier.fillMaxWidth().clickable(onClickLabel = "Ver pedidos", onClick = onOpen).semantics(mergeDescendants = true) {},
        highlighted = true,
    ) {
        SketchText(if (count == 1) "1 pedido de amizade" else "$count pedidos de amizade")
    }
}
