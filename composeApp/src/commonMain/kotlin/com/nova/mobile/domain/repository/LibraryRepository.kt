package com.nova.mobile.domain.repository

import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    fun observe(type: LibraryEntryType): Flow<List<LibraryEntry>>
    fun observeAll(): Flow<List<LibraryEntry>>
    suspend fun add(entry: LibraryEntry)
    suspend fun remove(itemId: String, type: LibraryEntryType)
    suspend fun isInLibrary(itemId: String, type: LibraryEntryType): Boolean
}
