package com.nova.mobile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.Download
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DownloadsUiState(
    val active: List<Download> = emptyList(),
    val completed: List<Download> = emptyList()
)

class DownloadsViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _state = MutableStateFlow(DownloadsUiState())
    val state: StateFlow<DownloadsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.downloadRepository.observeAll().collect { all ->
                _state.update {
                    it.copy(
                        active = all.filter { d ->
                            d.state == com.nova.mobile.domain.model.DownloadState.QUEUED ||
                                d.state == com.nova.mobile.domain.model.DownloadState.DOWNLOADING ||
                                d.state == com.nova.mobile.domain.model.DownloadState.PAUSED ||
                                d.state == com.nova.mobile.domain.model.DownloadState.FAILED
                        },
                        completed = all.filter { it.state == com.nova.mobile.domain.model.DownloadState.COMPLETED }
                    )
                }
            }
        }
    }

    fun pause(download: Download) = viewModelScope.launch { container.downloadRepository.pause(download.id) }
    fun resume(download: Download) = viewModelScope.launch { container.downloadRepository.resume(download.id) }
    fun cancel(download: Download) = viewModelScope.launch { container.downloadRepository.cancel(download.id) }
    fun delete(download: Download) = viewModelScope.launch { container.downloadRepository.delete(download.id) }
}
