package com.nova.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nova.mobile.data.local.entity.AddonEntity
import com.nova.mobile.data.local.entity.DownloadEntity
import com.nova.mobile.data.local.entity.LibraryEntity
import com.nova.mobile.data.local.entity.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AddonDao {
    @Query("SELECT * FROM addons ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<AddonEntity>>

    @Query("SELECT * FROM addons WHERE id = :id")
    fun observe(id: String): Flow<AddonEntity?>

    @Query("SELECT * FROM addons ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<AddonEntity>

    @Query("SELECT * FROM addons WHERE id = :id")
    suspend fun get(id: String): AddonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(addon: AddonEntity)

    @Query("DELETE FROM addons WHERE id = :id")
    suspend fun delete(id: String)

    @Query("UPDATE addons SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE itemId = :itemId ORDER BY updatedAt DESC")
    fun observeForItem(itemId: String): Flow<List<ProgressEntity>>

    @Query("""
        SELECT * FROM progress
        WHERE positionMs > 0 AND durationMs > 0 AND (positionMs * 1.0 / durationMs) < 0.95
        ORDER BY updatedAt DESC LIMIT :limit
    """)
    fun observeContinueWatching(limit: Int): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE itemId = :itemId AND videoId IS :videoId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun get(itemId: String, videoId: String?): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ProgressEntity)

    @Query("DELETE FROM progress WHERE itemId = :itemId")
    suspend fun clear(itemId: String)
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library WHERE type = :type ORDER BY addedAt DESC")
    fun observeByType(type: String): Flow<List<LibraryEntity>>

    @Query("SELECT * FROM library ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<LibraryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: LibraryEntity)

    @Query("DELETE FROM library WHERE itemId = :itemId AND type = :type")
    suspend fun delete(itemId: String, type: String)

    @Query("SELECT EXISTS(SELECT 1 FROM library WHERE itemId = :itemId AND type = :type)")
    suspend fun exists(itemId: String, type: String): Boolean
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE state IN ('QUEUED','DOWNLOADING','PAUSED') ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE state = 'COMPLETED' ORDER BY createdAt DESC")
    fun observeCompleted(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun get(id: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(download: DownloadEntity)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun delete(id: String)
}
