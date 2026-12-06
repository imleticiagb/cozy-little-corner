package com.diariojaque.feature.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diariojaque.core.data.MediaItem
import com.diariojaque.core.data.MediaRepository
import com.diariojaque.core.data.UndoToken
import com.diariojaque.domain.media.MediaCategory
import com.diariojaque.domain.media.MediaQuery
import com.diariojaque.domain.media.WatchStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Busca a cada caractere e filtros combinados (FR-039 a FR-041). */
@OptIn(ExperimentalCoroutinesApi::class)
class MediaViewModel(private val repository: MediaRepository) : ViewModel() {

    private val _query = MutableStateFlow(MediaQuery())
    val query: StateFlow<MediaQuery> = _query.asStateFlow()

    val items: StateFlow<List<MediaItem>?> = _query
        .flatMapLatest { repository.items(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _undo = MutableStateFlow<UndoToken?>(null)
    val undo: StateFlow<UndoToken?> = _undo.asStateFlow()

    fun setText(text: String) = _query.update { it.copy(text = text) }

    fun toggleCategory(c: MediaCategory) = _query.update {
        it.copy(categories = if (c in it.categories) it.categories - c else it.categories + c)
    }

    fun toggleStatus(s: WatchStatus) = _query.update {
        it.copy(statuses = if (s in it.statuses) it.statuses - s else it.statuses + s)
    }

    fun toggleOnlyFavorites() = _query.update { it.copy(onlyFavorites = !it.onlyFavorites) }

    fun clearFilters() {
        _query.value = MediaQuery()
    }

    fun toggleFavorite(id: Long) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }

    fun setRating(id: Long, rating: Int?) {
        viewModelScope.launch { repository.setRating(id, rating) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { _undo.value = repository.delete(id) }
    }

    fun undoDelete() {
        val token = _undo.value ?: return
        viewModelScope.launch {
            repository.undo(token)
            _undo.value = null
        }
    }

    fun undoExpired() {
        _undo.value = null
    }
}
