package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.data.local.toCatalogs
import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.CatalogType
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.WatchProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val addons: List<Addon> = emptyList(),
    val shelves: List<Shelf> = emptyList(),
    val continueWatching: List<WatchProgress> = emptyList(),
    val featured: MediaItem? = null
)

data class Shelf(
    val catalog: Catalog,
    val items: List<MediaItem>
)

class HomeViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                container.addonRepository.observeAddons(),
                container.progressRepository.observeContinueWatching()
            ) { addons, progress -> addons to progress }
                .collect { (addons, progress) ->
                    _state.update { it.copy(addons = addons, continueWatching = progress) }
                    if (addons.isEmpty()) {
                        _state.update { it.copy(isLoading = false, shelves = emptyList(), featured = null) }
                    } else {
                        loadShelves()
                    }
                }
        }
    }

    private fun loadShelves() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val catalogs = _state.value.addons.toCatalogs()

            val shelves = catalogs.take(6).mapNotNull { catalog ->
                val type = when (catalog.type) {
                    CatalogType.MOVIES -> ContentType.MOVIE
                    CatalogType.SERIES -> ContentType.SERIES
                    CatalogType.CHANNELS -> ContentType.CHANNEL
                    CatalogType.TV -> ContentType.TV
                }
                val items = (container.loadCatalogItemsUseCase(catalog.id, type) as? com.nova.mobile.domain.model.Result.Success)?.value
                if (items.isNullOrEmpty()) null else Shelf(catalog, items)
            }
            val featured = shelves.firstOrNull()?.items?.firstOrNull()
            _state.update { it.copy(isLoading = false, shelves = shelves, featured = featured) }
        }
    }

    fun progressFor(item: MediaItem): WatchProgress? =
        _state.value.continueWatching.firstOrNull { it.itemId == item.id }
}
