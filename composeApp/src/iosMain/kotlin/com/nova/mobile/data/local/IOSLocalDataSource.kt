package com.nova.mobile.data.local

import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.WatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import platform.Foundation.NSUserDefaults

class IOSLocalDataSource : LocalDataSource {

    private val addons = MutableStateFlow<List<Addon>>(emptyList())
    private val progress = MutableStateFlow<List<WatchProgress>>(emptyList())
    private val library = MutableStateFlow<List<LibraryEntry>>(emptyList())
    private val downloads = MutableStateFlow<List<Download>>(emptyList())
    private val mutex = Mutex()

    init {
        addons.value = loadAddonsFromDefaults()
    }

    private fun loadAddonsFromDefaults(): List<Addon> {
        val raw = NSUserDefaults.standardUserDefaults.stringForKey(KEY_ADDONS) ?: return emptyList()
        return runCatching {
            com.nova.mobile.data.local.mapperJson.decodeFromString<List<Addon>>(raw)
        }.getOrDefault(emptyList())
    }

    private fun persistAddons(list: List<Addon>) {
        val raw = com.nova.mobile.data.local.mapperJson.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(Addon.serializer()), list
        )
        NSUserDefaults.standardUserDefaults.setObject(raw, forKey = KEY_ADDONS)
    }

    override fun observeAddons(): Flow<List<Addon>> = addons.asStateFlow()
    override fun observeAddon(id: String): Flow<Addon?> = addons.map { it.firstOrNull { a -> a.id == id } }
    override suspend fun getAddons(): List<Addon> = addons.value
    override suspend fun getAddon(id: String): Addon? = addons.value.firstOrNull { it.id == id }
    override suspend fun upsertAddon(addon: Addon) = mutex.withLock {
        addons.update { current ->
            val newList = current.filterNot { it.id == addon.id } + addon
            persistAddons(newList)
            newList
        }
    }
    override suspend fun deleteAddon(id: String) = mutex.withLock {
        addons.update { current ->
            val newList = current.filterNot { it.id == id }
            persistAddons(newList)
            newList
        }
    }
    override suspend fun setAddonEnabled(id: String, enabled: Boolean) = mutex.withLock {
        addons.update { current ->
            val newList = current.map { if (it.id == id) it.copy(enabled = enabled) else it }
            persistAddons(newList)
            newList
        }
    }

    override fun observeProgressAll(): Flow<List<WatchProgress>> = progress.asStateFlow()
    override fun observeProgressForItem(itemId: String): Flow<WatchProgress?> =
        progress.map { it.firstOrNull { p -> p.itemId == itemId } }
    override fun observeContinueWatching(limit: Int): Flow<List<WatchProgress>> =
        progress.map { list ->
            list.filter { it.isStarted && !it.isFinished }
                .sortedByDescending { it.updatedAt }
                .take(limit)
        }
    override suspend fun getProgress(itemId: String, videoId: String?): WatchProgress? =
        progress.value.firstOrNull { it.itemId == itemId && it.videoId == videoId }
    override suspend fun saveProgress(progress: WatchProgress) = mutex.withLock {
        this.progress.update { current ->
            current.filterNot { it.itemId == progress.itemId && it.videoId == progress.videoId } + progress
        }
    }
    override suspend fun clearProgress(itemId: String) = mutex.withLock {
        progress.update { current -> current.filterNot { it.itemId == itemId } }
    }

    override fun observeLibrary(type: LibraryEntryType): Flow<List<LibraryEntry>> =
        library.map { it.filter { e -> e.type == type } }
    override fun observeLibraryAll(): Flow<List<LibraryEntry>> = library.asStateFlow()
    override suspend fun addLibraryEntry(entry: LibraryEntry) = mutex.withLock {
        library.update { current ->
            current.filterNot { it.itemId == entry.itemId && it.type == entry.type } + entry
        }
    }
    override suspend fun removeLibraryEntry(itemId: String, type: LibraryEntryType) = mutex.withLock {
        library.update { current -> current.filterNot { it.itemId == itemId && it.type == type } }
    }
    override suspend fun isInLibrary(itemId: String, type: LibraryEntryType): Boolean =
        library.value.any { it.itemId == itemId && it.type == type }

    override fun observeDownloads(): Flow<List<Download>> = downloads.asStateFlow()
    override fun observeActiveDownloads(): Flow<List<Download>> =
        downloads.map { list ->
            list.filter { it.state == DownloadState.QUEUED || it.state == DownloadState.DOWNLOADING || it.state == DownloadState.PAUSED }
        }
    override fun observeCompletedDownloads(): Flow<List<Download>> =
        downloads.map { it.filter { d -> d.state == DownloadState.COMPLETED } }
    override suspend fun getDownload(id: String): Download? = downloads.value.firstOrNull { it.id == id }
    override suspend fun upsertDownload(download: Download) = mutex.withLock {
        downloads.update { current -> current.filterNot { it.id == download.id } + download }
    }
    override suspend fun deleteDownload(id: String) = mutex.withLock {
        downloads.update { current -> current.filterNot { it.id == id } }
    }

    private companion object {
        const val KEY_ADDONS = "nova.addons.v1"
    }
}
