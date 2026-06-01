package com.nova.mobile.data.download

import com.nova.mobile.domain.model.Download as NovaDownload
import com.nova.mobile.domain.model.DownloadState

actual class DownloadManager actual constructor() {

    actual fun enqueue(download: NovaDownload) {
        println("[iOS] DownloadManager.enqueue not implemented on iOS scaffold: ${download.itemName}")
    }

    actual suspend fun pause(id: String) {
        println("[iOS] DownloadManager.pause not implemented: $id")
    }

    actual suspend fun resume(id: String) {
        println("[iOS] DownloadManager.resume not implemented: $id")
    }

    actual suspend fun cancel(id: String) {
        println("[iOS] DownloadManager.cancel not implemented: $id")
    }

    actual suspend fun localUriFor(download: NovaDownload): String? = null
}
