package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TvCategory
import com.example.data.model.TvCountry
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldPrimary
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvSurfaceFocused
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

@Composable
fun CategoriesScreen(
    countries: List<TvCountry>,
    categories: List<TvCategory>,
    selectedCountry: String,
    isExpandedTv: Boolean,
    onSelectCountry: (String) -> Unit,
    onSelectCategory: (String) -> Unit
) {
    val sidePadding = if (isExpandedTv) 28.dp else 16.dp
    var showCountries by remember { mutableStateOf(true) }
    var filterText by remember { mutableStateOf("") }

    val filteredCountries = remember(countries, filterText) {
        val q = filterText.trim().lowercase()
        if (q.isEmpty()) countries
        else countries.filter {
            it.name.lowercase().contains(q) || it.code.lowercase().contains(q)
        }
    }

    val filteredCategories = remember(categories, filterText) {
        val q = filterText.trim().lowercase()
        if (q.isEmpty()) categories
        else categories.filter {
            it.name.lowercase().contains(q) || it.id.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = if (isExpandedTv) 18.dp else 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = sidePadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showCountries) "Browse by Country" else "Genres & Categories",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TvTextPrimary
                    )
                    Text(
                        text = if (showCountries) {
                            "${countries.size - 1} countries • tap any flag to watch live channels"
                        } else {
                            "${categories.size - 1} genres available"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TvTextSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Segmented Countries / Genres Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TvSurfaceCard)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BrowseModeTab(
                    label = "Countries (${(countries.size - 1).coerceAtLeast(0)})",
                    selected = showCountries,
                    onClick = {
                        showCountries = true
                        filterText = ""
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("browse_tab_countries")
                )
                BrowseModeTab(
                    label = "Categories (${(categories.size - 1).coerceAtLeast(0)})",
                    selected = !showCountries,
                    onClick = {
                        showCountries = false
                        filterText = ""
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("browse_tab_categories")
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                placeholder = {
                    Text(if (showCountries) "Filter country (e.g., India, USA, UK)…" else "Filter category…")
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary)
                },
                trailingIcon = {
                    if (filterText.isNotEmpty()) {
                        IconButton(onClick = { filterText = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear filter", tint = TvTextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("browse_filter_input")
            )
        }

        Spacer(Modifier.height(14.dp))

        if (showCountries) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isExpandedTv) 200.dp else 156.dp),
                contentPadding = PaddingValues(
                    start = sidePadding,
                    end = sidePadding,
                    bottom = 28.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCountries, key = { it.code }) { country ->
                    CountryTile(
                        country = country,
                        selected = country.code.equals(selectedCountry, ignoreCase = true),
                        onClick = { onSelectCountry(country.code) }
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isExpandedTv) 190.dp else 156.dp),
                contentPadding = PaddingValues(
                    start = sidePadding,
                    end = sidePadding,
                    bottom = 28.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCategories, key = { it.id }) { category ->
                    CategoryTile(
                        category = category,
                        onClick = { onSelectCategory(category.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BrowseModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .height(48.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = when {
            selected -> EmeraldPrimary
            focused -> TvSurfaceFocused
            else -> TvObsidian.copy(alpha = 0.35f)
        },
        border = if (focused && !selected) BorderStroke(1.5.dp, EmeraldPrimary) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) OnEmeraldPrimary else TvTextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CountryTile(
    country: TvCountry,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "country_scale"
    )
    val border by animateColorAsState(
        targetValue = when {
            focused -> EmeraldPrimary
            selected -> EmeraldPrimary.copy(alpha = 0.7f)
            else -> TvSurfaceBorder
        },
        label = "country_border"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .testTag("country_tile_${country.code}"),
        shape = RoundedCornerShape(20.dp),
        color = if (focused) TvSurfaceFocused else if (selected) EmeraldContainer else TvSurfaceCard,
        border = BorderStroke(if (focused) 2.dp else 1.dp, border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            if (focused || selected) EmeraldContainer else EmeraldContainer.copy(alpha = 0.38f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = country.flag,
                    fontSize = 30.sp
                )
                if (country.code != "all") {
                    Text(
                        text = country.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TvObsidian.copy(alpha = 0.6f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = country.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (focused || selected) EmeraldBright else TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${country.channelCount} live channels",
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: TvCategory,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cat_scale"
    )
    val border by animateColorAsState(
        targetValue = if (focused) EmeraldPrimary else TvSurfaceBorder,
        label = "cat_border"
    )
    val icon = categoryIcon(category.id)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.id}"),
        shape = RoundedCornerShape(20.dp),
        color = if (focused) TvSurfaceFocused else TvSurfaceCard,
        border = BorderStroke(if (focused) 2.dp else 1.dp, border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            if (focused) EmeraldContainer else EmeraldContainer.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldPrimary.copy(alpha = if (focused) 0.25f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (focused) EmeraldBright else EmeraldPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (focused) EmeraldBright else TvTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${category.channelCount} live channels",
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextSecondary
                )
            }
        }
    }
}

private fun categoryIcon(id: String): ImageVector = when (id.lowercase()) {
    "all" -> Icons.Filled.Public
    "news" -> Icons.Filled.Newspaper
    "sports" -> Icons.Filled.SportsSoccer
    "movies" -> Icons.Filled.LocalMovies
    "music" -> Icons.Filled.MusicNote
    "kids", "animation" -> Icons.Filled.ChildCare
    "documentary" -> Icons.Filled.AutoStories
    "science", "weather" -> Icons.Filled.Science
    "education" -> Icons.Filled.School
    "cooking" -> Icons.Filled.Restaurant
    "comedy", "entertainment" -> Icons.Filled.TheaterComedy
    "series", "classic" -> Icons.Filled.VideoLibrary
    "general" -> Icons.Filled.Tv
    else -> Icons.Filled.LiveTv
}
