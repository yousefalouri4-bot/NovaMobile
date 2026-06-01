package com.nova.mobile.core.di

import com.nova.mobile.data.download.DownloadManager
import com.nova.mobile.data.local.LocalDataSource
import com.nova.mobile.data.remote.stremio.StremioApi
import com.nova.mobile.data.repository.AddonRepositoryImpl
import com.nova.mobile.data.repository.CatalogRepositoryImpl
import com.nova.mobile.data.repository.DownloadRepositoryImpl
import com.nova.mobile.data.repository.LibraryRepositoryImpl
import com.nova.mobile.data.repository.ProgressRepositoryImpl
import com.nova.mobile.domain.repository.AddonRepository
import com.nova.mobile.domain.repository.CatalogRepository
import com.nova.mobile.domain.repository.DownloadRepository
import com.nova.mobile.domain.repository.LibraryRepository
import com.nova.mobile.domain.repository.ProgressRepository
import com.nova.mobile.domain.usecase.ContinueWatchingUseCase
import com.nova.mobile.domain.usecase.DiscoverCatalogsUseCase
import com.nova.mobile.domain.usecase.GetItemDetailsUseCase
import com.nova.mobile.domain.usecase.GetStreamsUseCase
import com.nova.mobile.domain.usecase.InstallAddonUseCase
import com.nova.mobile.domain.usecase.LoadCatalogItemsUseCase
import com.nova.mobile.domain.usecase.RemoveAddonUseCase
import com.nova.mobile.domain.usecase.SearchUseCase
import com.nova.mobile.domain.usecase.ToggleLibraryEntryUseCase
import com.nova.mobile.domain.usecase.TrackProgressUseCase
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

class AppContainer(
    val localDataSource: LocalDataSource,
    val httpEngine: HttpClientEngine,
    val httpClient: HttpClient
) {
    val stremioApi: StremioApi = StremioApi(httpClient)
    val downloadManager: DownloadManager = DownloadManager()

    val addonRepository: AddonRepository = AddonRepositoryImpl(localDataSource, stremioApi)
    val catalogRepository: CatalogRepository = CatalogRepositoryImpl(localDataSource, stremioApi)
    val libraryRepository: LibraryRepository = LibraryRepositoryImpl(localDataSource)
    val progressRepository: ProgressRepository = ProgressRepositoryImpl(localDataSource)
    val downloadRepository: DownloadRepository = DownloadRepositoryImpl(localDataSource, downloadManager)

    val discoverCatalogsUseCase = DiscoverCatalogsUseCase(addonRepository, catalogRepository)
    val loadCatalogItemsUseCase = LoadCatalogItemsUseCase(catalogRepository)
    val getItemDetailsUseCase = GetItemDetailsUseCase(catalogRepository)
    val getStreamsUseCase = GetStreamsUseCase(catalogRepository)
    val searchUseCase = SearchUseCase(catalogRepository)
    val installAddonUseCase = InstallAddonUseCase(addonRepository)
    val removeAddonUseCase = RemoveAddonUseCase(addonRepository)
    val trackProgressUseCase = TrackProgressUseCase(progressRepository)
    val continueWatchingUseCase = ContinueWatchingUseCase(progressRepository)
    val toggleLibraryEntryUseCase = ToggleLibraryEntryUseCase(libraryRepository)
}
