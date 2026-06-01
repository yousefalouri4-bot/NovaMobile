package com.nova.mobile.domain.model

enum class LibraryEntryType { FAVORITE, WATCHLIST, COLLECTION }

data class LibraryEntry(
    val itemId: String,
    val type: LibraryEntryType,
    val addedAt: Long,
    val note: String? = null
)
