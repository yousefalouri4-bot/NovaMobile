package com.nova.mobile.core.di

import com.nova.mobile.core.network.Network
import com.nova.mobile.data.local.IOSLocalDataSource
import com.nova.mobile.data.local.LocalDataSource
import io.ktor.client.engine.darwin.Darwin

actual class PlatformContext

actual fun createPlatformContainer(platformContext: PlatformContext): AppContainer {
    val local: LocalDataSource = IOSLocalDataSource()
    val engine = Darwin.create()
    val http = Network.create(engine, debug = false)
    return AppContainer(
        localDataSource = local,
        httpEngine = engine,
        httpClient = http
    )
}
