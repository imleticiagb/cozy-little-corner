package com.diariojaque.core.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import com.diariojaque.R
import com.diariojaque.core.theme.SketchSpacing
import com.diariojaque.core.theme.SketchTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale.forLanguageTag("pt-BR")
private val dateFormat = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ptBr)
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", ptBr)

/**
 * Rótulo acima do campo (sobre o fundo da tela), nunca dentro dele. [content] recebe o
 * modificador da caixa do campo, aplicado ao próprio elemento interativo para que o alvo de
 * toque tenha ≥ 48 dp.
 */
@Composable
private fun FieldFrame(
    label: String,
    error: String?,
    modifier: Modifier,
    content: @Composable (fieldModifier: Modifier) -> Unit,
) {
    val palette = SketchTheme.palette
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
        SketchText(label, style = SketchTheme.typography.label13, color = palette.textSecondary)
        val lineColor = if (error != null) palette.accentStroke else palette.boundaryIndicator
        val lineWidth = SketchTheme.sizes.pencilStroke
        content(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = SketchTheme.sizes.touchTarget)
                .clip(SketchTheme.shapes.field12)
                .background(palette.surfaceMuted)
                .drawBehind {
                    val y = size.height - lineWidth.toPx() / 2
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = lineWidth.toPx())
                },
        )
        if (error != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                SketchIcon(R.drawable.ic_alert, contentDescription = null, tint = palette.accentStroke)
                SketchText(error, style = SketchTheme.typography.label13, color = palette.accentText)
            }
        }
    }
}

private fun Modifier.fieldPadding(): Modifier = padding(
    horizontal = SketchSpacing.x2,
    vertical = SketchSpacing.x1 + SketchSpacing.half,
)

/** Valor clicável de campos com seletor (hora, data). */
@Composable
private fun PickerValue(shown: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = shown }
            .fieldPadding(),
        contentAlignment = Alignment.CenterStart,
    ) { SketchText(shown) }
}

/** Campo de texto: raio 12 dp, fundo paper-3, linha inferior com contraste ≥ 3:1. */
@Composable
fun SketchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val palette = SketchTheme.palette
    FieldFrame(label, error, modifier) { fieldModifier ->
        BasicTextField(
            value = value,
            onValueChange = { new -> onValueChange(if (maxLength != null) new.take(maxLength) else new) },
            modifier = fieldModifier
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            textStyle = SketchTheme.typography.body16.copy(color = palette.textPrimary),
            cursorBrush = SolidColor(palette.textPrimary),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            decorationBox = { inner ->
                Box(Modifier.fieldPadding(), contentAlignment = Alignment.CenterStart) { inner() }
            },
        )
    }
}

/** Campo de hora com seletor próprio (sem Material); anuncia o valor ao TalkBack. */
@Composable
fun SketchTimeField(
    value: LocalTime?,
    onValueChange: (LocalTime) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "Escolher hora",
    error: String? = null,
) {
    var open by remember { mutableStateOf(false) }
    val shown = value?.format(timeFormat) ?: placeholder
    FieldFrame(label, error, modifier) { fieldModifier ->
        PickerValue(shown, onClick = { open = true }, modifier = fieldModifier)
    }
    if (open) {
        TimePickerSheet(initial = value ?: LocalTime.of(8, 0), onDismiss = { open = false }) {
            onValueChange(it)
            open = false
        }
    }
}

/** Campo de data que abre o [SketchCalendarSheet]. */
@Composable
fun SketchDateField(
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "Escolher data",
    error: String? = null,
) {
    var open by remember { mutableStateOf(false) }
    var month by remember { mutableStateOf(YearMonth.from(value ?: LocalDate.now())) }
    val shown = value?.format(dateFormat) ?: placeholder
    FieldFrame(label, error, modifier) { fieldModifier ->
        PickerValue(shown, onClick = { open = true }, modifier = fieldModifier)
    }
    if (open) {
        SketchCalendarSheet(
            month = month,
            markedDays = emptySet(),
            selectedDay = value,
            onMonthChange = { month = it },
            onDayClick = {
                onValueChange(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

@Composable
private fun TimePickerSheet(initial: LocalTime, onDismiss: () -> Unit, onConfirm: (LocalTime) -> Unit) {
    var hour by remember { mutableIntStateOf(initial.hour) }
    var minute by remember { mutableIntStateOf(initial.minute - initial.minute % 5) }
    SketchSheet(onDismiss = onDismiss, title = "Hora") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Stepper(value = hour, label = "hora", range = 0..23, step = 1) { hour = it }
            SketchText(":", style = SketchTheme.typography.display31, modifier = Modifier.padding(horizontal = SketchTheme.spacing.x2))
            Stepper(value = minute, label = "minuto", range = 0..55, step = 5) { minute = it }
        }
        IrregularMossButton(
            text = "Confirmar",
            onClick = { onConfirm(LocalTime.of(hour, minute)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SketchTheme.spacing.x3),
        )
    }
}

@Composable
private fun Stepper(value: Int, label: String, range: IntRange, step: Int, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SketchIconButton(R.drawable.ic_plus, contentDescription = "Aumentar $label", onClick = {
            onChange(if (value + step > range.last) range.first else value + step)
        })
        SketchText(
            "%02d".format(value),
            style = SketchTheme.typography.display31,
            modifier = Modifier.semantics { contentDescription = "$value $label" },
        )
        SketchIconButton(R.drawable.ic_minus, contentDescription = "Diminuir $label", onClick = {
            onChange(if (value - step < range.first) range.last - (range.last % step) else value - step)
        })
    }
}
