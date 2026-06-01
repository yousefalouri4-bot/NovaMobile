package com.nova.mobile.core.di

expect class PlatformContext

expect fun createPlatformContainer(platformContext: PlatformContext): AppContainer
