package com.nova.mobile.data.repository

import com.nova.mobile.data.local.LocalDataSource
import com.nova.mobile.domain.model.WatchProgress
import com.nova.mobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

class ProgressRepositoryImpl(
    private val local: LocalDataSource
) : ProgressRepository {
    override fun observeAll(): Flow<List<WatchProgress>> = local.observeProgressAll()
    override fun observeForItem(itemId: String): Flow<WatchProgress?> = local.observeProgressForItem(itemId)
    override fun observeContinueWatching(): Flow<List<WatchProgress>> = local.observeContinueWatching()
    override suspend fun saveProgress(progress: WatchProgress) = local.saveProgress(progress)
    override suspend fun getProgress(itemId: String, videoId: String?): WatchProgress? =
        local.getProgress(itemId, videoId)
    override suspend fun clear(itemId: String) = local.clearProgress(itemId)
}
