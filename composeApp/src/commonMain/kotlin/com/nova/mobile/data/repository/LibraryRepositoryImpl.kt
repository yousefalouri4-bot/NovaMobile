package com.nova.mobile.data.repository

import com.nova.mobile.data.local.LocalDataSource
import com.nova.mobile.domain.model.LibraryEntry
import com.nova.mobile.domain.model.LibraryEntryType
import com.nova.mobile.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibraryRepositoryImpl(
    private val local: LocalDataSource
) : LibraryRepository {
    override fun observe(type: LibraryEntryType): Flow<List<LibraryEntry>> =
        local.observeLibrary(type)

    override fun observeAll(): Flow<List<LibraryEntry>> = local.observeLibraryAll()

    override suspend fun add(entry: LibraryEntry) = local.addLibraryEntry(entry)

    override suspend fun remove(itemId: String, type: LibraryEntryType) =
        local.removeLibraryEntry(itemId, type)

    override suspend fun isInLibrary(itemId: String, type: LibraryEntryType): Boolean =
        local.isInLibrary(itemId, type)
}
