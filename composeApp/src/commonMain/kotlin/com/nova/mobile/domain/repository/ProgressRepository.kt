package com.nova.mobile.domain.repository

import com.nova.mobile.domain.model.WatchProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observeAll(): Flow<List<WatchProgress>>
    fun observeForItem(itemId: String): Flow<WatchProgress?>
    fun observeContinueWatching(): Flow<List<WatchProgress>>
    suspend fun saveProgress(progress: WatchProgress)
    suspend fun getProgress(itemId: String, videoId: String? = null): WatchProgress?
    suspend fun clear(itemId: String)
}
