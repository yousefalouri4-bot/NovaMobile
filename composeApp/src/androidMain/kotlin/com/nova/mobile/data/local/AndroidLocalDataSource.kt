package com.nova.mobile.data.local

import com.nova.mobile.data.local.dao.AddonDao
import com.nova.mobile.data.local.dao.DownloadDao
import com.nova.mobile.data.local.dao.LibraryDao
import com.nova.mobile.data.local.dao.ProgressDao
import com.nova.mobile.data.local.entity.AddonEntity
import com.nova.mobile.data.local.entity.DownloadEntity
import com.nova.mobile.data.local.entity.LibraryEntity
import com.nova.mobile.data.local.entity.ProgressEntity
import com.nova.mobile.domain.model.Addon
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.WatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidLocalDataSource(
    private val addonDao: AddonDao,
    private val progressDao: ProgressDao,
    private val libraryDao: LibraryDao,
    private val downloadDao: DownloadDao
) : LocalDataSource {

    override fun observeAddons(): Flow<List<Addon>> =
        addonDao.observeAll().map { list -> list.map { it.toAddon() } }

    override fun observeAddon(id: String): Flow<Addon?> =
        addonDao.observe(id).map { it?.toAddon() }

    override suspend fun getAddons(): List<Addon> = addonDao.getAll().map { it.toAddon() }
    override suspend fun getAddon(id: String): Addon? = addonDao.get(id)?.toAddon()
    override suspend fun upsertAddon(addon: Addon) = addonDao.upsert(addon.toEntity())
    override suspend fun deleteAddon(id: String) = addonDao.delete(id)
    override suspend fun setAddonEnabled(id: String, enabled: Boolean) = addonDao.setEnabled(id, enabled)

    override fun observeProgressAll(): Flow<List<WatchProgress>> =
        progressDao.observeAll().map { list -> list.map { it.toProgress() } }

    override fun observeProgressForItem(itemId: String): Flow<WatchProgress?> =
        progressDao.observeForItem(itemId).map { list -> list.firstOrNull()?.toProgress() }

    override fun observeContinueWatching(limit: Int): Flow<List<WatchProgress>> =
        progressDao.observeContinueWatching(limit).map { list -> list.map { it.toProgress() } }

    override suspend fun getProgress(itemId: String, videoId: String?): WatchProgress? =
        progressDao.get(itemId, videoId)?.toProgress()

    override suspend fun saveProgress(progress: WatchProgress) =
        progressDao.upsert(progress.toEntity())

    override suspend fun clearProgress(itemId: String) = progressDao.clear(itemId)

    override fun observeLibrary(type: LibraryEntryType): Flow<List<LibraryEntry>> =
        libraryDao.observeByType(type.name).map { list -> list.map { it.toEntry() } }

    override fun observeLibraryAll(): Flow<List<LibraryEntry>> =
        libraryDao.observeAll().map { list -> list.map { it.toEntry() } }

    override suspend fun addLibraryEntry(entry: LibraryEntry) = libraryDao.insert(entry.toEntity())
    override suspend fun removeLibraryEntry(itemId: String, type: LibraryEntryType) =
        libraryDao.delete(itemId, type.name)

    override suspend fun isInLibrary(itemId: String, type: LibraryEntryType): Boolean =
        libraryDao.exists(itemId, type.name)

    override fun observeDownloads(): Flow<List<Download>> =
        downloadDao.observeAll().map { list -> list.map { it.toDownload() } }

    override fun observeActiveDownloads(): Flow<List<Download>> =
        downloadDao.observeActive().map { list -> list.map { it.toDownload() } }

    override fun observeCompletedDownloads(): Flow<List<Download>> =
        downloadDao.observeCompleted().map { list -> list.map { it.toDownload() } }

    override suspend fun getDownload(id: String): Download? = downloadDao.get(id)?.toDownload()
    override suspend fun upsertDownload(download: Download) = downloadDao.upsert(download.toEntity())
    override suspend fun deleteDownload(id: String) = downloadDao.delete(id)
}

private fun AddonEntity.toAddon(): Addon = Addon(
    id = id,
    name = name,
    version = version,
    description = description,
    baseUrl = baseUrl,
    types = types.split(",").filter { it.isNotBlank() },
    catalogs = decodeCatalogs(catalogsJson),
    resources = decodeResources(resourcesJson),
    iconUrl = iconUrl,
    enabled = enabled,
    isOfficial = isOfficial
)

private fun Addon.toEntity(): AddonEntity = AddonEntity(
    id = id,
    name = name,
    version = version,
    description = description ?: "",
    baseUrl = baseUrl,
    types = types.joinToString(","),
    catalogsJson = encodeCatalogs(catalogs),
    resourcesJson = encodeResources(resources),
    iconUrl = iconUrl,
    enabled = enabled,
    isOfficial = isOfficial
)

private fun ProgressEntity.toProgress(): WatchProgress = WatchProgress(
    itemId = itemId,
    videoId = videoId,
    positionMs = positionMs,
    durationMs = durationMs,
    updatedAt = updatedAt
)

private fun WatchProgress.toEntity(): ProgressEntity = ProgressEntity(
    itemId = itemId,
    videoId = videoId,
    positionMs = positionMs,
    durationMs = durationMs,
    updatedAt = updatedAt
)

private fun LibraryEntity.toEntry(): LibraryEntry = LibraryEntry(
    itemId = itemId,
    type = LibraryEntryType.valueOf(type),
    addedAt = addedAt,
    note = note
)

private fun LibraryEntry.toEntity(): LibraryEntity = LibraryEntity(
    itemId = itemId,
    type = type.name,
    addedAt = addedAt,
    note = note
)

private fun DownloadEntity.toDownload(): Download = Download(
    id = id,
    itemId = itemId,
    itemName = itemName,
    videoId = videoId,
    streamUrl = streamUrl,
    poster = poster,
    state = com.nova.mobile.domain.model.DownloadState.valueOf(state),
    progress = progress,
    bytesDownloaded = bytesDownloaded,
    totalBytes = totalBytes,
    createdAt = createdAt
)

private fun Download.toEntity(): DownloadEntity = DownloadEntity(
    id = id,
    itemId = itemId,
    itemName = itemName,
    videoId = videoId,
    streamUrl = streamUrl,
    poster = poster,
    state = state.name,
    progress = progress,
    bytesDownloaded = bytesDownloaded,
    totalBytes = totalBytes,
    createdAt = createdAt
)
