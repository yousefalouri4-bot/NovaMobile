package com.nova.mobile.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class CatalogType(val stremioValue: String) {
    MOVIES("movie"),
    SERIES("series"),
    CHANNELS("channel"),
    TV("tv");

    companion object {
        fun fromStremio(value: String): CatalogType =
            entries.firstOrNull { it.stremioValue.equals(value, ignoreCase = true) } ?: MOVIES
    }
}

data class Catalog(
    val id: String,
    val addonId: String,
    val name: String,
    val type: CatalogType,
    val extra: List<CatalogExtra> = emptyList(),
    val itemCount: Int = 0
)

@Serializable
data class CatalogExtra(
    val name: String,
    val isRequired: Boolean = false,
    val options: List<String> = emptyList()
)
