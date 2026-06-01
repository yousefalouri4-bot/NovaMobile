package com.nova.mobile.domain.repository

import com.nova.mobile.domain.model.Download
import com.nova.mobile.domain.model.Stream
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun observeAll(): Flow<List<Download>>
    fun observeCompleted(): Flow<List<Download>>
    fun observeActive(): Flow<List<Download>>
    suspend fun queueDownload(itemId: String, itemName: String, videoId: String?, stream: Stream, poster: String?): Download
    suspend fun pause(id: String)
    suspend fun resume(id: String)
    suspend fun cancel(id: String)
    suspend fun delete(id: String)
    suspend fun getDownload(id: String): Download?
    suspend fun localUriFor(download: Download): String?
}
