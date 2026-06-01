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

data class CatalogUiState(
    val state: UiState<List<MediaItem>> = UiState.Loading
)

class CatalogViewModel(
    private val container: AppContainer,
    private val catalogId: String,
    private val type: ContentType
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    init { load() }

    fun load(extra: Map<String, String> = emptyMap()) {
        viewModelScope.launch {
            _state.update { it.copy(state = UiState.Loading) }
            val result = container.loadCatalogItemsUseCase(catalogId, type, extra)
            _state.update {
                it.copy(
                    state = when (result) {
                        is com.nova.mobile.domain.model.Result.Success -> UiState.Success(result.value)
                        is com.nova.mobile.domain.model.Result.Failure -> UiState.Error(result.error.message ?: "Failed to load", result.error)
                    }
                )
            }
        }
    }
}
