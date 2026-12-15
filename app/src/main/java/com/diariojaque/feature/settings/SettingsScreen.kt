package com.diariojaque.feature.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.datastore.AppSettings
import com.diariojaque.core.listening.ListeningAccess
import com.diariojaque.core.online.OnlineService
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchCheckbox
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.feature.account.AccountSection
import com.diariojaque.feature.account.AccountViewModel
import com.diariojaque.feature.account.NicknameSheet
import com.diariojaque.feature.account.SignOutSheet
import com.diariojaque.feature.common.appViewModel

private val themeLabels = listOf(
    ThemeMode.LIGHT to "Claro",
    ThemeMode.DARK to "Escuro",
    ThemeMode.SYSTEM to "Seguir o sistema",
)

/**
 * Configurações: tema (FR-009), serviços online (spec 003 FR-201), histórico local de
 * músicas (spec 003 US3), aviso sobre os dados
 * (FR-000f, spec 003 FR-202) e créditos (FR-140).
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = appViewModel {
        SettingsViewModel(it.settings, it.online::hasKey, it.listening) { ListeningAccess.isGranted(it.context) }
    },
    onOpenCredits: () -> Unit = {},
    accountViewModel: AccountViewModel = appViewModel { AccountViewModel(it.account, it.cloud, it.settings) },
    onOpenFriends: () -> Unit = {},
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()
    val account by accountViewModel.ui.collectAsStateWithLifecycle()
    val pendingRequests by accountViewModel.pendingRequests.collectAsStateWithLifecycle()
    val listening by viewModel.listeningUi.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        viewModel.refreshAccess()
        onPauseOrDispose {}
    }
    SketchScreen(title = "Configurações", onBack = onBack) {
        // Conta e amizades (spec 004): título e conteúdo num item só, como "Serviços online".
        item(key = "account") {
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                SectionTitle("Conta e amizades")
                AccountSection(
                    ui = account,
                    pendingRequests = pendingRequests,
                    onSignIn = accountViewModel::signIn,
                    onEditNickname = accountViewModel::editNickname,
                    onOpenFriends = onOpenFriends,
                    onSignOut = accountViewModel::askSignOut,
                )
            }
        }
        item { SectionTitle("Tema") }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
            ) {
                themeLabels.forEach { (mode, label) ->
                    FilterTag(
                        text = label,
                        selected = settings.themeMode == mode,
                        onClick = { viewModel.setTheme(mode) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        // Título e conteúdo no mesmo item: a tela não passa de 7 itens antes da rolagem.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                SectionTitle("Serviços online")
                OnlineServicesSection(settings, viewModel)
            }
        }
        item {
            ListeningSection(
                settings = settings,
                ui = listening,
                viewModel = viewModel,
                onOpenAccess = { context.startActivity(ListeningAccess.settingsIntent(context)) },
            )
        }
        item { SectionTitle("Seus dados") }
        item {
            PencilStrokeCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                    SketchText(YOUR_DATA_TEXT)
                    SketchText(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            "Ao trocar de celular, use a transferência direta do Android (por cabo ou na configuração do aparelho novo) para levar seus registros. Sem ela, ou ao desinstalar o app, os dados se perdem."
                        } else {
                            "Nesta versão do Android não há como levar os dados para outro aparelho. Ao trocar de celular ou desinstalar o app, os registros se perdem."
                        },
                        color = SketchTheme.palette.textSecondary,
                    )
                }
            }
        }
        item { SectionTitle("Sobre") }
        item { QuietTextButton("Créditos das artes", onClick = onOpenCredits) }
    }
    account.nicknameDraft?.let { draft ->
        NicknameSheet(
            draft = draft,
            error = account.nicknameError,
            onChange = accountViewModel::changeDraft,
            onSave = accountViewModel::saveNickname,
            onDismiss = accountViewModel::dismissNickname,
        )
    }
    if (account.confirmSignOut) SignOutSheet(onConfirm = accountViewModel::signOut, onDismiss = accountViewModel::cancelSignOut)
}

/** Texto de "Seus dados" (spec 003 FR-202). */
internal const val YOUR_DATA_TEXT =
    "Tudo o que você registra fica guardado só neste aparelho, inclusive o histórico de músicas. Se você ligar os serviços online, sai apenas o texto que você digita na busca de séries e filmes (para o TMDB). Nenhum outro dado do app é enviado."

internal const val UNAVAILABLE_IN_BUILD = "Indisponível nesta versão do app."

private data class OnlineOption(val service: OnlineService, val label: String, val explanation: String)

private val onlineOptions = listOf(
    OnlineOption(OnlineService.TMDB, "Busca de séries e filmes (TMDB)", "Envia ao TMDB só o nome que você digita na busca."),
)

/** Uma caixa por serviço, com a frase do que é enviado (spec 003 FR-201; contracts/ui-and-navigation.md). */
@Composable
private fun OnlineServicesSection(settings: AppSettings, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2)) {
        onlineOptions.forEach { option ->
            val available = viewModel.hasKey(option.service)
            Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                SketchCheckbox(
                    checked = available && settings.isOnline(option.service),
                    onCheckedChange = { viewModel.setOnline(option.service, it) },
                    label = option.label,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = available,
                    stateLabels = "ligado" to "desligado",
                )
                SketchText(
                    if (available) option.explanation else UNAVAILABLE_IN_BUILD,
                    color = SketchTheme.palette.textSecondary,
                )
            }
        }
    }
}

/**
 * Histórico local de músicas: estado do acesso do Android, pausa e "Apagar histórico de
 * músicas" com confirmação (spec 003 US3; Princípios IV e V).
 */
@Composable
private fun ListeningSection(
    settings: AppSettings,
    ui: ListeningSettingsUi,
    viewModel: SettingsViewModel,
    onOpenAccess: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
        SectionTitle("Histórico de músicas")
        SketchText(
            if (ui.accessGranted) "O app tem o acesso a notificações e conta as músicas que tocam no celular. Elas ficam só aqui."
            else "Desligado. Para contar as músicas que tocam, dê ao app o \"Acesso a notificações\" do Android.",
            color = SketchTheme.palette.textSecondary,
        )
        SketchCheckbox(
            checked = ui.accessGranted && settings.listeningOn,
            onCheckedChange = viewModel::setListeningOn,
            label = "Contar as músicas que tocam",
            modifier = Modifier.fillMaxWidth(),
            enabled = ui.accessGranted,
            stateLabels = "ligado" to "desligado",
        )
        QuietTextButton(
            if (ui.accessGranted) "Tirar o acesso nas configurações do Android" else "Dar o acesso nas configurações do Android",
            onClick = onOpenAccess,
        )
        QuietTextButton("Apagar histórico de músicas", onClick = viewModel::askClear)
        ui.confirmClear?.let { total ->
            PencilStrokeCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                    SketchText(
                        if (total == 0) "O histórico já está vazio."
                        else "Apagar $total ${if (total == 1) "música" else "músicas"} do histórico? Isso não pode ser desfeito. Os álbuns guardados continuam.",
                    )
                    if (total > 0) IrregularMossButton("Apagar", onClick = viewModel::confirmClear, modifier = Modifier.fillMaxWidth())
                    QuietTextButton(if (total == 0) "Fechar" else "Cancelar", onClick = viewModel::cancelClear, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        ui.notice?.let { SketchText(it, color = SketchTheme.palette.textSecondary) }
    }
}
