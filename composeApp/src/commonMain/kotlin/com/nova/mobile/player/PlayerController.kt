package com.nova.mobile.player

import com.nova.mobile.domain.model.Stream
import kotlinx.coroutines.flow.Flow

sealed class PlayerState {
    data object Idle : PlayerState()
    data object Buffering : PlayerState()
    data object Ready : PlayerState()
    data object Playing : PlayerState()
    data object Paused : PlayerState()
    data object Ended : PlayerState()
    data class Error(val message: String) : PlayerState()
}

sealed class PlayerEvent {
    data class StateChanged(val state: PlayerState) : PlayerEvent()
    data class PositionChanged(val positionMs: Long, val durationMs: Long) : PlayerEvent()
    data class Error(val message: String) : PlayerEvent()
}

interface PlayerController {
    val events: Flow<PlayerEvent>

    fun playStream(stream: Stream)
    fun resume()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    fun release()
    fun setVolume(volume: Float)
    fun setPlaybackSpeed(speed: Float)
}
