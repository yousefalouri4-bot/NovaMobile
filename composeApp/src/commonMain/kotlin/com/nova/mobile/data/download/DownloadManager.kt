package com.nova.mobile.data.download

import com.nova.mobile.domain.model.Download

expect class DownloadManager() {
    fun enqueue(download: Download)
    suspend fun pause(id: String)
    suspend fun resume(id: String)
    suspend fun cancel(id: String)
    suspend fun localUriFor(download: Download): String?
}
