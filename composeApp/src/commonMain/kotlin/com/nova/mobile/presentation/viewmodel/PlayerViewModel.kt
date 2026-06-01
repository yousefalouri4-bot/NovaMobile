package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.WatchProgress
import com.nova.mobile.player.PlayerController
import com.nova.mobile.player.PlayerEvent
import com.nova.mobile.player.PlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val state: PlayerState = PlayerState.Idle,
    val title: String = "",
    val subtitle: String? = null,
    val poster: String? = null,
    val background: String? = null,
    val streams: List<Stream> = emptyList(),
    val currentStream: Stream? = null,
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    val isLoadingStreams: Boolean = false
)

class PlayerViewModel(
    private val container: AppContainer,
    private val itemId: String,
    private val videoId: String,
    private val itemName: String,
    private val itemPoster: String?,
    private val itemBackground: String?,
    private val controller: PlayerController
) : ViewModel() {

    private val _state = MutableStateFlow(PlayerUiState(title = itemName, poster = itemPoster, background = itemBackground))
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    init {
        observePlayer()
        loadStreams()
        loadResume()
    }

    private fun observePlayer() {
        viewModelScope.launch {
            controller.events.collect { event ->
                when (event) {
                    is PlayerEvent.StateChanged -> _state.update { it.copy(state = event.state) }
                    is PlayerEvent.PositionChanged -> {
                        _state.update { it.copy(progressMs = event.positionMs, durationMs = event.durationMs) }
                        if (event.durationMs > 0 && event.positionMs > 0) {
                            container.progressRepository.saveProgress(
                                WatchProgress(
                                    itemId = itemId,
                                    videoId = videoId,
                                    positionMs = event.positionMs,
                                    durationMs = event.durationMs,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    is PlayerEvent.Error -> _state.update { it.copy(state = PlayerState.Error(event.message)) }
                }
            }
        }
    }

    private fun loadStreams() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingStreams = true) }
            val result = container.getStreamsUseCase(
                type = com.nova.mobile.domain.model.ContentType.MOVIE,
                videoId = videoId
            )
            val streams = (result as? com.nova.mobile.domain.model.Result.Success)?.value.orEmpty()
            _state.update { it.copy(streams = streams, isLoadingStreams = false) }
            streams.firstOrNull()?.let { play(it) }
        }
    }

    private fun loadResume() {
        viewModelScope.launch {
            val progress = container.progressRepository.getProgress(itemId, videoId)
            if (progress != null && progress.positionMs > 5_000L && !progress.isFinished) {
                _state.update { it.copy(progressMs = progress.positionMs, durationMs = progress.durationMs) }
                controller.seekTo(progress.positionMs)
            }
        }
    }

    fun play(stream: Stream) {
        _state.update { it.copy(currentStream = stream) }
        controller.playStream(stream)
    }

    fun togglePlayPause() {
        if (_state.value.state == PlayerState.Playing) controller.pause() else controller.resume()
    }

    fun seekTo(positionMs: Long) = controller.seekTo(positionMs)
    fun stop() = controller.stop()

    override fun onCleared() {
        super.onCleared()
        controller.release()
    }
}
