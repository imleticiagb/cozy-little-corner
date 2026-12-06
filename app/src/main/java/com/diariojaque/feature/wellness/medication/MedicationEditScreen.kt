package com.diariojaque.feature.wellness.medication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchDateField
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchSheet
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.SketchTimeField
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.appViewModel
import java.time.DayOfWeek
import java.time.format.TextStyle

/** Cadastro e edição de medicamento: nome, horários, dias e vigência (FR-010, FR-010a). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedicationEditScreen(
    id: Long?,
    onDone: () -> Unit,
    viewModel: MedicationEditViewModel = appViewModel(key = "med-edit-$id") { MedicationEditViewModel(it.medications, it.time, id) },
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(form.done) { if (form.done) onDone() }

    SketchScreen(
        title = stringResource(if (viewModel.isNew) R.string.medication_new_title else R.string.medication_edit_title),
        onBack = onDone,
        footer = {
            IrregularMossButton(stringResource(R.string.medication_save), onClick = viewModel::save, enabled = form.loaded)
        },
    ) {
        if (!form.loaded) return@SketchScreen
        item {
            SketchTextField(
                value = form.name,
                onValueChange = viewModel::setName,
                label = stringResource(R.string.medication_name),
                error = form.error,
            )
        }
        item { SectionTitle(stringResource(R.string.medication_times)) }
        form.times.forEach { t ->
            item(key = "time-$t") {
                Row(verticalAlignment = Alignment.Bottom) {
                    SketchTimeField(
                        value = t,
                        onValueChange = { viewModel.replaceTime(t, it) },
                        label = "Horário",
                        modifier = Modifier.weight(1f),
                    )
                    SketchIconButton(R.drawable.ic_delete, contentDescription = "Remover ${DateFormats.time(t)}", onClick = { viewModel.removeTime(t) })
                }
            }
        }
        item {
            SketchTimeField(
                value = null,
                onValueChange = viewModel::addTime,
                label = stringResource(R.string.medication_add_time),
                placeholder = "Escolher hora",
            )
        }
        item { SectionTitle(stringResource(R.string.medication_frequency)) }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
                verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
            ) {
                FilterTag(stringResource(R.string.medication_every_day), selected = form.everyDay, onClick = { viewModel.setEveryDay(!form.everyDay) })
                DayOfWeek.entries.forEach { day ->
                    FilterTag(
                        text = day.getDisplayName(TextStyle.SHORT, DateFormats.PT_BR).trimEnd('.'),
                        selected = !form.everyDay && day in form.days,
                        onClick = { viewModel.toggleDay(day) },
                    )
                }
            }
        }
        item {
            SketchDateField(value = form.startDate, onValueChange = viewModel::setStart, label = stringResource(R.string.medication_start))
        }
        item {
            SketchDateField(
                value = form.endDate,
                onValueChange = { viewModel.setEnd(it) },
                label = stringResource(R.string.medication_end),
                placeholder = "Sem data de término",
            )
        }
        if (form.endDate != null) {
            item { QuietTextButton(stringResource(R.string.medication_clear_end), onClick = { viewModel.setEnd(null) }) }
        }
        if (!viewModel.isNew) {
            item { QuietTextButton(stringResource(R.string.medication_delete), onClick = { confirmDelete = true }, leadingIcon = R.drawable.ic_delete) }
        }
    }

    if (confirmDelete) {
        SketchSheet(onDismiss = { confirmDelete = false }, title = stringResource(R.string.medication_delete)) {
            SketchText(stringResource(R.string.medication_delete_confirm))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1, Alignment.End)) {
                QuietTextButton("Cancelar", onClick = { confirmDelete = false })
                IrregularMossButton("Excluir", onClick = {
                    confirmDelete = false
                    viewModel.delete()
                })
            }
        }
    }
}
