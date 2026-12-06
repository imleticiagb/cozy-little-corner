package com.diariojaque.feature.wellness.meals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.MealInput
import com.diariojaque.core.data.MealRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.FilterTag
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchDateField
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.SketchTimeField
import com.diariojaque.domain.meals.MealRules
import com.diariojaque.domain.meals.MealType
import com.diariojaque.feature.common.appViewModel
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class MealForm(
    val description: String = "",
    val type: MealType = MealType.BREAKFAST,
    val date: LocalDate,
    val time: LocalTime,
    val error: String? = null,
    val loaded: Boolean = true,
    val done: Boolean = false,
    val reward: String? = null,
)

class MealEditViewModel(private val repository: MealRepository, private val clock: TodayProvider, private val id: Long?) : ViewModel() {
    private val now = clock.now().atZone(clock.zone())
    private val _form = MutableStateFlow(
        MealForm(date = now.toLocalDate(), time = now.toLocalTime().withSecond(0).withNano(0), loaded = id == null),
    )
    val form: StateFlow<MealForm> = _form.asStateFlow()
    val isNew get() = id == null

    init {
        if (id != null) {
            viewModelScope.launch {
                val meal = repository.meal(id)
                _form.update {
                    if (meal == null) it.copy(done = true) else it.copy(description = meal.description, type = meal.type, date = meal.date, time = meal.time, loaded = true)
                }
            }
        }
    }

    fun setDescription(v: String) = _form.update { it.copy(description = v.take(MealRules.MAX_DESCRIPTION_LENGTH), error = null) }
    fun setType(v: MealType) = _form.update { it.copy(type = v) }
    fun setDate(v: LocalDate) = _form.update { it.copy(date = v) }
    fun setTime(v: LocalTime) = _form.update { it.copy(time = v) }

    fun save() {
        val f = _form.value
        viewModelScope.launch {
            val result = repository.save(MealInput(id, f.description, f.type, f.date, f.time))
            _form.update { form ->
                result.fold(
                    onSuccess = { form.copy(done = true, reward = rewardMessage(it, clock.zone())) },
                    onFailure = { form.copy(error = it.message) },
                )
            }
        }
    }
}

/** Registro de refeição: descrição, tipo (5 categorias), data e horário (FR-030, FR-031). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealEditScreen(
    id: Long?,
    onDone: (reward: String?) -> Unit,
    viewModel: MealEditViewModel = appViewModel(key = "meal-edit-$id") { MealEditViewModel(it.meals, it.time, id) },
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    LaunchedEffect(form.done) { if (form.done) onDone(form.reward) }
    SketchScreen(
        title = if (viewModel.isNew) "Nova refeição" else "Editar refeição",
        onBack = { onDone(null) },
        footer = { IrregularMossButton("Salvar", onClick = viewModel::save, enabled = form.loaded) },
    ) {
        if (!form.loaded) return@SketchScreen
        item { SectionTitle("Tipo") }
        item {
            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
                verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
            ) {
                MealType.entries.forEach { type ->
                    FilterTag(type.label, selected = form.type == type, onClick = { viewModel.setType(type) })
                }
            }
        }
        item {
            SketchTextField(
                value = form.description,
                onValueChange = viewModel::setDescription,
                label = "O que você comeu",
                error = form.error,
                singleLine = false,
                maxLength = MealRules.MAX_DESCRIPTION_LENGTH,
            )
        }
        item { SketchDateField(value = form.date, onValueChange = viewModel::setDate, label = "Dia") }
        item { SketchTimeField(value = form.time, onValueChange = viewModel::setTime, label = "Horário") }
    }
}
