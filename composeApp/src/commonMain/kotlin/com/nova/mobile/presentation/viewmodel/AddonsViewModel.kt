package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddonsUiState(
    val addons: List<Addon> = emptyList(),
    val isInstalling: Boolean = false,
    val errorMessage: String? = null
)

class AddonsViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _state = MutableStateFlow(AddonsUiState())
    val state: StateFlow<AddonsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.addonRepository.observeAddons().collect { addons ->
                _state.update { it.copy(addons = addons) }
            }
        }
    }

    fun install(manifestUrl: String) {
        if (manifestUrl.isBlank()) {
            _state.update { it.copy(errorMessage = "Enter a valid manifest URL") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isInstalling = true, errorMessage = null) }
            val result = container.installAddonUseCase(manifestUrl)
            _state.update {
                when (result) {
                    is Result.Success -> it.copy(isInstalling = false, errorMessage = null)
                    is Result.Failure -> it.copy(isInstalling = false, errorMessage = result.error.message ?: "Install failed")
                }
            }
        }
    }

    fun remove(id: String) = viewModelScope.launch { container.removeAddonUseCase(id) }
    fun toggle(addon: Addon) = viewModelScope.launch { container.addonRepository.setEnabled(addon.id, !addon.enabled) }
    fun clearError() = _state.update { it.copy(errorMessage = null) }
}
