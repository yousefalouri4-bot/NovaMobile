package com.nova.mobile.presentation.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.mobile.core.util.UiState
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.presentation.components.EmptyState
import com.nova.mobile.presentation.components.LoadingState
import com.nova.mobile.presentation.components.PosterCard
import com.nova.mobile.presentation.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onItemClick: (type: String, id: String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search movies, series…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setQuery("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            shape = MaterialTheme.shapes.large,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.type == null,
                onClick = { viewModel.setType(null) },
                label = { Text("All") }
            )
            FilterChip(
                selected = state.type == ContentType.MOVIE,
                onClick = { viewModel.setType(ContentType.MOVIE) },
                label = { Text("Movies") }
            )
            FilterChip(
                selected = state.type == ContentType.SERIES,
                onClick = { viewModel.setType(ContentType.SERIES) },
                label = { Text("Series") }
            )
        }

        when (val s = state.state) {
            UiState.Loading -> LoadingState()
            is UiState.Error -> EmptyState(title = "Search failed", description = s.message)
            is UiState.Success -> {
                if (s.value.isEmpty() && state.query.length >= 2) {
                    EmptyState(title = "No results", description = "Try a different query.")
                } else if (s.value.isEmpty()) {
                    EmptyState(
                        title = "Discover more",
                        description = "Type at least 2 characters to search across addons."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 130.dp),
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
}
