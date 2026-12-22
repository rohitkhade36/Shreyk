package com.example.data.model

import java.util.Locale

data class TvChannel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String = "",
    val category: String = "general",
    val country: String = "",
    val quality: String = "",
    val referrer: String = "",
    val userAgent: String = "",
    val network: String = "",
    val isGeoBlocked: Boolean = false,
    val sourcePlaylistId: String = "iptv-org"
) {
    val displayCategory: String
        get() = category.replaceFirstChar { it.uppercase() }.ifBlank { "General" }

    val countryName: String
        get() = countryCodeToName(country)

    val countryFlag: String
        get() = countryCodeToFlag(country)

    val qualityRank: Int
        get() = when {
            quality.contains("2160") || quality.contains("4k", ignoreCase = true) -> 4
            quality.contains("1080") -> 3
            quality.contains("720") -> 2
            quality.contains("576") || quality.contains("480") -> 1
            else -> 0
        }

    val isHd: Boolean
        get() = qualityRank >= 2

    val initials: String
        get() {
            val words = name.split(" ", "-", "_", ".").filter { it.isNotBlank() }
            return when {
                words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
                words.size == 1 && words[0].length >= 2 -> words[0].take(2).uppercase()
                words.size == 1 -> words[0].first().uppercase()
                else -> "TV"
            }
        }
}

data class TvCategory(
    val id: String,
    val name: String,
    val channelCount: Int = 0
)

data class TvCountry(
    val code: String,
    val name: String,
    val flag: String,
    val channelCount: Int = 0
)

data class UserProfile(
    val id: String,
    val displayName: String,
    val username: String,
    val isGuest: Boolean = false,
    val createdAt: Long = 0L
)

data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val channelCount: Int = 0,
    val lastSyncedAt: Long = 0L
)

enum class AspectMode(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    ZOOM("Zoom")
}

sealed interface CatalogSyncState {
    data object Idle : CatalogSyncState
    data class Syncing(val stage: String) : CatalogSyncState
    data class Ready(val totalChannels: Int, val lastSyncedAt: Long) : CatalogSyncState
    data class Error(val message: String, val hasCachedData: Boolean) : CatalogSyncState
}

enum class NavTab(val label: String) {
    HOME("Home"),
    LIVE("Live Grid"),
    CATEGORIES("Countries"),
    FAVORITES("Favorites"),
    SEARCH("Search"),
    PROFILE("Profile")
}

fun countryCodeToFlag(code: String): String {
    val clean = code.trim().uppercase()
    if (clean.length != 2 || !clean[0].isLetter() || !clean[1].isLetter()) return "🌍"
    val first = Character.codePointAt(clean, 0) - 0x41 + 0x1F1E6
    val second = Character.codePointAt(clean, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}

fun countryCodeToName(code: String): String {
    val clean = code.trim().uppercase()
    if (clean.isBlank() || clean == "ALL") return "All Countries"
    if (clean == "INT" || clean == "GLOBAL") return "International"
    if (clean == "UK") return "United Kingdom"
    return runCatching {
        Locale.Builder().setRegion(clean).build().getDisplayCountry(Locale.ENGLISH)
            .ifBlank { clean }
    }.getOrDefault(clean)
}
