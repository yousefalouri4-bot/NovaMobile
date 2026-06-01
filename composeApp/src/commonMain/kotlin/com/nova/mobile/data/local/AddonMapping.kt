package com.nova.mobile.data.local

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.AddonCatalogRef
import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.CatalogType
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.DownloadState
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.WatchProgress
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

fun List<Addon>.toCatalogs(): List<Catalog> = flatMap { addon ->
    addon.catalogs.map { ref ->
        Catalog(
            id = "${addon.id}::${ref.id}::${ref.type}",
            addonId = addon.id,
            name = ref.name,
            type = CatalogType.fromStremio(ref.type),
            extra = ref.extra
        )
    }
}

fun List<Addon>.supports(type: ContentType): List<Addon> =
    filter { addon -> addon.types.any { it.equals(type.stremioType, ignoreCase = true) } }

internal val mapperJson: Json = json

internal fun decodeCatalogs(jsonStr: String): List<AddonCatalogRef> =
    runCatching { json.decodeFromString<List<AddonCatalogRef>>(jsonStr) }.getOrDefault(emptyList())

internal fun encodeCatalogs(list: List<AddonCatalogRef>): String =
    json.encodeToString(list)

internal fun decodeResources(jsonStr: String): List<String> =
    runCatching { json.decodeFromString<List<String>>(jsonStr) }.getOrDefault(emptyList())

internal fun encodeResources(list: List<String>): String =
    json.encodeToString(list)
