package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ShreyankUiState
import com.example.data.model.CatalogSyncState
import com.example.data.model.TvChannel
import com.example.ui.components.TvActionButton
import com.example.ui.components.TvCategoryChip
import com.example.ui.components.TvChannelCard
import com.example.ui.components.TvEmptyState
import com.example.ui.components.TvShimmerPlaceholderCard
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun ChannelGridScreen(
    state: ShreyankUiState,
    favoritesOnly: Boolean,
    isExpandedTv: Boolean,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectCountry: (String) -> Unit,
    onToggleHdOnly: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit
) {
    val sidePadding = if (isExpandedTv) 28.dp else 16.dp
    val channels = if (favoritesOnly) state.favoriteChannels else state.filteredChannels
    val activeCountryObj = state.countries.firstOrNull { it.code.equals(state.selectedCountry, ignoreCase = true) }
    val activeCategoryName = state.categories.firstOrNull { it.id == state.selectedCategory }?.name
    val title = when {
        favoritesOnly -> "Saved Favorites"
        activeCountryObj != null && activeCountryObj.code != "all" -> "${activeCountryObj.flag} ${activeCountryObj.name}"
        activeCategoryName != null && state.selectedCategory != "all" -> activeCategoryName
        else -> "Live Channel Grid"
    }
    val hasActiveFilter = !favoritesOnly && (state.selectedCountry != "all" || state.selectedCategory != "all" || state.hdOnly)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = if (isExpandedTv) 18.dp else 8.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sidePadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TvTextPrimary
                )
                Text(
                    text = buildString {
                        append("${channels.size} live streams")
                        if (!favoritesOnly && state.selectedCategory != "all" && activeCountryObj != null && activeCountryObj.code != "all") {
                            append(" in ${activeCategoryName.orEmpty()}")
                        }
                        if (!favoritesOnly && state.countries.size > 1 && state.selectedCountry == "all") {
                            append(" • ${state.countries.size - 1} countries")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextSecondary
                )
            }
            if (!favoritesOnly) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (hasActiveFilter) {
                        TvActionButton(
                            text = "Reset",
                            filled = false,
                            onClick = {
                                onResetFilters()
                                if (state.hdOnly) onToggleHdOnly(false)
                            },
                            modifier = Modifier.testTag("grid_reset_btn")
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("grid_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh),
                            tint = EmeraldPrimary
                        )
                    }
                }
            }
        }

        if (!favoritesOnly) {
            Spacer(Modifier.height(10.dp))
            // Country-wise Filter Strip
            if (state.countries.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = sidePadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.countries, key = { "grid_ctry_${it.code}" }) { country ->
                        TvCategoryChip(
                            label = if (country.code == "all") "🌍 All" else "${country.flag} ${country.name}",
                            count = country.channelCount,
                            selected = state.selectedCountry.equals(country.code, ignoreCase = true),
                            onClick = { onSelectCountry(country.code) },
                            modifier = Modifier.testTag("grid_country_${country.code}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Category & Quality Filter Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = sidePadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    TvCategoryChip(
                        label = "HD / FHD Only",
                        selected = state.hdOnly,
                        onClick = { onToggleHdOnly(!state.hdOnly) },
                        modifier = Modifier.testTag("filter_hd_chip")
                    )
                }
                items(state.categories, key = { it.id }) { cat ->
                    TvCategoryChip(
                        label = cat.name,
                        count = cat.channelCount,
                        selected = state.selectedCategory == cat.id,
                        onClick = { onSelectCategory(cat.id) },
                        modifier = Modifier.testTag("grid_cat_${cat.id}")
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            !favoritesOnly && channels.isEmpty() && state.syncState is CatalogSyncState.Syncing -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = if (isExpandedTv) 210.dp else 164.dp),
                    contentPadding = PaddingValues(horizontal = sidePadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(12) { TvShimmerPlaceholderCard() }
                }
            }
            !favoritesOnly && channels.isEmpty() && state.syncState is CatalogSyncState.Error -> {
                TvEmptyState(
                    icon = Icons.Filled.CloudOff,
                    title = "Stream directory unavailable",
                    subtitle = state.syncState.message,
                    actionLabel = stringResource(R.string.retry),
                    onAction = onRefresh
                )
            }
            channels.isEmpty() -> {
                TvEmptyState(
                    icon = if (favoritesOnly) Icons.Filled.FavoriteBorder else Icons.Filled.LiveTv,
                    title = if (favoritesOnly) "No favorite channels yet" else "No channels match this filter",
                    subtitle = if (favoritesOnly) {
                        "Tap the heart icon on any live channel card to save it here."
                    } else {
                        "Try choosing another country or category, or reset filters."
                    },
                    actionLabel = if (!favoritesOnly && hasActiveFilter) "Reset Filters" else null,
                    onAction = if (!favoritesOnly && hasActiveFilter) {
                        {
                            onResetFilters()
                            if (state.hdOnly) onToggleHdOnly(false)
                        }
                    } else null
                )
            }
            else -> {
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
                    items(channels, key = { it.id }) { channel ->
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
}
