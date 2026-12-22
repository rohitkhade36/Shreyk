package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionPreferences
import com.example.data.local.ShreyankDatabase
import com.example.data.model.AspectMode
import com.example.data.model.CatalogSyncState
import com.example.data.model.NavTab
import com.example.data.model.PlaylistSource
import com.example.data.model.TvCategory
import com.example.data.model.TvChannel
import com.example.data.model.TvCountry
import com.example.data.model.UserProfile
import com.example.data.model.countryCodeToFlag
import com.example.data.model.countryCodeToName
import com.example.data.repository.AuthRepository
import com.example.data.repository.AuthState
import com.example.data.repository.IptvRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

data class ShreyankUiState(
    val authState: AuthState = AuthState.Loading,
    val savedProfiles: List<UserProfile> = emptyList(),
    val activeTab: NavTab = NavTab.HOME,
    val selectedCategory: String = "all",
    val selectedCountry: String = "all",
    val searchQuery: String = "",
    val hdOnly: Boolean = false,
    val hideGeoBlocked: Boolean = true,
    val aspectMode: AspectMode = AspectMode.FIT,
    val syncState: CatalogSyncState = CatalogSyncState.Idle,
    val allChannels: List<TvChannel> = emptyList(),
    val filteredChannels: List<TvChannel> = emptyList(),
    val featuredChannel: TvChannel? = null,
    val categories: List<TvCategory> = emptyList(),
    val countries: List<TvCountry> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteChannels: List<TvChannel> = emptyList(),
    val recentChannels: List<TvChannel> = emptyList(),
    val playlists: List<PlaylistSource> = emptyList(),
    val activePlayerChannel: TvChannel? = null,
    val authError: String? = null,
    val authBusy: Boolean = false,
    val playlistStatusMessage: String? = null,
    val isAddingPlaylist: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ShreyankDatabase.getInstance(application)
    private val dao = database.shreyankDao()
    private val prefs = SessionPreferences(application)
    private val authRepository = AuthRepository(dao, prefs)
    val iptvRepository = IptvRepository(dao, prefs)
    val okHttpClient: OkHttpClient get() = iptvRepository.client.okHttpClient

    private val _activeTab = MutableStateFlow(NavTab.HOME)
    private val _selectedCategory = MutableStateFlow("all")
    private val _selectedCountry = MutableStateFlow("all")
    private val _searchQuery = MutableStateFlow("")
    private val _syncState = MutableStateFlow<CatalogSyncState>(CatalogSyncState.Idle)
    private val _activePlayerChannel = MutableStateFlow<TvChannel?>(null)
    private val _authError = MutableStateFlow<String?>(null)
    private val _authBusy = MutableStateFlow(false)
    private val _playlistStatusMessage = MutableStateFlow<String?>(null)
    private val _isAddingPlaylist = MutableStateFlow(false)

    private val currentUserId = authRepository.authState.flatMapLatest { state ->
        flowOf((state as? AuthState.SignedIn)?.profile?.id)
    }

    private val favoriteIdsFlow = currentUserId.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else iptvRepository.observeFavoriteIds(uid)
    }

    private val recentIdsFlow = currentUserId.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else iptvRepository.observeRecentChannelIds(uid)
    }

    val uiState: StateFlow<ShreyankUiState> = combine(
        combine(
            authRepository.authState,
            authRepository.savedProfiles,
            _authError,
            _authBusy
        ) { auth, profiles, error, busy ->
            AuthSlice(auth, profiles, error, busy)
        },
        combine(
            _activeTab,
            _selectedCategory,
            _selectedCountry,
            _searchQuery,
            _activePlayerChannel
        ) { tab, category, country, query, player ->
            SelectionSlice(tab, category, country, query, player)
        },
        prefs.snapshot,
        combine(
            iptvRepository.allChannels,
            favoriteIdsFlow,
            recentIdsFlow,
            iptvRepository.playlists,
            _syncState
        ) { channels, favIds, recentIds, playlists, sync ->
            DataSlice(channels, favIds, recentIds, playlists, sync)
        },
        combine(_playlistStatusMessage, _isAddingPlaylist) { msg, busy -> msg to busy }
    ) { authSlice, sel, pref, dataSlice, playlistUi ->
        val baseChannels = dataSlice.channels.filter { ch ->
            (!pref.hideGeoBlocked || !ch.isGeoBlocked) &&
                (!pref.hdOnly || ch.isHd)
        }

        // Category counts (scoped to selected country if chosen)
        val countryScoped = if (sel.country == "all") {
            baseChannels
        } else {
            baseChannels.filter { it.country.equals(sel.country, ignoreCase = true) }
        }
        val categoryCounts = LinkedHashMap<String, Int>()
        countryScoped.forEach { ch ->
            val key = ch.category.lowercase().ifBlank { "general" }
            categoryCounts[key] = (categoryCounts[key] ?: 0) + 1
        }
        val categories = buildList {
            add(TvCategory(id = "all", name = "All Categories", channelCount = countryScoped.size))
            categoryCounts.entries
                .sortedByDescending { it.value }
                .forEach { (id, count) ->
                    add(TvCategory(id = id, name = id.replaceFirstChar { it.uppercase() }, channelCount = count))
                }
        }

        // Country counts across entire base catalog
        val countryCounts = LinkedHashMap<String, Int>()
        baseChannels.forEach { ch ->
            val code = ch.country.trim().uppercase().ifBlank { "INT" }
            countryCounts[code] = (countryCounts[code] ?: 0) + 1
        }
        val countries = buildList {
            add(TvCountry(code = "all", name = "All Countries", flag = "🌍", channelCount = baseChannels.size))
            countryCounts.entries
                .sortedByDescending { it.value }
                .forEach { (code, count) ->
                    add(
                        TvCountry(
                            code = code,
                            name = countryCodeToName(code),
                            flag = countryCodeToFlag(code),
                            channelCount = count
                        )
                    )
                }
        }

        val query = sel.query.trim().lowercase()
        val filtered = baseChannels.filter { ch ->
            val matchesCountry = sel.country == "all" || ch.country.equals(sel.country, ignoreCase = true)
            val matchesCat = sel.category == "all" || ch.category.equals(sel.category, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                ch.name.lowercase().contains(query) ||
                ch.country.lowercase().contains(query) ||
                ch.countryName.lowercase().contains(query) ||
                ch.category.lowercase().contains(query) ||
                ch.network.lowercase().contains(query)
            matchesCountry && matchesCat && matchesQuery
        }

        val byId = dataSlice.channels.associateBy { it.id }
        val favSet = dataSlice.favIds.toSet()
        val favChannels = dataSlice.favIds.mapNotNull { byId[it] }
        val recentChannels = dataSlice.recentIds.mapNotNull { byId[it] }

        val featured = recentChannels.firstOrNull()
            ?: favChannels.firstOrNull()
            ?: filtered.firstOrNull { it.logoUrl.isNotBlank() && it.isHd }
            ?: baseChannels.firstOrNull { it.logoUrl.isNotBlank() && it.isHd }
            ?: baseChannels.firstOrNull()

        val resolvedSync = if (dataSlice.sync is CatalogSyncState.Idle && dataSlice.channels.isNotEmpty()) {
            CatalogSyncState.Ready(dataSlice.channels.size, pref.lastSyncedAt)
        } else {
            dataSlice.sync
        }

        ShreyankUiState(
            authState = authSlice.auth,
            savedProfiles = authSlice.profiles,
            activeTab = sel.tab,
            selectedCategory = sel.category,
            selectedCountry = sel.country,
            searchQuery = sel.query,
            hdOnly = pref.hdOnly,
            hideGeoBlocked = pref.hideGeoBlocked,
            aspectMode = pref.aspectMode,
            syncState = resolvedSync,
            allChannels = baseChannels,
            filteredChannels = filtered,
            featuredChannel = featured,
            categories = categories,
            countries = countries,
            favoriteIds = favSet,
            favoriteChannels = favChannels,
            recentChannels = recentChannels,
            playlists = dataSlice.playlists,
            activePlayerChannel = sel.player,
            authError = authSlice.error,
            authBusy = authSlice.busy,
            playlistStatusMessage = playlistUi.first,
            isAddingPlaylist = playlistUi.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShreyankUiState()
    )

    init {
        viewModelScope.launch {
            val cachedCount = iptvRepository.getCachedChannelCount()
            val prefSnap = prefs.snapshot.first()
            // Auto-upgrade older smaller cache to the expanded 6,000+ global catalog
            if (cachedCount == 0 || prefSnap.catalogVersion < IptvRepository.CURRENT_CATALOG_VERSION) {
                refreshCatalog()
            }
        }
    }

    fun selectTab(tab: NavTab) {
        _activeTab.value = tab
    }

    fun selectCategory(categoryId: String, navigateToGrid: Boolean = false) {
        _selectedCategory.value = categoryId
        if (navigateToGrid) {
            _activeTab.value = NavTab.LIVE
        }
    }

    fun selectCountry(countryCode: String, navigateToGrid: Boolean = false) {
        _selectedCountry.value = countryCode
        if (navigateToGrid) {
            _selectedCategory.value = "all"
            _activeTab.value = NavTab.LIVE
        }
    }

    fun resetFilters() {
        _selectedCategory.value = "all"
        _selectedCountry.value = "all"
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleHdOnly(enabled: Boolean) {
        viewModelScope.launch { prefs.setHdOnly(enabled) }
    }

    fun toggleHideGeoBlocked(enabled: Boolean) {
        viewModelScope.launch { prefs.setHideGeoBlocked(enabled) }
    }

    fun cycleAspectMode() {
        val current = uiState.value.aspectMode
        val values = AspectMode.entries
        val next = values[(values.indexOf(current) + 1) % values.size]
        viewModelScope.launch { prefs.setAspectMode(next) }
    }

    fun refreshCatalog() {
        if (_syncState.value is CatalogSyncState.Syncing) return
        viewModelScope.launch {
            _syncState.value = CatalogSyncState.Syncing("Connecting to iptv-org.github.io…")
            val result = iptvRepository.syncIptvOrg { stage ->
                _syncState.value = CatalogSyncState.Syncing(stage)
            }
            result.fold(
                onSuccess = { count ->
                    _syncState.value = CatalogSyncState.Ready(count, System.currentTimeMillis())
                },
                onFailure = { error ->
                    val hasCached = iptvRepository.getCachedChannelCount() > 0
                    _syncState.value = CatalogSyncState.Error(
                        message = error.localizedMessage ?: "Unable to reach iptv-org.github.io",
                        hasCachedData = hasCached
                    )
                }
            )
        }
    }

    fun playChannel(channel: TvChannel) {
        _activePlayerChannel.value = channel
        val uid = (uiState.value.authState as? AuthState.SignedIn)?.profile?.id ?: return
        viewModelScope.launch {
            iptvRepository.recordWatch(uid, channel.id)
        }
    }

    fun closePlayer() {
        _activePlayerChannel.value = null
    }

    fun zapNextChannel() {
        val pool = uiState.value.filteredChannels.ifEmpty { uiState.value.allChannels }
        val current = _activePlayerChannel.value ?: return
        if (pool.isEmpty()) return
        val idx = pool.indexOfFirst { it.id == current.id }
        val next = if (idx >= 0) pool[(idx + 1) % pool.size] else pool.first()
        playChannel(next)
    }

    fun zapPreviousChannel() {
        val pool = uiState.value.filteredChannels.ifEmpty { uiState.value.allChannels }
        val current = _activePlayerChannel.value ?: return
        if (pool.isEmpty()) return
        val idx = pool.indexOfFirst { it.id == current.id }
        val prev = if (idx >= 0) pool[(idx - 1 + pool.size) % pool.size] else pool.last()
        playChannel(prev)
    }

    fun toggleFavorite(channelId: String) {
        val uid = (uiState.value.authState as? AuthState.SignedIn)?.profile?.id ?: return
        viewModelScope.launch {
            iptvRepository.toggleFavorite(uid, channelId)
        }
    }

    fun clearHistory() {
        val uid = (uiState.value.authState as? AuthState.SignedIn)?.profile?.id ?: return
        viewModelScope.launch {
            iptvRepository.clearHistory(uid)
        }
    }

    fun signIn(username: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val res = authRepository.signIn(username, password)
            _authBusy.value = false
            res.onFailure { _authError.value = it.message ?: "Sign-in failed." }
        }
    }

    fun register(displayName: String, username: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val res = authRepository.register(displayName, username, password)
            _authBusy.value = false
            res.onFailure { _authError.value = it.message ?: "Account creation failed." }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _authError.value = null
            authRepository.continueAsGuest()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun updateDisplayName(newName: String) {
        val uid = (uiState.value.authState as? AuthState.SignedIn)?.profile?.id ?: return
        if (uid == AuthRepository.GUEST_USER_ID) return
        viewModelScope.launch {
            authRepository.updateDisplayName(uid, newName)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _activePlayerChannel.value = null
            _activeTab.value = NavTab.HOME
            authRepository.signOut()
        }
    }

    fun addCustomPlaylist(name: String, url: String) {
        if (_isAddingPlaylist.value) return
        viewModelScope.launch {
            _isAddingPlaylist.value = true
            _playlistStatusMessage.value = null
            val result = iptvRepository.addCustomPlaylist(name, url)
            _isAddingPlaylist.value = false
            result.fold(
                onSuccess = { count ->
                    _playlistStatusMessage.value = "Imported $count channels successfully."
                },
                onFailure = { err ->
                    _playlistStatusMessage.value = err.message ?: "Failed to import playlist."
                }
            )
        }
    }

    fun deleteCustomPlaylist(sourceId: String) {
        viewModelScope.launch {
            iptvRepository.deleteCustomPlaylist(sourceId)
            _playlistStatusMessage.value = "Removed playlist."
        }
    }

    fun clearPlaylistMessage() {
        _playlistStatusMessage.value = null
    }

    private data class AuthSlice(
        val auth: AuthState,
        val profiles: List<UserProfile>,
        val error: String?,
        val busy: Boolean
    )

    private data class SelectionSlice(
        val tab: NavTab,
        val category: String,
        val country: String,
        val query: String,
        val player: TvChannel?
    )

    private data class DataSlice(
        val channels: List<TvChannel>,
        val favIds: List<String>,
        val recentIds: List<String>,
        val playlists: List<PlaylistSource>,
        val sync: CatalogSyncState
    )
}
