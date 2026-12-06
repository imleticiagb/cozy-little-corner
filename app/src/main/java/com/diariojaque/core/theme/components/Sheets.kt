package com.diariojaque.core.theme.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.diariojaque.R
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.paperGrainTexture
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val ptBr = Locale.forLanguageTag("pt-BR")

/**
 * Folha modal ancorada embaixo, sem Material: fundo de papel com grão, entrada com fade e
 * subida de 8 dp (instantânea com redução de movimento). Toque fora ou "voltar" fecha.
 */
@Composable
fun SketchSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = SketchTheme.palette
    val motion = SketchTheme.motion
    val rise = with(LocalDensity.current) { SketchTheme.sizes.riseOffset.roundToPx() }
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Fechar",
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visibleState = visible,
                enter = fadeIn(motion.screenEnter()) +
                    if (motion.useEnterRise) slideInVertically(motion.screenEnter()) { rise } else fadeIn(motion.screenEnter()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SketchTheme.shapes.sheetTop)
                        .background(palette.background)
                        .paperGrainTexture(palette.grainAlpha)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .verticalScroll(rememberScrollState())
                        .padding(SketchTheme.spacing.x3),
                    verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.x2),
                ) {
                    if (title != null) {
                        SketchText(
                            title,
                            style = SketchTheme.typography.title25,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                    content()
                }
            }
        }
    }
}

/**
 * Calendário mensal do design system. Só desenha: recebe os dias marcados e avisa o toque.
 * Dias com registros ganham um ponto suave em blush e a descrição "tem registros" (nada só
 * por cor). Semana começando no domingo, como nos calendários brasileiros.
 */
@Composable
fun SketchCalendarSheet(
    month: YearMonth,
    markedDays: Set<LocalDate>,
    selectedDay: LocalDate?,
    onMonthChange: (YearMonth) -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    today: LocalDate = LocalDate.now(),
) {
    val palette = SketchTheme.palette
    val monthTitle = month.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", ptBr))
    SketchSheet(onDismiss = onDismiss) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SketchIconButton(R.drawable.ic_back, contentDescription = "Mês anterior", onClick = { onMonthChange(month.minusMonths(1)) })
            SketchText(
                monthTitle,
                style = SketchTheme.typography.title25,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            SketchIconButton(R.drawable.ic_forward, contentDescription = "Próximo mês", onClick = { onMonthChange(month.plusMonths(1)) })
        }
        val weekStart = DayOfWeek.SUNDAY
        Row(Modifier.fillMaxWidth()) {
            for (i in 0 until 7) {
                val day = weekStart.plus(i.toLong())
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    SketchText(
                        day.getDisplayName(TextStyle.NARROW, ptBr).uppercase(ptBr),
                        style = SketchTheme.typography.label13,
                        color = palette.textSecondary,
                        modifier = Modifier.semantics { contentDescription = day.getDisplayName(TextStyle.FULL, ptBr) },
                    )
                }
            }
        }
        val first = month.atDay(1)
        val offset = (first.dayOfWeek.value % 7)
        val cells = offset + month.lengthOfMonth()
        val rows = (cells + 6) / 7
        for (row in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val index = row * 7 + col - offset
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (index in 0 until month.lengthOfMonth()) {
                            val date = month.atDay(index + 1)
                            CalendarDay(
                                date = date,
                                marked = date in markedDays,
                                selected = date == selectedDay,
                                isToday = date == today,
                                onClick = { onDayClick(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(date: LocalDate, marked: Boolean, selected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val palette = SketchTheme.palette
    val description = buildString {
        append(date.format(DateTimeFormatter.ofPattern("d 'de' MMMM", ptBr)))
        if (isToday) append(", hoje")
        if (marked) append(", tem registros")
    }
    Box(
        modifier = Modifier
            .size(SketchTheme.sizes.touchTarget)
            .clip(SketchTheme.shapes.field12)
            .background(if (selected) palette.selected else palette.background.copy(alpha = 0f))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = description
                this.selected = selected
            }
            .then(if (isToday) Modifier.pencilOutline(seed = date.dayOfMonth) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SketchText(
                date.dayOfMonth.toString(),
                color = if (selected) palette.onSelected else palette.textPrimary,
            )
            Box(
                Modifier
                    .size(SketchTheme.sizes.dot)
                    .clip(CircleShape)
                    .background(
                        when {
                            !marked -> palette.selected.copy(alpha = 0f)
                            // No dia selecionado (fundo blush) o ponto passa a charcoal para continuar visível.
                            selected -> palette.onSelected
                            else -> palette.selected
                        },
                    ),
            )
        }
    }
}
