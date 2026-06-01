package com.nova.mobile

import androidx.compose.runtime.Composable
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.presentation.navigation.NovaApp
import com.nova.mobile.presentation.theme.NovaTheme

@Composable
fun App(container: AppContainer) {
    NovaTheme {
        NovaApp(container = container)
    }
}
