package com.nova.mobile.domain.usecase

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.AddonCatalogRef
import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.CatalogExtra
import com.nova.mobile.domain.model.CatalogType
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Result
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.Video
import com.nova.mobile.domain.repository.AddonRepository
import com.nova.mobile.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow

class DiscoverCatalogsUseCase(
    private val addonRepository: AddonRepository,
    private val catalogRepository: CatalogRepository
) {
    operator fun invoke(): Flow<List<Catalog>> = catalogRepository.observeCatalogs()

    suspend fun byType(type: ContentType): List<Catalog> =
        catalogRepository.getCatalogsForType(type)
}

class LoadCatalogItemsUseCase(
    private val catalogRepository: CatalogRepository
) {
    suspend operator fun invoke(
        catalogId: String,
        type: ContentType,
        extra: Map<String, String> = emptyMap()
    ): Result<List<MediaItem>> = catalogRepository.loadCatalogItems(catalogId, type, extra)
}

class GetItemDetailsUseCase(
    private val catalogRepository: CatalogRepository
) {
    data class Details(
        val item: MediaItem,
        val videos: List<Video>
    )

    suspend operator fun invoke(type: ContentType, id: String): Result<Details> {
        val itemResult = catalogRepository.getItem(type, id)
        if (itemResult is Result.Failure) return Result.Failure(itemResult.error)
        val item = (itemResult as Result.Success).value
        val videos = catalogRepository.getVideos(id, type)
        val videosValue = (videos as? Result.Success)?.value ?: emptyList()
        return Result.Success(Details(item, videosValue))
    }
}

class GetStreamsUseCase(
    private val catalogRepository: CatalogRepository
) {
    suspend operator fun invoke(type: ContentType, videoId: String): Result<List<Stream>> =
        catalogRepository.getStreams(type, videoId)
}

class SearchUseCase(
    private val catalogRepository: CatalogRepository
) {
    suspend operator fun invoke(query: String, type: ContentType? = null): Result<List<MediaItem>> =
        catalogRepository.search(query, type)
}

class InstallAddonUseCase(
    private val addonRepository: AddonRepository
) {
    suspend operator fun invoke(manifestUrl: String): Result<Addon> =
        addonRepository.installAddon(manifestUrl)
}

class RemoveAddonUseCase(
    private val addonRepository: AddonRepository
) {
    suspend operator fun invoke(id: String) = addonRepository.removeAddon(id)
}
