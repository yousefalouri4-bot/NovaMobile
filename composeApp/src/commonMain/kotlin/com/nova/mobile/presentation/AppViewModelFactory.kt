package com.nova.mobile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.player.PlayerController
import com.nova.mobile.player.createPlayerController
import com.nova.mobile.presentation.viewmodel.AddonsViewModel
import com.nova.mobile.presentation.viewmodel.CatalogViewModel
import com.nova.mobile.presentation.viewmodel.DetailViewModel
import com.nova.mobile.presentation.viewmodel.DownloadsViewModel
import com.nova.mobile.presentation.viewmodel.HomeViewModel
import com.nova.mobile.presentation.viewmodel.LibraryViewModel
import com.nova.mobile.presentation.viewmodel.PlayerViewModel
import com.nova.mobile.presentation.viewmodel.SearchViewModel

class AppViewModelFactory(
    private val container: AppContainer
) {
    fun home(): ViewModelProvider.Factory = viewModelFactory { HomeViewModel(container) }
    fun search(): ViewModelProvider.Factory = viewModelFactory { SearchViewModel(container) }
    fun library(): ViewModelProvider.Factory = viewModelFactory { LibraryViewModel(container) }
    fun downloads(): ViewModelProvider.Factory = viewModelFactory { DownloadsViewModel(container) }
    fun addons(): ViewModelProvider.Factory = viewModelFactory { AddonsViewModel(container) }

    fun detail(type: ContentType, id: String): ViewModelProvider.Factory =
        viewModelFactory { DetailViewModel(container, type, id) }

    fun catalog(catalogId: String, type: ContentType): ViewModelProvider.Factory =
        viewModelFactory { CatalogViewModel(container, catalogId, type) }

    fun player(
        itemId: String,
        videoId: String,
        itemName: String,
        itemPoster: String?,
        itemBackground: String?,
        controller: PlayerController
    ): ViewModelProvider.Factory = viewModelFactory {
        PlayerViewModel(
            container = container,
            itemId = itemId,
            videoId = videoId,
            itemName = itemName,
            itemPoster = itemPoster,
            itemBackground = itemBackground,
            controller = controller
        )
    }
}
