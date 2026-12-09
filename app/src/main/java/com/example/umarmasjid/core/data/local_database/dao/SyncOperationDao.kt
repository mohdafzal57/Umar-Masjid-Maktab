package com.example.umarmasjid.core.data.local_database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.umarmasjid.core.data.local_database.model.SyncOperationEntity

object SyncEntityType {
    const val STUDENT = "students"
    const val ATTENDANCE = "attendances"
    const val PAYMENT = "payments"
}

object SyncOperationType {
    const val INSERT = "INSERT"
    const val UPDATE = "UPDATE"
    const val DELETE = "DELETE"
}

@Dao
interface SyncOperationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(operation: SyncOperationEntity)

    @Query("SELECT * FROM sync_operations WHERE status != 'SYNCED' ORDER BY createdAt ASC")
    suspend fun getAllPending(): List<SyncOperationEntity>

    @Query("SELECT * FROM sync_operations ORDER BY createdAt DESC")
    fun getAllOperationsFlow(): kotlinx.coroutines.flow.Flow<List<SyncOperationEntity>>

    @Query("SELECT COUNT(*) FROM sync_operations WHERE status != 'SYNCED'")
    fun getPendingCountFlow(): kotlinx.coroutines.flow.Flow<Int>

    @Query("DELETE FROM sync_operations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM sync_operations WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("UPDATE sync_operations SET status = 'SYNCED', syncedAt = :timestamp, errorMessage = NULL WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>, timestamp: Long)

    @Query("UPDATE sync_operations SET status = 'FAILED', errorMessage = :errorMessage, retryCount = retryCount + 1 WHERE id IN (:ids)")
    suspend fun markAsFailed(ids: List<String>, errorMessage: String?)

    @Query("UPDATE sync_operations SET status = 'PENDING', errorMessage = NULL WHERE id IN (:ids)")
    suspend fun markAsPending(ids: List<String>)

    @Query("DELETE FROM sync_operations WHERE status = 'SYNCED' AND syncedAt < :timestampThreshold")
    suspend fun deleteOldSyncedOperations(timestampThreshold: Long)

    @Query("UPDATE sync_operations SET retryCount = retryCount + 1 WHERE id = :id")
    suspend fun incrementRetry(id: String)

    // Clear stale operations if a DELETE replaces earlier INSERT/UPDATE
    @Query("DELETE FROM sync_operations WHERE entityId = :entityId AND id != :currentOpId")
    suspend fun clearPrecedingForEntity(entityId: String, currentOpId: String)
}