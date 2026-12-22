package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.NavTab
import com.example.data.model.UserProfile
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldPrimary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvSurfaceFocused
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary

private data class NavDestination(
    val tab: NavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryDestinations = listOf(
    NavDestination(NavTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(NavTab.LIVE, "Live", Icons.Filled.GridView, Icons.Outlined.GridView),
    NavDestination(NavTab.CATEGORIES, "Countries", Icons.Filled.Public, Icons.Outlined.Public),
    NavDestination(NavTab.FAVORITES, "Saved", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    NavDestination(NavTab.SEARCH, "Search", Icons.Filled.Search, Icons.Outlined.Search)
)

@Composable
fun TvNavigationShell(
    activeTab: NavTab,
    profile: UserProfile,
    onSelectTab: (NavTab) -> Unit,
    content: @Composable (isExpandedTv: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TvObsidian)
    ) {
        val isExpandedTv = maxWidth >= 680.dp
        val isWideRail = maxWidth >= 960.dp

        if (isExpandedTv) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout)
            ) {
                // Sleek TV Left Navigation Rail
                TvSideNavRail(
                    activeTab = activeTab,
                    profile = profile,
                    onSelectTab = onSelectTab,
                    isWide = isWideRail
                )

                // Subtle divider glow
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    EmeraldPrimary.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    content(true)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Compact Top Bar for Phone/Portrait
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TvObsidian)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShreyankLogoMark(iconSize = 36.dp, compactWordmark = true)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onSelectTab(NavTab.SEARCH) },
                            modifier = Modifier.testTag("top_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = if (activeTab == NavTab.SEARCH) EmeraldPrimary else TvTextSecondary
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectTab(NavTab.PROFILE) }
                                .testTag("top_profile_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (activeTab == NavTab.PROFILE) EmeraldPrimary else EmeraldContainer
                                    )
                                    .border(1.5.dp, EmeraldPrimary.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.displayName.take(1).uppercase(),
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (activeTab == NavTab.PROFILE) OnEmeraldPrimary else EmeraldBright
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    content(false)
                }

                // Bottom Navigation Bar for Phone Portrait
                TvBottomNavBar(
                    activeTab = activeTab,
                    onSelectTab = onSelectTab
                )
            }
        }
    }
}

@Composable
private fun TvSideNavRail(
    activeTab: NavTab,
    profile: UserProfile,
    onSelectTab: (NavTab) -> Unit,
    isWide: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(if (isWide) 196.dp else 88.dp)
            .background(
                Brush.verticalGradient(
                    listOf(TvSurface, Color(0xFF07100C), TvObsidian)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = if (isWide) 14.dp else 10.dp, vertical = 20.dp),
        horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally
    ) {
        ShreyankLogoMark(
            iconSize = if (isWide) 42.dp else 44.dp,
            showWordmark = isWide,
            compactWordmark = true,
            modifier = Modifier.padding(horizontal = if (isWide) 6.dp else 0.dp)
        )

        Spacer(Modifier.height(28.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (isWide) Alignment.Start else Alignment.CenterHorizontally
        ) {
            primaryDestinations.forEach { dest ->
                TvRailItem(
                    label = dest.label,
                    icon = if (activeTab == dest.tab) dest.selectedIcon else dest.unselectedIcon,
                    selected = activeTab == dest.tab,
                    expanded = isWide,
                    onClick = { onSelectTab(dest.tab) },
                    modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                )
            }
        }

        // Profile item anchored at bottom
        TvRailItem(
            label = profile.displayName.substringBefore(" "),
            icon = if (activeTab == NavTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
            selected = activeTab == NavTab.PROFILE,
            expanded = isWide,
            onClick = { onSelectTab(NavTab.PROFILE) },
            modifier = Modifier.testTag("rail_profile")
        )
    }
}

@Composable
private fun TvRailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val bg by animateColorAsState(
        targetValue = when {
            focused -> EmeraldContainer
            selected -> EmeraldPrimary.copy(alpha = 0.16f)
            else -> Color.Transparent
        },
        label = "rail_bg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            focused -> EmeraldBright
            selected -> EmeraldPrimary
            else -> TvTextSecondary
        },
        label = "rail_fg"
    )
    val border = if (focused) BorderStroke(2.dp, EmeraldPrimary) else null

    Surface(
        modifier = modifier
            .then(if (expanded) Modifier.fillMaxWidth() else Modifier.width(64.dp))
            .height(52.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (expanded) 14.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(22.dp)
            )
            if (expanded) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = fg,
                    fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TvBottomNavBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit
) {
    Surface(
        color = TvSurface,
        border = BorderStroke(1.dp, TvSurfaceBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            primaryDestinations.forEach { dest ->
                val selected = activeTab == dest.tab
                var focused by remember { mutableStateOf(false) }
                val fg = if (selected || focused) EmeraldPrimary else TvTextMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                focused -> TvSurfaceFocused
                                selected -> EmeraldPrimary.copy(alpha = 0.14f)
                                else -> Color.Transparent
                            }
                        )
                        .onFocusChanged { focused = it.isFocused }
                        .focusable()
                        .clickable { onSelectTab(dest.tab) }
                        .testTag("bottom_${dest.tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
