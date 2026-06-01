package com.nova.mobile.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ContentType(val stremioType: String) {
    MOVIE("movie"),
    SERIES("series"),
    CHANNEL("channel"),
    TV("tv");

    companion object {
        fun fromStremio(value: String): ContentType =
            entries.firstOrNull { it.stremioType.equals(value, ignoreCase = true) } ?: MOVIE
    }
}
