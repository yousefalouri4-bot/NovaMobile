package com.nova.mobile.presentation.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.core.util.Formatters
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.viewmodel.LibraryViewModel
import kotlinx.datetime.Clock

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onEntryClick: (LibraryEntry) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Text(
            text = "Library",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selected == LibraryEntryType.FAVORITE,
                onClick = { viewModel.setTab(LibraryEntryType.FAVORITE) },
                label = { Text("Favorites") },
                leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null) }
            )
            FilterChip(
                selected = state.selected == LibraryEntryType.WATCHLIST,
                onClick = { viewModel.setTab(LibraryEntryType.WATCHLIST) },
                label = { Text("Watchlist") },
                leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null) }
            )
        }

        val entries = viewModel.currentEntries()
        if (entries.isEmpty()) {
            EmptyState(
                title = "Nothing here yet",
                description = "Add items from a title page to organize your watchlist and favorites."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { "${it.itemId}::${it.type}" }) { entry ->
                    LibraryRow(
                        entry = entry,
                        onClick = { onEntryClick(entry) },
                        onRemove = { viewModel.toggle(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(
    entry: LibraryEntry,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Box(modifier = Modifier.padding(start = 12.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(end = 40.dp)) {
                    Text(
                        text = entry.itemId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Added ${Formatters.duration(Clock.System.now().toEpochMilliseconds() - entry.addedAt)} ago",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove")
                }
            }
        }
    }
}
