package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ShreyankUiState
import com.example.data.model.CatalogSyncState
import com.example.data.model.UserProfile
import com.example.ui.components.TvActionButton
import com.example.ui.components.TvCategoryChip
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.OnEmeraldPrimary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvSurfaceElevated
import com.example.ui.theme.TvTextMuted
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import java.text.DateFormat
import java.util.Date

private data class IptvPreset(val name: String, val url: String)

private val iptvOrgPresets = listOf(
    IptvPreset("India M3U", "https://iptv-org.github.io/iptv/countries/in.m3u"),
    IptvPreset("USA M3U", "https://iptv-org.github.io/iptv/countries/us.m3u"),
    IptvPreset("UK M3U", "https://iptv-org.github.io/iptv/countries/gb.m3u"),
    IptvPreset("Pakistan M3U", "https://iptv-org.github.io/iptv/countries/pk.m3u"),
    IptvPreset("Bangladesh M3U", "https://iptv-org.github.io/iptv/countries/bd.m3u"),
    IptvPreset("UAE M3U", "https://iptv-org.github.io/iptv/countries/ae.m3u"),
    IptvPreset("Canada M3U", "https://iptv-org.github.io/iptv/countries/ca.m3u"),
    IptvPreset("Australia M3U", "https://iptv-org.github.io/iptv/countries/au.m3u"),
    IptvPreset("Germany M3U", "https://iptv-org.github.io/iptv/countries/de.m3u"),
    IptvPreset("France M3U", "https://iptv-org.github.io/iptv/countries/fr.m3u"),
    IptvPreset("Sports M3U", "https://iptv-org.github.io/iptv/categories/sports.m3u"),
    IptvPreset("News M3U", "https://iptv-org.github.io/iptv/categories/news.m3u"),
    IptvPreset("Movies M3U", "https://iptv-org.github.io/iptv/categories/movies.m3u")
)

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile,
    state: ShreyankUiState,
    isExpandedTv: Boolean,
    onToggleHdOnly: (Boolean) -> Unit,
    onToggleHideGeoBlocked: (Boolean) -> Unit,
    onRefreshCatalog: () -> Unit,
    onClearHistory: () -> Unit,
    onAddPlaylist: (name: String, url: String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit
) {
    var playlistName by remember { mutableStateOf("") }
    var playlistUrl by remember { mutableStateOf("") }
    val sidePadding = if (isExpandedTv) 28.dp else 16.dp

    LazyColumn(
        contentPadding = PaddingValues(
            start = sidePadding,
            end = sidePadding,
            top = if (isExpandedTv) 20.dp else 10.dp,
            bottom = 36.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 880.dp)
    ) {
        item {
            Text(
                text = "Profile & TV Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = TvTextPrimary
            )
        }

        // User Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = TvSurfaceCard,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                                .border(2.dp, EmeraldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = OnEmeraldPrimary
                            )
                        }
                        Column {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TvTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (profile.isGuest) "Guest Session • Local TV Storage" else "@${profile.username} • Local Profile",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${state.favoriteChannels.size} favorites • ${state.recentChannels.size} recently watched",
                                style = MaterialTheme.typography.labelMedium,
                                color = TvTextSecondary
                            )
                        }
                    }

                    TvActionButton(
                        text = if (profile.isGuest) stringResource(R.string.sign_in) else stringResource(R.string.sign_out),
                        icon = if (profile.isGuest) Icons.AutoMirrored.Filled.Login else Icons.AutoMirrored.Filled.Logout,
                        filled = profile.isGuest,
                        onClick = if (profile.isGuest) onOpenAuth else onSignOut,
                        modifier = Modifier.testTag("profile_sign_out_btn")
                    )
                }
            }
        }

        // Playback & Filter Settings
        item {
            SettingsCard(title = "Streaming Preferences") {
                SettingToggleRow(
                    title = "HD / Full HD Channels Only",
                    subtitle = "Filter grid to 720p, 1080p, and 4K feeds",
                    checked = state.hdOnly,
                    onCheckedChange = onToggleHdOnly
                )
                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Hide Geo-Blocked Streams",
                    subtitle = "Recommended so more channels play directly",
                    checked = state.hideGeoBlocked,
                    onCheckedChange = onToggleHideGeoBlocked
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TvActionButton(
                        text = if (state.syncState is CatalogSyncState.Syncing) "Syncing…" else "Sync iptv-org",
                        icon = Icons.Filled.Refresh,
                        filled = true,
                        enabled = state.syncState !is CatalogSyncState.Syncing,
                        onClick = onRefreshCatalog,
                        modifier = Modifier.testTag("settings_sync_btn")
                    )
                    TvActionButton(
                        text = "Clear History",
                        icon = Icons.Filled.History,
                        filled = false,
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("settings_clear_history_btn")
                    )
                }
            }
        }

        // Custom M3U Playlist Importer
        item {
            SettingsCard(title = "Add iptv-org or Custom M3U Playlist") {
                Text(
                    text = "Quick presets from iptv-org.github.io:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TvTextSecondary
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(iptvOrgPresets) { preset ->
                        TvCategoryChip(
                            label = preset.name,
                            selected = playlistUrl == preset.url,
                            onClick = {
                                playlistName = preset.name
                                playlistUrl = preset.url
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = TvSurfaceBorder,
                    focusedTextColor = TvTextPrimary,
                    unfocusedTextColor = TvTextPrimary,
                    focusedLabelColor = EmeraldPrimary,
                    unfocusedLabelColor = TvTextSecondary,
                    cursorColor = EmeraldPrimary,
                    focusedContainerColor = TvObsidian.copy(alpha = 0.6f),
                    unfocusedContainerColor = TvObsidian.copy(alpha = 0.45f)
                )
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = playlistUrl,
                    onValueChange = { playlistUrl = it },
                    label = { Text("M3U URL (https://…)") },
                    leadingIcon = { Icon(Icons.Filled.AddLink, contentDescription = null, tint = EmeraldPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_url_input")
                )
                Spacer(Modifier.height(12.dp))
                if (state.isAddingPlaylist) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = EmeraldPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text("Importing M3U playlist…", style = MaterialTheme.typography.bodySmall, color = EmeraldBright)
                    }
                } else {
                    TvActionButton(
                        text = stringResource(R.string.add_playlist),
                        icon = Icons.Filled.PlaylistPlay,
                        filled = true,
                        enabled = playlistUrl.isNotBlank(),
                        onClick = {
                            onAddPlaylist(playlistName, playlistUrl)
                            playlistName = ""
                            playlistUrl = ""
                        },
                        modifier = Modifier.testTag("add_playlist_btn")
                    )
                }
                if (!state.playlistStatusMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.playlistStatusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldBright
                    )
                }
            }
        }

        // Active Sources List
        if (state.playlists.isNotEmpty()) {
            item {
                SettingsCard(title = "Active Channel Sources") {
                    state.playlists.forEachIndexed { idx, source ->
                        if (idx > 0) Spacer(Modifier.height(10.dp))
                        val syncedStr = if (source.lastSyncedAt > 0L) {
                            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                .format(Date(source.lastSyncedAt))
                        } else "Pending"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = TvSurfaceElevated,
                            border = BorderStroke(1.dp, TvSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(EmeraldContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Tv, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                                    }
                                    Column {
                                        Text(
                                            text = source.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TvTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${source.channelCount} channels • Synced $syncedStr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TvTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (source.id != "iptv-org") {
                                    IconButton(onClick = { onDeletePlaylist(source.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete playlist",
                                            tint = ErrorRose
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = TvSurfaceCard,
        border = BorderStroke(1.dp, TvSurfaceBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TvTextPrimary
            )
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = TvTextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TvTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnEmeraldPrimary,
                checkedTrackColor = EmeraldPrimary,
                uncheckedThumbColor = TvTextSecondary,
                uncheckedTrackColor = TvObsidian,
                uncheckedBorderColor = TvSurfaceBorder
            )
        )
    }
}
