package com.nova.mobile.presentation.screens.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.core.util.Formatters
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.DownloadState
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.viewmodel.DownloadsViewModel

@Composable
fun DownloadsScreen(
    viewModel: DownloadsViewModel,
    onItemClick: (Download) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Text(
            text = "Downloads",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (state.active.isEmpty() && state.completed.isEmpty()) {
            EmptyState(
                title = "No downloads yet",
                description = "Download titles from a detail page to watch offline."
            )
            return
        }

        if (state.active.isNotEmpty()) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.active, key = { it.id }) { download ->
                    DownloadRow(
                        download = download,
                        onClick = { onItemClick(download) },
                        onPause = { viewModel.pause(download) },
                        onResume = { viewModel.resume(download) },
                        onCancel = { viewModel.cancel(download) }
                    )
                }
            }
        }

        if (state.completed.isNotEmpty()) {
            Text(
                text = "Completed",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.completed, key = { it.id }) { download ->
                    DownloadRow(
                        download = download,
                        onClick = { onItemClick(download) },
                        onPause = null,
                        onResume = null,
                        onCancel = null,
                        onDelete = { viewModel.delete(download) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadRow(
    download: Download,
    onClick: () -> Unit,
    onPause: (() -> Unit)?,
    onResume: (() -> Unit)?,
    onCancel: (() -> Unit)?,
    onDelete: (() -> Unit)? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (download.state == DownloadState.COMPLETED) Icons.Filled.DownloadDone else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Box(modifier = Modifier.padding(start = 12.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.padding(end = 96.dp)) {
                        Text(
                            text = download.itemName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = "${download.state.name} • ${Formatters.bytes(download.bytesDownloaded)} / ${Formatters.bytes(download.totalBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        when (download.state) {
                            DownloadState.DOWNLOADING -> onPause?.let {
                                IconButton(onClick = it, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Filled.Pause, contentDescription = "Pause")
                                }
                            }
                            DownloadState.PAUSED, DownloadState.QUEUED, DownloadState.FAILED -> onResume?.let {
                                IconButton(onClick = it, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Resume")
                                }
                            }
                            else -> {}
                        }
                        (onCancel ?: onDelete)?.let { action ->
                            IconButton(onClick = action, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (download.state == DownloadState.COMPLETED) Icons.Filled.Delete else Icons.Filled.Cancel,
                                    contentDescription = if (download.state == DownloadState.COMPLETED) "Delete" else "Cancel"
                                )
                            }
                        }
                    }
                }
            }
            if (download.state != DownloadState.COMPLETED) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(6.dp).clip(RoundedCornerShape(3.dp))) {
                    LinearProgressIndicator(
                        progress = { download.progress },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
