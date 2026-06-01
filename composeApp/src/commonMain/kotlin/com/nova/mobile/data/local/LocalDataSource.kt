package com.nova.mobile.data.local

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.WatchProgress
import kotlinx.coroutines.flow.Flow

interface LocalDataSource {
    fun observeAddons(): Flow<List<Addon>>
    fun observeAddon(id: String): Flow<Addon?>
    suspend fun getAddons(): List<Addon>
    suspend fun getAddon(id: String): Addon?
    suspend fun upsertAddon(addon: Addon)
    suspend fun deleteAddon(id: String)
    suspend fun setAddonEnabled(id: String, enabled: Boolean)

    fun observeProgressAll(): Flow<List<WatchProgress>>
    fun observeProgressForItem(itemId: String): Flow<WatchProgress?>
    fun observeContinueWatching(limit: Int = 20): Flow<List<WatchProgress>>
    suspend fun getProgress(itemId: String, videoId: String? = null): WatchProgress?
    suspend fun saveProgress(progress: WatchProgress)
    suspend fun clearProgress(itemId: String)

    fun observeLibrary(type: LibraryEntryType): Flow<List<LibraryEntry>>
    fun observeLibraryAll(): Flow<List<LibraryEntry>>
    suspend fun addLibraryEntry(entry: LibraryEntry)
    suspend fun removeLibraryEntry(itemId: String, type: LibraryEntryType)
    suspend fun isInLibrary(itemId: String, type: LibraryEntryType): Boolean

    fun observeDownloads(): Flow<List<Download>>
    fun observeActiveDownloads(): Flow<List<Download>>
    fun observeCompletedDownloads(): Flow<List<Download>>
    suspend fun getDownload(id: String): Download?
    suspend fun upsertDownload(download: Download)
    suspend fun deleteDownload(id: String)
}
