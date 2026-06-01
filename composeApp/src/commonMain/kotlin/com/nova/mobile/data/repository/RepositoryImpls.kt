package com.nova.mobile.data.local

import com.nova.mobile.data.remote.stremio.StremioApi
import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.AddonCatalogRef
import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Result
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.Video
import com.nova.mobile.domain.repository.AddonRepository
import com.nova.mobile.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AddonRepositoryImpl(
    private val local: LocalDataSource,
    private val api: StremioApi
) : AddonRepository {

    override fun observeAddons(): Flow<List<Addon>> = local.observeAddons()

    override suspend fun getAddons(): List<Addon> = local.getAddons()

    override suspend fun getAddon(id: String): Addon? = local.getAddon(id)

    override suspend fun installAddon(manifestUrl: String): Result<Addon> {
        val result = api.fetchManifest(manifestUrl)
        if (result is Result.Success) {
            local.upsertAddon(result.value)
        }
        return result
    }

    override suspend fun removeAddon(id: String) = local.deleteAddon(id)

    override suspend fun setEnabled(id: String, enabled: Boolean) =
        local.setAddonEnabled(id, enabled)

    override suspend fun fetchRemoteManifest(manifestUrl: String): Result<Addon> =
        api.fetchManifest(manifestUrl)

    override fun observeCatalogs(): Flow<List<Catalog>> =
        local.observeAddons().map { it.toCatalogs() }.distinctUntilChanged()
}

class CatalogRepositoryImpl(
    private val local: LocalDataSource,
    private val api: StremioApi
) : CatalogRepository {

    override fun observeCatalogs(): Flow<List<Catalog>> =
        local.observeAddons().map { it.toCatalogs() }.distinctUntilChanged()

    override suspend fun getCatalogsForType(type: ContentType): List<Catalog> {
        return local.getAddons().toCatalogs().filter { it.type.stremioValue == type.stremioType }
    }

    override suspend fun loadCatalogItems(
        catalogId: String,
        type: ContentType,
        extra: Map<String, String>
    ): Result<List<MediaItem>> = Result.catching {
        val parts = catalogId.split("::")
        if (parts.size != 3) error("Invalid catalog id: $catalogId")
        val (addonId, _, _) = parts
        val addon = local.getAddon(addonId) ?: error("Addon not installed: $addonId")
        val refCatalogId = catalogId.substringAfter("::").substringBefore("::")
        api.fetchCatalog(addon, type, refCatalogId, extra).let { result ->
            (result as? Result.Success)?.value ?: emptyList()
        }
    }

    override suspend fun search(query: String, type: ContentType?): Result<List<MediaItem>> {
        val addons = local.getAddons()
        return api.search(addons, query, type)
    }

    override suspend fun getItem(type: ContentType, id: String): Result<MediaItem> = Result.catching {
        val addons = local.getAddons().supports(type)
        if (addons.isEmpty()) error("No addon supports type ${type.stremioType}")
        for (addon in addons) {
            val meta = api.getMeta(addon, type, id).let { it as? Result.Success }
            val media = meta?.value
            if (media != null) return@Result.catching media
        }
        error("Item not found: $id")
    }

    override suspend fun getVideos(itemId: String, type: ContentType): Result<List<Video>> = Result.catching {
        if (type != ContentType.SERIES) return@Result.catching emptyList()
        val addon = local.getAddons().firstOrNull { it.types.contains("series") }
            ?: return@Result.catching emptyList()
        val meta = api.getMeta(addon, type, itemId).let { it as? Result.Success }?.value
            ?: return@Result.catching emptyList()
        emptyList<Video>()
    }

    override suspend fun getStreams(type: ContentType, videoId: String): Result<List<Stream>> {
        val addons = local.getAddons().supports(type)
        return api.getStreams(addons, type, videoId)
    }
}
