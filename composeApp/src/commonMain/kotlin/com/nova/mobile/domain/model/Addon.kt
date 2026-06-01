package com.nova.mobile.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Addon(
    val id: String,
    val name: String,
    val version: String,
    val description: String? = null,
    val baseUrl: String,
    val types: List<String> = emptyList(),
    val catalogs: List<AddonCatalogRef> = emptyList(),
    val resources: List<String> = emptyList(),
    val iconUrl: String? = null,
    val enabled: Boolean = true,
    val isOfficial: Boolean = false
)

@Serializable
data class AddonCatalogRef(
    val id: String,
    val name: String,
    val type: String,
    val extra: List<CatalogExtra> = emptyList()
)
