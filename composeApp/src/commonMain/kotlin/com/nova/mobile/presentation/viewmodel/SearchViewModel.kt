package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.core.util.UiState
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val type: ContentType? = null,
    val state: UiState<List<MediaItem>> = UiState.Success(emptyList())
)

class SearchViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    fun setQuery(query: String) {
        _state.update { it.copy(query = query) }
        if (query.length >= 2) search(query)
    }

    fun setType(type: ContentType?) {
        _state.update { it.copy(type = type) }
        if (_state.value.query.length >= 2) search(_state.value.query)
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(state = UiState.Loading) }
            val result = container.searchUseCase(query, _state.value.type)
            val uiState = when (result) {
                is com.nova.mobile.domain.model.Result.Success -> UiState.Success(result.value)
                is com.nova.mobile.domain.model.Result.Failure -> UiState.Error(result.error.message ?: "Search failed", result.error)
            }
            _state.update { it.copy(state = uiState) }
        }
    }
}
