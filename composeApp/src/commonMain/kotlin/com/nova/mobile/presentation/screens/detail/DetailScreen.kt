package com.nova.mobile.presentation.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.nova.mobile.core.util.Formatters
import com.nova.mobile.core.util.displayYear
import com.nova.mobile.core.util.isHighQuality
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.components.LoadingState
import com.nova.mobile.presentation.viewmodel.DetailViewModel

@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onPlay: (type: ContentType, itemId: String, videoId: String, title: String, poster: String?, background: String?) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedVideoId by remember { mutableStateOf<String?>(null) }

    when (val s = state.state) {
        com.nova.mobile.core.util.UiState.Loading -> LoadingState(Modifier.padding(contentPadding))
        is com.nova.mobile.core.util.UiState.Error -> EmptyState(title = "Failed to load", description = s.message, actionLabel = "Go back", onAction = onBack)
        is com.nova.mobile.core.util.UiState.Success -> DetailContent(
            item = s.value,
            isFavorite = state.isFavorite,
            isInWatchlist = state.isInWatchlist,
            streams = state.streams,
            isLoadingStreams = state.isLoadingStreams,
            selectedVideoId = selectedVideoId,
            onSelectVideo = { vid ->
                selectedVideoId = vid
                viewModel.loadStreams(vid)
            },
            onBack = onBack,
            onPlay = { videoId ->
                onPlay(ContentType.MOVIE, s.value.id, videoId, s.value.name, s.value.posterUrl, s.value.backgroundUrl)
            },
            onToggleFavorite = viewModel::toggleFavorite,
            onToggleWatchlist = viewModel::toggleWatchlist,
            onDownload = { stream -> viewModel.downloadStream(stream, selectedVideoId) },
            contentPadding = contentPadding
        )
    }
}

@Composable
private fun DetailContent(
    item: MediaItem,
    isFavorite: Boolean,
    isInWatchlist: Boolean,
    streams: List<Stream>,
    isLoadingStreams: Boolean,
    selectedVideoId: String?,
    onSelectVideo: (String) -> Unit,
    onBack: () -> Unit,
    onPlay: (videoId: String) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: (Stream) -> Unit,
    contentPadding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                SubcomposeAsyncImage(
                    model = item.backgroundUrl ?: item.posterUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.4f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(item.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.displayYear()?.let {
                        Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    item.runtime?.let {
                        Text("• $it", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    item.imdbRating?.let {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC857), modifier = Modifier.padding(end = 4.dp))
                                Text(Formatters.rating(it), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (item.genres.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(item.genres) { g ->
                            AssistChip(onClick = {}, label = { Text(g) })
                        }
                    }
                }
                item.description?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onToggleWatchlist) {
                        Icon(
                            imageVector = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Watchlist",
                            tint = if (isInWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (streams.isNotEmpty()) {
                    Text("Available streams", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        if (isLoadingStreams) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        items(streams, key = { it.url }) { stream ->
            StreamRow(
                stream = stream,
                onPlay = { onPlay(selectedVideoId ?: item.id) },
                onDownload = { onDownload(stream) }
            )
        }

        if (streams.isEmpty() && !isLoadingStreams) {
            item {
                Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("No streams yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Streams are sourced from your installed addons. Try installing a torrent or debrid addon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamRow(
    stream: Stream,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stream.displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    stream.qualityLabel?.let { q ->
                        AssistChip(onClick = {}, label = { Text(q) })
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = stream.source.name,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (stream.isHighQuality()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "HD",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onDownload) {
                Icon(Icons.Filled.Download, contentDescription = "Download")
            }
        }
    }
}
