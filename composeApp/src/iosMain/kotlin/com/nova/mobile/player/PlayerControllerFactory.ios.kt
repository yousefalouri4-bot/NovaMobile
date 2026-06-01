package com.nova.mobile.player

import com.nova.mobile.domain.model.Stream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

actual fun createPlayerController(): PlayerController = IosPlayerController()

private class IosPlayerController : PlayerController {
    private val _events = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 32)
    override val events: Flow<PlayerEvent> = _events

    override fun playStream(stream: Stream) {
        _events.tryEmit(PlayerEvent.StateChanged(PlayerState.Buffering))
        _events.tryEmit(PlayerEvent.Error("iOS player not implemented in this scaffold"))
    }
    override fun resume() {}
    override fun pause() {}
    override fun stop() {}
    override fun seekTo(positionMs: Long) {}
    override fun release() {}
    override fun setVolume(volume: Float) {}
    override fun setPlaybackSpeed(speed: Float) {}
}
