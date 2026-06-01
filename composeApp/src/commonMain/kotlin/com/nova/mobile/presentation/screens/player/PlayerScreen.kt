package com.nova.mobile.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.core.util.Formatters
import com.nova.mobile.presentation.viewmodel.PlayerViewModel

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    var scrubbing by remember { mutableFloatStateOf(-1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(contentPadding)
    ) {
        VideoSurface(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        if (uiState.state == com.nova.mobile.player.PlayerState.Buffering || uiState.state == com.nova.mobile.player.PlayerState.Idle) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        IconButton(
            onClick = { viewModel.togglePlayPause() },
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = if (uiState.state == com.nova.mobile.player.PlayerState.Playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = "Play/Pause",
                tint = Color.White,
                modifier = Modifier.fillMaxSize().padding(48.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            androidx.compose.foundation.layout.Column {
                Text(
                    text = uiState.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (uiState.streams.isNotEmpty()) {
                    Text(
                        text = "Stream: ${uiState.currentStream?.displayTitle ?: uiState.streams.first().displayTitle}",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Formatters.duration(if (scrubbing >= 0) scrubbing.toLong() else uiState.progressMs),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = if (scrubbing >= 0) scrubbing
                                else uiState.progressMs.toFloat().coerceAtLeast(0f),
                        onValueChange = { scrubbing = it },
                        onValueChangeFinished = {
                            if (scrubbing >= 0) viewModel.seekTo(scrubbing.toLong())
                            scrubbing = -1f
                        },
                        valueRange = 0f..(uiState.durationMs.toFloat().coerceAtLeast(1f)),
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                    )
                    Text(
                        text = Formatters.duration(uiState.durationMs),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoSurface(modifier: Modifier = Modifier) {
    // Real Media3 PlayerView is attached on Android side via AndroidView interop.
    // See AndroidPlayerSurface.kt for the interop bridge.
    Box(modifier = modifier.background(Color.Black))
}
