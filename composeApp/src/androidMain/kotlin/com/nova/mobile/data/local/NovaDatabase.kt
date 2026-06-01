package com.nova.mobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nova.mobile.data.local.dao.AddonDao
import com.nova.mobile.data.local.dao.DownloadDao
import com.nova.mobile.data.local.dao.LibraryDao
import com.nova.mobile.data.local.dao.ProgressDao
import com.nova.mobile.data.local.entity.AddonEntity
import com.nova.mobile.data.local.entity.DownloadEntity
import com.nova.mobile.data.local.entity.LibraryEntity
import com.nova.mobile.data.local.entity.ProgressEntity

@Database(
    entities = [
        AddonEntity::class,
        ProgressEntity::class,
        LibraryEntity::class,
        DownloadEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun addonDao(): AddonDao
    abstract fun progressDao(): ProgressDao
    abstract fun libraryDao(): LibraryDao
    abstract fun downloadDao(): DownloadDao
}
