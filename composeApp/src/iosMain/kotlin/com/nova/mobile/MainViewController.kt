package com.nova.mobile

import androidx.compose.ui.window.ComposeUIViewController
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.core.di.PlatformContext
import com.nova.mobile.core.di.createPlatformContainer
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val container: AppContainer = createPlatformContainer(PlatformContext())
    return ComposeUIViewController {
        App(container = container)
    }
}
