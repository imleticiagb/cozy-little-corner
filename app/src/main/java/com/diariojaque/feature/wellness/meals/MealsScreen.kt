package com.diariojaque.feature.wellness.meals

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.database.entity.MealEntity
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchDateField
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.UndoBar
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.UNDO_VISIBLE_MS
import com.diariojaque.feature.common.appViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Histórico de refeições agrupado por dia, com filtro por dia (US6, FR-032). */
@Composable
fun MealsScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    initialDay: LocalDate? = null,
    viewModel: MealsViewModel = appViewModel(key = "meals-$initialDay") { MealsViewModel(it.meals, initialDay) },
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val day by viewModel.day.collectAsStateWithLifecycle()
    val undo by viewModel.undo.collectAsStateWithLifecycle()
    LaunchedEffect(undo) {
        if (undo != null) {
            delay(UNDO_VISIBLE_MS)
            viewModel.undoExpired()
        }
    }

    SketchScreen(
        title = "Refeições",
        onBack = onBack,
        footer = {
            if (undo != null) {
                UndoBar("Refeição excluída", onUndo = viewModel::undoDelete)
            } else {
                IrregularMossButton("Registrar refeição", onClick = onAdd, leadingIcon = R.drawable.ic_plus)
            }
        },
    ) {
        item {
            SketchDateField(value = day, onValueChange = viewModel::filterDay, label = "Filtrar por dia", placeholder = "Todos os dias")
        }
        if (day != null) item { QuietTextButton("Mostrar todos os dias", onClick = { viewModel.filterDay(null) }) }
        val list = groups ?: return@SketchScreen
        if (list.isEmpty()) {
            item { NightEmptyState("Nenhuma refeição anotada por aqui.", R.drawable.empty_meals) }
        }
        list.forEach { group ->
            item(key = "day-${group.date}") { SectionTitle(DateFormats.longPtBr(group.date)) }
            group.meals.forEach { meal ->
                item(key = "meal-${meal.id}") {
                    MealRow(meal, onEdit = { onEdit(meal.id) }, onDelete = { viewModel.delete(meal.id) })
                }
            }
        }
    }
}

@Composable
private fun MealRow(meal: MealEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    PencilStrokeCard(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Editar refeição", onClick = onEdit),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SketchText(
                    "${meal.type.label} · ${DateFormats.time(meal.time)}",
                    style = SketchTheme.typography.label13,
                    color = SketchTheme.palette.textSecondary,
                )
                SketchText(meal.description)
            }
            SketchIconButton(R.drawable.ic_delete, contentDescription = "Excluir ${meal.type.label}", onClick = onDelete)
        }
    }
}
