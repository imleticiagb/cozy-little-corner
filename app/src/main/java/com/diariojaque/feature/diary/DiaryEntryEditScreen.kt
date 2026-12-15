package com.diariojaque.feature.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchCheckbox
import com.diariojaque.core.theme.components.SketchDateField
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.SketchTimeField
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.feature.common.appContainer
import com.diariojaque.feature.common.appViewModel

/** Nota, lembrete ou lista, com caderno e data opcionais (FR-050 a FR-053, FR-051a–c). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryEntryEditScreen(
    id: Long?,
    type: DiaryEntryType,
    onDone: () -> Unit,
    viewModel: DiaryEntryEditViewModel = appViewModel(key = "diary-edit-$id-$type") {
        DiaryEntryEditViewModel(it.diary, it.settings, it.time, id, type)
    },
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle()
    val hintShown by viewModel.exactAlarmHintShown.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()
    val canExact = appContainer().reminders.canScheduleExact()
    LaunchedEffect(form.done) { if (form.done) onDone() }
    val spacing = SketchTheme.spacing
    val title = when (form.type) {
        DiaryEntryType.NOTE -> if (viewModel.isNew) "Nova nota" else "Nota"
        DiaryEntryType.REMINDER -> if (viewModel.isNew) "Novo lembrete" else "Lembrete"
        DiaryEntryType.LIST -> if (viewModel.isNew) "Nova lista" else "Lista"
    }
    val save = {
        if (form.type == DiaryEntryType.REMINDER && form.time != null) permission.ensureThen(viewModel::save) else viewModel.save()
    }

    SketchScreen(
        mood = com.diariojaque.core.theme.ScreenMood.GRAPHITE,
        title = title,
        onBack = onDone,
        footer = { IrregularMossButton("Salvar", onClick = save, enabled = form.loaded) },
    ) {
        if (!form.loaded) return@SketchScreen
        item {
            SketchTextField(
                form.title, viewModel::setTitle,
                label = if (form.type == DiaryEntryType.LIST) "Nome da lista" else "Título",
                error = form.error,
            )
        }
        if (form.type != DiaryEntryType.LIST) {
            item { SketchTextField(form.body, viewModel::setBody, label = "Texto", singleLine = false) }
        } else {
            item { SectionTitle("Itens") }
            form.items.forEachIndexed { index, it ->
                item(key = "item-${it.key}") {
                    PencilStrokeCard(seed = it.key.toInt()) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.half)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Box(Modifier.weight(1f)) {
                                    SketchTextField(it.text, { t -> viewModel.setItemText(it.key, t) }, label = "Item ${index + 1}")
                                }
                                SketchIconButton(R.drawable.ic_delete, "Remover item ${index + 1}", onClick = { viewModel.removeItem(it.key) })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SketchCheckbox(it.done, { _ -> viewModel.toggleItem(it.key) }, label = "Concluído", modifier = Modifier.weight(1f))
                                QuietTextButton("Subir", onClick = { viewModel.moveItem(it.key, -1) }, enabled = index > 0)
                                QuietTextButton("Descer", onClick = { viewModel.moveItem(it.key, 1) }, enabled = index < form.items.lastIndex)
                            }
                        }
                    }
                }
            }
            item { QuietTextButton("Adicionar item", onClick = viewModel::addItem, leadingIcon = R.drawable.ic_plus) }
        }
        item { SectionTitle("Caderno e data (opcional)") }
        item { SketchTextField(form.notebook, viewModel::setNotebook, label = "Caderno") }
        if (notebooks.isNotEmpty()) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.x1), verticalArrangement = Arrangement.spacedBy(spacing.x1)) {
                    notebooks.forEach { n -> FilterTag(n, selected = form.notebook == n, onClick = { viewModel.setNotebook(n) }) }
                }
            }
        }
        item { SketchDateField(form.date, { viewModel.setDate(it) }, label = "Data", placeholder = "Sem data") }
        if (form.date != null) item { QuietTextButton("Remover data", onClick = { viewModel.setDate(null) }) }
        if (form.type == DiaryEntryType.REMINDER) {
            item { SketchTimeField(form.time, { viewModel.setTime(it) }, label = "Hora do aviso", placeholder = "Sem aviso") }
            if (form.time != null) {
                item { QuietTextButton("Remover hora", onClick = { viewModel.setTime(null) }) }
                if (!permission.granted) {
                    item {
                        Column {
                            SketchText("Sem permissão de notificação, este lembrete fica salvo, mas não vai avisar.", color = SketchTheme.palette.textSecondary)
                            QuietTextButton("Abrir configurações de notificação", onClick = permission::openAppSettings)
                        }
                    }
                } else if (!canExact && !hintShown) {
                    item {
                        Column {
                            SketchText(
                                "O aviso pode chegar até 10 minutos depois do horário. Se preferir pontualidade, permita alarmes exatos.",
                                color = SketchTheme.palette.textSecondary,
                            )
                            Row {
                                QuietTextButton("Permitir alarmes exatos", onClick = {
                                    viewModel.markExactAlarmHintShown()
                                    permission.openExactAlarmSettings()
                                })
                                QuietTextButton("Agora não", onClick = viewModel::markExactAlarmHintShown)
                            }
                        }
                    }
                }
            }
        }
    }
}
