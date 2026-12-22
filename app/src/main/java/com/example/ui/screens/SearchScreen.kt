package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ShreyankUiState
import com.example.data.model.TvChannel
import com.example.ui.components.TvCategoryChip
import com.example.ui.components.TvChannelCard
import com.example.ui.components.TvEmptyState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

private val quickSearchTerms = listOf(
    "News", "Sports", "Movies", "Music", "IN", "US", "GB", "1080p", "Kids", "Documentary"
)

@Composable
fun SearchScreen(
    state: ShreyankUiState,
    isExpandedTv: Boolean,
    onQueryChange: (String) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val sidePadding = if (isExpandedTv) 28.dp else 16.dp
    val results = if (state.searchQuery.isBlank()) state.allChannels.take(40) else state.filteredChannels

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = if (isExpandedTv) 18.dp else 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = sidePadding)) {
            Text(
                text = "Search Channels",
                style = MaterialTheme.typography.headlineMedium,
                color = TvTextPrimary
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Search by channel, country (IN, US), or genre…") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary)
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_btn")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TvTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TvSurfaceBorder,
                    focusedTextColor = TvTextPrimary,
                    unfocusedTextColor = TvTextPrimary,
                    focusedPlaceholderColor = TvTextMuted,
                    unfocusedPlaceholderColor = TvTextMuted,
                    cursorColor = EmeraldPrimary,
                    focusedContainerColor = TvSurfaceCard,
                    unfocusedContainerColor = TvSurfaceCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = sidePadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickSearchTerms) { term ->
                TvCategoryChip(
                    label = term,
                    selected = state.searchQuery.equals(term, ignoreCase = true),
                    onClick = {
                        onQueryChange(if (state.searchQuery.equals(term, ignoreCase = true)) "" else term)
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = if (state.searchQuery.isBlank()) "Trending Live Channels" else "${results.size} matches for \"${state.searchQuery}\"",
            style = MaterialTheme.typography.titleSmall,
            color = TvTextSecondary,
            modifier = Modifier.padding(horizontal = sidePadding)
        )

        Spacer(Modifier.height(10.dp))

        if (results.isEmpty()) {
            TvEmptyState(
                icon = Icons.Filled.SearchOff,
                title = "No matching channels",
                subtitle = "Try another channel name, country code like US or IN, or genre.",
                actionLabel = "Clear Search",
                onAction = { onQueryChange("") }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isExpandedTv) 210.dp else 164.dp),
                contentPadding = PaddingValues(
                    start = sidePadding,
                    end = sidePadding,
                    top = 4.dp,
                    bottom = 28.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { channel ->
                    TvChannelCard(
                        channel = channel,
                        isFavorite = channel.id in state.favoriteIds,
                        onPlay = { onPlayChannel(channel) },
                        onToggleFavorite = { onToggleFavorite(channel.id) }
                    )
                }
            }
        }
    }
}
