package com.nova.mobile.domain.model

data class Download(
    val id: String,
    val itemId: String,
    val itemName: String,
    val videoId: String? = null,
    val streamUrl: String,
    val poster: String? = null,
    val state: DownloadState,
    val progress: Float = 0f,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val createdAt: Long
)

enum class DownloadState { QUEUED, DOWNLOADING, PAUSED, COMPLETED, FAILED, CANCELED }
