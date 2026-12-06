package com.diariojaque.feature.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.DiaryInput
import com.diariojaque.core.data.DiaryRepository
import com.diariojaque.core.data.ListItemInput
import com.diariojaque.core.datastore.SettingsRepository
import com.diariojaque.core.time.TodayProvider
import com.diariojaque.domain.diary.DiaryEntryType
import com.diariojaque.domain.diary.DiaryFilter
import com.diariojaque.feature.common.rewardMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class EditableItem(val key: Long, val id: Long?, val text: String, val done: Boolean)

data class DiaryForm(
    val type: DiaryEntryType,
    val title: String = "",
    val body: String = "",
    val notebook: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val items: List<EditableItem> = emptyList(),
    val error: String? = null,
    val loaded: Boolean = true,
    val done: Boolean = false,
    val reward: String? = null,
)

class DiaryEntryEditViewModel(
    private val repository: DiaryRepository,
    private val settings: SettingsRepository,
    private val clock: TodayProvider,
    private val id: Long?,
    type: DiaryEntryType,
) : ViewModel() {

    private var nextKey = 1L
    private val _form = MutableStateFlow(DiaryForm(type = type, loaded = id == null))
    val form: StateFlow<DiaryForm> = _form.asStateFlow()
    val isNew get() = id == null

    val notebooks: StateFlow<List<String>> = repository.notebooks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val exactAlarmHintShown: StateFlow<Boolean> = settings.settings.map { it.exactAlarmHintShown }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    init {
        if (id != null) viewModelScope.launch {
            val details = repository.details(id)
            _form.update {
                if (details == null) it.copy(done = true) else {
                    val e = details.entry
                    it.copy(
                        type = e.type, title = e.title, body = e.body.orEmpty(), notebook = e.notebook.orEmpty(),
                        date = e.date, time = e.time, loaded = true,
                        items = details.items.map { item -> EditableItem(nextKey++, item.id, item.text, item.done) },
                    )
                }
            }
        }
    }

    fun update(change: (DiaryForm) -> DiaryForm) = _form.update { change(it).copy(error = null) }

    fun setTitle(v: String) = update { it.copy(title = v.take(DiaryFilter.MAX_TITLE_LENGTH)) }
    fun setBody(v: String) = update { it.copy(body = v) }
    fun setNotebook(v: String) = update { it.copy(notebook = v) }
    fun setDate(v: LocalDate?) = update { it.copy(date = v, time = if (v == null) null else it.time) }
    fun setTime(v: LocalTime?) = update { it.copy(time = v, date = it.date ?: if (v != null) clock.todayDate() else null) }

    fun addItem() = update { it.copy(items = it.items + EditableItem(nextKey++, null, "", false)) }
    fun setItemText(key: Long, text: String) = update { f -> f.copy(items = f.items.map { if (it.key == key) it.copy(text = text.take(DiaryFilter.MAX_ITEM_LENGTH)) else it }) }
    fun toggleItem(key: Long) = update { f -> f.copy(items = f.items.map { if (it.key == key) it.copy(done = !it.done) else it }) }
    fun removeItem(key: Long) = update { f -> f.copy(items = f.items.filterNot { it.key == key }) }
    fun moveItem(key: Long, delta: Int) = update { f ->
        val list = f.items.toMutableList()
        val from = list.indexOfFirst { it.key == key }
        val to = (from + delta).coerceIn(0, list.lastIndex)
        if (from >= 0 && from != to) list.add(to, list.removeAt(from))
        f.copy(items = list)
    }

    fun markExactAlarmHintShown() {
        viewModelScope.launch { settings.markExactAlarmHintShown() }
    }

    fun save() {
        val f = _form.value
        val input = DiaryInput(
            id = id, type = f.type, title = f.title, body = f.body, notebook = f.notebook, date = f.date, time = f.time,
            items = f.items.map { ListItemInput(it.id, it.text, it.done) },
        )
        viewModelScope.launch {
            val result = repository.save(input)
            _form.update { form ->
                result.fold({ form.copy(done = true, reward = rewardMessage(it, clock.zone())) }, { form.copy(error = it.message) })
            }
        }
    }
}
