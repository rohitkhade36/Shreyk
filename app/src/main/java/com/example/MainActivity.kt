package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.Coil
import coil.ImageLoader
import coil.decode.SvgDecoder
import com.example.data.model.NavTab
import com.example.data.repository.AuthState
import com.example.ui.components.TvNavigationShell
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ChannelGridScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ShreyankTVTheme
import com.example.ui.theme.TvObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Register Coil ImageLoader with SVG support for iptv-org channel logos
        val imageLoader = ImageLoader.Builder(this)
            .components {
                add(SvgDecoder.Factory())
            }
            .crossfade(true)
            .build()
        Coil.setImageLoader(imageLoader)

        setContent {
            ShreyankTVTheme {
                val vm: MainViewModel = viewModel()
                ShreyankTvApp(viewModel = vm)
            }
        }
    }
}

@Composable
private fun ShreyankTvApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAuthOverlay by remember { mutableStateOf(false) }

    val currentUserId = (state.authState as? AuthState.SignedIn)?.profile?.id
    LaunchedEffect(currentUserId) {
        if (currentUserId != null && currentUserId != com.example.data.repository.AuthRepository.GUEST_USER_ID) {
            showAuthOverlay = false
        }
    }

    // Full-screen player overlays everything when active
    val activePlayerChannel = state.activePlayerChannel
    if (activePlayerChannel != null) {
        PlayerScreen(
            channel = activePlayerChannel,
            guideChannels = state.filteredChannels.ifEmpty { state.allChannels },
            favoriteIds = state.favoriteIds,
            aspectMode = state.aspectMode,
            okHttpClient = viewModel.okHttpClient,
            onClose = viewModel::closePlayer,
            onPreviousChannel = viewModel::zapPreviousChannel,
            onNextChannel = viewModel::zapNextChannel,
            onSelectChannel = viewModel::playChannel,
            onToggleFavorite = viewModel::toggleFavorite,
            onCycleAspectMode = viewModel::cycleAspectMode
        )
        return
    }

    if (showAuthOverlay) {
        BackHandler { showAuthOverlay = false }
        AuthScreen(
            savedProfiles = state.savedProfiles,
            errorMessage = state.authError,
            isBusy = state.authBusy,
            onSignIn = viewModel::signIn,
            onRegister = viewModel::register,
            onContinueGuest = {
                viewModel.continueAsGuest()
                showAuthOverlay = false
            },
            onClearError = viewModel::clearAuthError
        )
        return
    }

    when (val auth = state.authState) {
        is AuthState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TvObsidian),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        }
        is AuthState.SignedOut, is AuthState.SignedIn -> {
            val activeProfile = (auth as? AuthState.SignedIn)?.profile ?: com.example.data.model.UserProfile(
                id = com.example.data.repository.AuthRepository.GUEST_USER_ID,
                displayName = "Viewer",
                username = "guest",
                isGuest = true
            )

            // Back button on non-Home tabs returns cleanly to Home
            if (state.activeTab != NavTab.HOME) {
                BackHandler {
                    viewModel.selectTab(NavTab.HOME)
                }
            }

            TvNavigationShell(
                activeTab = state.activeTab,
                profile = activeProfile,
                onSelectTab = viewModel::selectTab
            ) { isExpandedTv ->
                when (state.activeTab) {
                    NavTab.HOME -> HomeScreen(
                        state = state,
                        isExpandedTv = isExpandedTv,
                        onPlayChannel = viewModel::playChannel,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSelectCategory = { catId ->
                            viewModel.selectCategory(catId, navigateToGrid = true)
                        },
                        onSelectCountry = { code ->
                            viewModel.selectCountry(code, navigateToGrid = true)
                        },
                        onNavigateTab = viewModel::selectTab,
                        onRefresh = viewModel::refreshCatalog
                    )
                    NavTab.LIVE -> ChannelGridScreen(
                        state = state,
                        favoritesOnly = false,
                        isExpandedTv = isExpandedTv,
                        onPlayChannel = viewModel::playChannel,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSelectCategory = { catId ->
                            viewModel.selectCategory(catId, navigateToGrid = false)
                        },
                        onSelectCountry = { code ->
                            viewModel.selectCountry(code, navigateToGrid = false)
                        },
                        onToggleHdOnly = viewModel::toggleHdOnly,
                        onResetFilters = viewModel::resetFilters,
                        onRefresh = viewModel::refreshCatalog
                    )
                    NavTab.CATEGORIES -> CategoriesScreen(
                        countries = state.countries,
                        categories = state.categories,
                        selectedCountry = state.selectedCountry,
                        isExpandedTv = isExpandedTv,
                        onSelectCountry = { code ->
                            viewModel.selectCountry(code, navigateToGrid = true)
                        },
                        onSelectCategory = { catId ->
                            viewModel.selectCategory(catId, navigateToGrid = true)
                        }
                    )
                    NavTab.FAVORITES -> ChannelGridScreen(
                        state = state,
                        favoritesOnly = true,
                        isExpandedTv = isExpandedTv,
                        onPlayChannel = viewModel::playChannel,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSelectCategory = {},
                        onSelectCountry = {},
                        onToggleHdOnly = {},
                        onResetFilters = {},
                        onRefresh = viewModel::refreshCatalog
                    )
                    NavTab.SEARCH -> SearchScreen(
                        state = state,
                        isExpandedTv = isExpandedTv,
                        onQueryChange = viewModel::updateSearchQuery,
                        onPlayChannel = viewModel::playChannel,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                    NavTab.PROFILE -> ProfileSettingsScreen(
                        profile = activeProfile,
                        state = state,
                        isExpandedTv = isExpandedTv,
                        onToggleHdOnly = viewModel::toggleHdOnly,
                        onToggleHideGeoBlocked = viewModel::toggleHideGeoBlocked,
                        onRefreshCatalog = viewModel::refreshCatalog,
                        onClearHistory = viewModel::clearHistory,
                        onAddPlaylist = viewModel::addCustomPlaylist,
                        onDeletePlaylist = viewModel::deleteCustomPlaylist,
                        onOpenAuth = {
                            viewModel.clearAuthError()
                            showAuthOverlay = true
                        },
                        onSignOut = viewModel::signOut
                    )
                }
            }
        }
    }
}
