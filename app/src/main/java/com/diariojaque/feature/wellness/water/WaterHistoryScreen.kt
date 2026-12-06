package com.diariojaque.feature.wellness.water

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.diariojaque.R
import com.diariojaque.core.data.WaterDay
import com.diariojaque.core.data.WaterRepository
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.appViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class WaterHistoryViewModel(repository: WaterRepository) : ViewModel() {
    val days: StateFlow<List<WaterDay>?> = repository.history().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

/** Histórico de água por dia, do mais recente ao mais antigo (FR-025). */
@Composable
fun WaterHistoryScreen(
    onBack: () -> Unit,
    onOpenDay: (WaterDay) -> Unit,
    viewModel: WaterHistoryViewModel = appViewModel { WaterHistoryViewModel(it.water) },
) {
    val days by viewModel.days.collectAsStateWithLifecycle()
    SketchScreen(title = "Histórico de água", onBack = onBack) {
        val list = days ?: return@SketchScreen
        if (list.isEmpty()) {
            item { NightEmptyState("Nenhum gole registrado ainda.", R.drawable.empty_water_history) }
        }
        items(list, key = { it.date.toString() }) { day ->
            PencilStrokeCard(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "Abrir este dia") { onOpenDay(day) },
            ) {
                Column {
                    SketchText(DateFormats.longPtBr(day.date), style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
                    SketchText("${day.totalMl} ml de ${day.goalMl} ml (${day.percent}%)")
                }
            }
        }
    }
}
