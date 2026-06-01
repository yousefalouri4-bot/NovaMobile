package com.nova.mobile.data.remote.stremio

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.CatalogType
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.model.StreamBehaviorHints
import com.nova.mobile.domain.model.StreamSource
import com.nova.mobile.domain.model.Video

internal fun StremioMetaPreviewDto.toMediaItem(addonId: String? = null): MediaItem? {
    val itemId = id ?: return null
    val type = ContentType.fromStremio(this.type ?: "movie")
    return MediaItem(
        id = itemId,
        type = type,
        name = name ?: itemId,
        poster = poster,
        background = background,
        logo = logo,
        description = description,
        releaseInfo = releaseInfo,
        imdbRating = imdbRating,
        genres = genres.orEmpty(),
        runtime = runtime,
        cast = cast.orEmpty(),
        director = director.orEmpty(),
        addonId = addonId
    )
}

internal fun StremioStreamDto.toStream(addonId: String? = null): Stream? {
    val targetUrl = when {
        !url.isNullOrBlank() -> url
        !ytId.isNullOrBlank() -> "https://www.youtube.com/watch?v=$ytId"
        !infoHash.isNullOrBlank() -> "magnet:?xt=urn:btih:$infoHash${fileIdx?.let { "&dn=&tr=&ws=&ix=$it" }.orEmpty()}"
        else -> return null
    }
    val source = when {
        !ytId.isNullOrBlank() -> StreamSource.YOUTUBE
        !infoHash.isNullOrBlank() -> StreamSource.TORRENT
        !url.isNullOrBlank() -> StreamSource.URL
        else -> StreamSource.UNKNOWN
    }
    val hints = behaviorHints?.let {
        StreamBehaviorHints(
            bingeGroup = it.bingeGroup,
            notWebReady = it.notWebReady == true,
            proxyHeaders = it.proxyHeaders.orEmpty()
        )
    } ?: StreamBehaviorHints()

    return Stream(
        url = targetUrl,
        title = title,
        name = name,
        source = source,
        behaviorHints = hints,
        addonId = addonId
    )
}
