package com.nova.mobile.data.remote.stremio

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StremioMetaPreviewDto(
    @SerialName("id") val id: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("poster") val poster: String? = null,
    @SerialName("posterShape") val posterShape: String? = null,
    @SerialName("background") val background: String? = null,
    @SerialName("logo") val logo: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("releaseInfo") val releaseInfo: String? = null,
    @SerialName("imdbRating") val imdbRating: Double? = null,
    @SerialName("genres") val genres: List<String>? = null,
    @SerialName("runtime") val runtime: String? = null,
    @SerialName("cast") val cast: List<String>? = null,
    @SerialName("director") val director: List<String>? = null
)

@Serializable
data class StremioMetasResponseDto(
    @SerialName("metas") val metas: List<StremioMetaPreviewDto> = emptyList(),
    @SerialName("cacheMaxAge") val cacheMaxAge: Long? = null
)

@Serializable
data class StremioMetaDetailDto(
    @SerialName("meta") val meta: StremioMetaPreviewDto? = null
)

@Serializable
data class StremioStreamsResponseDto(
    @SerialName("streams") val streams: List<StremioStreamDto> = emptyList()
)

@Serializable
data class StremioStreamDto(
    @SerialName("url") val url: String? = null,
    @SerialName("ytId") val ytId: String? = null,
    @SerialName("infoHash") val infoHash: String? = null,
    @SerialName("fileIdx") val fileIdx: Int? = null,
    @SerialName("behaviorHints") val behaviorHints: StremioBehaviorHintsDto? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("description") val description: String? = null
)

@Serializable
data class StremioBehaviorHintsDto(
    @SerialName("bingeGroup") val bingeGroup: String? = null,
    @SerialName("notWebReady") val notWebReady: Boolean? = null,
    @SerialName("proxyHeaders") val proxyHeaders: Map<String, String>? = null
)
