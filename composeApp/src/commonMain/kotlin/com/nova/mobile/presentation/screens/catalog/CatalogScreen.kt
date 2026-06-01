package com.nova.mobile.presentation.screens.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.core.util.UiState
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.components.LoadingState
import com.nova.mobile.presentation.components.PosterCard
import com.nova.mobile.presentation.viewmodel.CatalogViewModel

@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onItemClick: (type: String, id: String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val s = state.state) {
        UiState.Loading -> LoadingState(Modifier.padding(contentPadding))
        is UiState.Error -> EmptyState(
            title = "Failed to load",
            description = s.message,
            modifier = Modifier.padding(contentPadding)
        )
        is UiState.Success -> {
            if (s.value.isEmpty()) {
                EmptyState(title = "No items", modifier = Modifier.padding(contentPadding))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(s.value, key = { it.id }) { item ->
                        PosterCard(
                            item = item,
                            onClick = { onItemClick(item.type.stremioType, item.id) }
                        )
                    }
                }
            }
        }
    }
}
