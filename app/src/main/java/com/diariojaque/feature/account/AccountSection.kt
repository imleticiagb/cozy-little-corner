package com.diariojaque.feature.account

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import com.diariojaque.core.cloud.AccountMessages
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SketchSheet
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.domain.social.FriendCode
import com.diariojaque.domain.social.Nickname

/** Texto de quem ainda não entrou (contracts/ui-and-navigation.md, Configurações). */
internal const val SIGNED_OUT_TEXT = "Entre para fazer amizade e, se quiser, guardar seus dados."

/**
 * Seção "Conta e amizades" de Configurações (spec 004 FR-301–FR-304). Sem conta, um botão; com
 * conta, apelido, código e os atalhos. A folha do apelido e a confirmação de sair ficam aqui.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSection(
    ui: AccountUi,
    pendingRequests: Int,
    onSignIn: (Activity) -> Unit,
    onEditNickname: () -> Unit,
    onOpenFriends: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val spacing = SketchTheme.spacing
    val secondary = SketchTheme.palette.textSecondary
    PencilStrokeCard(modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
            val profile = ui.profile
            when {
                !ui.available -> SketchText(AccountMessages.UNAVAILABLE, color = secondary)
                ui.session == null -> {
                    SketchText(SIGNED_OUT_TEXT)
                    IrregularMossButton(
                        if (ui.busy) "Entrando…" else "Entrar com Google",
                        onClick = { context.findActivity()?.let(onSignIn) },
                        enabled = !ui.busy,
                    )
                }
                profile == null -> SketchText("Abrindo sua conta…", color = secondary)
                else -> {
                    SketchText(profile.nickname, style = SketchTheme.typography.title25)
                    ui.session.email?.let { SketchText(it, style = SketchTheme.typography.label13, color = secondary) }
                    val code = FriendCode.display(profile.code)
                    SketchText(
                        "Seu código de amizade: $code",
                        modifier = Modifier.semantics { contentDescription = "Seu código de amizade: ${code.toList().joinToString(" ")}" },
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1)) {
                        QuietTextButton("Copiar código", onClick = { clipboard.setText(AnnotatedString(profile.code)) })
                        QuietTextButton("Compartilhar código", onClick = { context.shareCode(profile.nickname, code) })
                        QuietTextButton("Trocar apelido", onClick = onEditNickname)
                    }
                    IrregularMossButton(
                        if (pendingRequests > 0) "Amizades · $pendingRequests ${if (pendingRequests == 1) "pedido" else "pedidos"}" else "Amizades",
                        onClick = onOpenFriends,
                    )
                    QuietTextButton("Sair da conta", onClick = onSignOut)
                }
            }
            ui.message?.let { SketchText(it, color = secondary) }
        }
    }
}

/** Primeira entrada ou "Trocar apelido" (FR-304). */
@Composable
fun NicknameSheet(draft: String, error: String?, onChange: (String) -> Unit, onSave: () -> Unit, onDismiss: () -> Unit) {
    SketchSheet(onDismiss = onDismiss, title = "Como sua amiga vai te chamar?") {
        SketchText("É assim que você aparece para as suas amizades. Dá para trocar depois.", color = SketchTheme.palette.textSecondary)
        SketchTextField(draft, onChange, label = "Apelido", error = error, maxLength = Nickname.MAX)
        IrregularMossButton("Continuar", onClick = onSave, modifier = Modifier.fillMaxWidth())
    }
}

/** "Sair da conta" pede confirmação e explica o que fica (FR-301). */
@Composable
fun SignOutSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    SketchSheet(onDismiss = onDismiss, title = "Sair da conta?") {
        SketchText("Seus registros continuam neste aparelho. Para ver suas amizades de novo, é só entrar outra vez.")
        IrregularMossButton("Sair", onClick = onConfirm, modifier = Modifier.fillMaxWidth())
        QuietTextButton("Ficar", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
    }
}

private fun Context.shareCode(nickname: String, code: String) {
    val text = "Me adiciona no cozy little corner: meu código é $code ($nickname)."
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(intent, "Compartilhar código"))
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
