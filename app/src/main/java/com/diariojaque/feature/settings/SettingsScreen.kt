package com.diariojaque.feature.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.ThemeMode
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.feature.common.appViewModel

private val themeLabels = listOf(
    ThemeMode.LIGHT to "Claro",
    ThemeMode.DARK to "Escuro",
    ThemeMode.SYSTEM to "Seguir o sistema",
)

/** Configurações: tema (FR-009), aviso sobre dados no aparelho (FR-000f) e créditos (FR-140). */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = appViewModel { SettingsViewModel(it.settings) },
    onOpenCredits: () -> Unit = {},
) {
    val settings by viewModel.state.collectAsStateWithLifecycle()
    SketchScreen(title = "Configurações", onBack = onBack) {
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
        item { SectionTitle("Seus dados") }
        item {
            PencilStrokeCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                    SketchText(
                        "Tudo o que você registra fica guardado só neste aparelho. Nada é enviado para a nuvem.",
                    )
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
}
