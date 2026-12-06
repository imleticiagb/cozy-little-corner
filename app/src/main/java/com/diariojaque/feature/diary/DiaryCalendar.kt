package com.diariojaque.feature.diary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.core.theme.components.SketchCalendarSheet

/** Liga o calendário do design system aos dias com registros do diário (FR-057, FR-058). */
@Composable
fun DiaryCalendar(viewModel: DiaryViewModel) {
    val month by viewModel.calendarMonth.collectAsStateWithLifecycle()
    val marked by viewModel.markedDays.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val shown = month ?: return
    SketchCalendarSheet(
        month = shown,
        markedDays = marked,
        selectedDay = query.day,
        onMonthChange = viewModel::changeMonth,
        onDayClick = viewModel::pickDay,
        onDismiss = viewModel::closeCalendar,
        today = viewModel.today(),
    )
}
