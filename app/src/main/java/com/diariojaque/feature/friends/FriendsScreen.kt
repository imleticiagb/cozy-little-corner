package com.diariojaque.feature.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.cloud.Person
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchDropdown
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchSheet
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.feature.common.appViewModel

/** Ação do menu de uma amiga. */
private enum class FriendAction(val label: String) { UNFRIEND("Desfazer amizade"), BLOCK("Bloquear") }

/**
 * Amizades (spec 004 US2; contracts/ui-and-navigation.md): enviar pedido, pedidos recebidos e
 * enviados, amizades com o menu de desfazer e bloquear, e as bloqueadas, recolhidas.
 */
@Composable
fun FriendsScreen(
    onBack: () -> Unit,
    onOpenFriend: (String) -> Unit = {},
    viewModel: FriendsViewModel = appViewModel { FriendsViewModel(it.account, it.cloud, it.settings) },
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val relations by viewModel.relations.collectAsStateWithLifecycle()
    val spacing = SketchTheme.spacing
    val secondary = SketchTheme.palette.textSecondary
    var showBlocked by rememberSaveable { mutableStateOf(false) }
    SketchScreen(title = "Amizades", onBack = onBack) {
        item(key = "add") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                SketchTextField(ui.query, viewModel::setQuery, label = "Código ou e-mail da amiga")
                IrregularMossButton("Enviar pedido", onClick = viewModel::send, enabled = !ui.busy && ui.query.isNotBlank())
                ui.message?.let { SketchText(it, color = secondary, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            }
        }
        if (relations.received.isNotEmpty()) {
            item(key = "received") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                    SectionTitle("Pedidos para você")
                    relations.received.forEach { p ->
                        PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = true, seed = p.uid.hashCode()) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                                SketchText("${p.nickname.ifBlank { "Alguém" }} quer ser sua amiga")
                                Row(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalAlignment = Alignment.CenterVertically) {
                                    IrregularMossButton("Aceitar", onClick = { viewModel.accept(p) })
                                    QuietTextButton("Recusar", onClick = { viewModel.drop(p) })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (relations.sent.isNotEmpty()) {
            item(key = "sent") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                    SectionTitle("Pedidos enviados")
                    relations.sent.forEach { p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SketchText("${p.nickname.ifBlank { "Pedido" }} · aguardando", color = secondary, modifier = Modifier.weight(1f))
                            QuietTextButton("Desistir", onClick = { viewModel.drop(p) })
                        }
                    }
                }
            }
        }
        item(key = "friends") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                SectionTitle("Suas amizades")
                if (relations.friends.isEmpty()) {
                    NightEmptyState("Mande o seu código para uma amiga, ou digite o dela aqui em cima.")
                }
                relations.friends.forEach { p -> FriendRow(p, onOpen = { onOpenFriend(p.uid) }, viewModel = viewModel) }
            }
        }
        if (relations.blocked.isNotEmpty()) {
            item(key = "blocked") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                    QuietTextButton(
                        if (showBlocked) "Esconder bloqueadas" else "Bloqueadas (${relations.blocked.size})",
                        onClick = { showBlocked = !showBlocked },
                    )
                    if (showBlocked) {
                        relations.blocked.forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SketchText(p.nickname.ifBlank { "Pessoa bloqueada" }, modifier = Modifier.weight(1f))
                                QuietTextButton("Desbloquear", onClick = { viewModel.unblock(p) })
                            }
                        }
                    }
                }
            }
        }
    }
    ui.confirm?.let { c ->
        val (title, text, button) = when (c) {
            is FriendConfirm.Unfriend -> Triple(
                "Desfazer a amizade com ${c.person.nickname}?",
                "Vocês param de ver o que a outra compartilha. Dá para mandar outro pedido depois.",
                "Desfazer amizade",
            )
            is FriendConfirm.Block -> Triple(
                "Bloquear ${c.person.nickname}?",
                "A amizade e os pedidos somem, e ela não consegue mais te achar. Ela não recebe aviso.",
                "Bloquear",
            )
        }
        SketchSheet(onDismiss = viewModel::cancelConfirm, title = title) {
            SketchText(text)
            IrregularMossButton(button, onClick = viewModel::confirm, modifier = Modifier.fillMaxWidth())
            QuietTextButton("Cancelar", onClick = viewModel::cancelConfirm, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FriendRow(person: Person, onOpen: () -> Unit, viewModel: FriendsViewModel) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
        QuietTextButton(person.nickname, onClick = onOpen, modifier = Modifier.weight(1f))
        SketchDropdown(
            text = "Opções",
            label = "Opções de ${person.nickname}",
            options = FriendAction.entries,
            labelOf = { it.label },
            onSelect = { action ->
                when (action) {
                    FriendAction.UNFRIEND -> viewModel.askUnfriend(person)
                    FriendAction.BLOCK -> viewModel.askBlock(person)
                }
            },
        )
    }
}
