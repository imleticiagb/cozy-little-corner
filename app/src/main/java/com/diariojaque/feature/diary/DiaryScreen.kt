package com.diariojaque.feature.diary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diariojaque.R
import com.diariojaque.core.data.DiaryEntrySummary
import com.diariojaque.core.theme.SketchTheme
import com.diariojaque.core.theme.components.SketchTabRow
import com.diariojaque.core.theme.components.IrregularMossButton
import com.diariojaque.core.theme.components.NightEmptyState
import com.diariojaque.core.theme.components.PencilStrokeCard
import com.diariojaque.core.theme.components.QuietTextButton
import com.diariojaque.core.theme.components.Reference
import com.diariojaque.core.theme.components.SketchCheckbox
import com.diariojaque.core.theme.components.SketchIconButton
import com.diariojaque.core.theme.components.SketchScreen
import com.diariojaque.core.theme.components.SketchText
import com.diariojaque.core.theme.components.UndoBar
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.QuickFilter
import com.diariojaque.domain.time.DateFormats
import com.diariojaque.feature.common.RewardNote
import com.diariojaque.feature.common.UNDO_VISIBLE_MS
import com.diariojaque.feature.common.appViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Diário: filtros rápidos, filtro por dia pelo calendário e lista de registros (US4). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(
    onCreate: (DiaryEntryType) -> Unit,
    onOpen: (Long, DiaryEntryType) -> Unit,
    initialDay: LocalDate? = null,
    initialFilter: QuickFilter = QuickFilter.ALL,
    viewModel: DiaryViewModel = appViewModel(key = "diary-$initialDay-$initialFilter") {
        DiaryViewModel(it.diary, it.time, initialDay, initialFilter)
    },
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val undo by viewModel.undo.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    LaunchedEffect(undo) {
        if (undo != null) {
            delay(UNDO_VISIBLE_MS)
            viewModel.undoExpired()
        }
    }
    val spacing = SketchTheme.spacing
    SketchScreen(
        title = "Diário",
        headerArt = Reference.Galhadas,
        actions = { SketchIconButton(R.drawable.ic_calendar, contentDescription = "Abrir calendário", onClick = viewModel::openCalendar) },
        footer = if (undo == null && query.quick !in CREATE_TABS) null else {
            {
            if (undo != null) {
                UndoBar("Registro excluído", onUndo = viewModel::undoDelete)
            } else {
                // "Todos" e "Concluídos" só mostram; cada aba de tipo tem o seu botão.
                when (query.quick) {
                    QuickFilter.NOTES -> IrregularMossButton("Adicionar nota", onClick = { onCreate(DiaryEntryType.NOTE) }, leadingIcon = R.drawable.ic_plus)
                    QuickFilter.REMINDERS -> IrregularMossButton("Adicionar lembrete", onClick = { onCreate(DiaryEntryType.REMINDER) }, leadingIcon = R.drawable.ic_plus)
                    QuickFilter.LISTS -> IrregularMossButton("Adicionar lista", onClick = { onCreate(DiaryEntryType.LIST) }, leadingIcon = R.drawable.ic_plus)
                    else -> Unit
                }
            }
            }
        },
    ) {
        item {
            SketchTabRow(
                tabs = QuickFilter.entries,
                selected = query.quick,
                labelOf = { it.label },
                onSelect = viewModel::setFilter,
            )
        }
        query.day?.let { day ->
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SketchText("Mostrando ${DateFormats.dayMonth(day)}", style = SketchTheme.typography.label13, modifier = Modifier.weight(1f))
                    QuietTextButton("Ver todos os dias", onClick = viewModel::clearDay)
                }
            }
        }
        item { RewardNote(message, onShown = viewModel::messageShown) }
        val list = entries ?: return@SketchScreen
        if (list.isEmpty()) item { NightEmptyState("As páginas ainda estão em branco.") }
        items(list, key = { it.entry.id }) { summary ->
            EntryCard(
                summary = summary,
                onOpen = { onOpen(summary.entry.id, summary.entry.type) },
                onToggleReminder = { viewModel.toggleReminder(summary) },
                onToggleItem = viewModel::toggleItem,
                onDelete = { viewModel.delete(summary.entry.id) },
            )
        }
    }
    DiaryCalendar(viewModel)
}


/** Abas que têm botão de adicionar; "Todos" e "Concluídos" são só para ver. */
private val CREATE_TABS = setOf(QuickFilter.NOTES, QuickFilter.REMINDERS, QuickFilter.LISTS)

@Composable
private fun EntryCard(
    summary: DiaryEntrySummary,
    onOpen: () -> Unit,
    onToggleReminder: () -> Unit,
    onToggleItem: (Long, Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val e = summary.entry
    val meta = buildList {
        add(e.type.label)
        add(DateFormats.dayMonth(e.effectiveDate))
        e.time?.let { add(DateFormats.time(it)) }
        e.notebook?.let { add(it) }
        if (e.type == DiaryEntryType.LIST) add("${summary.doneCount} de ${summary.itemCount} itens")
        if (summary.completed) add("concluído")
    }.joinToString(" · ")
    PencilStrokeCard(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Abrir ${e.title}", onClick = onOpen),
        seed = e.id.toInt(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SketchTheme.spacing.half)) {
                SketchText(meta, style = SketchTheme.typography.label13, color = SketchTheme.palette.textSecondary)
                if (e.type == DiaryEntryType.REMINDER) {
                    SketchCheckbox(checked = e.completed, onCheckedChange = { onToggleReminder() }, label = e.title)
                } else {
                    SketchText(e.title, style = SketchTheme.typography.title25)
                }
                e.body?.let { SketchText(it, maxLines = 3) }
                // Lista como to-do: cada item marca e desmarca direto daqui.
                summary.items.forEach { item ->
                    SketchCheckbox(
                        checked = item.done,
                        onCheckedChange = { onToggleItem(item.id, it) },
                        label = item.text,
                        modifier = Modifier.fillMaxWidth(),
                        seed = item.id.toInt(),
                        strikeWhenChecked = true,
                    )
                }
            }
            SketchIconButton(R.drawable.ic_delete, contentDescription = "Excluir ${e.title}", onClick = onDelete)
        }
    }
}
