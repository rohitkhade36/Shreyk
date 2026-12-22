package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ShreyankDao {

    @Query("SELECT * FROM cached_channels ORDER BY sortPriority DESC, name ASC")
    fun observeAllChannels(): Flow<List<CachedChannelEntity>>

    @Query("SELECT COUNT(*) FROM cached_channels")
    suspend fun getChannelCount(): Int

    @Query("DELETE FROM cached_channels WHERE sourcePlaylistId = :sourceId")
    suspend fun deleteChannelsBySource(sourceId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<CachedChannelEntity>)

    @Transaction
    suspend fun replaceChannelsForSource(sourceId: String, channels: List<CachedChannelEntity>) {
        deleteChannelsBySource(sourceId)
        channels.chunked(500).forEach { chunk ->
            insertChannels(chunk)
        }
    }

    @Query("SELECT channelId FROM favorites WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeFavoriteIds(userId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND channelId = :channelId")
    suspend fun removeFavorite(userId: String, channelId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND channelId = :channelId)")
    suspend fun isFavorite(userId: String, channelId: String): Boolean

    @Query("SELECT channelId FROM watch_history WHERE userId = :userId ORDER BY watchedAt DESC LIMIT 30")
    fun observeRecentChannelIds(userId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchHistory(entry: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE userId = :userId")
    suspend fun clearWatchHistory(userId: String)

    @Query("SELECT * FROM user_accounts ORDER BY createdAt ASC")
    fun observeAccounts(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findAccountByUsername(username: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun findAccountById(id: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET displayName = :displayName WHERE id = :id")
    suspend fun updateDisplayName(id: String, displayName: String)

    @Query("SELECT * FROM playlist_sources ORDER BY lastSyncedAt DESC")
    fun observePlaylists(): Flow<List<PlaylistSourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistSourceEntity)

    @Query("DELETE FROM playlist_sources WHERE id = :id")
    suspend fun deletePlaylist(id: String)
}
