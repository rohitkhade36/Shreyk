package com.example.data.repository

import com.example.data.local.CachedChannelEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.PlaylistSourceEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.ShreyankDao
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.PlaylistSource
import com.example.data.model.TvChannel
import com.example.data.remote.IptvOrgClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class IptvRepository(
    private val dao: ShreyankDao,
    private val prefs: SessionPreferences,
    val client: IptvOrgClient = IptvOrgClient()
) {
    val allChannels: Flow<List<TvChannel>> = dao.observeAllChannels().map { list ->
        list.map { it.toDomain() }
    }

    val playlists: Flow<List<PlaylistSource>> = dao.observePlaylists().map { list ->
        list.map {
            PlaylistSource(
                id = it.id,
                name = it.name,
                url = it.url,
                channelCount = it.channelCount,
                lastSyncedAt = it.lastSyncedAt
            )
        }
    }

    fun observeFavoriteIds(userId: String): Flow<List<String>> = dao.observeFavoriteIds(userId)

    fun observeRecentChannelIds(userId: String): Flow<List<String>> = dao.observeRecentChannelIds(userId)

    suspend fun getCachedChannelCount(): Int = dao.getChannelCount()

    suspend fun syncIptvOrg(onProgress: (String) -> Unit = {}): Result<Int> {
        return try {
            val channels = client.fetchIptvOrgCatalog(onProgress)
            dao.replaceChannelsForSource("iptv-org", channels)
            val now = System.currentTimeMillis()
            dao.upsertPlaylist(
                PlaylistSourceEntity(
                    id = "iptv-org",
                    name = "iptv-org Global Directory",
                    url = IptvOrgClient.API_STREAMS,
                    channelCount = channels.size,
                    lastSyncedAt = now
                )
            )
            prefs.setLastSyncedAt(now)
            prefs.setCatalogVersion(CURRENT_CATALOG_VERSION)
            Result.success(channels.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val CURRENT_CATALOG_VERSION = 2
    }

    suspend fun addCustomPlaylist(name: String, url: String): Result<Int> {
        val cleanName = name.trim().ifBlank { "Custom M3U" }
        val cleanUrl = url.trim()
        val id = "m3u_${UUID.randomUUID().toString().take(8)}"
        return try {
            val channels = client.fetchM3uPlaylist(cleanUrl, id)
            dao.replaceChannelsForSource(id, channels)
            dao.upsertPlaylist(
                PlaylistSourceEntity(
                    id = id,
                    name = cleanName,
                    url = cleanUrl,
                    channelCount = channels.size,
                    lastSyncedAt = System.currentTimeMillis()
                )
            )
            Result.success(channels.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomPlaylist(sourceId: String) {
        if (sourceId == "iptv-org") return
        dao.deleteChannelsBySource(sourceId)
        dao.deletePlaylist(sourceId)
    }

    suspend fun toggleFavorite(userId: String, channelId: String) {
        if (dao.isFavorite(userId, channelId)) {
            dao.removeFavorite(userId, channelId)
        } else {
            dao.addFavorite(FavoriteEntity(userId, channelId, System.currentTimeMillis()))
        }
    }

    suspend fun recordWatch(userId: String, channelId: String) {
        dao.upsertWatchHistory(WatchHistoryEntity(userId, channelId, System.currentTimeMillis()))
    }

    suspend fun clearHistory(userId: String) {
        dao.clearWatchHistory(userId)
    }

    private fun CachedChannelEntity.toDomain() = TvChannel(
        id = id,
        name = name,
        streamUrl = streamUrl,
        logoUrl = logoUrl,
        category = category,
        country = country,
        quality = quality,
        referrer = referrer,
        userAgent = userAgent,
        network = network,
        isGeoBlocked = isGeoBlocked,
        sourcePlaylistId = sourcePlaylistId
    )
}
