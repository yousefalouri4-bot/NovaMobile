package com.nova.mobile.presentation.screens.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.components.FeaturedHero
import com.nova.mobile.presentation.components.LoadingState
import com.nova.mobile.presentation.components.MediaShelf
import com.nova.mobile.presentation.viewmodel.HomeViewModel
import com.nova.mobile.presentation.viewmodel.Shelf

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onItemClick: (type: String, id: String) -> Unit,
    onCatalogClick: (catalogId: String, type: String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.isLoading && state.shelves.isEmpty() -> LoadingState(Modifier.padding(contentPadding))
        state.addons.isEmpty() -> EmptyState(
            title = "Welcome to Nova",
            description = "Install an addon to start exploring movies and series.",
            modifier = Modifier.padding(contentPadding)
        )
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(contentPadding),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "Nova",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                state.featured?.let { featured ->
                    item {
                        FeaturedHero(
                            item = featured,
                            onClick = { onItemClick(featured.type.stremioType, featured.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
                items(state.shelves, key = { it.catalog.id }) { shelf ->
                    ShelfRow(
                        shelf = shelf,
                        onItemClick = { onItemClick(it.type.stremioType, it.id) },
                        onShelfTitleClick = { onCatalogClick(shelf.catalog.id, shelf.catalog.type.stremioValue) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfRow(
    shelf: Shelf,
    onItemClick: (com.nova.mobile.domain.model.MediaItem) -> Unit,
    onShelfTitleClick: () -> Unit
) {
    MediaShelf(
        title = shelf.catalog.name,
        items = shelf.items,
        onItemClick = onItemClick
    )
}
