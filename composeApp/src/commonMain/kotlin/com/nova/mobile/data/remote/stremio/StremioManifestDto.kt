package com.nova.mobile.data.remote.stremio

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.AddonCatalogRef
import com.nova.mobile.domain.model.CatalogExtra
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class StremioManifestDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("version") val version: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("types") val types: List<String> = emptyList(),
    @SerialName("resources") val resources: List<JsonElement> = emptyList(),
    @SerialName("catalogs") val catalogs: List<StremioCatalogDto> = emptyList(),
    @SerialName("idPrefixes") val idPrefixes: List<String> = emptyList(),
    @SerialName("logo") val logo: String? = null,
    @SerialName("icon") val icon: String? = null
) {
    fun toAddon(baseUrl: String): Addon? {
        val addonId = id ?: return null
        val addonName = name ?: addonId
        return Addon(
            id = addonId,
            name = addonName,
            version = version ?: "0.0.0",
            description = description,
            baseUrl = baseUrl,
            types = types,
            catalogs = catalogs.mapNotNull { c ->
                val catalogId = c.id ?: return@mapNotNull null
                val catalogType = c.type ?: return@mapNotNull null
                AddonCatalogRef(
                    id = catalogId,
                    name = c.name ?: catalogId.replaceFirstChar { it.uppercase() },
                    type = catalogType,
                    extra = c.extra.orEmpty()
                )
            },
            resources = resources.mapNotNull { element ->
                runCatching {
                    kotlinx.serialization.json.Json.decodeFromJsonElement(
                        kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.builtins.serializer<String>()),
                        element
                    )
                }.getOrNull()
            }.flatten(),
            iconUrl = icon ?: logo,
            isOfficial = false
        )
    }
}

@Serializable
data class StremioCatalogDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("extra") val extra: List<StremioExtraDto>? = null
)

@Serializable
data class StremioExtraDto(
    @SerialName("name") val name: String? = null,
    @SerialName("isRequired") val isRequired: Boolean? = null,
    @SerialName("options") val options: List<String>? = null
) {
    fun toModel(): CatalogExtra? {
        val n = name ?: return null
        return CatalogExtra(
            name = n,
            isRequired = isRequired ?: false,
            options = options.orEmpty()
        )
    }
}
