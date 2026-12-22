package com.example.data.remote

import android.util.JsonReader
import android.util.JsonToken
import com.example.data.local.CachedChannelEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class IptvOrgClient(
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    companion object {
        const val API_STREAMS = "https://iptv-org.github.io/api/streams.json"
        const val API_CHANNELS = "https://iptv-org.github.io/api/channels.json"
        const val API_LOGOS = "https://iptv-org.github.io/api/logos.json"
        const val DEFAULT_USER_AGENT = "ShreyankTV/1.0 (Android TV; Media3)"
    }

    private data class StreamCandidate(
        val url: String,
        val quality: String,
        val referrer: String,
        val userAgent: String,
        val isGeoBlocked: Boolean,
        val score: Int
    )

    private data class LogoCandidate(
        val url: String,
        val score: Int
    )

    private data class ChannelMeta(
        val id: String,
        val name: String,
        val country: String,
        val category: String,
        val network: String
    )

    suspend fun fetchIptvOrgCatalog(
        onProgress: (String) -> Unit = {}
    ): List<CachedChannelEntity> = withContext(Dispatchers.IO) {
        onProgress("Fetching live stream directory…")
        val streamsMap = fetchStreamsMap()

        onProgress("Fetching channel artwork…")
        val logosMap = runCatching { fetchLogosMap(streamsMap.keys) }.getOrDefault(emptyMap())

        onProgress("Building Smart TV channel guide…")
        val channels = fetchAndJoinChannels(streamsMap, logosMap)

        if (channels.isEmpty()) {
            error("No playable channels returned from iptv-org.")
        }
        channels
    }

    private fun fetchStreamsMap(): Map<String, StreamCandidate> {
        val request = Request.Builder()
            .url(API_STREAMS)
            .header("User-Agent", DEFAULT_USER_AGENT)
            .build()

        val result = HashMap<String, StreamCandidate>(4096)
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("iptv-org streams returned HTTP ${response.code}")
            }
            val body = response.body ?: error("Empty streams response")
            JsonReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    var channelId = ""
                    var url = ""
                    var quality = ""
                    var referrer = ""
                    var userAgent = ""
                    var isGeoBlocked = false

                    reader.beginObject()
                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "channel" -> channelId = reader.nextNullableString()
                            "url" -> url = reader.nextNullableString()
                            "quality" -> quality = reader.nextNullableString()
                            "referrer" -> referrer = reader.nextNullableString()
                            "user_agent" -> userAgent = reader.nextNullableString()
                            "labels" -> {
                                if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        val label = reader.nextNullableString()
                                        if (label.contains("geo", ignoreCase = true)) {
                                            isGeoBlocked = true
                                        }
                                    }
                                    reader.endArray()
                                } else {
                                    reader.skipValue()
                                }
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()

                    if (channelId.isNotBlank() && isValidStreamUrl(url)) {
                        val score = computeStreamScore(url, quality, isGeoBlocked)
                        val existing = result[channelId]
                        if (existing == null || score > existing.score) {
                            result[channelId] = StreamCandidate(
                                url = url,
                                quality = quality,
                                referrer = referrer,
                                userAgent = userAgent,
                                isGeoBlocked = isGeoBlocked,
                                score = score
                            )
                        }
                    }
                }
                reader.endArray()
            }
        }
        return result
    }

    private fun fetchLogosMap(neededChannelIds: Set<String>): Map<String, String> {
        val request = Request.Builder()
            .url(API_LOGOS)
            .header("User-Agent", DEFAULT_USER_AGENT)
            .build()

        val bestLogos = HashMap<String, LogoCandidate>(neededChannelIds.size)
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyMap()
            val body = response.body ?: return emptyMap()
            JsonReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    var channelId = ""
                    var url = ""
                    var format = ""
                    var inUse = true

                    reader.beginObject()
                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "channel" -> channelId = reader.nextNullableString()
                            "url" -> url = reader.nextNullableString()
                            "format" -> format = reader.nextNullableString()
                            "in_use" -> {
                                inUse = if (reader.peek() == JsonToken.BOOLEAN) {
                                    reader.nextBoolean()
                                } else {
                                    reader.skipValue()
                                    true
                                }
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()

                    if (channelId in neededChannelIds && url.startsWith("http", ignoreCase = true)) {
                        val score = (if (inUse) 10 else 0) +
                            (if (url.startsWith("https", ignoreCase = true)) 5 else 0) +
                            when (format.uppercase()) {
                                "PNG" -> 6
                                "WEBP" -> 5
                                "JPG", "JPEG" -> 4
                                "SVG" -> 2
                                else -> 1
                            }
                        val existing = bestLogos[channelId]
                        if (existing == null || score > existing.score) {
                            bestLogos[channelId] = LogoCandidate(url, score)
                        }
                    }
                }
                reader.endArray()
            }
        }
        return bestLogos.mapValues { it.value.url }
    }

    private fun fetchAndJoinChannels(
        streamsMap: Map<String, StreamCandidate>,
        logosMap: Map<String, String>
    ): List<CachedChannelEntity> {
        val request = Request.Builder()
            .url(API_CHANNELS)
            .header("User-Agent", DEFAULT_USER_AGENT)
            .build()

        val joined = ArrayList<CachedChannelEntity>(2400)
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("iptv-org channels returned HTTP ${response.code}")
            }
            val body = response.body ?: error("Empty channels response")
            JsonReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    var id = ""
                    var name = ""
                    var network = ""
                    var country = ""
                    var primaryCategory = "general"
                    var isNsfw = false
                    var isClosed = false

                    reader.beginObject()
                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "id" -> id = reader.nextNullableString()
                            "name" -> name = reader.nextNullableString()
                            "network" -> network = reader.nextNullableString()
                            "country" -> country = reader.nextNullableString()
                            "is_nsfw" -> {
                                isNsfw = if (reader.peek() == JsonToken.BOOLEAN) {
                                    reader.nextBoolean()
                                } else {
                                    reader.skipValue()
                                    false
                                }
                            }
                            "closed" -> {
                                isClosed = if (reader.peek() == JsonToken.NULL) {
                                    reader.nextNull()
                                    false
                                } else {
                                    reader.skipValue()
                                    true
                                }
                            }
                            "categories" -> {
                                if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                                    reader.beginArray()
                                    var first = true
                                    while (reader.hasNext()) {
                                        val cat = reader.nextNullableString()
                                        if (first && cat.isNotBlank()) {
                                            primaryCategory = cat.lowercase()
                                            first = false
                                        }
                                    }
                                    reader.endArray()
                                } else {
                                    reader.skipValue()
                                }
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()

                    val stream = streamsMap[id] ?: continue
                    if (isNsfw || isClosed || name.isBlank()) continue

                    val logoUrl = logosMap[id].orEmpty()
                    val priority = stream.score +
                        (if (logoUrl.isNotBlank()) 18 else 0) +
                        (if (primaryCategory in PRIORITY_CATEGORIES) 6 else 0) +
                        (if (country.uppercase() in FEATURED_COUNTRIES) 4 else 0)

                    joined.add(
                        CachedChannelEntity(
                            id = id,
                            name = name.trim(),
                            streamUrl = stream.url,
                            logoUrl = logoUrl,
                            category = primaryCategory,
                            country = country.uppercase(),
                            quality = stream.quality,
                            referrer = stream.referrer,
                            userAgent = stream.userAgent,
                            network = network,
                            isGeoBlocked = stream.isGeoBlocked,
                            sourcePlaylistId = "iptv-org",
                            sortPriority = priority
                        )
                    )
                }
                reader.endArray()
            }
        }

        // Balance variety: keep top 1,800 playable channels sorted by stream reliability & metadata richness
        return joined
            .sortedWith(compareByDescending<CachedChannelEntity> { it.sortPriority }.thenBy { it.name })
            .take(1800)
    }

    suspend fun fetchM3uPlaylist(
        playlistUrl: String,
        sourceId: String
    ): List<CachedChannelEntity> = withContext(Dispatchers.IO) {
        val cleanUrl = playlistUrl.trim()
        require(cleanUrl.startsWith("http://", ignoreCase = true) || cleanUrl.startsWith("https://", ignoreCase = true)) {
            "Playlist URL must start with http:// or https://"
        }

        val request = Request.Builder()
            .url(cleanUrl)
            .header("User-Agent", DEFAULT_USER_AGENT)
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Playlist returned HTTP ${response.code}")
            }
            val text = response.body?.string().orEmpty()
            parseM3u(text, sourceId)
        }
    }

    private fun parseM3u(content: String, sourceId: String): List<CachedChannelEntity> {
        val channels = ArrayList<CachedChannelEntity>()
        val lines = content.lineSequence()
        var pendingName = ""
        var pendingLogo = ""
        var pendingCategory = "general"
        var pendingCountry = ""
        var pendingId = ""
        var pendingReferrer = ""
        var pendingUserAgent = ""
        var index = 0

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    pendingLogo = extractAttr(line, "tvg-logo")
                    pendingCategory = extractAttr(line, "group-title")
                        .substringBefore(";")
                        .trim()
                        .lowercase()
                        .ifBlank { "general" }
                    pendingCountry = extractAttr(line, "tvg-country").uppercase()
                    pendingId = extractAttr(line, "tvg-id")
                    pendingName = line.substringAfterLast(",").trim()
                    pendingReferrer = ""
                    pendingUserAgent = ""
                }
                line.startsWith("#EXTVLCOPT:http-referrer=", ignoreCase = true) -> {
                    pendingReferrer = line.substringAfter("=").trim()
                }
                line.startsWith("#EXTVLCOPT:http-user-agent=", ignoreCase = true) -> {
                    pendingUserAgent = line.substringAfter("=").trim()
                }
                !line.startsWith("#") && isValidStreamUrl(line) -> {
                    val safeName = pendingName.ifBlank { "Channel ${index + 1}" }
                    val entityId = if (pendingId.isNotBlank()) {
                        "${sourceId}_$pendingId"
                    } else {
                        "${sourceId}_${index}_${safeName.hashCode()}"
                    }
                    val quality = QUALITY_REGEX.find(safeName)?.value.orEmpty()
                    channels.add(
                        CachedChannelEntity(
                            id = entityId,
                            name = safeName,
                            streamUrl = line,
                            logoUrl = pendingLogo,
                            category = pendingCategory,
                            country = pendingCountry,
                            quality = quality,
                            referrer = pendingReferrer,
                            userAgent = pendingUserAgent,
                            network = "",
                            isGeoBlocked = false,
                            sourcePlaylistId = sourceId,
                            sortPriority = 100 + (if (line.startsWith("https")) 5 else 0) +
                                (if (pendingLogo.isNotBlank()) 10 else 0)
                        )
                    )
                    index++
                    pendingName = ""
                    pendingLogo = ""
                    pendingId = ""
                    pendingReferrer = ""
                    pendingUserAgent = ""
                    if (channels.size >= 3000) break
                }
            }
        }
        if (channels.isEmpty()) {
            error("No valid stream URLs found in playlist.")
        }
        return channels
    }

    private fun extractAttr(line: String, attrName: String): String {
        val pattern = Regex("""$attrName="([^"]*)"""", RegexOption.IGNORE_CASE)
        return pattern.find(line)?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun isValidStreamUrl(url: String): Boolean {
        val lower = url.lowercase()
        return (lower.startsWith("https://") || lower.startsWith("http://")) &&
            !lower.endsWith(".html") &&
            !lower.endsWith(".php")
    }

    private fun computeStreamScore(url: String, quality: String, isGeoBlocked: Boolean): Int {
        var score = 0
        if (url.startsWith("https://", ignoreCase = true)) score += 16
        if (url.contains(".m3u8", ignoreCase = true)) score += 12
        if (!isGeoBlocked) score += 14
        score += when {
            quality.contains("2160") || quality.contains("4k", ignoreCase = true) -> 16
            quality.contains("1080") -> 14
            quality.contains("720") -> 10
            quality.contains("576") || quality.contains("480") -> 5
            else -> 3
        }
        return score
    }

    private fun JsonReader.nextNullableString(): String {
        return when (peek()) {
            JsonToken.STRING -> nextString()
            JsonToken.NULL -> {
                nextNull()
                ""
            }
            JsonToken.NUMBER -> nextString()
            JsonToken.BOOLEAN -> nextBoolean().toString()
            else -> {
                skipValue()
                ""
            }
        }
    }

    private val QUALITY_REGEX = Regex("""(2160p|1080p|720p|480p|4K)""", RegexOption.IGNORE_CASE)

    private val PRIORITY_CATEGORIES = setOf(
        "news", "movies", "sports", "entertainment", "documentary", "music", "kids", "science"
    )

    private val FEATURED_COUNTRIES = setOf(
        "IN", "US", "GB", "CA", "AU", "PK", "BD", "AE", "SA", "SG", "MY",
        "DE", "FR", "IT", "ES", "PT", "NL", "BR", "MX", "JP", "KR", "ZA", "NG", "PH", "ID"
    )
}
