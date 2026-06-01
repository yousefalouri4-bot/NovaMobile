package com.nova.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.core.di.PlatformContext
import com.nova.mobile.core.di.createPlatformContainer
import com.nova.mobile.data.download.DownloadContextProvider
import com.nova.mobile.player.PlayerContextProvider

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val appContext = applicationContext
        DownloadContextProvider.context = appContext
        PlayerContextProvider.context = appContext

        container = createPlatformContainer(PlatformContext(appContext))

        setContent {
            App(container)
        }
    }
}
