package com.diariojaque.feature.wellness.medication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.data.DoseItem
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SketchCheckbox
import com.diariojaque.core.theme.components.SketchIcon
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.DayNavigator
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.appViewModel
import java.time.LocalDate

/**
 * Medicamentos do dia (US2). O aviso de FR-016 fica fixo acima da lista, sempre visível e
 * legível pelo leitor de tela.
 */
@Composable
fun MedicationsScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    initialDate: LocalDate? = null,
    viewModel: MedicationsViewModel = appViewModel(key = "meds-$initialDate") {
        MedicationsViewModel(it.medications, it.time, initialDate)
    },
) {
    val doses by viewModel.doses.collectAsStateWithLifecycle()
    val date by viewModel.date.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    SketchScreen(
        title = stringResource(R.string.medication_title),
        onBack = onBack,
        pinned = { MedicationDisclaimer() },
        footer = { IrregularMossButton(stringResource(R.string.medication_add), onClick = onAdd, leadingIcon = R.drawable.ic_plus) },
    ) {
        item { DayNavigator(date = date, today = today, onChange = viewModel::selectDate) }
        item { RewardNote(message, onShown = viewModel::messageShown) }
        val list = doses ?: return@SketchScreen
        if (list.isEmpty()) {
            item { NightEmptyState(stringResource(R.string.medication_empty), R.drawable.empty_medications) }
        }
        items(list, key = { "${it.medicationId}-${it.time}" }) { dose ->
            DoseRow(dose = dose, onToggle = { viewModel.toggle(dose) }, onEdit = { onEdit(dose.medicationId) })
        }
    }
}

@Composable
fun MedicationDisclaimer(modifier: Modifier = Modifier) {
    PencilStrokeCard(modifier.fillMaxWidth(), color = SketchTheme.palette.surface) {
        Row(horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
            SketchIcon(R.drawable.ic_leaf, contentDescription = null)
            SketchText(stringResource(R.string.medication_disclaimer), color = SketchTheme.palette.textPrimary)
        }
    }
}

@Composable
private fun DoseRow(dose: DoseItem, onToggle: () -> Unit, onEdit: () -> Unit) {
    val state = when {
        dose.taken -> stringResource(R.string.medication_taken)
        dose.canMark -> stringResource(R.string.medication_pending)
        else -> stringResource(R.string.medication_planned)
    }
    PencilStrokeCard(Modifier.fillMaxWidth(), highlighted = !dose.taken && dose.canMark, seed = dose.medicationId.toInt()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SketchText(DateFormats.time(dose.time), style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
                if (dose.canMark) {
                    SketchCheckbox(
                        checked = dose.taken,
                        onCheckedChange = { onToggle() },
                        label = "${dose.name} — $state",
                        modifier = Modifier.semantics { stateDescription = state },
                    )
                } else {
                    SketchText("${dose.name} — $state")
                }
            }
            SketchIconButton(R.drawable.ic_edit, contentDescription = "Editar ${dose.name}", onClick = onEdit)
        }
    }
}
