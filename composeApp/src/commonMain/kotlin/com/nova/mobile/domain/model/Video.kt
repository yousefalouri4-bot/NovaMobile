package com.nova.mobile.domain.model

data class Video(
    val id: String,
    val title: String,
    val released: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val overview: String? = null,
    val thumbnail: String? = null,
    val streams: List<Stream> = emptyList(),
    val progress: WatchProgress? = null
)
