package com.nova.mobile.domain.usecase

import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.model.WatchProgress
import com.nova.mobile.domain.repository.LibraryRepository
import com.nova.mobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

class TrackProgressUseCase(
    private val progressRepository: ProgressRepository
) {
    suspend operator fun invoke(progress: WatchProgress) = progressRepository.saveProgress(progress)
}

class ContinueWatchingUseCase(
    private val progressRepository: ProgressRepository
) {
    operator fun invoke(): Flow<List<WatchProgress>> = progressRepository.observeContinueWatching()
}

class ToggleLibraryEntryUseCase(
    private val libraryRepository: LibraryRepository
) {
    suspend operator fun invoke(
        itemId: String,
        type: LibraryEntryType,
        note: String? = null
    ) {
        if (libraryRepository.isInLibrary(itemId, type)) {
            libraryRepository.remove(itemId, type)
        } else {
            libraryRepository.add(
                LibraryEntry(
                    itemId = itemId,
                    type = type,
                    addedAt = currentTimeMillis(),
                    note = note
                )
            )
        }
    }
}

internal expect fun currentTimeMillis(): Long
