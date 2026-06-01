package com.nova.mobile.domain.repository

import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeCatalogs(): Flow<List<Catalog>>
    suspend fun getCatalogsForType(type: ContentType): List<Catalog>
    suspend fun loadCatalogItems(
        catalogId: String,
        type: ContentType,
        extra: Map<String, String> = emptyMap()
    ): Result<List<MediaItem>>

    suspend fun search(
        query: String,
        type: ContentType? = null
    ): Result<List<MediaItem>>

    suspend fun getItem(type: ContentType, id: String): Result<MediaItem>

    suspend fun getVideos(itemId: String, type: ContentType): Result<List<Video>>

    suspend fun getStreams(
        type: ContentType,
        videoId: String
    ): Result<List<Stream>>
}
