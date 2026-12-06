package com.diariojaque.feature.wellness.water

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.SectionTitle
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.SketchTextField
import com.diariojaque.core.theme.components.WatercolorFill
import com.diariojaque.domain.water.WaterRules
import com.diariojaque.feature.common.DayNavigator
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.appViewModel
import java.time.LocalDate

/** Água: meta, +200/+400/−200 ml, aquarela e acesso ao histórico (US3, FR-020–FR-024). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaterScreen(
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    initialDate: LocalDate? = null,
    viewModel: WaterViewModel = appViewModel(key = "water-$initialDate") { WaterViewModel(it.water, it.time, initialDate) },
) {
    val day by viewModel.day.collectAsStateWithLifecycle()
    val date by viewModel.date.collectAsStateWithLifecycle()
    val today by viewModel.today.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val goalError by viewModel.goalError.collectAsStateWithLifecycle()
    var goalText by remember(day.goalMl) { mutableStateOf(day.goalMl.toString()) }
    val summary = "${day.totalMl} ml de ${day.goalMl} ml (${day.percent}%)"

    SketchScreen(
        title = "Água",
        onBack = onBack,
        actions = { QuietTextButton("Histórico", onClick = onOpenHistory) },
    ) {
        item { DayNavigator(date = date, today = today, onChange = viewModel::selectDate, allowFuture = false) }
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                WatercolorFill(
                    fraction = day.fraction,
                    contentDescription = summary,
                    modifier = Modifier.size(SketchTheme.sizes.illustrationLarge),
                )
                SketchText(summary, style = SketchTheme.typography.title25)
                RewardNote(message, onShown = viewModel::messageShown)
            }
        }
        item {
            // Quebra de linha em vez de espremer os botões (fonte grande, telas estreitas).
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1),
            ) {
                IrregularMossButton("+${WaterRules.SMALL} ml", onClick = { viewModel.add(WaterRules.SMALL) })
                IrregularMossButton("+${WaterRules.LARGE} ml", onClick = { viewModel.add(WaterRules.LARGE) })
                IrregularMossButton("−${WaterRules.SMALL} ml", onClick = viewModel::remove, enabled = day.totalMl > 0)
            }
        }
        item { SectionTitle("Meta diária") }
        item {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x1)) {
                Box(Modifier.weight(1f)) {
                    SketchTextField(
                        value = goalText,
                        onValueChange = { goalText = it.filter(Char::isDigit) },
                        label = "Meta em ml",
                        error = goalError,
                        maxLength = 5,
                        keyboardType = KeyboardType.Number,
                    )
                }
                QuietTextButton("Salvar meta", onClick = { viewModel.setGoal(goalText) })
            }
        }
    }
}
