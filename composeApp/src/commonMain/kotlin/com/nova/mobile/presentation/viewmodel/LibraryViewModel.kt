package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val favorites: List<LibraryEntry> = emptyList(),
    val watchlist: List<LibraryEntry> = emptyList(),
    val selected: LibraryEntryType = LibraryEntryType.FAVORITE
)

class LibraryViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryUiState())
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                container.libraryRepository.observe(LibraryEntryType.FAVORITE),
                container.libraryRepository.observe(LibraryEntryType.WATCHLIST)
            ) { f, w -> f to w }.collect { (favorites, watchlist) ->
                _state.update { it.copy(favorites = favorites, watchlist = watchlist) }
            }
        }
    }

    fun setTab(type: LibraryEntryType) {
        _state.update { it.copy(selected = type) }
    }

    fun currentEntries(): List<LibraryEntry> = when (_state.value.selected) {
        LibraryEntryType.FAVORITE -> _state.value.favorites
        LibraryEntryType.WATCHLIST -> _state.value.watchlist
        LibraryEntryType.COLLECTION -> emptyList()
    }

    fun toggle(entry: LibraryEntry) {
        viewModelScope.launch {
            container.libraryRepository.remove(entry.itemId, entry.type)
        }
    }
}
