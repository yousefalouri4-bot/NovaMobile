package com.nova.mobile.domain.repository

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.AddonCatalogRef
import com.nova.mobile.domain.model.Catalog
import com.nova.mobile.domain.model.CatalogExtra
import com.nova.mobile.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface AddonRepository {
    fun observeAddons(): Flow<List<Addon>>
    suspend fun getAddons(): List<Addon>
    suspend fun getAddon(id: String): Addon?
    suspend fun installAddon(manifestUrl: String): Result<Addon>
    suspend fun removeAddon(id: String)
    suspend fun setEnabled(id: String, enabled: Boolean)
    suspend fun fetchRemoteManifest(manifestUrl: String): Result<Addon>
    fun observeCatalogs(): Flow<List<Catalog>>
}
