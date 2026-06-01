package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.core.util.UiState
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Stream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val state: UiState<MediaItem> = UiState.Loading,
    val streams: List<Stream> = emptyList(),
    val isLoadingStreams: Boolean = false,
    val isFavorite: Boolean = false,
    val isInWatchlist: Boolean = false
)

class DetailViewModel(
    private val container: AppContainer,
    private val type: ContentType,
    private val id: String
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(state = UiState.Loading) }
            val result = container.getItemDetailsUseCase(type, id)
            val ui = when (result) {
                is com.nova.mobile.domain.model.Result.Success -> UiState.Success(result.value.item)
                is com.nova.mobile.domain.model.Result.Failure -> UiState.Error(result.error.message ?: "Failed to load", result.error)
            }
            _state.update { it.copy(state = ui) }
            refreshLibraryFlags()
        }
    }

    fun loadStreams(videoId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingStreams = true) }
            val result = container.getStreamsUseCase(type, videoId)
            _state.update {
                when (result) {
                    is com.nova.mobile.domain.model.Result.Success -> it.copy(streams = result.value, isLoadingStreams = false)
                    is com.nova.mobile.domain.model.Result.Failure -> it.copy(isLoadingStreams = false)
                }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            container.toggleLibraryEntryUseCase(id, LibraryEntryType.FAVORITE)
            refreshLibraryFlags()
        }
    }

    fun toggleWatchlist() {
        viewModelScope.launch {
            container.toggleLibraryEntryUseCase(id, LibraryEntryType.WATCHLIST)
            refreshLibraryFlags()
        }
    }

    fun downloadStream(stream: Stream, videoId: String?) {
        val item = (_state.value.state as? UiState.Success)?.value ?: return
        viewModelScope.launch {
            container.downloadRepository.queueDownload(
                itemId = id,
                itemName = item.name,
                videoId = videoId,
                stream = stream,
                poster = item.posterUrl
            )
        }
    }

    private suspend fun refreshLibraryFlags() {
        val isFav = container.libraryRepository.isInLibrary(id, LibraryEntryType.FAVORITE)
        val isW = container.libraryRepository.isInLibrary(id, LibraryEntryType.WATCHLIST)
        _state.update { it.copy(isFavorite = isFav, isInWatchlist = isW) }
    }
}
