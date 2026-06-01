package com.nova.mobile.data.download

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import com.nova.mobile.domain.model.Download as NovaDownload
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import androidx.media3.exoplayer.offline.Download as Media3Download
import androidx.media3.exoplayer.offline.DownloadIndex
import androidx.media3.exoplayer.offline.DownloadManager as Media3DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest

@UnstableApi
actual class DownloadManager actual constructor() {

    private val context: Context get() = DownloadContextProvider.context
        ?: error("DownloadContextProvider not initialized")

    private val databaseProvider: StandaloneDatabaseProvider by lazy {
        StandaloneDatabaseProvider(context)
    }

    private val cacheDir: File by lazy {
        File(context.filesDir, "downloads").apply { mkdirs() }
    }

    private val cache: Cache by lazy {
        SimpleCache(cacheDir, NoOpCacheEvictor(), databaseProvider)
    }

    private val media3DownloadManager: Media3DownloadManager by lazy {
        Media3DownloadManager(
            context,
            databaseProvider,
            cache,
            DefaultHttpDataSource.Factory(),
            Executors.newFixedThreadPool(2)
        )
    }

    actual fun enqueue(download: NovaDownload) {
        val request = DownloadRequest.Builder(download.id, android.net.Uri.parse(download.streamUrl))
            .setData(download.itemName.toByteArray(Charsets.UTF_8))
            .build()
        media3DownloadManager.addDownload(request)
    }

    actual suspend fun pause(id: String) {
        val download = media3DownloadManager.downloadIndex.getDownload(id)
        if (download?.state == Media3Download.STATE_DOWNLOADING) {
            media3DownloadManager.setStopReason(id, Media3Download.STOP_REASON_PAUSED)
        }
    }

    actual suspend fun resume(id: String) {
        val download = media3DownloadManager.downloadIndex.getDownload(id)
        if (download?.state == Media3Download.STATE_QUEUED || download?.state == Media3Download.STATE_STOPPED) {
            media3DownloadManager.setStopReason(id, Media3Download.STOP_REASON_NONE)
        }
    }

    actual suspend fun cancel(id: String) {
        media3DownloadManager.removeDownload(id)
    }

    actual suspend fun localUriFor(download: NovaDownload): String? {
        val index: DownloadIndex = media3DownloadManager.downloadIndex
        return suspendCancellableCoroutine { cont ->
            index.getDownload(download.id) { d ->
                cont.resume(d?.request?.uri?.toString())
            }
        }
    }
}

object DownloadContextProvider {
    @Volatile var context: Context? = null
}
