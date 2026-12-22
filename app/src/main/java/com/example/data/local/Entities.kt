package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_channels")
data class CachedChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String,
    val category: String,
    val country: String,
    val quality: String,
    val referrer: String,
    val userAgent: String,
    val network: String,
    val isGeoBlocked: Boolean,
    val sourcePlaylistId: String,
    val sortPriority: Int
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "channelId"]
)
data class FavoriteEntity(
    val userId: String,
    val channelId: String,
    val addedAt: Long
)

@Entity(
    tableName = "watch_history",
    primaryKeys = ["userId", "channelId"]
)
data class WatchHistoryEntity(
    val userId: String,
    val channelId: String,
    val watchedAt: Long
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long
)

@Entity(tableName = "playlist_sources")
data class PlaylistSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val channelCount: Int,
    val lastSyncedAt: Long
)
