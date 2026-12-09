package com.example.umarmasjid.core.data.repository

import com.example.umarmasjid.core.data.local_database.dao.SyncOperationDao
import com.example.umarmasjid.core.domain.repository.PendingSyncRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomPendingSyncRepository @Inject constructor(
    private val syncOperationDao: SyncOperationDao,
) : PendingSyncRepository {
    override fun observePendingCount(): Flow<Int> =
        syncOperationDao.getPendingCountFlow()
}
