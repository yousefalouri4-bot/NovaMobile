package com.nova.mobile.data.remote.stremio

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Result
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.Video
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

class StremioApi(
    private val httpClient: HttpClient
) {
    suspend fun fetchManifest(manifestUrl: String): Result<Addon> = Result.catching {
        val normalized = normalizeManifestUrl(manifestUrl)
        val response = httpClient.get(normalized)
        if (!response.status.isSuccess()) error("HTTP ${response.status.value}")
        val dto = response.body<StremioManifestDto>()
        val baseUrl = normalized.substringBefore("/manifest.json")
        dto.toAddon(baseUrl) ?: error("Invalid manifest: missing id")
    }

    suspend fun fetchCatalog(
        addon: Addon,
        type: ContentType,
        catalogId: String,
        extra: Map<String, String> = emptyMap(),
        skip: Int = 0
    ): Result<List<MediaItem>> = Result.catching {
        val url = buildString {
            append(addon.baseUrl.trimEnd('/'))
            append("/catalog/")
            append(type.stremioType)
            append("/")
            append(addon.id)
            append("/")
            append(catalogId)
            append(".json")
        }
        val response = httpClient.get(url) {
            extra.forEach { (k, v) -> parameter(k, v) }
            parameter("skip", skip)
        }
        if (!response.status.isSuccess()) error("HTTP ${response.status.value}")
        val body = response.body<StremioMetasResponseDto>()
        body.metas.mapNotNull { it.toMediaItem(addon.id) }
    }

    suspend fun search(
        addons: List<Addon>,
        query: String,
        type: ContentType? = null
    ): Result<List<MediaItem>> = Result.catching {
        if (addons.isEmpty()) emptyList()
        else {
            val supported = if (type == null) addons
                            else addons.filter { it.types.any { t -> t.equals(type.stremioType, ignoreCase = true) } }
            supported.flatMap { addon ->
                val typesToQuery = if (type != null) listOf(type)
                                   else listOf(ContentType.MOVIE, ContentType.SERIES)
                typesToQuery.flatMap { ct ->
                    fetchCatalogSafe(addon, ct, "search", mapOf("search" to query))
                }
            }.distinctBy { it.id }
        }
    }

    suspend fun getMeta(addon: Addon, type: ContentType, id: String): Result<MediaItem?> = Result.catching {
        val url = "${addon.baseUrl.trimEnd('/')}/meta/${type.stremioType}/${addon.id}/$id.json"
        val response = httpClient.get(url)
        if (!response.status.isSuccess()) return@Result.catching null
        val body = response.body<StremioMetaDetailDto>()
        body.meta?.toMediaItem(addon.id)
    }

    suspend fun getStreams(
        addons: List<Addon>,
        type: ContentType,
        videoId: String
    ): Result<List<Stream>> = Result.catching {
        addons.flatMap { addon ->
            if (!addon.types.any { it.equals(type.stremioType, ignoreCase = true) }) emptyList()
            else {
                val url = "${addon.baseUrl.trimEnd('/')}/stream/${type.stremioType}/${addon.id}/$videoId.json"
                runCatching {
                    val response = httpClient.get(url)
                    if (!response.status.isSuccess()) emptyList()
                    else response.body<StremioStreamsResponseDto>().streams.mapNotNull { it.toStream(addon.id) }
                }.getOrDefault(emptyList())
            }
        }
    }

    private suspend fun fetchCatalogSafe(
        addon: Addon,
        type: ContentType,
        catalogId: String,
        extra: Map<String, String>
    ): List<MediaItem> = runCatching {
        fetchCatalog(addon, type, catalogId, extra).let { result ->
            (result as? Result.Success)?.value ?: emptyList()
        }
    }.getOrDefault(emptyList())

    private fun normalizeManifestUrl(input: String): String {
        val trimmed = input.trim()
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
                         else "https://$trimmed"
        return if (withScheme.endsWith("/manifest.json")) withScheme
               else withScheme.trimEnd('/') + "/manifest.json"
    }
}
