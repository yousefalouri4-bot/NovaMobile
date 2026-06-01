package com.nova.mobile.data.repository

import com.nova.mobile.data.download.DownloadManager
import com.nova.mobile.data.local.LocalDataSource
import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.Stream
import com.nova.mobile.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import java.util.UUID

class DownloadRepositoryImpl(
    private val local: LocalDataSource,
    private val manager: DownloadManager
) : DownloadRepository {

    override fun observeAll(): Flow<List<Download>> = local.observeDownloads()

    override fun observeCompleted(): Flow<List<Download>> = local.observeCompletedDownloads()

    override fun observeActive(): Flow<List<Download>> = local.observeActiveDownloads()

    override suspend fun queueDownload(
        itemId: String,
        itemName: String,
        videoId: String?,
        stream: Stream,
        poster: String?
    ): Download {
        val download = Download(
            id = UUID.randomUUID().toString(),
            itemId = itemId,
            itemName = itemName,
            videoId = videoId,
            streamUrl = stream.url,
            poster = poster,
            state = com.nova.mobile.domain.model.DownloadState.QUEUED,
            progress = 0f,
            bytesDownloaded = 0L,
            totalBytes = 0L,
            createdAt = System.currentTimeMillis()
        )
        local.upsertDownload(download)
        manager.enqueue(download)
        return download
    }

    override suspend fun pause(id: String) = manager.pause(id)
    override suspend fun resume(id: String) = manager.resume(id)
    override suspend fun cancel(id: String) = manager.cancel(id)
    override suspend fun delete(id: String) {
        manager.cancel(id)
        local.deleteDownload(id)
    }

    override suspend fun getDownload(id: String): Download? = local.getDownload(id)

    override suspend fun localUriFor(download: Download): String? = manager.localUriFor(download)
}
