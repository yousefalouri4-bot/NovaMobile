package com.nova.mobile.core.di

import com.nova.mobile.core.network.Network
import com.nova.mobile.data.local.LocalDataSource
import com.nova.mobile.data.local.AndroidLocalDataSource
import com.nova.mobile.data.local.NovaDatabase
import com.nova.mobile.data.download.AndroidDownloadManager
import com.nova.mobile.data.download.DownloadContextProvider
import android.content.Context
import io.ktor.client.engine.okhttp.OkHttp

actual class PlatformContext(val applicationContext: Context)

actual fun createPlatformContainer(platformContext: PlatformContext): AppContainer {
    val ctx = platformContext.applicationContext
    DownloadContextProvider.context = ctx.applicationContext

    val db = androidx.room.Room.databaseBuilder(ctx, NovaDatabase::class.java, "nova.db")
        .fallbackToDestructiveMigration()
        .build()

    val local = AndroidLocalDataSource(
        addonDao = db.addonDao(),
        progressDao = db.progressDao(),
        libraryDao = db.libraryDao(),
        downloadDao = db.downloadDao()
    )

    val engine = OkHttp.create()
    val http = Network.create(engine, debug = true)

    return AppContainer(
        localDataSource = local,
        httpEngine = engine,
        httpClient = http
    )
}
