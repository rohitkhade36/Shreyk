package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ShreyankUiState
import com.example.data.model.CatalogSyncState
import com.example.data.model.NavTab
import com.example.data.model.TvChannel
import com.example.ui.components.TvActionButton
import com.example.ui.components.TvCategoryChip
import com.example.ui.components.TvChannelCard
import com.example.ui.components.TvEmptyState
import com.example.ui.components.TvLiveDot
import com.example.ui.components.TvShimmerPlaceholderCard
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun HomeScreen(
    state: ShreyankUiState,
    isExpandedTv: Boolean,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectCountry: (String) -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    onRefresh: () -> Unit
) {
    val gridMinWidth = if (isExpandedTv) 210.dp else 164.dp
    val sidePadding = if (isExpandedTv) 28.dp else 16.dp

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = gridMinWidth),
        contentPadding = PaddingValues(
            start = sidePadding,
            end = sidePadding,
            top = if (isExpandedTv) 20.dp else 8.dp,
            bottom = 28.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Featured Hero Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroBanner(
                channel = state.featuredChannel,
                totalChannelCount = state.allChannels.size,
                isFavorite = state.featuredChannel?.id in state.favoriteIds,
                syncState = state.syncState,
                isExpandedTv = isExpandedTv,
                onPlay = { state.featuredChannel?.let(onPlayChannel) },
                onToggleFavorite = { state.featuredChannel?.id?.let(onToggleFavorite) },
                onBrowseGrid = { onNavigateTab(NavTab.LIVE) },
                onRefresh = onRefresh
            )
        }

        // Syncing banner / Error banner
        if (state.syncState is CatalogSyncState.Syncing && state.allChannels.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SyncStatusPill(stage = state.syncState.stage)
            }
        } else if (state.syncState is CatalogSyncState.Error && state.syncState.hasCachedData) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                OfflineRetryBanner(message = state.syncState.message, onRetry = onRefresh)
            }
        }

        // Quick Country Strip
        if (state.countries.size > 1) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Browse by Country",
                        subtitle = "${state.countries.size - 1} countries available",
                        actionLabel = "All Countries"
                    ) {
                        onNavigateTab(NavTab.CATEGORIES)
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.countries.take(18), key = { "home_ctry_${it.code}" }) { country ->
                            TvCategoryChip(
                                label = "${country.flag} ${country.name}",
                                count = country.channelCount,
                                selected = state.selectedCountry == country.code,
                                onClick = { onSelectCountry(country.code) },
                                modifier = Modifier.testTag("home_country_${country.code}")
                            )
                        }
                    }
                }
            }
        }

        // Quick Category Strip
        if (state.categories.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Browse Categories", actionLabel = "See All") {
                        onNavigateTab(NavTab.CATEGORIES)
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.categories.take(14), key = { it.id }) { category ->
                            TvCategoryChip(
                                label = category.name,
                                count = category.channelCount,
                                selected = state.selectedCategory == category.id,
                                onClick = { onSelectCategory(category.id) },
                                modifier = Modifier.testTag("home_cat_${category.id}")
                            )
                        }
                    }
                }
            }
        }

        // Continue Watching Rail
        if (state.recentChannels.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Continue Watching")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(state.recentChannels.take(10), key = { "recent_${it.id}" }) { channel ->
                            TvChannelCard(
                                channel = channel,
                                isFavorite = channel.id in state.favoriteIds,
                                onPlay = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                                modifier = Modifier.width(if (isExpandedTv) 248.dp else 210.dp)
                            )
                        }
                    }
                }
            }
        }

        // Favorites Rail
        if (state.favoriteChannels.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Your Favorites", actionLabel = "View All") {
                        onNavigateTab(NavTab.FAVORITES)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(state.favoriteChannels.take(10), key = { "fav_${it.id}" }) { channel ->
                            TvChannelCard(
                                channel = channel,
                                isFavorite = true,
                                onPlay = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                                modifier = Modifier.width(if (isExpandedTv) 248.dp else 210.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live Channel Grid Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "Live Channels",
                subtitle = if (state.allChannels.isNotEmpty()) "${state.allChannels.size} streaming from iptv-org" else null,
                actionLabel = "Full Grid"
            ) {
                onNavigateTab(NavTab.LIVE)
            }
        }

        when {
            state.allChannels.isEmpty() && state.syncState is CatalogSyncState.Syncing -> {
                items(8) {
                    TvShimmerPlaceholderCard()
                }
            }
            state.allChannels.isEmpty() && state.syncState is CatalogSyncState.Error -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TvEmptyState(
                        icon = Icons.Filled.CloudOff,
                        title = "Couldn't load iptv-org channels",
                        subtitle = state.syncState.message,
                        actionLabel = stringResource(R.string.retry),
                        onAction = onRefresh
                    )
                }
            }
            else -> {
                items(state.allChannels.take(24), key = { "grid_${it.id}" }) { channel ->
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

@Composable
private fun HeroBanner(
    channel: TvChannel?,
    totalChannelCount: Int,
    isFavorite: Boolean,
    syncState: CatalogSyncState,
    isExpandedTv: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBrowseGrid: () -> Unit,
    onRefresh: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = TvSurfaceCard,
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isExpandedTv) 270.dp else 248.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_tv_hero_bg_1797965216647),
                contentDescription = stringResource(R.string.cd_hero_backdrop),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                TvObsidian.copy(alpha = 0.94f),
                                TvObsidian.copy(alpha = 0.72f),
                                TvObsidian.copy(alpha = 0.25f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isExpandedTv) 32.dp else 20.dp, vertical = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 540.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(EmeraldContainer.copy(alpha = 0.9f))
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TvLiveDot()
                        Text(
                            text = when {
                                channel != null -> "FEATURED LIVE • ${channel.displayCategory.uppercase()}"
                                syncState is CatalogSyncState.Syncing -> syncState.stage.uppercase()
                                else -> "SHREYANKTV LIVE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = channel?.name ?: "Welcome to ShreyankTV",
                        style = if (isExpandedTv) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
                        color = TvTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (channel != null) {
                            buildString {
                                if (channel.country.isNotBlank()) append("${channel.country} • ")
                                if (channel.quality.isNotBlank()) append("${channel.quality.uppercase()} • ")
                                append("$totalChannelCount live channels from iptv-org")
                            }
                        } else if (syncState is CatalogSyncState.Syncing) {
                            syncState.stage
                        } else {
                            "Free global public television streams optimized for Android TV remote control."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TvTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (channel != null) {
                            TvActionButton(
                                text = stringResource(R.string.watch_now),
                                icon = Icons.Filled.PlayArrow,
                                filled = true,
                                onClick = onPlay,
                                modifier = Modifier.testTag("hero_watch_btn")
                            )
                            if (isExpandedTv) {
                                TvActionButton(
                                    text = if (isFavorite) "Saved" else "Save",
                                    icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    filled = false,
                                    onClick = onToggleFavorite,
                                    modifier = Modifier.testTag("hero_fav_btn")
                                )
                            }
                            TvActionButton(
                                text = stringResource(R.string.browse_grid),
                                icon = Icons.Filled.GridView,
                                filled = false,
                                onClick = onBrowseGrid,
                                modifier = Modifier.testTag("hero_grid_btn")
                            )
                        } else {
                            TvActionButton(
                                text = if (syncState is CatalogSyncState.Syncing) "Syncing…" else stringResource(R.string.retry),
                                icon = Icons.Filled.Refresh,
                                filled = true,
                                enabled = syncState !is CatalogSyncState.Syncing,
                                onClick = onRefresh
                            )
                        }
                    }
                }

                // Right Logo Showcase on wide TV screens
                if (isExpandedTv && channel?.logoUrl?.isNotBlank() == true) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = TvObsidian.copy(alpha = 0.68f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .padding(start = 24.dp)
                            .size(width = 188.dp, height = 128.dp)
                    ) {
                        AsyncImage(
                            model = channel.logoUrl,
                            contentDescription = stringResource(R.string.cd_channel_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TvTextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextSecondary
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TvActionButton(
                text = actionLabel,
                filled = false,
                onClick = onAction
            )
        }
    }
}

@Composable
internal fun SyncStatusPill(stage: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                color = EmeraldPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stage,
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldBright,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun OfflineRetryBanner(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ErrorContainerDark,
        border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CloudOff, contentDescription = null, tint = ErrorRose, modifier = Modifier.size(18.dp))
                Text(
                    text = "Showing cached channels ($message)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            TvActionButton(text = stringResource(R.string.retry), onClick = onRetry, filled = false)
        }
    }
}
