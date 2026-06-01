package com.nova.mobile.player

import androidx.media3.common.util.UnstableApi

@UnstableApi
actual fun createPlayerController(): PlayerController {
    val ctx = PlayerContextProvider.context ?: error("PlayerContextProvider not initialized")
    return AndroidPlayerController(ctx)
}

object PlayerContextProvider {
    @Volatile var context: android.content.Context? = null
}
