package com.nova.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addons")
data class AddonEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val description: String,
    val baseUrl: String,
    val types: String,
    val catalogsJson: String,
    val resourcesJson: String,
    val iconUrl: String?,
    val enabled: Boolean,
    val isOfficial: Boolean
)

@Entity(tableName = "progress", primaryKeys = ["itemId", "videoId"])
data class ProgressEntity(
    val itemId: String,
    val videoId: String?,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
)

@Entity(tableName = "library", primaryKeys = ["itemId", "type"])
data class LibraryEntity(
    val itemId: String,
    val type: String,
    val addedAt: Long,
    val note: String?
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val itemName: String,
    val videoId: String?,
    val streamUrl: String,
    val poster: String?,
    val state: String,
    val progress: Float,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val createdAt: Long
)
