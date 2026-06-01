package com.nova.mobile.player

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.nova.mobile.domain.model.Stream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

@UnstableApi
class AndroidPlayerController(
    private val context: Context
) : PlayerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _events = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 32)
    override val events: Flow<PlayerEvent> = _events.asSharedFlow()

    private var pollJob: Job? = null

    val exo: ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(buildFactory())
        .build()
        .also { player ->
            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    val mapped = when (playbackState) {
                        Player.STATE_IDLE -> PlayerState.Idle
                        Player.STATE_BUFFERING -> PlayerState.Buffering
                        Player.STATE_READY -> PlayerState.Ready
                        Player.STATE_ENDED -> PlayerState.Ended
                        else -> PlayerState.Idle
                    }
                    _events.tryEmit(PlayerEvent.StateChanged(mapped))
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _events.tryEmit(PlayerEvent.StateChanged(if (isPlaying) PlayerState.Playing else PlayerState.Paused))
                }

                override fun onPlayerError(error: PlaybackException) {
                    _events.tryEmit(PlayerEvent.Error(error.message ?: "Playback error"))
                }
            })
        }

    private fun buildFactory(): DefaultMediaSourceFactory {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(true)

        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        return DefaultMediaSourceFactory(context)
            .setDataSourceFactory(dataSourceFactory)
    }

    override fun playStream(stream: Stream) {
        val uri = android.net.Uri.parse(stream.url)
        val mediaItem = ExoMediaItem.Builder().setUri(uri).build()
        exo.setMediaItem(mediaItem)
        exo.prepare()
        exo.playWhenReady = true
        startPolling()
    }

    override fun resume() {
        exo.playWhenReady = true
    }

    override fun pause() {
        exo.playWhenReady = false
    }

    override fun stop() {
        pollJob?.cancel()
        exo.stop()
    }

    override fun seekTo(positionMs: Long) {
        exo.seekTo(positionMs)
    }

    override fun release() {
        pollJob?.cancel()
        scope.cancel()
        exo.release()
    }

    override fun setVolume(volume: Float) {
        exo.volume = volume.coerceIn(0f, 1f)
    }

    override fun setPlaybackSpeed(speed: Float) {
        exo.playbackParameters = PlaybackParameters(speed)
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (true) {
                val pos = exo.currentPosition
                val dur = exo.duration.takeIf { it != C.TIME_UNSET } ?: 0L
                _events.tryEmit(PlayerEvent.PositionChanged(pos, dur))
                delay(500)
            }
        }
    }
}
