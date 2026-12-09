package com.example.umarmasjid.core.data.repository

import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.umarmasjid.core.data.local_database.dao.SyncOperationDao
import com.example.umarmasjid.core.domain.model.SyncActivitySnapshot
import com.example.umarmasjid.core.domain.model.SyncOperation
import com.example.umarmasjid.core.domain.repository.SyncActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class RoomSyncActivityRepository @Inject constructor(
    private val syncOperationDao: SyncOperationDao,
    private val workManager: WorkManager,
) : SyncActivityRepository {
    override fun observeSyncActivity(): Flow<SyncActivitySnapshot> =
        combine(
            syncOperationDao.getAllOperationsFlow(),
            workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME),
        ) { operations, workInfos ->
            SyncActivitySnapshot(
                operations = operations.map { operation ->
                    SyncOperation(
                        id = operation.id,
                        entityType = operation.entityType,
                        operation = operation.operation,
                        createdAt = operation.createdAt,
                        status = operation.status,
                        errorMessage = operation.errorMessage,
                        syncedAt = operation.syncedAt,
                        entityName = operation.entityName,
                        entityDetails = operation.entityDetails,
                        amount = operation.amount,
                        relatedDate = operation.relatedDate,
                    )
                },
                isSyncing = workInfos.any { workInfo ->
                    workInfo.state in ACTIVE_WORK_STATES
                },
            )
        }

    private companion object {
        const val SYNC_WORK_NAME = "SyncOutboxWork"
        val ACTIVE_WORK_STATES = setOf(
            WorkInfo.State.RUNNING,
            WorkInfo.State.ENQUEUED,
            WorkInfo.State.BLOCKED,
        )
    }
}
